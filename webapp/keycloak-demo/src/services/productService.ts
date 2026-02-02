import apiClient from '../config/axios';
import type { ApiResponse, Product } from '../types';

export const productService = {
    // Get all products (placeholder - adjust endpoint based on your product-service)
    getProducts: async (): Promise<Product[]> => {
        try {
            const response = await apiClient.get<ApiResponse<Product[]>>('/product/api/v1/products');
            return response.data.result || [];
        } catch (error) {
            console.error('Failed to fetch products:', error);
            // Return mock data for demo
            return mockProducts;
        }
    },

    // Get product by ID
    getProduct: async (id: string): Promise<Product> => {
        try {
            const response = await apiClient.get<ApiResponse<Product>>(`/product/api/v1/products/${id}`);
            return response.data.result!;
        } catch (error) {
            console.error('Failed to fetch product:', error);
            return mockProducts[0];
        }
    },
};

// Mock products for demo (remove when real API is ready)
const mockProducts: Product[] = [
    {
        id: '1',
        name: 'Premium Laptop',
        description: 'High-performance laptop for professionals',
        price: 1299.99,
        imageUrl: 'https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=500',
        category: 'Electronics',
        stock: 15,
    },
    {
        id: '2',
        name: 'Wireless Headphones',
        description: 'Noise-cancelling wireless headphones',
        price: 199.99,
        imageUrl: 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=500',
        category: 'Electronics',
        stock: 30,
    },
    {
        id: '3',
        name: 'Smart Watch',
        description: 'Fitness tracking smart watch',
        price: 299.99,
        imageUrl: 'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=500',
        category: 'Electronics',
        stock: 25,
    },
    {
        id: '4',
        name: 'Mechanical Keyboard',
        description: 'RGB mechanical gaming keyboard',
        price: 149.99,
        imageUrl: 'https://images.unsplash.com/photo-1587829741301-dc798b83add3?w=500',
        category: 'Electronics',
        stock: 20,
    },
    {
        id: '5',
        name: 'Wireless Mouse',
        description: 'Ergonomic wireless mouse',
        price: 49.99,
        imageUrl: 'https://images.unsplash.com/photo-1527814050087-3793815479db?w=500',
        category: 'Electronics',
        stock: 40,
    },
    {
        id: '6',
        name: 'USB-C Hub',
        description: 'Multi-port USB-C hub adapter',
        price: 59.99,
        imageUrl: 'https://images.unsplash.com/photo-1625948515291-69613efd103f?w=500',
        category: 'Electronics',
        stock: 35,
    },
];
