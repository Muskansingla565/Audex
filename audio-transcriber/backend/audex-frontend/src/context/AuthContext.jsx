import { createContext, useState, useEffect } from "react";
import axios from "axios";

export const AuthContext = createContext();

export const AuthProvider = ({ children }) => {
    const [user, setUser] = useState(null); // {username, role, token}

    useEffect(() => {
        const storedUser = localStorage.getItem("authUser");
        if (storedUser) setUser(JSON.parse(storedUser));
    }, []);

    const login = async (username, password) => {
        try {
            const res = await axios.post("/api/auth/login", { username, password });
            const data = res.data;
            const userObj = { username, role: data.role, token: data.token };
            localStorage.setItem("authUser", JSON.stringify(userObj));
            setUser(userObj);
            return { success: true };
        } catch (err) {
            return { success: false, message: err.response?.data || "Login failed" };
        }
    };

    const logout = () => {
        localStorage.removeItem("authUser");
        setUser(null);
    };

    return (
        <AuthContext.Provider value={{ user, login, logout }}>
            {children}
        </AuthContext.Provider>
    );
};
