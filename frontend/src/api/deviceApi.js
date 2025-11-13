import axios from "axios";

export const deviceApi = axios.create({
    baseURL: "http://localhost/device/api/devices"
});

deviceApi.interceptors.request.use((config) => {
    const token = localStorage.getItem("token");
    if (token) {
        config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
});
