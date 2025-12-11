import axios from "axios";

export const monitoringApi = axios.create({
    baseURL: "http://localhost/monitor/api/monitoring",
});



monitoringApi.interceptors.request.use((config) => {
    const token = localStorage.getItem("token");
    if (token) {

        config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
});