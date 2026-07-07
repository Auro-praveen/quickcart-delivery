import { AuthApi } from "./authApi.js";

const USER_KEY = "quickcart_customer_user";
const TOKEN_KEY = "quickcart_customer_tokens";
const REFRESH_TOKEN_KEY = "quickcart_customer_refresh_token";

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
  // Access token + user profile stay in localStorage for demo reload behavior.
  // Refresh token is only in sessionStorage here; the production target is a
  // backend-set Secure HttpOnly cookie, because JavaScript-created cookies are
  // still readable by JavaScript and are not safe for long-lived auth tokens.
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

export async function register(email, name, password) {
  const existingUser = currentUser();
  if (hasActiveSession()) {
    throw new Error(`Already signed in as ${existingUser.email}. Logout before creating another account.`);
  }

  const data = responseData(await AuthApi.register({ email, name, password, tenantId: "quickcart" }));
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
  try {
    if (tokens?.accessToken) {
      responseData(await AuthApi.logout(refreshToken, tokens.accessToken));
    } else if (refreshToken) {
      responseData(await AuthApi.logout(refreshToken, await refreshAccessToken()));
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
