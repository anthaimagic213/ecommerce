'use client';
import { useState } from 'react';
import axiosInstance from '@/lib/api';
import { useRouter } from 'next/navigation';

export default function LoginPage() {
  const [credentials, setCredentials] = useState({ username: '', password: '' });
  const router = useRouter();

  const handleLogin = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const response = await axiosInstance.post('/auth/login', credentials);
      
      // Giả sử Backend trả về: { token: "abc...", username: "haidang" }
      const { token, username } = response.data;

      // Cất "chìa khóa" vào Local Storage
      localStorage.setItem('token', token);
      localStorage.setItem('username', response.data.username);
      localStorage.setItem('address', response.data.address); // <-- Lưu thêm dòng này
      alert("Đăng nhập thành công!");
      router.push('/'); // Về trang chủ
      router.refresh(); // Làm mới để Navbar cập nhật trạng thái đã login
    } catch (error: any) {
      alert(error.response?.data || "Sai tài khoản hoặc mật khẩu!");
    }
  };

  return (
    <div className="flex min-h-screen items-center justify-center bg-gray-50">
      <form onSubmit={handleLogin} className="bg-white p-8 rounded-xl shadow-lg w-full max-w-md">
        <h1 className="text-2xl font-bold text-center mb-6">Chào mừng quay trở lại</h1>
        <div className="space-y-4">
          <input 
            type="text" placeholder="Username" 
            className="w-full px-4 py-2 border rounded-lg focus:ring-2 focus:ring-blue-500 outline-none"
            onChange={(e) => setCredentials({...credentials, username: e.target.value})}
          />
          <input 
            type="password" placeholder="Password" 
            className="w-full px-4 py-2 border rounded-lg focus:ring-2 focus:ring-blue-500 outline-none"
            onChange={(e) => setCredentials({...credentials, password: e.target.value})}
          />
        </div>
        <button type="submit" className="w-full mt-6 bg-green-600 text-white py-3 rounded-lg font-semibold hover:bg-green-700">
          Đăng nhập
        </button>
      </form>
    </div>
  );
}