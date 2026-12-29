const TOKEN_KEY = 'ems.jwt';

export function getToken() {
  return sessionStorage.getItem(TOKEN_KEY);
}

export function saveToken(token) {
  sessionStorage.setItem(TOKEN_KEY, token);
}

export function clearToken() {
  sessionStorage.removeItem(TOKEN_KEY);
}

export async function api(path, { token = getToken(), method = 'GET', body } = {}) {
  const headers = { Accept: 'application/json' };
  if (body !== undefined) headers['Content-Type'] = 'application/json';
  if (token) headers.Authorization = `Bearer ${token}`;

  let response;
  try {
    response = await fetch(path, {
      method,
      headers,
      body: body === undefined ? undefined : JSON.stringify(body),
    });
  } catch {
    throw new Error('Could not reach EMS. Make sure the backend is running.');
  }

  let payload;
  try {
    payload = await response.json();
  } catch {
    payload = null;
  }
  if (!response.ok || payload?.success === false) {
    if (response.status === 401) window.dispatchEvent(new Event('ems:unauthorized'));
    const validation = Array.isArray(payload?.data) ? payload.data.join(' ') : '';
    throw new Error(validation || payload?.message || `Request failed (${response.status}).`);
  }
  return payload?.data;
}
