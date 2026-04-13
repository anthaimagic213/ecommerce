'use client';
import { useEffect, useState } from 'react';
import { productService } from '@/services/product.service';
import { Product } from '@/types';
import { useCart } from '@/hooks/useCart';
import Link from 'next/link';

export default function HomePage() {
  const [products, setProducts] = useState<Product[]>([]);
  const [loading, setLoading] = useState(true);
  const { addToCart } = useCart();

  useEffect(() => {
    const fetchProducts = async () => {
      try {
        const data = await productService.getAllProducts();
        setProducts(data);
      } catch (error) {
        console.error("Lỗi:", error);
      } finally {
        setLoading(false);
      }
    };
    fetchProducts();
  }, []);

  if (loading) return <div className="p-20 text-center font-black animate-pulse">ĐANG TẢI TECH SHOP ...</div>;

  return (
    <div className="max-w-7xl mx-auto px-4 py-8">
      
      {/* BANNER CHÀO MỪNG */}
      <section className="bg-gray-900 rounded-[3rem] p-12 md:p-20 mb-12 text-white relative overflow-hidden">
        <div className="relative z-10">
          <h1 className="text-6xl font-black italic mb-4 tracking-tighter">TECH SHOP 2026</h1>
          <p className="text-gray-400 text-lg max-w-md uppercase font-bold tracking-widest opacity-80">Hệ thống giao dịch điện tử thế hệ mới</p>
        </div>
        <div className="absolute top-0 right-0 w-64 h-64 bg-blue-600 rounded-full blur-[120px] opacity-20"></div>
      </section>

      {/* KHU VỰC ĐIỀU HƯỚNG QUẢN LÝ */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-8 mb-16">
        
        {/* CỘT 1: DÀNH CHO NGƯỜI BÁN (SELLER) */}
        <div className="bg-white border-4 border-blue-50 p-8 rounded-[2.5rem] shadow-sm">
          <h2 className="text-xl font-black italic mb-6 text-blue-600 uppercase">Kênh người bán 🏪</h2>
          <div className="flex flex-col gap-3">
            <Link href="/seller/add-product" className="bg-blue-600 text-white p-4 rounded-2xl font-black text-center hover:bg-blue-700 transition-all">
              + ĐĂNG SẢN PHẨM MỚI
            </Link>
            <Link href="/seller/orders" className="bg-blue-50 text-blue-600 p-4 rounded-2xl font-black text-center border-2 border-blue-100 hover:bg-blue-100 transition-all">
              📋 QUẢN LÝ ĐƠN HÀNG ĐỔ VỀ
            </Link>
          </div>
        </div>

        {/* CỘT 2: DÀNH CHO NGƯỜI MUA (BUYER) - NÚT BẠN CẦN Ở ĐÂY */}
        <div className="bg-white border-4 border-green-50 p-8 rounded-[2.5rem] shadow-sm">
          <h2 className="text-xl font-black italic mb-6 text-green-600 uppercase">Kênh người mua 🛒</h2>
          <div className="flex flex-col gap-3">
            {/* ĐƯỜNG DẪN SANG TRANG QUẢN LÝ ĐƠN MÌNH ĐÃ ĐẶT */}
            <Link href="/orders" className="bg-green-600 text-white p-4 rounded-2xl font-black text-center hover:bg-green-700 transition-all shadow-lg shadow-green-100">
              🛍️ ĐƠN HÀNG CỦA TÔI
            </Link>
            <div className="p-4 bg-gray-50 rounded-2xl text-[10px] font-bold text-gray-400 text-center uppercase tracking-widest italic border border-dashed">
              Xem lịch sử mua hàng & Xác nhận DELIVERED
            </div>
          </div>
        </div>

      </div>

      {/* DANH SÁCH SẢN PHẨM */}
      <div className="flex items-center gap-4 mb-10">
        <h2 className="text-3xl font-black italic uppercase tracking-tighter">Sản phẩm mới nhất</h2>
        <div className="h-[2px] bg-gray-100 flex-1"></div>
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-8">
        {products.map((product) => (
          <div key={product.id} className="group bg-white rounded-[2rem] border border-gray-100 overflow-hidden hover:shadow-2xl transition-all duration-500 flex flex-col h-full">
            <div className="h-60 bg-gray-50 relative overflow-hidden">
              <img src={product.imageUrl} alt={product.name} className="w-full h-full object-cover group-hover:scale-110 transition-transform duration-700" />
            </div>
            <div className="p-6 flex flex-col flex-1">
              <h3 className="font-black text-lg mb-2 line-clamp-1">{product.name}</h3>
              <p className="text-2xl font-black text-blue-600 mb-6">{product.price.toLocaleString()}đ</p>
              
              <div className="mt-auto grid grid-cols-2 gap-2">
                <Link href={`/products/${product.id}`} className="bg-gray-100 text-gray-400 py-3 rounded-xl font-bold text-[10px] text-center uppercase">Chi tiết</Link>
                <button onClick={() => addToCart(product)} className="bg-gray-900 text-white py-3 rounded-xl font-black text-[10px] uppercase hover:bg-blue-600 transition-colors">
                  + Giỏ hàng
                </button>
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}