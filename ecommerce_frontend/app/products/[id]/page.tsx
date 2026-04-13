'use client';
import { useEffect, useState } from 'react';
import { useParams } from 'next/navigation';
import { productService } from '@/services/product.service';
import { Product } from '@/types';
import { useCart } from '@/hooks/useCart';

export default function ProductDetailPage() {
  const { id } = useParams(); // Lấy ID từ thanh địa chỉ
  const [product, setProduct] = useState<Product | null>(null);
  const { addToCart } = useCart();

  useEffect(() => {
    if (id) {
      productService.getProductById(id as string).then(setProduct);
    }
  }, [id]);

  if (!product) return <div className="p-20 text-center text-xl">Đang tìm sản phẩm...</div>;

  return (
    <div className="max-w-5xl mx-auto p-6 mt-10">
      <div className="grid md:grid-cols-2 gap-12 bg-white p-8 rounded-3xl shadow-sm border border-gray-100">
        {/* Bên trái: Ảnh */}
        <div className="rounded-2xl overflow-hidden bg-gray-50 border">
          <img src={product.imageUrl || 'https://via.placeholder.com/500'} alt={product.name} className="w-full h-auto object-cover" />
        </div>

        {/* Bên phải: Thông tin */}
        <div className="flex flex-col justify-center">
          <h1 className="text-4xl font-bold text-gray-900 mb-4">{product.name}</h1>
          <p className="text-3xl font-extrabold text-blue-600 mb-6">{product.price.toLocaleString()}đ</p>
          
          <div className="space-y-4 mb-8">
            <div className="bg-blue-50 p-4 rounded-xl text-blue-800 text-sm">
              <p>✅ <strong>Trạng thái:</strong> {product.stockQuantity > 0 ? 'Còn hàng' : 'Hết hàng'}</p>
              <p>📦 <strong>Số lượng trong kho:</strong> {product.stockQuantity}</p>
            </div>
            <p className="text-gray-600 leading-relaxed">{product.description}</p>
          </div>

          <button 
            onClick={() => addToCart(product)}
            className="w-full py-4 bg-blue-600 text-white rounded-xl font-bold text-lg hover:bg-blue-700 transition-all shadow-lg shadow-blue-200 active:scale-95"
          >
            THÊM VÀO GIỎ HÀNG
          </button>
        </div>
      </div>
    </div>
  );
}