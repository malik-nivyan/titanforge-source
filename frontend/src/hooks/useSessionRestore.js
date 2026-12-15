import { useEffect, useState, useCallback } from 'react';
import { COOKIE_AUTH } from '../auth/mode.js';
import { initializeCookieAuth, cookieTransport } from '../auth/cookieTransport.js';
import { apiErrorMessage } from '../api/errors.js';
import { readSession, receiveSessionChange } from '../auth/session.js';

export function useSessionRestore(kind) {
  const [loading, setLoading] = useState(COOKIE_AUTH);
  const [sessionError, setError] = useState('');
  const retrySession = useCallback(async () => {
    if (!COOKIE_AUTH) return;
    if (!readSession(kind)) setLoading(true);
    setError('');
    try {
      await initializeCookieAuth();
      await cookieTransport.restore(kind);
    } catch (failure) {
      setError(apiErrorMessage(failure, 'Could not restore your session. Please retry.'));
    } finally { setLoading(false); }
  }, [kind]);
  useEffect(() => {
    if (!COOKIE_AUTH) return;
    retrySession();
    window.addEventListener('focus', retrySession);
    const channel = typeof BroadcastChannel === 'undefined' ? null : new BroadcastChannel('tf-auth-state');
    if (channel) channel.onmessage = (event) => receiveSessionChange(kind, event.data, retrySession);
    return () => { window.removeEventListener('focus', retrySession); channel?.close(); };
  }, [kind, retrySession]);
  const clearSessionError = useCallback(() => setError(''), []);
  return { loading, sessionError, retrySession, clearSessionError };
}

export function notifySessionChange(kind) {
  if (COOKIE_AUTH && typeof BroadcastChannel !== 'undefined') {
    const channel = new BroadcastChannel('tf-auth-state');
    channel.postMessage(kind); // Context name only: no tokens or account details.
    channel.close();
  }
}
