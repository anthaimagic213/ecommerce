import axiosInstance from '@/lib/api';

export const sellerService = {
  // Lấy đơn hàng dành cho Seller (Backend của bạn cần 1 endpoint trả về đơn hàng theo Seller ID)
  getSellerOrders: async () => {
    const response = await axiosInstance.get('/orders/seller'); 
    return response.data;
  },

  // Khớp với @PutMapping("/{id}/status") - Dùng StatusRequest
  updateStatus: async (orderId: number, status: string) => {
    const response = await axiosInstance.put(`/orders/${orderId}/status`, { status });
    return response.data;
  },

  // Khớp với @PutMapping("/{id}/cancel")
  cancelOrder: async (orderId: number) => {
    const response = await axiosInstance.put(`/orders/${orderId}/cancel`);
    return response.data;
  }
};