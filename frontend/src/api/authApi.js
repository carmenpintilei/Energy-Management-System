import axios from "axios";

export const authApi = axios.create({
    baseURL: "http://localhost/auth/api/auth",
});

authApi.interceptors.request.use((config) => {
    const token = localStorage.getItem("token");
    if (token) {
        config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
});
