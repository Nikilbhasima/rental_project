import axios, { type InternalAxiosRequestConfig } from "axios";
import { refresh } from "../auth/apiCall";
import { tokenStore } from "../auth/tokenStore";

export const http = axios.create({ baseURL: "/api", timeout: 15_000 });

http.interceptors.request.use((cfg) => {
  const token = tokenStore.getAccessToken();
  if (token) cfg.headers.Authorization = `Bearer ${token}`;
  return cfg;
});

type Retryable = InternalAxiosRequestConfig & { _retried?: boolean };

http.interceptors.response.use(
  (r) => r,
  async (error) => {
    const original = error.config as Retryable | undefined;
    if (error.response?.status === 401 && original && !original._retried) {
      original._retried = true;
      try {
        await refresh(); // single-flight: parallel 401s share one refresh
      } catch {
        return Promise.reject(error); // tokenStore.clear() already ran -> session null -> redirect
      }
      return http(original);
    }
    return Promise.reject(error);
  },
);