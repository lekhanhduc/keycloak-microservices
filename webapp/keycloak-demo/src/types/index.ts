// API Response wrapper (matching backend ApiResponse)
export interface ApiResponse<T> {
    code: number;
    message: string;
    result?: T;
}

// User Profile (matching backend UserProfile entity)
export interface UserProfile {
    id: string;
    username: string;
    email: string;
    firstName: string;
    lastName: string;
    avatar?: string;
    birthDate?: string;
    phoneNumber?: string;
    bio?: string;
}

// Create User Profile Request
export interface CreateUserProfileRequest {
    username: string;
    password: string;
    firstName: string;
    lastName: string;
    email: string;
}

// Update User Profile Request
export interface UpdateUserProfileRequest {
    firstName?: string;
    lastName?: string;
    email?: string;
    avatar?: string;
    birthDate?: string;
    phoneNumber?: string;
    bio?: string;
}

// Product (placeholder - adjust based on your product-service)
export interface Product {
    id: string;
    name: string;
    description: string;
    price: number;
    imageUrl?: string;
    category?: string;
    stock?: number;
}

// Cart Item
export interface CartItem {
    product: Product;
    quantity: number;
}
