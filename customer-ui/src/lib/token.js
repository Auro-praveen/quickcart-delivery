const TOKEN_KEY = "quickcart_customer_tokens";

function readTokens() {
  try {
    return JSON.parse(localStorage.getItem(TOKEN_KEY) || "null");
  } catch {
    localStorage.removeItem(TOKEN_KEY);
    return null;
  }
}

export const tokenService = {
  get: () => readTokens()?.accessToken || null,
};
