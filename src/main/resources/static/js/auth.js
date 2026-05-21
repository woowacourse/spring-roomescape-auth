const ACCESS_TOKEN_KEY = 'accessToken';

function saveAccessToken(accessToken) {
  if (isLocalStorageAvailable()) {
    window.localStorage.setItem(ACCESS_TOKEN_KEY, accessToken);
  }
  document.cookie = `${ACCESS_TOKEN_KEY}=${encodeURIComponent(
      accessToken)}; path=/`;
}

function getAccessToken() {
  if (isLocalStorageAvailable()) {
    return window.localStorage.getItem(ACCESS_TOKEN_KEY) || getCookie(
        ACCESS_TOKEN_KEY);
  }
  return getCookie(ACCESS_TOKEN_KEY);
}

function removeAccessToken() {
  if (isLocalStorageAvailable()) {
    window.localStorage.removeItem(ACCESS_TOKEN_KEY);
  }
  document.cookie = `${ACCESS_TOKEN_KEY}=; path=/; max-age=0`;
}

function authHeaders(headers = {}) {
  const accessToken = getAccessToken();
  if (!accessToken) {
    return headers;
  }

  return {
    ...headers,
    Authorization: `Bearer ${accessToken}`
  };
}

function authFetch(url, options = {}) {
  return fetch(url, {
    ...options,
    headers: authHeaders(options.headers || {})
  });
}

function redirectToMainAfterLogout() {
  removeAccessToken();
  window.location.href = '/';
}

function redirectToLogin() {
  removeAccessToken();
  window.location.href = '/login';
}

function logout() {
  authFetch('/logout', {method: 'POST'})
  .finally(() => {
    redirectToMainAfterLogout();
  });
}

function bindLogoutButton(buttonId = 'logout-btn') {
  const logoutButton = document.getElementById(buttonId);
  if (!logoutButton) {
    return;
  }

  logoutButton.hidden = !getAccessToken();
  logoutButton.addEventListener('click', logout);
}

function isLocalStorageAvailable() {
  try {
    return Boolean(window.localStorage);
  } catch (error) {
    return false;
  }
}

function getCookie(name) {
  const value = document.cookie
  .split('; ')
  .find(cookie => cookie.startsWith(`${name}=`))
  ?.split('=')[1] || null;
  return value ? decodeURIComponent(value) : null;
}
