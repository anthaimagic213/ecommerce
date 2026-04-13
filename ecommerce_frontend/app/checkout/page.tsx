'use client';
import { useState, useEffect } from 'react';
import { useRouter } from 'next/navigation';
import axiosInstance from '@/lib/api';

export default function CheckoutPage() {
  const [cart, setCart] = useState<any[]>([]);
  const [address, setAddress] = useState('');
  const [paymentMethod, setPaymentMethod] = useState('COD'); // Mặc định là COD
  const [proofFile, setProofFile] = useState<File | null>(null);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [loading, setLoading] = useState(false);
  const router = useRouter();

  useEffect(() => {
    // Lấy giỏ hàng và địa chỉ từ localStorage
    setCart(JSON.parse(localStorage.getItem('cart') || '[]'));
    setAddress(localStorage.getItem('address') || '');
  }, []);

  const totalPrice = cart.reduce((sum, item) => sum + item.price * item.quantity, 0);

  const handlePlaceOrder = async () => {
    setLoading(true);
    const formData = new FormData();

    // 1. Dữ liệu đơn hàng (Khớp với OrderRequest.java)
    const orderData = {
      shippingAddress: address,
      items: cart.map(item => ({ productId: item.id, quantity: item.quantity })),
      paymentMethod: paymentMethod, // "COD" hoặc "BANK_TRANSFER"
      transactionProof: "" // Sẽ được Backend ghi đè sau khi lưu file
    };

    // Đóng gói JSON vào 'orderData' khớp với @RequestPart ở Controller
    formData.append('orderData', new Blob([JSON.stringify(orderData)], { type: 'application/json' }));
    
    // 2. Đính kèm file ảnh minh chứng nếu có
    if (paymentMethod === 'BANK_TRANSFER' && proofFile) {
      formData.append('proofImage', proofFile);
    }

    try {
      await axiosInstance.post('/orders', formData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      });
      alert("🎉 Đặt hàng thành công!");
      localStorage.removeItem('cart');
      router.push('/orders');
    } catch (error: any) {
      alert(error.response?.data?.message || "Lỗi khi đặt hàng!");
    } finally {
      setLoading(false);
      setIsModalOpen(false);
    }
  };

  return (
    <div className="max-w-4xl mx-auto p-6 mt-10">
      <h1 className="text-3xl font-black mb-8 italic text-gray-800">Xác nhận thanh toán</h1>

      <div className="grid md:grid-cols-2 gap-10">
        {/* PHẦN CHỌN PHƯƠNG THỨC */}
        <div className="space-y-6">
          <div className="bg-white p-6 rounded-[2rem] border shadow-sm">
            <h2 className="font-bold mb-4 flex items-center gap-2">📍 Địa chỉ nhận hàng</h2>
            <p className="text-gray-500 italic text-sm">"{address}"</p>
          </div>

          <div className="bg-white p-6 rounded-[2rem] border shadow-sm">
            <h2 className="font-bold mb-4">💳 Chọn phương thức thanh toán</h2>
            <div className="space-y-3">
              <label className={`flex items-center gap-3 p-4 rounded-2xl border-2 cursor-pointer transition-all ${paymentMethod === 'COD' ? 'border-blue-500 bg-blue-50' : 'border-gray-100'}`}>
                <input type="radio" checked={paymentMethod === 'COD'} onChange={() => setPaymentMethod('COD')} className="w-5 h-5 accent-blue-600" />
                <span className="font-bold text-sm">Thanh toán khi nhận hàng (COD)</span>
              </label>

              <label className={`flex items-center gap-3 p-4 rounded-2xl border-2 cursor-pointer transition-all ${paymentMethod === 'BANK_TRANSFER' ? 'border-blue-500 bg-blue-50' : 'border-gray-100'}`}>
                <input type="radio" checked={paymentMethod === 'BANK_TRANSFER'} onChange={() => setPaymentMethod('BANK_TRANSFER')} className="w-5 h-5 accent-blue-600" />
                <span className="font-bold text-sm">Chuyển khoản ngân hàng (BANK_TRANSFER)</span>
              </label>
            </div>

            {/* HIỆN Ô UP ẢNH NẾU CHỌN CHUYỂN KHOẢN */}
            {paymentMethod === 'BANK_TRANSFER' && (
              <div className="mt-4 p-4 bg-orange-50 rounded-2xl border border-orange-200">
                <p className="text-[10px] font-black text-orange-600 mb-2 uppercase tracking-widest">📸 Tải ảnh minh chứng chuyển khoản</p>
                <input 
                  type="file" accept="image/*" 
                  onChange={(e) => setProofFile(e.target.files?.[0] || null)}
                  className="text-xs w-full file:mr-4 file:py-2 file:px-4 file:rounded-full file:border-0 file:text-xs file:font-bold file:bg-orange-600 file:text-white"
                />
              </div>
            )}
          </div>
        </div>

        {/* TỔNG KẾT & NÚT BẤM */}
        <div className="bg-gray-900 text-white p-8 rounded-[2.5rem] shadow-xl h-fit">
          <h2 className="text-xl font-bold mb-6 text-yellow-400">Tóm tắt đơn hàng</h2>
          <div className="flex justify-between items-end mb-8">
            <span className="text-gray-400 text-sm font-bold uppercase">Tổng cộng:</span>
            <span className="text-4xl font-black">{totalPrice.toLocaleString()}đ</span>
          </div>
          <button 
            onClick={() => setIsModalOpen(true)}
            className="w-full py-5 bg-blue-600 rounded-2xl font-black text-xl hover:bg-blue-500 transition-all active:scale-95 shadow-lg shadow-blue-900/50"
          >
            CHỐT ĐƠN NGAY
          </button>
        </div>
      </div>

      {/* --- MODAL XÁC NHẬN (THÔNG BÁO) --- */}
      {isModalOpen && (
        <div className="fixed inset-0 bg-black/60 backdrop-blur-sm flex items-center justify-center z-50 p-4">
          <div className="bg-white p-8 rounded-[2.5rem] max-w-sm w-full shadow-2xl animate-in zoom-in duration-300">
            <h2 className="text-2xl font-black mb-4 italic text-gray-900">Đặt hàng nhé?</h2>
            <p className="text-gray-500 text-sm mb-8 leading-relaxed">
              Hệ thống sẽ ghi nhận đơn hàng trị giá <span className="font-bold text-blue-600">{totalPrice.toLocaleString()}đ</span>. Bạn có chắc chắn muốn tiếp tục?
            </p>
            <div className="grid grid-cols-2 gap-4">
              <button 
                onClick={() => setIsModalOpen(false)} 
                className="py-4 bg-gray-100 rounded-2xl font-bold text-gray-400 hover:bg-gray-200 transition-colors"
              >
                QUAY LẠI
              </button>
              <button 
                onClick={handlePlaceOrder} 
                disabled={loading}
                className="py-4 bg-blue-600 text-white rounded-2xl font-black shadow-lg shadow-blue-200 hover:bg-blue-700 disabled:bg-gray-400"
              >
                {loading ? 'ĐANG TẠO...' : 'ĐỒNG Ý'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}