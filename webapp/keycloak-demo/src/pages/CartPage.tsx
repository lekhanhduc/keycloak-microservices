import { Link } from 'react-router-dom';
import { useCartStore } from '../store/useCartStore';

export default function CartPage() {
    const { items, removeItem, updateQuantity, getTotalPrice, clearCart } = useCartStore();

    if (items.length === 0) {
        return (
            <div className="min-h-screen bg-gray-50 py-12">
                <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 text-center">
                    <h1 className="text-4xl font-bold text-gray-900 mb-8">Shopping Cart</h1>
                    <p className="text-xl text-gray-600 mb-8">Your cart is empty</p>
                    <Link
                        to="/products"
                        className="inline-block bg-primary-600 hover:bg-primary-700 text-white px-8 py-3 rounded-lg font-medium"
                    >
                        Continue Shopping
                    </Link>
                </div>
            </div>
        );
    }

    return (
        <div className="min-h-screen bg-gray-50 py-12">
            <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
                <h1 className="text-4xl font-bold text-gray-900 mb-8">Shopping Cart</h1>

                <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
                    {/* Cart Items */}
                    <div className="lg:col-span-2 space-y-4">
                        {items.map((item) => (
                            <div key={item.product.id} className="bg-white rounded-lg shadow p-6">
                                <div className="flex items-center space-x-4">
                                    <img
                                        src={item.product.imageUrl || 'https://via.placeholder.com/100'}
                                        alt={item.product.name}
                                        className="w-24 h-24 object-cover rounded"
                                    />
                                    <div className="flex-1">
                                        <h3 className="text-lg font-bold text-gray-900">{item.product.name}</h3>
                                        <p className="text-gray-600">${item.product.price.toFixed(2)}</p>
                                    </div>
                                    <div className="flex items-center space-x-2">
                                        <button
                                            onClick={() => updateQuantity(item.product.id, item.quantity - 1)}
                                            className="bg-gray-200 hover:bg-gray-300 px-3 py-1 rounded"
                                        >
                                            -
                                        </button>
                                        <span className="px-4">{item.quantity}</span>
                                        <button
                                            onClick={() => updateQuantity(item.product.id, item.quantity + 1)}
                                            className="bg-gray-200 hover:bg-gray-300 px-3 py-1 rounded"
                                        >
                                            +
                                        </button>
                                    </div>
                                    <div className="text-right">
                                        <p className="text-xl font-bold text-gray-900">
                                            ${(item.product.price * item.quantity).toFixed(2)}
                                        </p>
                                        <button
                                            onClick={() => removeItem(item.product.id)}
                                            className="text-red-600 hover:text-red-700 text-sm mt-2"
                                        >
                                            Remove
                                        </button>
                                    </div>
                                </div>
                            </div>
                        ))}
                    </div>

                    {/* Order Summary */}
                    <div className="lg:col-span-1">
                        <div className="bg-white rounded-lg shadow p-6 sticky top-4">
                            <h2 className="text-2xl font-bold text-gray-900 mb-6">Order Summary</h2>

                            <div className="space-y-3 mb-6">
                                <div className="flex justify-between">
                                    <span className="text-gray-600">Subtotal</span>
                                    <span className="font-semibold">${getTotalPrice().toFixed(2)}</span>
                                </div>
                                <div className="flex justify-between">
                                    <span className="text-gray-600">Shipping</span>
                                    <span className="font-semibold">Free</span>
                                </div>
                                <div className="border-t pt-3 flex justify-between">
                                    <span className="text-lg font-bold">Total</span>
                                    <span className="text-lg font-bold text-primary-600">
                                        ${getTotalPrice().toFixed(2)}
                                    </span>
                                </div>
                            </div>

                            <button className="w-full bg-primary-600 hover:bg-primary-700 text-white py-3 rounded-lg font-medium mb-3">
                                Proceed to Checkout
                            </button>

                            <button
                                onClick={clearCart}
                                className="w-full bg-red-600 hover:bg-red-700 text-white py-3 rounded-lg font-medium mb-3"
                            >
                                Clear Cart
                            </button>

                            <Link
                                to="/products"
                                className="block text-center text-primary-600 hover:text-primary-700 font-medium"
                            >
                                Continue Shopping
                            </Link>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
}
