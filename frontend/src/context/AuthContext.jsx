import React, { createContext, useContext, useState, useEffect } from 'react';
import api from '../services/api';
import { jwtDecode } from 'jwt-decode';

const AuthContext = createContext();

export const AuthProvider = ({ children }) => {
    const [user, setUser] = useState(null);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const checkAuth = () => {
            const token = localStorage.getItem('token');
            const role = localStorage.getItem('role');
            const userId = localStorage.getItem('userId');
            const storedUser = localStorage.getItem('user');
            
            if (token && storedUser) {
                try {
                    const decoded = jwtDecode(token);
                    if (decoded.exp * 1000 < Date.now()) {
                        logout();
                    } else {
                        const parsedUser = JSON.parse(storedUser);
                        setUser({
                            ...parsedUser,
                            token,
                            role: role || parsedUser.role,
                            userId: userId || parsedUser.userId || parsedUser.id
                        });
                    }
                } catch (error) {
                    logout();
                }
            } else {
                setUser(null);
            }
            setLoading(false);
        };
        checkAuth();
    }, []);

    const login = async (email, password) => {
        const response = await api.post('/auth/authenticate', { email, password });
        const { token, ...userData } = response.data;
        const userId = userData.userId || userData.id;
        const role = userData.role;

        localStorage.setItem('token', token);
        localStorage.setItem('role', role);
        localStorage.setItem('userId', userId);
        localStorage.setItem('user', JSON.stringify({ ...userData, token, userId }));

        const fullUser = { ...userData, token, userId, role };
        setUser(fullUser);
        return fullUser;
    };

    const register = async (name, email, password, role) => {
        const response = await api.post('/auth/register', { name, email, password, role });
        const { token, ...userData } = response.data;
        const userId = userData.userId || userData.id;
        const userRole = userData.role || role;

        localStorage.setItem('token', token);
        localStorage.setItem('role', userRole);
        localStorage.setItem('userId', userId);
        localStorage.setItem('user', JSON.stringify({ ...userData, token, userId }));

        const fullUser = { ...userData, token, userId, role: userRole };
        setUser(fullUser);
        return fullUser;
    };

    const logout = () => {
        localStorage.removeItem('token');
        localStorage.removeItem('role');
        localStorage.removeItem('userId');
        localStorage.removeItem('user');
        setUser(null);
    };

    return (
        <AuthContext.Provider value={{ user, login, register, logout, loading }}>
            {children}
        </AuthContext.Provider>
    );
};

export const useAuth = () => useContext(AuthContext);
