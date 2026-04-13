import axiosInstance from '@/lib/api';

export const orderService = {
  // Lấy tất cả đơn hàng của User đang đăng nhập
  getMyOrders: async () => {
    const response = await axiosInstance.get('/orders');
    return response.data;
  },

  // (Tùy chọn) Xem chi tiết một đơn hàng
  getOrderById: async (id: string) => {
    const response = await axiosInstance.get(`/orders/${id}`);
    return response.data;
  }
};