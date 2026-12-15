import { test } from 'node:test';
import assert from 'node:assert/strict';
import axios from 'axios';
import { createCookieTransport } from '../src/auth/cookieTransport.js';
import { sessionEpoch, beginSessionTransition, receiveSessionChange } from '../src/auth/session.js';

const failure = (status, code) => ({ response: { status, data: { code } } });
function fixture(overrides = {}) {
  const state = { staff: 0, member: 0, profiles: {}, cleared: [], posts: [] };
  const http = {
    get: async (url) => {
      if (url.endsWith('/csrf')) return { data: { token: 'csrf-fixture' } };
      throw failure(401);
    },
    post: async (url, body, config) => {
      state.posts.push({ url, config });
      return { data: { fullName: 'Test Member' } };
    },
    ...overrides,
  };
  const transport = createCookieTransport({
    http,
    epoch: (kind) => state[kind],
    begin: (kind) => ++state[kind],
    update: (kind, profile) => { state.profiles[kind] = profile; },
    clear: (kind) => { state[kind]++; state.cleared.push(kind); delete state.profiles[kind]; },
  });
  return { state, http, transport };
}

test('cookie login sends CSRF and stores only the returned profile in memory', async () => {
  const { state, transport } = fixture();
  await transport.authenticate('member', 'login', {});
  assert.equal(state.posts[0].url, '/member-auth/login');
  assert.equal(state.posts[0].config.headers['X-CSRF-TOKEN'], 'csrf-fixture');
  assert.deepEqual(state.profiles.member, { fullName: 'Test Member' });
  assert.equal(state.profiles.staff, undefined);
});

test('parallel refreshes share one request per authentication context', async () => {
  const { state, transport } = fixture();
  await Promise.all([transport.refresh('staff'), transport.refresh('staff'), transport.refresh('member')]);
  assert.equal(state.posts.filter((request) => request.url === '/auth/refresh').length, 1);
  assert.equal(state.posts.filter((request) => request.url === '/member-auth/refresh').length, 1);
});

test('another tab completing refresh avoids a second rotation after lock acquisition', async () => {
  const { state, transport } = fixture({ get: async () => ({ data: { username: 'fixture', role: 'Staff' } }) });
  await transport.refresh('staff');
  assert.equal(state.posts.length, 0);
});

test('401 refresh failures clear only the affected context', async () => {
  const { state, transport } = fixture({ post: async () => { throw failure(401); } });
  await assert.rejects(transport.refresh('member'));
  assert.deepEqual(state.cleared, ['member']);
});

test('429 and network refresh failures keep the session state for retry', async () => {
  for (const error of [failure(429), new Error('network')]) {
    const { state, transport } = fixture({ post: async () => { throw error; } });
    await assert.rejects(transport.refresh('staff'));
    assert.deepEqual(state.cleared, []);
  }
});

test('protected request retries exactly once after refresh and never attaches a bearer', async () => {
  const { state, transport } = fixture();
  let attempts = 0;
  const client = axios.create({ adapter: async (config) => {
    assert.equal(config.withCredentials, true);
    assert.equal(config.headers.get('Authorization'), undefined);
    if (++attempts === 1) throw { ...failure(401), config };
    return { status: 200, data: [], headers: {}, config };
  } });
  transport.attach(client, 'staff');
  await client.get('/members', { headers: { Authorization: 'obsolete-fixture' } });
  assert.equal(attempts, 2);
  assert.equal(state.posts.length, 1);
});

test('repeated 401 cannot cause an infinite refresh loop', async () => {
  const { state, transport } = fixture();
  let attempts = 0;
  const client = axios.create({ adapter: async (config) => {
    attempts++; throw { ...failure(401), config };
  } });
  transport.attach(client, 'staff');
  await assert.rejects(client.get('/members'));
  assert.equal(attempts, 2);
  assert.equal(state.posts.length, 1);
  assert.deepEqual(state.cleared, ['staff']);
});

test('RBAC 403 and rate-limit 429 never trigger refresh', async () => {
  for (const status of [403, 429]) {
    const { state, transport } = fixture();
    const client = axios.create({ adapter: async (config) => { throw { ...failure(status), config }; } });
    transport.attach(client, 'member');
    await assert.rejects(client.post('/checkins', {}));
    assert.equal(state.posts.length, 0);
    assert.deepEqual(state.cleared, []);
  }
});

test('a stale CSRF rejection initializes a new token and retries only once', async () => {
  const { state, transport } = fixture();
  let attempts = 0;
  const client = axios.create({ adapter: async (config) => {
    if (++attempts === 1) throw { ...failure(403, 'CSRF_INVALID'), config };
    return { status: 200, data: {}, headers: {}, config };
  } });
  transport.attach(client, 'member');
  await client.post('/favorites/7', {});
  assert.equal(attempts, 2);
  assert.equal(state.posts.length, 0);
});

