import axios from 'axios';

const api = axios.create({
    baseURL: 'http://localhost:8080/api/v1',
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
                        const res = await axios.post('http://localhost:8080/api/v1/auth/refresh', {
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
