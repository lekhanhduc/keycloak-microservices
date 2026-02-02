import { Link } from 'react-router-dom';
import { useKeycloak } from '@react-keycloak/web';
import { useEffect, useState } from 'react';
import { profileService } from '../services/profileService';
import type { UserProfile } from '../types';

export default function HomePage() {
    const { keycloak } = useKeycloak();
    const [users, setUsers] = useState<UserProfile[]>([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');

    useEffect(() => {
        if (keycloak.authenticated) {
            loadUsers();
        }
    }, [keycloak.authenticated]);

    const loadUsers = async () => {
        setLoading(true);
        setError('');
        try {
            const data = await profileService.getAllUsers();
            setUsers(data);
        } catch (err: any) {
            console.error('Failed to load users:', err);
            setError(err.response?.data?.message || 'Failed to load users');
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="min-h-screen bg-gradient-to-b from-blue-50 to-white">
            {/* Hero Section */}
            <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-20">
                <div className="text-center">
                    <h1 className="text-5xl font-bold text-gray-900 mb-6">
                        Welcome to E-Shop
                    </h1>
                    <p className="text-xl text-gray-600 mb-8 max-w-2xl mx-auto">
                        Discover amazing products at unbeatable prices. Your one-stop shop for all your needs.
                    </p>

                    <div className="flex justify-center space-x-4">
                        <Link
                            to="/products"
                            className="bg-primary-600 hover:bg-primary-700 text-white px-8 py-3 rounded-lg text-lg font-medium shadow-lg transition"
                        >
                            Shop Now
                        </Link>
                        {!keycloak.authenticated && (
                            <Link
                                to="/register"
                                className="bg-green-600 hover:bg-green-700 text-white px-8 py-3 rounded-lg text-lg font-medium shadow-lg transition"
                            >
                                Sign Up Free
                            </Link>
                        )}
                    </div>
                </div>

                {/* Features */}
                <div className="mt-20 grid grid-cols-1 md:grid-cols-3 gap-8">
                    <div className="bg-white p-8 rounded-lg shadow-lg text-center">
                        <div className="text-4xl mb-4">🚚</div>
                        <h3 className="text-xl font-bold text-gray-900 mb-2">Free Shipping</h3>
                        <p className="text-gray-600">On orders over $50</p>
                    </div>

                    <div className="bg-white p-8 rounded-lg shadow-lg text-center">
                        <div className="text-4xl mb-4">🔒</div>
                        <h3 className="text-xl font-bold text-gray-900 mb-2">Secure Payment</h3>
                        <p className="text-gray-600">Powered by Keycloak authentication</p>
                    </div>

                    <div className="bg-white p-8 rounded-lg shadow-lg text-center">
                        <div className="text-4xl mb-4">💯</div>
                        <h3 className="text-xl font-bold text-gray-900 mb-2">Quality Products</h3>
                        <p className="text-gray-600">100% satisfaction guaranteed</p>
                    </div>
                </div>

                {/* All Users Section (Only show when logged in) */}
                {keycloak.authenticated && (
                    <div className="mt-20">
                        <h2 className="text-3xl font-bold text-gray-900 mb-8 text-center">
                            All Users
                        </h2>

                        {loading && (
                            <div className="text-center text-gray-600">
                                Loading users...
                            </div>
                        )}

                        {error && (
                            <div className="bg-red-50 border border-red-400 text-red-700 px-4 py-3 rounded">
                                {error}
                            </div>
                        )}

                        {!loading && !error && users.length === 0 && (
                            <div className="text-center text-gray-600">
                                No users found
                            </div>
                        )}

                        {!loading && users.length > 0 && (
                            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                                {users.map((user) => (
                                    <div key={user.id} className="bg-white p-6 rounded-lg shadow-lg hover:shadow-xl transition">
                                        <div className="flex items-center space-x-4">
                                            <div className="w-16 h-16 bg-primary-100 rounded-full flex items-center justify-center text-primary-600 font-bold text-xl">
                                                {user.firstName?.charAt(0)}{user.lastName?.charAt(0)}
                                            </div>
                                            <div className="flex-1">
                                                <h3 className="text-lg font-bold text-gray-900">
                                                    {user.firstName} {user.lastName}
                                                </h3>
                                                <p className="text-sm text-gray-600">@{user.username}</p>
                                                <p className="text-sm text-gray-500">{user.email}</p>
                                                {user.bio && (
                                                    <p className="text-sm text-gray-700 mt-2">{user.bio}</p>
                                                )}
                                            </div>
                                        </div>
                                    </div>
                                ))}
                            </div>
                        )}
                    </div>
                )}

                {/* Categories */}
                <div className="mt-20">
                    <h2 className="text-3xl font-bold text-gray-900 mb-8 text-center">
                        Popular Categories
                    </h2>
                    <div className="grid grid-cols-2 md:grid-cols-4 gap-6">
                        {['Electronics', 'Fashion', 'Home', 'Sports'].map((category) => (
                            <Link
                                key={category}
                                to="/products"
                                className="bg-white p-6 rounded-lg shadow-lg hover:shadow-xl transition text-center"
                            >
                                <div className="text-3xl mb-3">
                                    {category === 'Electronics' && '💻'}
                                    {category === 'Fashion' && '👗'}
                                    {category === 'Home' && '🏠'}
                                    {category === 'Sports' && '⚽'}
                                </div>
                                <h3 className="text-lg font-semibold text-gray-900">{category}</h3>
                            </Link>
                        ))}
                    </div>
                </div>
            </div>
        </div>
    );
}
