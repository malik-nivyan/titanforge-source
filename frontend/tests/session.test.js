import { test, beforeEach } from 'node:test';
import assert from 'node:assert/strict';
import { readSession, writeSession, clearSession, observeSession, tokenExpiresAt, safeReturnTo, removeLegacyTokens } from '../src/auth/session.js';
import { apiErrorMessage } from '../src/api/errors.js';
import api from '../src/api/axios.js';
import memberApi from '../src/api/memberApi.js';
import publicApi from '../src/api/publicApi.js';

function token(exp = Math.floor(Date.now() / 1000) + 60) {
  return 'header.' + Buffer.from(JSON.stringify({ exp })).toString('base64url') + '.signature';
}

beforeEach(() => {
  const values = new Map();
  globalThis.localStorage = {
    getItem: (key) => values.get(key) ?? null,
    setItem: (key, value) => values.set(key, String(value)),
    removeItem: (key) => values.delete(key),
  };
  globalThis.window = new EventTarget();
  window.setInterval = setInterval;
  window.clearInterval = clearInterval;
});

test('activation purges old authentication storage while retaining UI preferences', () => {
  writeSession('staff', token(), { username: 'fixture', role: 'Staff' });
  writeSession('member', token(), { fullName: 'Test Member', email: 'fixture@example.invalid' });
  localStorage.setItem('theme', 'existing-preference');
  removeLegacyTokens();
  for (const key of ['tf_token', 'tf_user', 'tf_member_token', 'tf_member']) assert.equal(localStorage.getItem(key), null);
  assert.equal(localStorage.getItem('theme'), 'existing-preference');
});

test('corrupt browser profile cannot crash app startup', () => {
  localStorage.setItem('tf_user', '{not-json');
  assert.equal(readSession('staff'), null);
  assert.equal(localStorage.getItem('tf_user'), null);
});

test('expired tokens clear their profile without affecting the other context', () => {
  writeSession('staff', token(1), { username: 'fixture', role: 'Staff' });
  writeSession('member', token(), { fullName: 'Test Member', email: 'test@example.invalid' });
  assert.equal(readSession('staff'), null);
  assert.equal(localStorage.getItem('tf_token'), null);
  assert.equal(readSession('member').fullName, 'Test Member');
});

test('logout notifies active contexts and clears only its own storage', () => {
  writeSession('staff', token(), { username: 'fixture', role: 'Admin' });
  writeSession('member', token(), { fullName: 'Test Member', email: 'test@example.invalid' });
  let profile = 'unchanged';
  const stop = observeSession('member', (next) => { profile = next; });
  clearSession('member');
  stop();
  assert.equal(profile, null);
  assert.equal(readSession('staff').role, 'Admin');
});

test('browser focus reconciles an idle expired session', () => {
  writeSession('member', token(1), { fullName: 'Test Member', email: 'test@example.invalid' });
  let profile = 'unchanged';
  const stop = observeSession('member', (next) => { profile = next; });
  window.dispatchEvent(new Event('focus'));
  stop();
  assert.equal(profile, null);
});

test('invalid or missing JWT expiry fails closed in client session hint', () => {
  assert.equal(tokenExpiresAt('invalid'), 0);
  assert.equal(tokenExpiresAt('a.' + Buffer.from('{}').toString('base64url') + '.b'), 0);
});

test('login return navigation rejects external and protocol-relative URLs', () => {
  assert.equal(safeReturnTo('https://example.invalid', '/account'), '/account');
  assert.equal(safeReturnTo('//example.invalid', '/account'), '/account');
  assert.equal(safeReturnTo('/checkin/5', '/account'), '/checkin/5');
});

function rejection(status) {
  return async (config) => {
    throw { config, response: { status, data: { message: 'Request rejected.' }, headers: {} } };
  };
}

for (const [client, path] of [
  [api, '/auth/login'],
  [publicApi, '/member-auth/login'],
  [publicApi, '/member-auth/signup'],
]) {
  test(`public authentication ${path} omits stale stored Authorization tokens`, async () => {
    writeSession('staff', token(), { username: 'fixture', role: 'Staff' });
    writeSession('member', token(), { fullName: 'Test Member', email: 'fixture@example.invalid' });
    let authorization;
    await client.post(path, {}, { adapter: async (config) => {
      authorization = config.headers.get('Authorization');
      return { status: 200, statusText: 'OK', data: {}, headers: {}, config };
    } });
    assert.equal(authorization, undefined);
  });
}

test('failed staff login keeps the form in place instead of logging out a session', async () => {
  writeSession('staff', token(), { username: 'fixture', role: 'Staff' });
  await assert.rejects(api.post('/auth/login', {}, { adapter: rejection(401) }));
  assert.equal(readSession('staff').username, 'fixture');
});

test('401 on protected member API clears member session only', async () => {
  writeSession('member', token(), { fullName: 'Test Member', email: 'test@example.invalid' });
  writeSession('staff', token(), { username: 'fixture', role: 'Staff' });
  await assert.rejects(memberApi.get('/favorites/me', { adapter: rejection(401) }));
  assert.equal(readSession('member'), null);
  assert.equal(readSession('staff').role, 'Staff');
});

test('403 and 429 do not discard a valid authenticated session', async () => {
  writeSession('member', token(), { fullName: 'Test Member', email: 'test@example.invalid' });
  for (const status of [403, 429]) {
    await assert.rejects(memberApi.get('/checkins/me', { adapter: rejection(status) }));
    assert.ok(readSession('member'));
  }
});

test('late 401 from a previous login preserves the newer session', async () => {
  writeSession('member', token(), { fullName: 'Previous Member', email: 'previous@example.invalid' });
  await assert.rejects(memberApi.get('/favorites/me', { adapter: async (config) => {
    writeSession('member', token(Math.floor(Date.now() / 1000) + 120), {
      fullName: 'Current Member', email: 'current@example.invalid',
    });
    throw { config, response: { status: 401 } };
  } }));
  assert.equal(readSession('member').fullName, 'Current Member');
});

test('API object errors and rate limits produce user-visible strings', () => {
  assert.equal(apiErrorMessage({ response: { status: 400, data: { message: 'Invalid email.' } } }), 'Invalid email.');
  assert.match(apiErrorMessage({ response: { status: 429, headers: { 'retry-after': '8' } } }), /8 seconds/);
  assert.match(apiErrorMessage({ response: { status: 403 } }), /permission/);
  assert.doesNotMatch(apiErrorMessage({ response: { status: 500, data: 'internal detail' } }), /internal detail/);
});
