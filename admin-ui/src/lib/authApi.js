import { api } from "./axios.js";

export const AuthApi = {
  login: (data) => api.post("/auth/login", data),
  register: (data) => api.post("/auth/register", data),
  refresh: (refreshToken) => api.post("/auth/refresh", { refreshToken }),
  logout: (refreshToken, accessToken) => api.post("/auth/logout", { refreshToken }, {
    headers: accessToken ? { Authorization: `Bearer ${accessToken}` } : {},
  }),
};
