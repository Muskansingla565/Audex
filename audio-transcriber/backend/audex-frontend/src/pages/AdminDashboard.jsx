import React, { useEffect, useState } from "react";
import axios from "axios";

export default function AdminDashboard() {
    const [data, setData] = useState(null);
    const authUser = JSON.parse(localStorage.getItem("authUser"));

    useEffect(() => {
        const fetchDashboard = async () => {
            try {
                const res = await axios.get("http://localhost:8080/api/admin/dashboard", {
                    headers: {
                        Authorization: `Bearer ${authUser.token}`,
                    },
                });
                setData(res.data);
            } catch (err) {
                console.error("Failed to fetch admin dashboard:", err.response || err);
            }
        };

        fetchDashboard();
    }, [authUser]);

    return (
        <div>
            <h1>Admin Dashboard</h1>
            {data ? (
                <div>
                    <p>Status: {data.status}</p>
                    <p>Message: {data.message}</p>
                </div>
            ) : (
                <p>Loading dashboard...</p>
            )}
        </div>
    );
}
