'use client';
import { useState } from 'react';
import axiosInstance from '@/lib/api';
import { useRouter } from 'next/navigation';

const TAG_LIST = [
  { id: 1, name: 'iPhone' }, { id: 2, name: 'Samsung' }, { id: 3, name: 'Xiaomi' },
  { id: 4, name: 'Oppo' }, { id: 5, name: 'Flagship' }, { id: 6, name: 'Điện thoại giá rẻ' },
  { id: 7, name: 'iPad' }, { id: 8, name: 'Máy tính bảng' }, { id: 9, name: 'Laptop Gaming' },
  { id: 10, name: 'Macbook' }, { id: 11, name: 'Laptop Văn phòng' }, { id: 12, name: 'Ultrabook' },
  { id: 13, name: 'Workstation' }, { id: 14, name: 'Surface' }, { id: 15, name: 'CPU' },
  { id: 16, name: 'Card đồ họa (VGA)' }, { id: 17, name: 'Mainboard' }, { id: 18, name: 'RAM' },
  { id: 19, name: 'Ổ cứng SSD' }, { id: 20, name: 'Nguồn (PSU)' }, { id: 21, name: 'Vỏ case' },
  { id: 22, name: 'Tản nhiệt' }, { id: 23, name: 'Bàn phím cơ' }, { id: 24, name: 'Chuột Gaming' },
  { id: 25, name: 'Tai nghe Bluetooth' }, { id: 26, name: 'Loa thông minh' }, { id: 27, name: 'Sạc dự phòng' },
  { id: 28, name: 'Cáp sạc nhanh' }, { id: 29, name: 'Webcam' }, { id: 30, name: 'Microphone' },
  { id: 31, name: 'Màn hình 4K' }, { id: 32, name: 'Màn hình 144Hz' }, { id: 33, name: 'Màn hình Đồ họa' },
  { id: 34, name: 'Màn hình Cong' }, { id: 35, name: 'Máy ảnh Mirrorless' }, { id: 36, name: 'DSLR' },
  { id: 37, name: 'Lens (Ống kính)' }, { id: 38, name: 'Flycam' }, { id: 39, name: 'Gimbal' },
  { id: 40, name: 'Action Cam' }, { id: 41, name: 'PlayStation 5' }, { id: 42, name: 'Nintendo Switch' },
  { id: 43, name: 'Xbox' }, { id: 44, name: 'Máy chơi game cầm tay' }, { id: 45, name: 'Kính VR' },
  { id: 46, name: 'Smartwatch' }, { id: 47, name: 'Apple Watch' }, { id: 48, name: 'Robot hút bụi' },
  { id: 49, name: 'Camera an ninh' }, { id: 50, name: 'Đèn thông minh' }, { id: 51, name: 'Mới 100% (New)' },
  { id: 52, name: 'Like New 99%' }, { id: 53, name: 'Hàng cũ giá rẻ' }, { id: 54, name: 'Fullbox' },
  { id: 55, name: 'Còn bảo hành' }, { id: 56, name: 'Hàng hiếm' }, { id: 57, name: 'Chính hãng VN/A' }
];