test('CSRF recovery cannot replay an older action under a newer login', async () => {
  let resolveRenewal, signalRenewal;
  const renewal = new Promise((resolve) => { resolveRenewal = resolve; });
  const started = new Promise((resolve) => { signalRenewal = resolve; });
  let fetches = 0;
  const { state, transport } = fixture({ get: async () => {
    if (++fetches === 1) return { data: { token: 'csrf-fixture' } };
    signalRenewal();
    return renewal;
  } });
  let attempts = 0;
  const client = axios.create({ adapter: async (config) => {
    attempts++;
    throw { ...failure(403, 'CSRF_INVALID'), config };
  } });
  transport.attach(client, 'member');
  const pending = client.post('/favorites/7', {});
  await started;
  state.member++;
  resolveRenewal({ data: { token: 'renewed-fixture' } });
  await assert.rejects(pending);
  assert.equal(attempts, 1);
});

test('late restore cannot replace a newer login', async () => {
  let resolveRestore;
  const oldResponse = new Promise((resolve) => { resolveRestore = resolve; });
  const { state, transport } = fixture({
    get: async (url) => url.endsWith('/csrf') ? { data: { token: 'csrf-fixture' } } : oldResponse,
  });
  const restoring = transport.restore('member');
  await transport.authenticate('member', 'login', {});
  resolveRestore({ data: { fullName: 'Previous Member' } });
  await restoring;
  assert.equal(state.profiles.member.fullName, 'Test Member');
});

test('a failed stale restore cannot invalidate a successful newer login', async () => {
  let rejectRestore;
  const oldResponse = new Promise((_resolve, reject) => { rejectRestore = reject; });
  const { state, transport } = fixture({
    get: async (url) => url.endsWith('/csrf') ? { data: { token: 'csrf-fixture' } } : oldResponse,
  });
  const restoring = transport.restore('member');
  await transport.authenticate('member', 'login', {});
  rejectRestore(new Error('old network failure'));
  await assert.doesNotReject(restoring);
  assert.equal(state.profiles.member.fullName, 'Test Member');
});

test('a cross-tab login invalidates older restores before reconciling the new profile', async () => {
  let resolveOld;
  const oldResponse = new Promise((resolve) => { resolveOld = resolve; });
  let requests = 0;
  let profile;
  const staffEpoch = sessionEpoch('staff');
  const memberEpoch = sessionEpoch('member');
  const transport = createCookieTransport({
    http: { get: async () => ++requests === 1 ? oldResponse : { data: { fullName: 'Current Member' } } },
    epoch: sessionEpoch,
    begin: beginSessionTransition,
    update: (_kind, next) => { profile = next; },
    clear: () => assert.fail('A successful cross-tab login must not clear the session.'),
  });
  const pending = transport.restore('member');
  await receiveSessionChange('member', 'member', () => transport.restore('member'));
  resolveOld({ data: { fullName: 'Previous Member' } });
  await pending;
  assert.equal(profile.fullName, 'Current Member');
  assert.equal(sessionEpoch('member'), memberEpoch + 1);
  assert.equal(sessionEpoch('staff'), staffEpoch);
});

test('a cross-tab event for another context does not disturb the current session', () => {
  const memberEpoch = sessionEpoch('member');
  const staffEpoch = sessionEpoch('staff');
  let restores = 0;
  receiveSessionChange('member', 'staff', () => { restores++; });
  assert.equal(restores, 0);
  assert.equal(sessionEpoch('member'), memberEpoch);
  assert.equal(sessionEpoch('staff'), staffEpoch);
});

test('logout waits for server revocation and does not clear the other context', async () => {
  const { state, transport } = fixture();
  await transport.authenticate('staff', 'login', {});
  await transport.authenticate('member', 'login', {});
  await transport.logout('staff');
  assert.deepEqual(state.cleared, ['staff']);
  assert.ok(state.profiles.member);
});

test('failed logout does not claim the server session has been revoked', async () => {
  const { state, transport } = fixture({ post: async () => { throw new Error('network'); } });
  await assert.rejects(transport.logout('member'));
  assert.deepEqual(state.cleared, []);
});

test('control requests renew stale CSRF once without falling back to a bearer', async () => {
  let attempts = 0;
  const { state, transport } = fixture({ post: async (_url, _body, config) => {
    assert.ok(config.headers['X-CSRF-TOKEN']);
    if (++attempts === 1) throw failure(403, 'CSRF_INVALID');
    return { data: { fullName: 'Test Member' } };
  } });
  await transport.authenticate('member', 'login', {});
  assert.equal(attempts, 2);
  assert.equal(state.profiles.member.fullName, 'Test Member');
});
