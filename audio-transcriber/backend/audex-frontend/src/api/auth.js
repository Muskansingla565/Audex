import axios from "./axiosInstance";

export const signupUser = (user) => axios.post("/api/auth/signup", user);
export const loginUser = (user) => axios.post("/api/auth/login", user);
export const getProfile = () => axios.get("/api/user/profile");
