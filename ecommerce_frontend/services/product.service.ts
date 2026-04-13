import api from '@/lib/api'; // Bạn vẫn có thể giữ tên 'api' ở đây vì nó là default export
// Hoặc nếu muốn rõ ràng hơn:
import axiosInstance from '@/lib/api';
import { Product } from '@/types';

export const productService = {
  // Lấy tất cả sản phẩm cho trang chủ
  getAllProducts: async (): Promise<Product[]> => {
    const response = await axiosInstance.get('/products');
    return response.data;
  },

  // Lấy chi tiết 1 sản phẩm
  getProductById: async (id: string): Promise<Product> => {
    const response = await api.get(`/products/${id}`);
    return response.data;
  }
};