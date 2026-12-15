import { createContext, useContext, useState, useCallback, useEffect } from 'react';
import publicApi from '../api/publicApi';
import { readSession, writeSession, clearSession, observeSession } from '../auth/session';
import { COOKIE_AUTH } from '../auth/mode.js';
import { initializeCookieAuth, cookieTransport } from '../auth/cookieTransport.js';
import { useSessionRestore, notifySessionChange } from '../hooks/useSessionRestore';

const MemberAuthContext = createContext(null);

export function MemberAuthProvider({ children }) {
  const restoration = useSessionRestore('member');
  const [member, setMember] = useState(() => readSession('member'));
  useEffect(() => observeSession('member', (next) => {
    setMember((previous) => JSON.stringify(previous) === JSON.stringify(next) ? previous : next);
  }), []);

  const persist = (data) => {
    writeSession('member', data.token, {
      memberId: data.memberId,
      fullName: data.fullName,
      email: data.email,
    });
    setMember({ memberId: data.memberId, fullName: data.fullName, email: data.email });
  };

  const signup = useCallback(async (fullName, email, password, phone) => {
    if (COOKIE_AUTH) {
      await initializeCookieAuth();
      const data = await cookieTransport.authenticate('member', 'signup', { fullName, email, password, phone });
      restoration.clearSessionError();
      notifySessionChange('member');
      return data;
    }
    const res = await publicApi.post('/member-auth/signup', { fullName, email, password, phone });
    persist(res.data);
    return res.data;
  }, []);

  const login = useCallback(async (email, password) => {
    if (COOKIE_AUTH) {
      await initializeCookieAuth();
      const data = await cookieTransport.authenticate('member', 'login', { email, password });
      restoration.clearSessionError();
      notifySessionChange('member');
      return data;
    }
    const res = await publicApi.post('/member-auth/login', { email, password });
    persist(res.data);
    return res.data;
  }, []);

  const logout = useCallback(async () => {
    if (COOKIE_AUTH) {
      await cookieTransport.logout('member');
      notifySessionChange('member');
      return;
    }
    clearSession('member');
    setMember(null);
  }, []);

  return (
    <MemberAuthContext.Provider value={{ member, signup, login, logout, ...restoration }}>
      {children}
    </MemberAuthContext.Provider>
  );
}

export function useMemberAuth() {
  const ctx = useContext(MemberAuthContext);
  if (!ctx) throw new Error('useMemberAuth must be used within MemberAuthProvider');
  return ctx;
}
