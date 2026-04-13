'use client';
import { useState, useEffect } from 'react';
import { Product } from '@/types';

export const useCart = () => {
  const [cart, setCart] = useState<any[]>([]);

  // Lấy giỏ hàng từ máy người dùng khi trang web vừa load
  useEffect(() => {
    const savedCart = localStorage.getItem('cart');
    if (savedCart) {
      setCart(JSON.parse(savedCart));
    }
  }, []);

  // Hàm thêm sản phẩm
  const addToCart = (product: Product) => {
    const currentCart = JSON.parse(localStorage.getItem('cart') || '[]');
    const existingItemIndex = currentCart.findIndex((item: any) => item.id === product.id);

    if (existingItemIndex !== -1) {
      currentCart[existingItemIndex].quantity += 1;
    } else {
      currentCart.push({ ...product, quantity: 1 });
    }

    setCart(currentCart);
    localStorage.setItem('cart', JSON.stringify(currentCart));
    alert(`Đã thêm ${product.name} vào giỏ hàng!`);
    // Gợi ý: Sau này dùng window.dispatchEvent để Navbar tự cập nhật số lượng
    window.dispatchEvent(new Event('storage')); 
  };

  const removeFromCart = (productId: number) => {
    const newCart = cart.filter(item => item.id !== productId);
    setCart(newCart);
    localStorage.setItem('cart', JSON.stringify(newCart));
  };

  return { cart, addToCart, removeFromCart, setCart };
};