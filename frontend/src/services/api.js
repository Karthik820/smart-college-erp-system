import axios from 'axios';

// API base URL is configurable at build time via VITE_API_BASE_URL.
// Falls back to the local backend for development.
const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api/v1';

const api = axios.create({
    baseURL: API_BASE_URL,
});

api.interceptors.request.use((config) => {
    const token = localStorage.getItem('token');
    if (token) {
        config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
}, (error) => {
    return Promise.reject(error);
});

// Response interceptor to handle token expiration & refresh
api.interceptors.response.use(
    (response) => response,
    async (error) => {
        const originalRequest = error.config;
        if (error.response?.status === 401 && !originalRequest._retry) {
            originalRequest._retry = true;
            try {
                const storedUser = localStorage.getItem('user');
                if (storedUser) {
                    const userObj = JSON.parse(storedUser);
                    const refreshToken = userObj.refreshToken;
                    if (refreshToken) {
                        // Request new token
                        const res = await axios.post(`${API_BASE_URL}/auth/refresh`, {
                            refreshToken: refreshToken
                        });
                        const { token, refreshToken: newRefreshToken } = res.data;
                        
                        // Update storage
                        localStorage.setItem('token', token);
                        userObj.refreshToken = newRefreshToken;
                        localStorage.setItem('user', JSON.stringify(userObj));
                        
                        // Retry request
                        originalRequest.headers.Authorization = `Bearer ${token}`;
                        return api(originalRequest);
                    }
                }
            } catch (refreshError) {
                // Refresh failed: clear storage and send to login
                localStorage.removeItem('token');
                localStorage.removeItem('user');
                window.location.href = '/login';
            }
        }
        return Promise.reject(error);
    }
);

export default api;
