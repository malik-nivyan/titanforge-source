// Explicit coordinated activation; never infer a legacy fallback after a cookie failure.
export const COOKIE_AUTH = import.meta.env?.VITE_AUTH_MODE === 'cookie';
