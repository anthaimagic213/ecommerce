'use client';
import { useEffect, useState } from 'react';
import axiosInstance from '@/lib/api';

export default function SellerOrdersPage() {
  const [orders, setOrders] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);

  // 1. Lấy danh sách đơn hàng dành cho Seller
  const fetchOrders = async () => {
    try {
      const res = await axiosInstance.get('/orders/seller');
      // Backend trả về danh sách Order kèm thông tin Payment lồng bên trong
      setOrders(Array.isArray(res.data) ? res.data : []);
    } catch (err) {
      console.error("Lỗi lấy đơn hàng:", err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { fetchOrders(); }, []);

  // 2. Hàm Xác nhận nhận tiền
  const handleConfirmPayment = async (orderId: number) => {
    if (!confirm("Bạn xác nhận đã nhận đủ tiền cho đơn hàng này?")) return;
    try {
      // Gọi đúng endpoint: PUT /api/payments/order/{id}/confirm
      await axiosInstance.put(`/payments/order/${orderId}/confirm`);
      alert("✅ Xác nhận thành công! Đơn hàng đã chuyển sang CONFIRMED.");
      fetchOrders(); 
    } catch (error: any) {
      alert(error.response?.data?.message || "Lỗi khi xác nhận thanh toán!");
    }
  };

  // 3. Hàm Bắt đầu giao hàng
  const handleShipOrder = async (orderId: number) => {
    try {
      // Gửi body { status: 'SHIPPING' } khớp với StatusRequest.java
      await axiosInstance.put(`/orders/${orderId}/status`, { status: 'SHIPPING' });
      alert("🚚 Đang thực hiện giao hàng!");
      fetchOrders();
    } catch (error: any) {
      alert("Lỗi cập nhật trạng thái!");
    }
  };

  // 4. Hàm Hủy đơn hàng
  const handleCancelOrder = async (orderId: number) => {
    if (!confirm("Bạn có chắc chắn muốn hủy đơn hàng này?")) return;
    try {
      await axiosInstance.put(`/orders/${orderId}/cancel`);
      alert("✖ Đơn hàng đã được hủy.");
      fetchOrders();
    } catch (error: any) {
      alert("Lỗi khi hủy đơn!");
    }
  };

  if (loading) return <div className="p-20 text-center font-black text-blue-600">ĐANG TẢI...</div>;

  return (
    <div className="max-w-6xl mx-auto p-10">
      <h1 className="text-3xl font-black italic mb-10 text-blue-700 uppercase tracking-tighter text-center">
        Xử lý đơn hàng đổ về Shop
      </h1>

      <div className="grid gap-8">
        {orders.map((order) => (
          <div key={order.id} className="bg-white rounded-[2.5rem] border-2 border-gray-100 p-8 flex flex-col md:flex-row justify-between items-center shadow-sm hover:border-blue-100 transition-all">
            
            {/* THÔNG TIN BÊN TRÁI: ID, ĐỊA CHỈ, GIÁ */}
            <div className="space-y-4 flex-1">
              <div className="flex items-center gap-3">
                <span className="text-xl font-black italic uppercase">Đơn #{order.id}</span>
                <span className={`px-4 py-1 rounded-full text-[10px] font-black uppercase ${
                  order.status === 'CONFIRMED' ? 'bg-green-100 text-green-600' : 
                  order.status === 'SHIPPING' ? 'bg-blue-100 text-blue-600' : 'bg-gray-100 text-gray-500'
                }`}>
                  {order.status}
                </span>
              </div>

              <div className="space-y-1">
                <p className="text-sm text-gray-400 font-bold italic">📍 {order.shippingAddress || 'Chưa có địa chỉ'}</p>
                <p className="text-3xl font-black text-blue-700">{order.totalPrice?.toLocaleString()}đ</p>
              </div>

              {/* KHU VỰC XEM BILL (Chỉ dành cho BANK_TRANSFER) */}
              {order.payment?.method === 'BANK_TRANSFER' && (
                <div className="mt-4 p-4 bg-blue-50 rounded-2xl border border-dashed border-blue-200 inline-block">
                  <p className="text-[10px] font-black text-blue-600 uppercase mb-2 tracking-widest">Minh chứng thanh toán</p>
                  {order.payment?.transactionProof ? (
                    <a 
                      href={order.payment.transactionProof} 
                      target="_blank" 
                      className="inline-flex items-center gap-2 bg-blue-600 text-white px-5 py-2.5 rounded-xl font-black text-[10px] hover:bg-blue-700 transition-all shadow-md"
                    >
                      📄 XEM ẢNH BILL CHI TIẾT
                    </a>
                  ) : (
                    <span className="text-[10px] text-red-500 font-black italic">Chưa có ảnh minh chứng</span>
                  )}
                </div>
              )}
            </div>

            {/* KHU VỰC NÚT BẤM BÊN PHẢI */}
            <div className="w-full md:w-64 space-y-3">
              
              {/* 1. NÚT XÁC NHẬN TIỀN: CHỈ HIỆN KHI PENDING */}
              {order.status === 'PENDING' && (
                <button 
                  onClick={() => handleConfirmPayment(order.id)}
                  className="w-full py-5 bg-green-600 text-white rounded-[1.5rem] font-black text-xs hover:bg-green-700 shadow-xl shadow-green-100 active:scale-95 transition-all"
                >
                  XÁC NHẬN NHẬN TIỀN 💰
                </button>
              )}

              {/* 2. NÚT GIAO HÀNG & HỦY: HIỆN KHI ĐÃ CONFIRMED */}
              {order.status === 'CONFIRMED' && (
                <>
                  <button 
                    onClick={() => handleShipOrder(order.id)}
                    className="w-full py-4 bg-blue-600 text-white rounded-2xl font-black text-xs hover:bg-blue-700 shadow-xl shadow-blue-100 transition-all"
                  >
                    BẮT ĐẦU GIAO HÀNG 🚚
                  </button>
                  <button 
                    onClick={() => handleCancelOrder(order.id)}
                    className="w-full py-3 bg-red-50 text-red-600 rounded-2xl font-black text-[10px] hover:bg-red-100 border border-red-100 transition-all"
                  >
                    HỦY ĐƠN HÀNG X
                  </button>
                </>
              )}

              {/* 3. HIỂN THỊ TRẠNG THÁI GIAO HÀNG */}
              {order.status === 'SHIPPING' && (
                <div className="text-center p-4 bg-blue-50 rounded-2xl border border-dashed border-blue-200 text-[10px] font-bold text-blue-400 uppercase italic">
                  Hàng đang được giao...
                </div>
              )}
            </div>

          </div>
        ))}
      </div>
    </div>
  );
}