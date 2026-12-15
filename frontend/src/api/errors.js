// Always return text, including when the backend returns an ApiError object.
export function apiErrorMessage(error, fallback = 'Unable to complete this request. Please try again.') {
  const status = error.response?.status;
  if (status === 429) {
    const seconds = Number(error.response?.headers?.['retry-after']);
    return seconds > 0
      ? `Too many attempts. Please try again in ${Math.ceil(seconds)} seconds.`
      : 'Too many attempts. Please try again shortly.';
  }
  if (status === 401) return 'Your session has expired. Please log in again.';
  if (status === 403) return 'You do not have permission to perform this action.';
  if (status >= 500) return 'The service is temporarily unavailable. Please try again later.';
  const body = error.response?.data;
  if (typeof body === 'string' && body.length < 300 && !body.trim().startsWith('<')) return body;
  if (typeof body?.message === 'string') return body.message;
  return fallback;
}