export default function AddProductPage() {
  const router = useRouter();
  const [imageFile, setImageFile] = useState<File | null>(null);
  const [previewUrl, setPreviewUrl] = useState<string | null>(null);
  const [selectedTagIds, setSelectedTagIds] = useState<number[]>([]);
  const [loading, setLoading] = useState(false);

  const [productData, setProductData] = useState({
    name: '',
    description: '',
    price: 0,
    stockQuantity: 0,
  });

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (file) {
      setImageFile(file);
      setPreviewUrl(URL.createObjectURL(file)); // Tạo ảnh xem trước
    }
  };

  const handleTagToggle = (id: number) => {
    setSelectedTagIds(prev => 
      prev.includes(id) ? prev.filter(t => t !== id) : [...prev, id]
    );
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!imageFile) return alert("Vui lòng chọn ảnh sản phẩm!");

    setLoading(true);
    const formData = new FormData();
    const jsonPayload = { ...productData, tagIds: selectedTagIds, imageUrl: "" };

    formData.append('product', new Blob([JSON.stringify(jsonPayload)], { type: 'application/json' }));
    formData.append('image', imageFile);

    try {
      await axiosInstance.post('/products/add', formData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      });
      alert("Đăng hàng thành công!");
      router.push('/');
    } catch (error) {
      alert("Lỗi khi đăng hàng!");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="max-w-5xl mx-auto p-10">
      <form onSubmit={handleSubmit} className="bg-white rounded-[3rem] shadow-2xl overflow-hidden grid lg:grid-cols-5 gap-0 border">
        {/* Cột trái: Form nhập liệu */}
        <div className="lg:col-span-3 p-12 space-y-8 border-r">
          <h1 className="text-3xl font-black italic uppercase text-blue-600">Thông tin sản phẩm</h1>
          
          <div className="space-y-4">
            <input 
              type="text" required placeholder="Tên sản phẩm"
              className="w-full p-5 bg-gray-50 rounded-2xl outline-none focus:ring-2 focus:ring-blue-500 font-bold"
              onChange={e => setProductData({...productData, name: e.target.value})}
            />
            <div className="grid grid-cols-2 gap-4">
              <input 
                type="number" required placeholder="Giá (đ)"
                className="p-5 bg-gray-50 rounded-2xl outline-none font-bold text-blue-600"
                onChange={e => setProductData({...productData, price: Number(e.target.value)})}
              />
              <input 
                type="number" required placeholder="Số lượng kho"
                className="p-5 bg-gray-50 rounded-2xl outline-none font-bold"
                onChange={e => setProductData({...productData, stockQuantity: Number(e.target.value)})}
              />
            </div>
            <textarea 
              required placeholder="Mô tả chi tiết sản phẩm..."
              className="w-full p-6 bg-gray-50 rounded-[2rem] h-64 outline-none resize-none focus:ring-2 focus:ring-blue-500 transition-all"
              onChange={e => setProductData({...productData, description: e.target.value})}
            />
          </div>
        </div>

        {/* Cột phải: Ảnh & Tags */}
        <div className="lg:col-span-2 p-12 bg-gray-50 space-y-8">
          {/* Vùng chọn ảnh cực nhạy */}
          <div>
            <label className="text-sm font-black text-gray-400 uppercase tracking-widest block mb-4">Ảnh sản phẩm</label>
            <label htmlFor="file-upload" className="relative cursor-pointer block border-4 border-dashed border-gray-200 rounded-[2rem] p-4 text-center hover:bg-white hover:border-blue-400 transition-all overflow-hidden h-48 flex items-center justify-center">
              <input 
                id="file-upload"
                name="file-upload"
                type="file" 
                className="sr-only" // Ẩn input nhưng label vẫn điều khiển được
                accept="image/*" 
                onChange={handleFileChange}
              />
              {previewUrl ? (
                <img src={previewUrl} className="absolute inset-0 w-full h-full object-cover rounded-[1.8rem]" />
              ) : (
                <div className="text-gray-400 font-bold uppercase text-xs">Nhấn để chọn ảnh</div>
              )}
            </label>
          </div>

          <div>
            <label className="text-sm font-black text-gray-400 uppercase tracking-widest block mb-4">Tags phân loại</label>
            <div className="grid grid-cols-2 gap-2 h-64 overflow-y-auto pr-2 scrollbar-thin scrollbar-thumb-gray-200">
              {TAG_LIST.map(tag => (
                <button
                  key={tag.id}
                  type="button"
                  onClick={() => handleTagToggle(tag.id)}
                  className={`p-3 rounded-xl text-[10px] font-bold uppercase transition-all border-2 ${
                    selectedTagIds.includes(tag.id) ? 'bg-blue-600 border-blue-600 text-white' : 'bg-white border-transparent text-gray-500 hover:border-blue-100'
                  }`}
                >
                  {tag.name}
                </button>
              ))}
            </div>
          </div>

          <button 
            disabled={loading}
            className="w-full py-5 bg-blue-600 text-white font-black rounded-[1.5rem] text-xl shadow-xl hover:bg-blue-700 active:scale-95 transition-all"
          >
            {loading ? "ĐANG LƯU..." : "ĐĂNG BÁN NGAY"}
          </button>
        </div>
      </form>
    </div>
  );
}