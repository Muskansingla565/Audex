import React from "react";
import { BrowserRouter as Router, Routes, Route, Navigate } from "react-router-dom";
import Login from "./pages/Login";
import Register from "./pages/Register";
import Dashboard from "./pages/Dashboard";
import AdminDashboard from "./pages/AdminDashboard";

function App() {
    const authUser = JSON.parse(localStorage.getItem("authUser"));

    return (
        <Router>
            <Routes>
                <Route path="/" element={<Navigate to="/login" />} />
                <Route path="/login" element={<Login />} />
                <Route path="/register" element={<Register />} />

                {/* Protected Routes */}
                <Route
                    path="/dashboard"
                    element={authUser && authUser.role === "ROLE_USER" ? <Dashboard /> : <Navigate to="/login" />}
                />
                <Route
                    path="/admin-dashboard"
                    element={authUser && authUser.role === "ROLE_ADMIN" ? <AdminDashboard /> : <Navigate to="/login" />}
                />
            </Routes>
        </Router>
    );
}

export default App;
