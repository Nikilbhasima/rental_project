
import axios from "axios";
import { tokenStore } from "../auth/tokenStore";
import { refresh } from "../auth/apiCall";

// No default Content-Type header here on purpose: a default
// "application/json" makes axios JSON-stringify FormData bodies (415 from
// multipart endpoints like POST /api/room). Without it, axios adds
// application/json automatically for plain-object bodies, and the browser
// sets multipart/form-data + boundary itself for FormData.
const axiosInstance = axios.create({
    baseURL: "http://localhost:8081",
});

// Add access token to every request
axiosInstance.interceptors.request.use((config) => {
    const accessToken = tokenStore.getAccessToken();

    if (accessToken) {
        config.headers.Authorization = `Bearer ${accessToken}`;
    }

    return config;
});

// Handle expired access tokens
axiosInstance.interceptors.response.use(
    (response) => response,

    async (error) => {
        const originalRequest = error.config;

        if (
            error.response?.status === 401 &&
            originalRequest &&
            !originalRequest._retry
        ) {
            originalRequest._retry = true;

            try {
                const tokens = await refresh();

                originalRequest.headers.Authorization =
                    `Bearer ${tokens.access_token}`;

                return axiosInstance(originalRequest);

            } catch (refreshError) {
                return Promise.reject(refreshError);
            }
        }

        return Promise.reject(error);
    }
);

export default axiosInstance;
