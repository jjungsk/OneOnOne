import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  withCredentials: true, // 쿠키 전송을 위해 필요
});

export const authApi = {
  login: (emailId) => api.post('/auth/login', { emailId }),
  logout: () => api.post('/auth/logout'),
  getCurrentUser: () => api.get('/auth/me'),
};

