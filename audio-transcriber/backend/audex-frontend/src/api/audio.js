import axios from "./axiosInstance";

export const uploadAudio = (file) => {
    const formData = new FormData();
    formData.append("file", file);
    return axios.post("/api/audio/upload", formData, {
        headers: { "Content-Type": "multipart/form-data" }
    });
};

export const getUserTranscriptions = (username) =>
    axios.get(`/api/audio/user/${username}`);
