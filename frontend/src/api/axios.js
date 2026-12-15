import axios from 'axios';
import { expireRequestSession } from '../auth/session.js';
import { COOKIE_AUTH } from '../auth/mode.js';
import { cookieTransport } from '../auth/cookieTransport.js';
import {gymScopeHeader} from '../utils/gymTenancy.js';

const api = axios.create({
  baseURL: '/api',
  timeout: 15000,
});

api.interceptors.request.use((config) => {
  const gymId = gymScopeHeader(sessionStorage.getItem('tf_gym_id'));
  if (gymId) config.headers['X-TitanForge-Gym-Id'] = gymId;
  if (COOKIE_AUTH) return config;
  if (config.url === '/auth/login') return config;
  const token = localStorage.getItem('tf_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (!COOKIE_AUTH && error.response?.status === 401 && error.config?.url !== '/auth/login') {
      expireRequestSession('staff', error.config?.headers?.Authorization);
    }
    return Promise.reject(error);
  }
);

if (COOKIE_AUTH) cookieTransport.attach(api, 'staff');

export default api;
