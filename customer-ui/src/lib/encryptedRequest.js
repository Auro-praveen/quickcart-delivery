import axiosClient from "./axiosClient.js";
import { decryptPayload, encryptPayload } from "./payloadCrypto.js";

const ENCRYPTED_HEADER = "X-Encrypted";

/**
 * Sends one HTTP request. The encryption marker is only present when data is
 * present too, so body-less requests cannot be mistaken for encrypted input.
 */
export async function encryptedRequest(config) {
  const hasBody = config.data !== undefined && config.data !== null;
  const response = await axiosClient({
    ...config,
    data: hasBody ? await encryptPayload(config.data) : undefined,
    headers: {
      Accept: "application/json",
      ...(hasBody
        ? { "Content-Type": "application/json", [ENCRYPTED_HEADER]: "true" }
        : {}),
      ...(config.headers || {}),
    },
  });
  const body =
    response.headers[ENCRYPTED_HEADER.toLowerCase()] === "true" &&
    response.data?.payload
      ? await decryptPayload(response.data.payload)
      : response.data;
  return { status: response.status, body };
}
