import axios from "axios";

const instance = axios.create({
    baseURL: "http://localhost:8080", // Spring Boot backend
});

// Attach token automatically
instance.interceptors.request.use(config => {
    const storedUser = localStorage.getItem("authUser");
    if (storedUser) {
        const token = JSON.parse(storedUser).token;
        config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
});

export default instance;
