import { COOKIE_AUTH } from './mode.js';

const cookieProfiles = { staff: null, member: null };
const epochs = { staff: 0, member: 0 };
export const sessionEpoch = (kind) => epochs[kind];
export const beginSessionTransition = (kind) => ++epochs[kind];

// Cookies change across tabs, but in-memory profiles and request epochs do not.
// Invalidate responses captured before another tab changed this session.
export function receiveSessionChange(kind, changedKind, restore) {
  if (changedKind !== kind) return;
  beginSessionTransition(kind);
  return restore();
}

export function writeCookieProfile(kind, profile) {
  cookieProfiles[kind] = profile;
  window.dispatchEvent(new CustomEvent(SESSION_EVENT, { detail: kind }));
}

export function removeLegacyTokens() {
  for (const keys of Object.values(sessions)) {
    localStorage.removeItem(keys.token);
    localStorage.removeItem(keys.profile);
  }
}

const sessions = {
  staff: { token: 'tf_token', profile: 'tf_user' },
  member: { token: 'tf_member_token', profile: 'tf_member' },
};

export const SESSION_EVENT = 'tf-session-changed';

// This client-side expiry hint never grants API authorization; the server verifies JWTs.
export function tokenExpiresAt(token) {
  try {
    const payload = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
    const { exp } = JSON.parse(atob(payload));
    return typeof exp === 'number' && Number.isFinite(exp) ? exp * 1000 : 0;
  } catch {
    return 0;
  }
}

export function clearSession(kind) {
  epochs[kind]++;
  cookieProfiles[kind] = null;
  const keys = sessions[kind];
  localStorage.removeItem(keys.token);
  localStorage.removeItem(keys.profile);
  window.dispatchEvent(new CustomEvent(SESSION_EVENT, { detail: kind }));
}

// A late response from an older login must not log out a newer session.
export function expireRequestSession(kind, requestAuthorization) {
  const token = localStorage.getItem(sessions[kind].token);
  if (!token || requestAuthorization === `Bearer ${token}`) clearSession(kind);
}

export function readSession(kind) {
  if (COOKIE_AUTH) return cookieProfiles[kind];
  const keys = sessions[kind];
  try {
    const token = localStorage.getItem(keys.token);
    const profile = JSON.parse(localStorage.getItem(keys.profile));
    const valid = kind === 'staff'
      ? typeof profile?.username === 'string' && ['Admin', 'Staff'].includes(profile.role)
      : typeof profile?.fullName === 'string' && typeof profile?.email === 'string';
    if (valid && tokenExpiresAt(token || '') > Date.now()) return profile;
  } catch {
    // Ignore corrupt browser storage; one bad entry must not crash the entire app.
  }
  localStorage.removeItem(keys.token);
  localStorage.removeItem(keys.profile);
  return null;
}

export function writeSession(kind, token, profile) {
  if (COOKIE_AUTH) throw new Error('Token storage is disabled in cookie mode.');
  const keys = sessions[kind];
  localStorage.setItem(keys.token, token);
  localStorage.setItem(keys.profile, JSON.stringify(profile));
  window.dispatchEvent(new CustomEvent(SESSION_EVENT, { detail: kind }));
}

export function observeSession(kind, onChange) {
  const sync = () => onChange(readSession(kind));
  const localChange = (event) => { if (event.detail === kind) sync(); };
  const storageChange = (event) => {
    if (!event.key || Object.values(sessions[kind]).includes(event.key)) sync();
  };
  window.addEventListener(SESSION_EVENT, localChange);
  window.addEventListener('storage', storageChange);
  window.addEventListener('focus', sync);
  // Also expire idle tabs without waiting for an API request.
  const timer = window.setInterval(sync, 1000);
  return () => {
    window.removeEventListener(SESSION_EVENT, localChange);
    window.removeEventListener('storage', storageChange);
    window.removeEventListener('focus', sync);
    window.clearInterval(timer);
  };
}

export function safeReturnTo(value, fallback) {
  return typeof value === 'string' && value.startsWith('/') && !value.startsWith('//')
    && !/[\u0000-\u001f\u007f\\]/.test(value) ? value : fallback;
}
