import { createContext, useContext, useState, useCallback, useEffect } from 'react';
import api from '../api/axios';
import { readSession, writeSession, clearSession, observeSession } from '../auth/session';
import { COOKIE_AUTH } from '../auth/mode.js';
import { initializeCookieAuth, cookieTransport } from '../auth/cookieTransport.js';
import { useSessionRestore, notifySessionChange } from '../hooks/useSessionRestore';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const restoration = useSessionRestore('staff');
  const [user, setUser] = useState(() => readSession('staff'));
  useEffect(() => observeSession('staff', (next) => {
    setUser((previous) => JSON.stringify(previous) === JSON.stringify(next) ? previous : next);
  }), []);

  const login = useCallback(async (username, password) => {
    if (COOKIE_AUTH) {
      await initializeCookieAuth();
      const data = await cookieTransport.authenticate('staff', 'login', { username, password });
      restoration.clearSessionError();
      notifySessionChange('staff');
      return data;
    }
    const res = await api.post('/auth/login', { username, password });
    const { token, username: uname, role } = res.data;
    writeSession('staff', token, { username: uname, role });
    setUser({ username: uname, role });
    return { username: uname, role };
  }, []);

  const logout = useCallback(async () => {
    if (COOKIE_AUTH) {
      await cookieTransport.logout('staff');
      notifySessionChange('staff');
      return;
    }
    clearSession('staff');
    setUser(null);
  }, []);

  return (
    <AuthContext.Provider value={{ user, login, logout, ...restoration }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within AuthProvider');
  return ctx;
}
