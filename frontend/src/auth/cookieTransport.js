import axios from 'axios';
import { COOKIE_AUTH } from './mode.js';
import {
  sessionEpoch, beginSessionTransition, writeCookieProfile, clearSession, removeLegacyTokens,
} from './session.js';

// Injectable transport makes refresh races and retries testable without browser cookies.
export function createCookieTransport({ http, epoch, begin, update, clear, lock = async (_kind, work) => work() }) {
  const csrf = {};
  const refreshes = {};
  const bases = { staff: '/auth', member: '/member-auth' };

  function csrfToken(kind, renew = false) {
    if (renew) delete csrf[kind];
    if (!csrf[kind]) {
      csrf[kind] = http.get(bases[kind] + '/csrf').then((response) => response.data.token)
        .catch((error) => { delete csrf[kind]; throw error; });
    }
    return csrf[kind];
  }
  async function control(kind, action, data) {
    const token = await csrfToken(kind);
    try {
      return await http.post(bases[kind] + '/' + action, data ?? {}, { headers: { 'X-CSRF-TOKEN': token } });
    } catch (error) {
      if (error.response?.status !== 403 || error.response?.data?.code !== 'CSRF_INVALID') throw error;
      const renewed = await csrfToken(kind, true);
      return http.post(bases[kind] + '/' + action, data ?? {}, { headers: { 'X-CSRF-TOKEN': renewed } });
    }
  }
  async function refresh(kind) {
    if (refreshes[kind]) return refreshes[kind];
    const generation = epoch(kind);
    refreshes[kind] = lock(kind, async () => {
      if (generation !== epoch(kind)) throw new Error('Session changed while refreshing.');
      // Another tab may already have refreshed while this one waited for its lock.
      try { await http.get(bases[kind] + '/me'); return; }
      catch (error) { if (error.response?.status !== 401) throw error; }
      try {
        await control(kind, 'refresh');
      } catch (error) {
        if (error.response?.status === 409) {
          // A newer rotation won; accept it only when the current cookies authenticate.
          await http.get(bases[kind] + '/me');
          return;
        }
        throw error;
      }
    }).catch((error) => {
      if ([401, 403].includes(error.response?.status) && epoch(kind) === generation) clear(kind);
      throw error;
    }).finally(() => { delete refreshes[kind]; });
    return refreshes[kind];
  }
  async function restore(kind) {
    const generation = epoch(kind);
    let response;
    try {
      try { response = await http.get(bases[kind] + '/me'); }
      catch (error) {
        if (error.response?.status !== 401) throw error;
        await refresh(kind);
        response = await http.get(bases[kind] + '/me');
      }
      if (generation === epoch(kind)) update(kind, response.data);
      return response.data;
    } catch (error) {
      if (generation !== epoch(kind)) return null;
      if ([401, 403].includes(error.response?.status)) {
        if (generation === epoch(kind)) clear(kind);
        return null;
      }
      throw error;
    }
  }
  async function authenticate(kind, action, data) {
    const generation = begin(kind);
    return lock(kind, async () => {
      const response = await control(kind, action, data);
      delete csrf[kind]; // Login rotates the CSRF cookie; initialize a new token on the next write.
      if (generation === epoch(kind)) update(kind, response.data);
      return response.data;
    });
  }
  async function logout(kind) {
    const generation = begin(kind);
    return lock(kind, async () => {
      await control(kind, 'logout');
      delete csrf[kind];
      if (generation === epoch(kind)) clear(kind);
    });
  }
  function attach(client, kind) {
    client.interceptors.request.use(async (config) => {
      config.withCredentials = true;
      config.headers.delete('Authorization');
      config.__tfEpoch ??= epoch(kind);
      if (!['get', 'head', 'options'].includes((config.method || 'get').toLowerCase())) {
        config.headers.set('X-CSRF-TOKEN', await csrfToken(kind));
      }
      if (config.__tfEpoch !== epoch(kind)) throw new Error('Session changed before the request could be sent.');
      return config;
    });
    client.interceptors.response.use((response) => response, async (error) => {
      const request = error.config;
      if (!request || request.__tfEpoch !== epoch(kind)) throw error;
      const controlRequest = /^\/(auth|member-auth)\/(login|signup|logout|refresh|csrf)(?:$|\?)/.test(request.url);
      if (controlRequest) throw error;
      if (error.response?.status === 403 && error.response?.data?.code === 'CSRF_INVALID' && !request.__tfCsrfRetried) {
        request.__tfCsrfRetried = true;
        await csrfToken(kind, true);
        if (request.__tfEpoch !== epoch(kind)) throw error;
        return client.request(request);
      }
      if (error.response?.status === 401 && !request.__tfRetried) {
        request.__tfRetried = true;
        await refresh(kind);
        if (request.__tfEpoch !== epoch(kind)) throw error;
        return client.request(request);
      }
      if (error.response?.status === 401) clear(kind);
      throw error;
    });
  }
  return { attach, authenticate, logout, restore, refresh, csrfToken };
}

const http = axios.create({ baseURL: '/api', withCredentials: true, timeout: 15000 });
const browserLock = (kind, work) => globalThis.navigator?.locks
  ? navigator.locks.request('tf-' + kind + '-session', work) : work();
export const cookieTransport = createCookieTransport({
  http, epoch: sessionEpoch, begin: beginSessionTransition,
  update: writeCookieProfile, clear: clearSession, lock: browserLock,
});

let initialization;
export async function initializeCookieAuth() {
  if (!COOKIE_AUTH) return;
  removeLegacyTokens();
  if (!initialization) {
    initialization = http.get('/auth/config').then(({ data }) => {
      if (data.mode !== 'cookie') throw new Error('Cookie authentication is not enabled on the server.');
    }).catch((error) => { initialization = undefined; throw error; });
  }
  return initialization;
}
