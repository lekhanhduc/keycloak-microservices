import apiClient from '../config/axios';
import type { ApiResponse, UserProfile, CreateUserProfileRequest, UpdateUserProfileRequest } from '../types';

export const profileService = {
    // Get current user's profile
    getMyProfile: async (): Promise<UserProfile> => {
        const response = await apiClient.get<ApiResponse<UserProfile>>('/profile/api/v1/profiles/me');
        return response.data.result!;
    },

    // Get all users
    getAllUsers: async (): Promise<UserProfile[]> => {
        const response = await apiClient.get<ApiResponse<UserProfile[]>>('/profile/api/v1/profiles/users');
        return response.data.result || [];
    },

    // Get user profile by ID
    getProfile: async (userId: string): Promise<UserProfile> => {
        const response = await apiClient.get<ApiResponse<UserProfile>>(`/profile/api/v1/profiles/${userId}`);
        return response.data.result!;
    },

    // Update current user's profile
    updateMyProfile: async (data: UpdateUserProfileRequest): Promise<UserProfile> => {
        const response = await apiClient.put<ApiResponse<UserProfile>>('/profile/api/v1/profiles/me', data);
        return response.data.result!;
    },

    // Create new user profile (registration)
    createProfile: async (data: CreateUserProfileRequest): Promise<void> => {
        await apiClient.post<ApiResponse<void>>('/profile/api/v1/profiles', data);
    },
};
