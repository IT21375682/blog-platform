import axios from "axios";

const baseURL = import.meta.env.VITE_API_BASE || "http://localhost:8080";

// simple localStorage token store (demo)
const LS_KEY = "blogger_tokens";
export function getAuthTokens(): { accessToken: string; refreshToken: string } | null {
  try { return JSON.parse(localStorage.getItem(LS_KEY) || "null"); } catch { return null; }
}
export function setAuthTokens(tokens: any) {
  if (!tokens) { localStorage.removeItem(LS_KEY); return; }
  localStorage.setItem(LS_KEY, JSON.stringify(tokens));
}
export function clearAuthTokens() { localStorage.removeItem(LS_KEY); }

export const api = axios.create({ baseURL });

// attach access token
api.interceptors.request.use((config) => {
  const t = getAuthTokens();
  if (t?.accessToken) {
    config.headers = config.headers || {};
    (config.headers as any)["Authorization"] = `Bearer ${t.accessToken}`;
  }
  return config;
});

// refresh on 401/403
let isRefreshing = false;
let queue: Array<() => void> = [];

api.interceptors.response.use(
  (r) => r,
  async (error) => {
    const original = error.config;
    const status = error?.response?.status;
    if ((status === 401 || status === 403) && !original._retry) {
      const t = getAuthTokens();
      if (!t?.refreshToken) return Promise.reject(error);

      if (isRefreshing) {
        await new Promise<void>((res) => queue.push(res));
        original._retry = true;
        return api(original);
      }

      isRefreshing = true;
      try {
        const resp = await axios.post(`${baseURL}/api/auth/refresh`, {}, {
          headers: { Authorization: `Bearer ${t.refreshToken}` }
        });
        setAuthTokens(resp.data);
        queue.forEach((fn) => fn());
        queue = [];
        original._retry = true;
        return api(original);
      } catch (e) {
        clearAuthTokens();
        return Promise.reject(e);
      } finally {
        isRefreshing = false;
      }
    }
    return Promise.reject(error);
  }
);
