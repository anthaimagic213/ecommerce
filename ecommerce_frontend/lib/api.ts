import axios, { InternalAxiosRequestConfig } from 'axios';

// Đổi tên thành axiosInstance để không bị xung đột (Fix lỗi 2)
const axiosInstance = axios.create({
  baseURL: 'http://localhost:8080/api', // Dừng ở đây là chuẩn nhất
  headers: {
    'Content-Type': 'application/json',
  },
});

// Thêm kiểu dữ liệu : InternalAxiosRequestConfig (Fix lỗi 3)
axiosInstance.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  if (typeof window !== 'undefined') {
    const token = localStorage.getItem('token');
    if (token && config.headers) {
      config.headers.Authorization = `Bearer ${token}`;
    }
  }
  return config;
});

export default axiosInstance;