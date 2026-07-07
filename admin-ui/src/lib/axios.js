import axios from "axios";
import { decryptPayload, encryptPayload } from "./payloadCrypto.js";
import { tokenService } from "./token.js";

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || "http://localhost:8090/api";
const ENCRYPTED_HEADER = "X-Encrypted";
const PUBLIC_AUTH_PATHS = ["/auth/login", "/auth/register", "/auth/refresh"];

export const api = axios.create({ baseURL: API_BASE_URL, validateStatus: () => true });

api.interceptors.request.use(async (config) => {
  // STUDY NOTE - outgoing browser request:
  // Add Bearer access token for protected APIs, then encrypt JSON bodies. GET
  // requests are not encrypted because there is no body to wrap.
  const isPublicAuthRequest = PUBLIC_AUTH_PATHS.some((path) => config.url?.startsWith(path));
  const accessToken = tokenService.get();

  if (accessToken && !isPublicAuthRequest) {
    config.headers.Authorization = `Bearer ${accessToken}`;
  }

  // Only requests with a body are encrypted. Never attach X-Encrypted to GETs.
  if (
    config.data !== undefined &&
    config.data !== null &&
    config.headers[ENCRYPTED_HEADER] !== "true" &&
    !config.data?.payload
  ) {
    config.data = await encryptPayload(config.data);
    config.headers[ENCRYPTED_HEADER] = "true";
    config.headers["Content-Type"] = "application/json";
  }
  return config;
});

api.interceptors.response.use(async (response) => {
  // STUDY NOTE - incoming gateway response:
  // If the gateway marked the response as encrypted, decrypt before page code
  // reads response.data.
  if (response.headers[ENCRYPTED_HEADER.toLowerCase()] === "true" && response.data?.payload) {
    response.data = await decryptPayload(response.data.payload);
  }
  return response;
});
