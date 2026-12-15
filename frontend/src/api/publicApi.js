import axios from 'axios';

// Separate instance for public pages: no auth header, no 401 redirect-to-login
// behavior (that's only for the admin panel).
const publicApi = axios.create({
  baseURL: '/api',
  timeout: 15000,
});

export default publicApi;
