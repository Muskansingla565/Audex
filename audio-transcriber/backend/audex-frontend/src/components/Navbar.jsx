import React from "react";
import { Link, useNavigate } from "react-router-dom";

export default function Navbar() {
    const navigate = useNavigate();
    const authUser = JSON.parse(localStorage.getItem("authUser"));

    const handleLogout = () => {
        localStorage.removeItem("authUser");
        navigate("/login");
    };

    return (
        <nav className="navbar">
            <Link to="/">Home</Link>

            {authUser ? (
                <>
                    {authUser.role === "ROLE_ADMIN" && <Link to="/admin">Admin Dashboard</Link>}
                    {authUser.role === "ROLE_USER" && <Link to="/dashboard">Dashboard</Link>}
                    <button onClick={handleLogout}>Logout</button>
                </>
            ) : (
                <>
                    <Link to="/login">Login</Link>
                    <Link to="/register">Register</Link>
                </>
            )}
        </nav>
    );
}
