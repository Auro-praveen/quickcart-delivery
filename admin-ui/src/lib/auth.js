import { AuthApi } from "./authApi.js";

const USER_KEY = "quickcart_admin_user";
const TOKEN_KEY = "quickcart_admin_tokens";
const REFRESH_TOKEN_KEY = "quickcart_admin_refresh_token";

function responseData(response) {
  if (response.status >= 400 || response.data?.success === false) {
    throw new Error(response.data?.message || `Auth request failed with ${response.status}`);
  }
  return response.data?.data ?? response.data;
}

function readJson(key) {
  try {
    return JSON.parse(localStorage.getItem(key) || "null");
  } catch {
    localStorage.removeItem(key);
    return null;
  }
}

function saveSession(data) {
  // STUDY NOTE - frontend token storage:
  // Access tokens are short-lived and used on API calls. The refresh token is
  // kept out of localStorage in this demo; production should use a backend-set
  // Secure HttpOnly cookie so JavaScript cannot read the refresh token at all.
  localStorage.setItem(USER_KEY, JSON.stringify(data.user));
  localStorage.setItem(TOKEN_KEY, JSON.stringify({
    accessToken: data.accessToken,
    tokenType: data.tokenType,
    expiresInSeconds: data.expiresInSeconds,
  }));
  sessionStorage.setItem(REFRESH_TOKEN_KEY, data.refreshToken);
}

export function clearSession() {
  localStorage.removeItem(USER_KEY);
  localStorage.removeItem(TOKEN_KEY);
  sessionStorage.removeItem(REFRESH_TOKEN_KEY);
}

export function hasActiveSession() {
  return Boolean(currentUser() && currentTokens()?.accessToken && currentRefreshToken());
}

export async function login(email, password) {
  const existingUser = currentUser();
  if (hasActiveSession()) {
    if (existingUser?.email?.toLowerCase() === email.toLowerCase()) {
      return existingUser;
    }
    throw new Error(`Already signed in as ${existingUser.email}. Logout before signing in as another user.`);
  }

  const data = responseData(await AuthApi.login({ email, password }));
  saveSession(data);
  return data.user;
}

export async function refreshAccessToken() {
  const refreshToken = currentRefreshToken();
  if (!refreshToken) {
    clearSession();
    throw new Error("Missing refresh token");
  }

  try {
    const data = responseData(await AuthApi.refresh(refreshToken));
    saveSession(data);
    return data.accessToken;
  } catch (error) {
    clearSession();
    throw error;
  }
}

export async function logout() {
  const tokens = currentTokens();
  const refreshToken = currentRefreshToken();
  const sendLogout = async (accessToken) => responseData(await AuthApi.logout(refreshToken, accessToken));

  try {
    if (tokens?.accessToken) {
      await sendLogout(tokens.accessToken);
    } else if (refreshToken) {
      await sendLogout(await refreshAccessToken());
    }
  } catch {
    if (refreshToken) {
      try {
        await sendLogout(await refreshAccessToken());
      } catch {
        // Local logout should still complete if the auth service is offline.
      }
    }
  } finally {
    clearSession();
  }
}

export function currentUser() {
  return readJson(USER_KEY);
}

export function currentTokens() {
  return readJson(TOKEN_KEY);
}

export function currentRefreshToken() {
  return sessionStorage.getItem(REFRESH_TOKEN_KEY);
}

export function hasRole(allowed) {
  const user = currentUser();
  return !!user && allowed.some((role) => user.roles?.includes(role));
}

export function allowedForCurrentUser(items) {
  const user = currentUser();
  return items.filter((item) => !item.roles || item.roles.some((role) => user?.roles?.includes(role)));
}
