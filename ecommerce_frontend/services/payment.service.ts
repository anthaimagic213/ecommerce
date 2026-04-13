import axiosInstance from '@/lib/api';

export const paymentService = {
  // Khớp với @PutMapping("/order/{orderId}/confirm")
  confirmPayment: async (orderId: number) => {
    // Lưu ý: Kiểm tra xem @RequestMapping ở đầu PaymentController của bạn là gì (ví dụ: /api/payment)
    // Giả sử đường dẫn đầy đủ là /api/payment/order/{orderId}/confirm
    const response = await axiosInstance.put(`/payment/order/${orderId}/confirm`);
    return response.data;
  }
};