export interface Product {
  id: number;
  name: string;
  description: string;
  price: number;
  stockQuantity: number;
  imageUrl?: string; // Dấu ? nghĩa là có thể có hoặc không
}

export interface RegisterResponse {
  message: string;
}