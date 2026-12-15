import axios from 'axios';
import { expireRequestSession } from '../auth/session.js';
import { COOKIE_AUTH } from '../auth/mode.js';
import { cookieTransport } from '../auth/cookieTransport.js';

// For authenticated platform-member calls (subscriptions, check-ins,
// member dashboard in later phases). Separate from the admin api/axios.js
// (different token, different storage key, no redirect-to-admin-login
// on 401 - that would send a logged-out member to the staff login page,
// which is wrong).
const memberApi = axios.create({
  baseURL: '/api',
  timeout: 15000,
});

memberApi.interceptors.request.use((config) => {
  if (COOKIE_AUTH) return config;
  const token = localStorage.getItem('tf_member_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

memberApi.interceptors.response.use(
  (response) => response,
  (error) => {
    if (!COOKIE_AUTH && error.response?.status === 401) expireRequestSession('member', error.config?.headers?.Authorization);
    return Promise.reject(error);
  }
);

if (COOKIE_AUTH) cookieTransport.attach(memberApi, 'member');

export default memberApi;
