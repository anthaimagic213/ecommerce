'use client';

import { useCart } from '@/hooks/useCart';
import Link from 'next/link';
// QUAN TRỌNG: Phải dùng next/navigation thay vì next/router
import { useRouter } from 'next/navigation'; 

export default function CartPage() {
  const { cart, removeFromCart } = useCart();
  const router = useRouter();

  // Tính tổng tiền của toàn bộ giỏ hàng
  const totalPrice = cart.reduce((sum, item) => sum + (item.price * item.quantity), 0);

  // Giao diện khi giỏ hàng trống
  if (cart.length === 0) {
    return (
      <div className="flex flex-col items-center justify-center min-h-[60vh] text-center px-4">
        <div className="bg-gray-100 p-6 rounded-full mb-6">
          <svg xmlns="http://www.w3.org/2000/svg" className="h-16 w-16 text-gray-400" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M16 11V7a4 4 0 00-8 0v4M5 9h14l1 12H4L5 9z" />
          </svg>
        </div>
        <h2 className="text-2xl font-bold text-gray-800 mb-2">Giỏ hàng đang trống!</h2>
        <p className="text-gray-500 mb-8">Có vẻ như bạn chưa chọn được món đồ ưng ý nào.</p>
        <Link 
          href="/" 
          className="bg-blue-600 text-white px-8 py-3 rounded-xl font-bold hover:bg-blue-700 transition-all shadow-lg shadow-blue-100"
        >
          Quay lại mua sắm ngay
        </Link>
      </div>
    );
  }

  return (
    <div className="max-w-4xl mx-auto p-6 mt-10">
      <div className="flex items-center justify-between mb-8">
        <h1 className="text-3xl font-black text-gray-900 italic">Giỏ hàng của bạn</h1>
        <span className="text-gray-500 font-medium">{cart.length} sản phẩm</span>
      </div>
      
      <div className="bg-white rounded-3xl shadow-sm border border-gray-100 overflow-hidden">
        {/* Danh sách sản phẩm trong giỏ */}
        <div className="divide-y divide-gray-100">
          {cart.map((item) => (
            <div key={item.id} className="flex flex-col sm:flex-row items-center justify-between p-6 hover:bg-gray-50 transition-colors">
              <div className="flex items-center gap-6 w-full sm:w-auto">
                <img 
                  src={item.imageUrl || 'https://via.placeholder.com/150'} 
                  className="w-24 h-24 object-cover rounded-2xl border border-gray-100 shadow-sm"
                  alt={item.name}
                />
                <div>
                  <h3 className="font-bold text-lg text-gray-800 mb-1">{item.name}</h3>
                  <p className="text-blue-600 font-bold">{item.price.toLocaleString()}đ</p>
                  <p className="text-gray-400 text-sm mt-1">Số lượng: <span className="text-gray-700 font-semibold">{item.quantity}</span></p>
                </div>
              </div>
              
              <div className="flex items-center justify-between w-full sm:w-auto mt-4 sm:mt-0 gap-8">
                <p className="font-black text-gray-800 text-xl">
                  {(item.price * item.quantity).toLocaleString()}đ
                </p>
                <button 
                  onClick={() => removeFromCart(item.id)}
                  className="p-2 text-red-400 hover:text-red-600 hover:bg-red-50 rounded-xl transition-all"
                  title="Xóa khỏi giỏ"
                >
                  <svg xmlns="http://www.w3.org/2000/svg" className="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                  </svg>
                </button>
              </div>
            </div>
          ))}
        </div>

        {/* Phần Tổng kết & Thanh toán */}
        <div className="p-8 bg-gray-50 border-t border-gray-100">
          <div className="flex flex-col sm:flex-row justify-between items-center gap-6">
            <div className="text-center sm:text-left">
              <p className="text-gray-500 font-medium uppercase tracking-wider text-xs mb-1">Tổng tiền thanh toán</p>
              <p className="text-4xl font-black text-blue-700">{totalPrice.toLocaleString()}đ</p>
            </div>
            
            <div className="flex flex-col sm:flex-row gap-4 w-full sm:w-auto">
              <Link 
                href="/" 
                className="px-6 py-4 text-center text-gray-500 font-bold hover:text-gray-800 transition"
              >
                Tiếp tục mua sắm
              </Link>
              <button 
                onClick={() => router.push('/checkout')} // Bây giờ lệnh này sẽ chạy đúng!
                className="px-10 py-4 bg-blue-600 text-white font-black rounded-2xl hover:bg-blue-700 transition-all shadow-xl shadow-blue-100 active:scale-95"
              >
                TIẾN HÀNH THANH TOÁN
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}