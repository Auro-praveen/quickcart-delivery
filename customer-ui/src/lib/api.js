import { api } from "./axios.js";
import { refreshAccessToken } from "./auth.js";

function isAuthFailure(status) {
  return status === 401 || status === 403;
}

function redirectToLogin() {
  window.location.assign("/login");
}

async function request(config) {
  // STUDY NOTE - UI behavior after a 15-minute access token expires:
  // The gateway returns 401, the UI asks auth-service for a new access token
  // using the refresh token, then retries once. If refresh fails too, auth.js
  // clears the session and protected pages redirect to login.
  let response = await api.request(config);
  if (isAuthFailure(response.status) && !config._retry) {
    try {
      const accessToken = await refreshAccessToken();
      response = await api.request({
        ...config,
        _retry: true,
        headers: {
          ...(config.headers || {}),
          Authorization: `Bearer ${accessToken}`,
        },
      });
    } catch (error) {
      redirectToLogin();
      throw error;
    }
  }
  if (response.status >= 400 || response.data?.success === false) {
    throw new Error(response.data?.message || `Request failed with ${response.status}`);
  }
  if (typeof response.data === "string" && response.data.trim().startsWith("<")) {
    throw new Error("Backend returned HTML instead of API JSON. Restart gateway/services after the security fix.");
  }
  return response.data?.data ?? response.data;
}

export const CatalogApi = {
  products: () => request({ url: "/catalog/products", method: "GET" }),
};

export const OrderApi = {
  list: () => request({ url: "/orders", method: "GET" }),
  create: (data) => request({ url: "/orders", method: "POST", data }),
  cancel: (id) => request({ url: `/orders/${id}`, method: "DELETE" }),
};

export const fetchProducts = CatalogApi.products;
export const fetchOrders = OrderApi.list;
export const createOrder = OrderApi.create;
export const cancelOrder = OrderApi.cancel;
