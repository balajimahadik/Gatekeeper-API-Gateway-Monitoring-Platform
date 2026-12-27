export const SESSION_KEY = 'gatekeeper-control-plane-session';
export const BASE = {
  login: '/api/auth/login',
  organizations: '/api/platform/organizations',
  routes: '/api/tenant/routes',
  organization: '/api/tenant/organization',
  audit: '/api/tenant/audit-records',
  versions: '/api/tenant/route-versions/'
};
export function correlationId() {
  return globalThis.crypto?.randomUUID?.() || 'ui-' + Date.now() + '-' + Math.random().toString(16).slice(2);
}
export async function request(path, options = {}, token, onExpired) {
  const { method = 'GET', body, allow404, publicRequest, signal } = options;
  const headers = { Accept: 'application/json' };
  if (body !== undefined) headers['Content-Type'] = 'application/json';
  if (!publicRequest && token) headers.Authorization = 'Bearer ' + token;
  if (method !== 'GET') headers['X-Correlation-ID'] = correlationId();
  let response;
  try {
    response = await fetch(path, { method, headers, body: body === undefined ? undefined : JSON.stringify(body), signal });
  } catch (err) {
    if (err.name === 'AbortError') throw err;
    throw new Error('Cannot reach the API management service. Check that Spring Boot is running.');
  }
  if (response.status === 401 && !publicRequest) {
    onExpired?.();
    throw new Error('Your session expired. Please sign in again.');
  }
  if (response.status === 404 && allow404) return null;
  let data = null;
  const type = response.headers.get('content-type') || '';
  if (type.includes('json')) {
    const raw = await response.text();
    if (raw) { try { data = JSON.parse(raw); } catch { throw new Error('The API returned an invalid JSON response.'); } }
  }
  if (!response.ok) {
    const details = data?.errors && typeof data.errors === 'object'
      ? Object.entries(data.errors).map(([key, val]) => key + ': ' + val).join(' · ') : '';
    throw new Error((data?.message || 'Request failed with status ' + response.status) + (details ? ' — ' + details : ''));
  }
  if (!type.includes('json') && method === 'GET' && response.status !== 204) throw new Error('Expected JSON from the API. Verify the backend URL and Spring Boot configuration.');
  if (!type.includes('json') && publicRequest) throw new Error('Expected a JSON login response. Verify the backend.');
  return data;
}
export function restoreSession() {
  try {
    const session = JSON.parse(sessionStorage.getItem(SESSION_KEY));
    if (session?.token && ['PLATFORM_ADMIN','TENANT_ADMIN'].includes(session.role)) return session;
  } catch {}
  return null;
}
