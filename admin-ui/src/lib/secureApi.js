import { currentTokens, refreshAccessToken } from "./auth.js";
import { api } from "./axios.js";

function isAuthFailure(status) {
  return status === 401 || status === 403;
}

function redirectToLogin() {
  window.location.assign("/login");
}

async function sendSecureApi(path, options = {}, accessToken) {
  const tokens = currentTokens();
  return api.request({
    url: path,
    method: options.method || "GET",
    data: options.body ? JSON.parse(options.body) : undefined,
    headers: {
      ...((accessToken || tokens?.accessToken) ? { Authorization: `Bearer ${accessToken || tokens.accessToken}` } : {}),
      ...(options.headers || {}),
    },
  });
}

export async function secureApi(path, options = {}) {
  // STUDY NOTE - UI behavior after a 15-minute access token expires:
  // First protected request gets 401 from the gateway, then the UI calls
  // /auth/refresh. If refresh works, retry the original request. If refresh is
  // expired too, refreshAccessToken clears the session and the page falls back
  // to login through ProtectedRoute.
  let response = await sendSecureApi(path, options);
  if (isAuthFailure(response.status)) {
    try {
      const accessToken = await refreshAccessToken();
      response = await sendSecureApi(path, options, accessToken);
    } catch (error) {
      redirectToLogin();
      throw error;
    }
  }

  const body = response.data;
  if (response.status >= 400 || body?.success === false) {
    throw new Error(body?.message || `API request failed with ${response.status}`);
  }
  if (typeof body === "string" && body.trim().startsWith("<")) {
    throw new Error("Backend returned HTML instead of API JSON. Restart gateway/services after the security fix.");
  }
  return body?.data ?? body;
}
