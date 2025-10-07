import React, { useState, useEffect } from "react";
import axios from "axios";

export default function Dashboard() {
    const [file, setFile] = useState(null);
    const [transcriptions, setTranscriptions] = useState([]);
    const [loading, setLoading] = useState(false);

    // Get logged-in user info from localStorage
    const authUser = JSON.parse(localStorage.getItem("authUser"));

    // Fetch user transcriptions
    const fetchTranscriptions = async () => {
        try {
            const res = await axios.get(
                `http://localhost:8080/api/audio/user/${authUser.username}`,
                {
                    headers: {
                        Authorization: `Bearer ${authUser.token}`,
                    },
                }
            );
            setTranscriptions(res.data);
        } catch (err) {
            console.error("Failed to fetch transcriptions:", err.response || err);
        }
    };

    useEffect(() => {
        fetchTranscriptions();
    }, []);

    // Handle file selection
    const handleFileChange = (e) => {
        setFile(e.target.files[0]);
    };

    // Handle file upload
    const handleUpload = async () => {
        if (!file) return alert("Please select a file first!");

        const formData = new FormData();
        formData.append("file", file);
        formData.append("username", authUser.username);

        try {
            setLoading(true);
            const res = await axios.post(
                "http://localhost:8080/api/audio/upload",
                formData,
                {
                    headers: {
                        "Content-Type": "multipart/form-data",
                        Authorization: `Bearer ${authUser.token}`,
                    },
                }
            );
            setTranscriptions([res.data, ...transcriptions]);
            setFile(null);
            setLoading(false);
        } catch (err) {
            console.error("Upload failed:", err.response || err);
            setLoading(false);
        }
    };

    return (
        <div>
            <h1>Welcome, {authUser.username}!</h1>

            <div style={{ margin: "20px 0" }}>
                <input type="file" onChange={handleFileChange} />
                <button onClick={handleUpload} disabled={loading}>
                    {loading ? "Uploading..." : "Upload & Transcribe"}
                </button>
            </div>

            <h2>Your Transcriptions</h2>
            {transcriptions.length === 0 ? (
                <p>No transcriptions yet.</p>
            ) : (
                transcriptions.map((t) => (
                    <div
                        key={t.id}
                        style={{
                            border: "1px solid #ccc",
                            padding: "10px",
                            marginBottom: "10px",
                        }}
                    >
                        <p>
                            <strong>File:</strong> {t.filename}
                        </p>
                        <p>
                            <strong>Transcription:</strong>
                        </p>
                        <pre>{t.transcription}</pre>
                    </div>
                ))
            )}
        </div>
    );
}
