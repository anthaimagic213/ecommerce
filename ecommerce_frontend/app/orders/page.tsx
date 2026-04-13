'use client';
import { useEffect, useState } from 'react';
import axiosInstance from '@/lib/api';

export default function MyOrdersPage() {
  const [orders, setOrders] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);

  // 1. Lấy danh sách đơn hàng tôi đã mua
  const fetchMyOrders = async () => {
    try {
      const res = await axiosInstance.get('/orders/my-orders');
      setOrders(Array.isArray(res.data) ? res.data : []);
    } catch (err) {
      console.error("Lỗi lấy đơn hàng:", err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { fetchMyOrders(); }, []);

  // 2. Xác nhận đã nhận hàng (Chuyển sang DELIVERED)
  const handleConfirmReceived = async (orderId: number) => {
    if (!confirm("Bạn xác nhận đã nhận được hàng và hài lòng với sản phẩm?")) return;
    try {
      // Gọi API update status với giá trị DELIVERED
      await axiosInstance.put(`/orders/${orderId}/status`, { status: 'DELIVERED' });
      alert("🎉 Cảm ơn bạn đã mua hàng!");
      fetchMyOrders(); // Tải lại danh sách
    } catch (error: any) {
      alert(error.response?.data?.message || "Lỗi khi xác nhận!");
    }
  }

  if (loading) return <div className="p-20 text-center font-black text-gray-400">ĐANG TẢI ĐƠN HÀNG...</div>;

  return (
    <div className="max-w-5xl mx-auto p-6 mt-10">
      <h1 className="text-3xl font-black italic mb-10 text-gray-800 uppercase tracking-tighter">
        Đơn hàng của tôi 🛍️
      </h1>

      <div className="space-y-6">
        {orders.length === 0 ? (
          <div className="bg-gray-50 p-20 rounded-[2.5rem] text-center border-4 border-dashed font-bold text-gray-300">
            Bạn chưa mua đơn hàng nào.
          </div>
        ) : (
          orders.map((order) => (
            <div key={order.id} className="bg-white rounded-4xl border p-8 flex flex-col md:flex-row justify-between items-center gap-6 shadow-sm">
              
              <div className="space-y-2 flex-1">
                <div className="flex items-center gap-3">
                  <span className="text-xl font-black">MÃ ĐƠN #{order.id}</span>
                  <span className={`px-4 py-1 rounded-full text-[10px] font-black uppercase ${
                    order.status === 'DELIVERED' ? 'bg-gray-100 text-gray-500' : 'bg-blue-100 text-blue-600'
                  }`}>
                    {order.status} {/* PENDING, CONFIRMED, SHIPPING, DELIVERED */}
                  </span>
                </div>
                <p className="text-sm text-gray-400">📍 Giao tới: {order.shippingAddress}</p>
                <p className="text-2xl font-black text-blue-600">{order.totalPrice?.toLocaleString()}đ</p>
              </div>

              <div className="w-full md:w-64">
                {/* NÚT XÁC NHẬN: CHỈ HIỆN KHI ĐƠN ĐANG GIAO (SHIPPING) */}
                {order.status === 'SHIPPING' && (
                  <button 
                    onClick={() => handleConfirmReceived(order.id)}
                    className="w-full py-4 bg-blue-600 text-white rounded-2xl font-black text-xs hover:bg-blue-700 shadow-xl shadow-blue-100 transition-all active:scale-95"
                  >
                    ĐÃ NHẬN ĐƯỢC HÀNG ✅
                  </button>
                )}

                {/* HIỂN THỊ KHI ĐÃ HOÀN THÀNH */}
                {order.status === 'DELIVERED' && (
                  <div className="text-center p-4 bg-green-50 text-green-600 rounded-2xl font-black text-[10px] uppercase border border-green-100">
                    Giao dịch hoàn tất
                  </div>
                )}

                {/* HIỂN THỊ KHI ĐANG CHỜ SHOP DUYỆT */}
                {(order.status === 'PENDING' || order.status === 'CONFIRMED') && (
                  <div className="text-center p-4 bg-gray-50 text-gray-400 rounded-2xl font-black text-[10px] uppercase border border-dashed">
                    Chờ vận chuyển...
                  </div>
                )}
              </div>
            </div>
          ))
        )}
      </div>
    </div>
  );
}