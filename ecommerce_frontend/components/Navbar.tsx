'use client';
import Link from 'next/link';
import { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';

export default function Navbar() {
  const [cartCount, setCartCount] = useState(0);
  const [isLoggedIn, setIsLoggedIn] = useState(false);
  const [username, setUsername] = useState('');
  const router = useRouter();

  // Hàm cập nhật toàn bộ trạng thái (Giỏ hàng + Auth)
  const syncStates = () => {
    // 1. Cập nhật giỏ hàng
    const cart = JSON.parse(localStorage.getItem('cart') || '[]');
    const totalItems = cart.reduce((sum: number, item: any) => sum + item.quantity, 0);
    setCartCount(totalItems);

    // 2. Cập nhật trạng thái đăng nhập
    const token = localStorage.getItem('token');
    const savedUser = localStorage.getItem('username');
    setIsLoggedIn(!!token);
    setUsername(savedUser || '');
  };

  useEffect(() => {
    syncStates(); // Chạy ngay khi load trang

    // Lắng nghe sự kiện 'storage' để cập nhật realtime khi các trang khác thay đổi localStorage
    window.addEventListener('storage', syncStates);
    return () => window.removeEventListener('storage', syncStates);
  }, []);

  const handleLogout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('username');
    syncStates();
    router.push('/login');
    router.refresh(); // Ép trang chủ render lại trạng thái sạch
  };

  return (
    <nav className="fixed top-0 w-full bg-white/80 backdrop-blur-md border-b z-50 px-4 md:px-12 py-4 flex justify-between items-center shadow-sm">
      {/* 1. LOGO */}
      <Link href="/" className="text-2xl font-black text-blue-600 hover:opacity-80 transition">
        TECH<span className="text-gray-800 font-light">SHOP</span>
      </Link>

      {/* 2. MENU CHÍNH */}
      <div className="flex items-center gap-4 md:gap-8">
        <Link href="/" className="text-sm font-semibold text-gray-600 hover:text-blue-600 transition hidden sm:block">
          Trang chủ
        </Link>
        
        {/* GIỎ HÀNG (Luôn hiện) */}
        <Link href="/cart" className="relative p-2 hover:bg-blue-50 rounded-full transition group">
          <svg xmlns="http://www.w3.org/2000/svg" className="h-6 w-6 text-gray-700 group-hover:text-blue-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M3 3h2l.4 2M7 13h10l4-8H5.4M7 13L5.4 5M7 13l-2.293 2.293c-.63.63-.184 1.707.707 1.707H17m0 0a2 2 0 100 4 2 2 0 000-4zm-8 2a2 2 0 11-4 0 2 2 0 014 0z" />
          </svg>
          {cartCount > 0 && (
            <span className="absolute -top-1 -right-1 bg-red-500 text-white text-[10px] font-bold h-5 w-5 flex items-center justify-center rounded-full animate-in zoom-in duration-300 shadow-md">
              {cartCount}
            </span>
          )}
        </Link>

        {/* 3. AUTH SECTION (Thay đổi theo trạng thái) */}
        <div className="h-6 w-px bg-gray-200 mx-2 hidden sm:block"></div>

        {isLoggedIn ? (
          <div className="flex items-center gap-4">
            <div className="hidden md:flex flex-col items-end leading-none">
              <span className="text-[10px] text-gray-400 uppercase font-bold tracking-widest">Thành viên</span>
              <span className="text-sm font-bold text-gray-800">{username}</span>
            </div>
            <button 
              onClick={handleLogout}
              className="text-xs font-bold text-red-500 border border-red-200 px-3 py-1.5 rounded-lg hover:bg-red-50 transition"
            >
              Thoát
            </button>
          </div>
        ) : (
          <div className="flex items-center gap-2">
            <Link href="/login" className="text-sm font-bold text-gray-600 hover:text-blue-600 px-3 py-2 transition">
              Đăng nhập
            </Link>
            <Link href="/register" className="text-sm font-bold bg-blue-600 text-white px-4 py-2 rounded-xl hover:bg-blue-700 shadow-lg shadow-blue-100 transition active:scale-95">
              Đăng ký
            </Link>
          </div>
        )}
      </div>
    </nav>
  );
}