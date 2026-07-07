const PAYLOAD_KEY = import.meta.env.VITE_PAYLOAD_ENCRYPTION_KEY
  || "quickcart-enterprise-payload-encryption-key-v1-2026";

function bytesToBase64(bytes) {
  let binary = "";
  bytes.forEach((byte) => { binary += String.fromCharCode(byte); });
  return btoa(binary);
}

function base64ToBytes(value) {
  return Uint8Array.from(atob(value), (char) => char.charCodeAt(0));
}

async function cryptoKey() {
  const digest = await crypto.subtle.digest("SHA-256", new TextEncoder().encode(PAYLOAD_KEY));
  return crypto.subtle.importKey("raw", digest, "AES-GCM", false, ["encrypt", "decrypt"]);
}

export async function encryptPayload(data) {
  const iv = crypto.getRandomValues(new Uint8Array(12));
  const plainText = typeof data === "string" ? data : JSON.stringify(data);
  const cipherBytes = new Uint8Array(await crypto.subtle.encrypt(
    { name: "AES-GCM", iv }, await cryptoKey(), new TextEncoder().encode(plainText),
  ));
  const payload = new Uint8Array(iv.length + cipherBytes.length);
  payload.set(iv);
  payload.set(cipherBytes, iv.length);
  return { payload: bytesToBase64(payload), algorithm: "AES/GCM/NoPadding" };
}

export async function decryptPayload(payload) {
  const combined = base64ToBytes(payload);
  const plainBytes = await crypto.subtle.decrypt(
    { name: "AES-GCM", iv: combined.slice(0, 12) }, await cryptoKey(), combined.slice(12),
  );
  return JSON.parse(new TextDecoder().decode(plainBytes));
}
