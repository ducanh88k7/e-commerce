import React, { useState, useEffect } from 'react';
import { ShoppingCart, User, LogOut, Search, Star, Trash2, Plus, Minus } from 'lucide-react';
import AdminDashboard from './AdminDashboard';
import CheckoutModal from './CheckoutModal';
import QRPaymentModal from './QRPaymentModal';

const API_URL = 'http://localhost:8080/api';

const App = () => {
  const [user, setUser] = useState(null);
  const [products, setProducts] = useState([]);
  const [cart, setCart] = useState(null);
  const [selectedProduct, setSelectedProduct] = useState(null);
  const [comments, setComments] = useState([]);
  const [view, setView] = useState('products');
  const [searchTerm, setSearchTerm] = useState('');
  const [loginForm, setLoginForm] = useState({ email: '', password: '' });
  const [registerForm, setRegisterForm] = useState({ name: '', email: '', password: '', phone: '', address: '' });
  const [commentForm, setCommentForm] = useState({ content: '', rating: '' });
  const [showCheckout, setShowCheckout] = useState(false);
  const [showQRPayment, setShowQRPayment] = useState(false);
  const [qrPaymentData, setQRPaymentData] = useState(null);

  useEffect(() => {
    const token = localStorage.getItem('token');
    if (token) {
      const userData = JSON.parse(localStorage.getItem('user'));
      setUser(userData);
      if (userData.role === 'CUSTOMER') {
        fetchCart(token);
      }
        }
    fetchProducts();
  }, []);

  const fetchProducts = async () => {
    try {
      const res = await fetch(`${API_URL}/products`);
      const data = await res.json();
      setProducts(data);
    } catch (err) {
      console.error('Error fetching products:', err);
    }
  };

  const fetchCart = async (token) => {
    try {
      const res = await fetch(`${API_URL}/cart`, {
        headers: { Authorization: `Bearer ${token}` }
      });
      if (!res.ok) {
          // Nếu status là 403, 404, 500, v.v.
          console.error('Server responded with an error status:', res.status);
          // Trả về hoặc hiển thị lỗi thân thiện hơn cho người dùng
          return;
      }
      const data = await res.json();
      setCart(data);
    } catch (err) {
      console.error('Error fetching cart:', err);
    }
  };

  const handleLogin = async () => {
    try {
      const res = await fetch(`${API_URL}/auth/login`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(loginForm)
      });

      if (res.ok) {
        const data = await res.json();
        localStorage.setItem('token', data.token);
        localStorage.setItem('user', JSON.stringify(data));
        setUser(data);
        fetchCart(data.token);
        setView('products');
      } else {
        alert('Login failed!');
      }
    } catch (err) {
      alert('Error: ' + err.message);
    }
  };

  const handleRegister = async () => {
    try {
      const res = await fetch(`${API_URL}/auth/register`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(registerForm)
      });

      if (res.ok) {
        const data = await res.json();
        localStorage.setItem('token', data.token);
        localStorage.setItem('user', JSON.stringify(data));
        setUser(data);
        fetchCart(data.token);
        setView('products');
      } else {
        alert('Registration failed!');
      }
    } catch (err) {
      alert('Error: ' + err.message);
    }
  };

  const handleLogout = () => {
    localStorage.clear();
    setUser(null);
    setCart(null);
    setView('products');
  };

  const addToCart = async (productId) => {
    if (!user) {
      alert('Please login first!');
      setView('login');
      return;
    }

    try {
      const res = await fetch(`${API_URL}/cart/add`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          Authorization: `Bearer ${localStorage.getItem('token')}`
        },
        body: JSON.stringify({ productId, quantity: 1 })
      });

      if (res.ok) {
        const data = await res.json();
        setCart(data);
        alert('Added to cart!');
      }
    } catch (err) {
      alert('Error: ' + err.message);
    }
  };

  const updateCartItem = async (itemId, quantity) => {
    try {
      const res = await fetch(`${API_URL}/cart/items/${itemId}?quantity=${quantity}`, {
        method: 'PUT',
        headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
      });

      if (res.ok) {
        const data = await res.json();
        setCart(data);
      }
    } catch (err) {
      alert('Error: ' + err.message);
    }
  };

  const removeFromCart = async (itemId) => {
    try {
      await fetch(`${API_URL}/cart/items/${itemId}`, {
        method: 'DELETE',
        headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
      });
      fetchCart(localStorage.getItem('token'));
    } catch (err) {
      alert('Error: ' + err.message);
    }
  };

  const checkout = async (checkoutData) => {
    try {
      const res = await fetch(`${API_URL}/orders`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          Authorization: `Bearer ${localStorage.getItem('token')}`
        },
        body: JSON.stringify(checkoutData)
      });

      if (res.ok) {
        const data = await res.json();

        //  Nếu có QR payment info, hiển thị modal QR
        if (data.qrPaymentInfo) {
          setQRPaymentData({
                    ...data,
                    orderId: data.orderId // Đảm bảo có orderId
          });
          setShowCheckout(false);
          setShowQRPayment(true);
          return;
        }

        // Nếu có redirectUrl (thanh toán online), chuyển hướng
        if (data.redirectUrl) {
          window.location.href = data.redirectUrl;
          return;
        }

        // COD - hiển thị thông báo thành công
        alert(data.message);
        setCart(null);
        fetchCart(localStorage.getItem('token'));
        fetchProducts();
        setView('products');
        setShowCheckout(false);
      } else {
        const error = await res.json();
        throw new Error(error.message || 'Order failed');
      }
    } catch (err) {
      alert('Error: ' + err.message);
    }
  };

  const handlePaymentComplete = async (orderId) => {
    try {
      const res = await fetch(`${API_URL}/orders/${orderId}/confirm-payment`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          Authorization: `Bearer ${localStorage.getItem('token')}`
        }
      });

      if (res.ok) {
        const updatedOrder = await res.json();
        alert('✅ Đã xác nhận thanh toán! Đơn hàng của bạn đang được xử lý.');

        // Clear cart và chuyển về trang products
        setShowQRPayment(false);
        setQRPaymentData(null);
        setCart(null);
        fetchCart(localStorage.getItem('token'));
        setView('products');

        console.log('✅ Order status updated:', updatedOrder.status);
      } else {
        const error = await res.json();
        throw new Error(error.message || 'Payment confirmation failed');
      }
    } catch (err) {
      console.error('❌ Payment confirmation error:', err);
      throw err; // Throw để QRPaymentModal hiển thị lỗi
    }
  };

  const viewProductDetails = async (product) => {
    setSelectedProduct(product);
    try {
      const res = await fetch(`${API_URL}/products/${product.id}/comments`);
      const data = await res.json();
      setComments(data);
    } catch (err) {
      console.error('Error fetching comments:', err);
    }
    setView('productDetail');
  };

  const addComment = async () => {
    if (!user) {
      alert('Please login to comment!');
      return;
    }

    if (!commentForm.content || !commentForm.rating) {
      alert('Please fill all fields!');
      return;
    }

    try {
      const res = await fetch(`${API_URL}/comments`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          Authorization: `Bearer ${localStorage.getItem('token')}`
        },
        body: JSON.stringify({
          productId: selectedProduct.id,
          content: commentForm.content,
          rating: parseInt(commentForm.rating)
        })
      });

      if (res.ok) {
        const data = await res.json();
        setComments([data, ...comments]);
        setCommentForm({ content: '', rating: '' });
      }
    } catch (err) {
      alert('Error: ' + err.message);
    }
  };

  const filteredProducts = products.filter(p =>
    p.name.toLowerCase().includes(searchTerm.toLowerCase())
  );

  return (
    <div>
        {user?.role === 'ADMIN' ? (
            <AdminDashboard user={user} onLogout = {handleLogout} />
        ):(
            <div className="min-h-screen bg-gray-50">
                  <header className="bg-white shadow-sm sticky top-0 z-50">
                    <div className="max-w-7xl mx-auto px-4 py-4 flex items-center justify-between">
                      <h1
                        className="text-2xl font-bold text-blue-600 cursor-pointer"
                        onClick={() => setView('products')}
                      >
                        🛒 E-Shop
                      </h1>

                      <div className="flex items-center gap-4">
                        {user ? (
                          <>
                            <button
                              onClick={() => setView('cart')}
                              className="relative p-2 hover:bg-gray-100 rounded-full"
                            >
                              <ShoppingCart className="w-6 h-6" />
                              {cart?.items?.length > 0 && (
                                <span className="absolute -top-1 -right-1 bg-red-500 text-white text-xs w-5 h-5 rounded-full flex items-center justify-center">
                                  {cart.items.length}
                                </span>
                              )}
                            </button>
                            <div className="flex items-center gap-2">
                              <User className="w-5 h-5" />
                              <span>{user.name}</span>
                            </div>
                            <button
                              onClick={handleLogout}
                              className="p-2 hover:bg-gray-100 rounded-full"
                            >
                              <LogOut className="w-5 h-5" />
                            </button>
                          </>
                        ) : (
                          <button
                            onClick={() => setView('login')}
                            className="bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700"
                          >
                            Login
                          </button>
                        )}
                      </div>
                    </div>
                  </header>

                  <main className="max-w-7xl mx-auto px-4 py-8">
                    {view === 'products' && (
                      <div>
                        <div className="mb-6">
                          <div className="relative">
                            <Search className="absolute left-3 top-3 w-5 h-5 text-gray-400" />
                            <input
                              type="text"
                              placeholder="Search products..."
                              value={searchTerm}
                              onChange={(e) => setSearchTerm(e.target.value)}
                              className="w-full pl-10 pr-4 py-2 border rounded-lg"
                            />
                          </div>
                        </div>

                        <div className="grid grid-cols-1 md:grid-cols-3 lg:grid-cols-4 gap-6">
                          {filteredProducts.map(product => (
                            <div key={product.id} className="bg-white rounded-lg shadow hover:shadow-lg transition">
                              <img
                                src={product.imageUrl}
                                alt={product.name}
                                className="w-full h-48 object-cover rounded-t-lg cursor-pointer"
                                onClick={() => viewProductDetails(product)}
                              />
                              <div className="p-4">
                                <h3
                                  className="font-semibold mb-2 cursor-pointer hover:text-blue-600"
                                  onClick={() => viewProductDetails(product)}
                                >
                                  {product.name}
                                </h3>
                                <div className="flex items-center gap-2 mb-2">
                                  <div className="flex items-center">
                                    <Star className="w-4 h-4 fill-yellow-400 text-yellow-400" />
                                    <span className="text-sm ml-1">{product.averageRating?.toFixed(1) || '0.0'}</span>
                                  </div>
                                  <span className="text-sm text-gray-500">({product.commentCount} reviews)</span>
                                </div>
                                <p className="text-xl font-bold text-blue-600 mb-2">
                                  {product.price.toLocaleString('vi-VN')} VND
                                </p>
                                <p className="text-sm text-gray-500 mb-3">Stock: {product.stockQuantity}</p>
                                <button
                                  onClick={() => addToCart(product.id)}
                                  className="w-full bg-blue-600 text-white py-2 rounded-lg hover:bg-blue-700"
                                >
                                  Add to Cart
                                </button>
                              </div>
                            </div>
                          ))}
                        </div>
                      </div>
                    )}

                    {view === 'productDetail' && selectedProduct && (
                      <div className="bg-white rounded-lg shadow-lg p-6">
                        <button
                          onClick={() => setView('products')}
                          className="mb-4 text-blue-600 hover:underline"
                        >
                          ← Back to Products
                        </button>

                        <div className="grid md:grid-cols-2 gap-8">
                          <img
                            src={selectedProduct.imageUrl}
                            alt={selectedProduct.name}
                            className="w-full rounded-lg"
                          />
                          <div>
                            <h2 className="text-3xl font-bold mb-4">{selectedProduct.name}</h2>
                            <div className="flex items-center gap-2 mb-4">
                              <Star className="w-5 h-5 fill-yellow-400 text-yellow-400" />
                              <span>{selectedProduct.averageRating?.toFixed(1) || '0.0'}</span>
                              <span className="text-gray-500">({selectedProduct.commentCount} reviews)</span>
                            </div>
                            <p className="text-3xl font-bold text-blue-600 mb-4">
                              {selectedProduct.price.toLocaleString('vi-VN')} VND
                            </p>
                            <p className="text-gray-700 mb-4">{selectedProduct.description}</p>
                            <p className="mb-6">Stock: {selectedProduct.stockQuantity} units</p>
                            <button
                              onClick={() => addToCart(selectedProduct.id)}
                              className="w-full bg-blue-600 text-white py-3 rounded-lg hover:bg-blue-700 text-lg"
                            >
                              Add to Cart
                            </button>
                          </div>
                        </div>

                        <div className="mt-8 border-t pt-8">
                          <h3 className="text-2xl font-bold mb-4">Customer Reviews</h3>

                          {user && (
                            <div className="mb-6 bg-gray-50 p-4 rounded-lg">
                              <textarea
                                placeholder="Write your review..."
                                value={commentForm.content}
                                onChange={(e) => setCommentForm({ ...commentForm, content: e.target.value })}
                                className="w-full p-2 border rounded mb-2"
                                rows="3"
                              />
                              <div className="flex items-center gap-4">
                                <select
                                  value={commentForm.rating}
                                  onChange={(e) => setCommentForm({ ...commentForm, rating: e.target.value })}
                                  className="border p-2 rounded"
                                >
                                  <option value="">Rating</option>
                                  <option value="5">5 Stars</option>
                                  <option value="4">4 Stars</option>
                                  <option value="3">3 Stars</option>
                                  <option value="2">2 Stars</option>
                                  <option value="1">1 Star</option>
                                </select>
                                <button
                                  onClick={addComment}
                                  className="bg-blue-600 text-white px-6 py-2 rounded hover:bg-blue-700"
                                >
                                  Submit Review
                                </button>
                              </div>
                            </div>
                          )}

                          <div className="space-y-4">
                            {comments.map(comment => (
                              <div key={comment.id} className="border-b pb-4">
                                <div className="flex items-center gap-2 mb-2">
                                  <span className="font-semibold">{comment.userName}</span>
                                  <div className="flex">
                                    {[...Array(comment.rating)].map((_, i) => (
                                      <Star key={i} className="w-4 h-4 fill-yellow-400 text-yellow-400" />
                                    ))}
                                  </div>
                                  <span className="text-sm text-gray-500">{comment.createdAt}</span>
                                </div>
                                <p className="text-gray-700">{comment.content}</p>
                              </div>
                            ))}
                          </div>
                        </div>
                      </div>
                    )}

                    {view === 'cart' && (
                      <div className="bg-white rounded-lg shadow-lg p-6">
                        <h2 className="text-2xl font-bold mb-6">Shopping Cart</h2>
                        {cart?.items?.length > 0 ? (
                          <>
                            {cart.items.map(item => (
                              <div key={item.id} className="flex items-center gap-4 border-b py-4">
                                <img src={item.imageUrl} alt={item.productName} className="w-20 h-20 object-cover rounded" />
                                <div className="flex-1">
                                  <h3 className="font-semibold">{item.productName}</h3>
                                  <p className="text-blue-600">{item.price.toLocaleString('vi-VN')} VND</p>
                                </div>
                                <div className="flex items-center gap-2">
                                  <button
                                    onClick={() => updateCartItem(item.id, item.quantity - 1)}
                                    className="p-1 border rounded hover:bg-gray-100"
                                  >
                                    <Minus className="w-4 h-4" />
                                  </button>
                                  <span className="w-8 text-center">{item.quantity}</span>
                                  <button
                                    onClick={() => updateCartItem(item.id, item.quantity + 1)}
                                    className="p-1 border rounded hover:bg-gray-100"
                                  >
                                    <Plus className="w-4 h-4" />
                                  </button>
                                </div>
                                <p className="font-bold">{item.subtotal.toLocaleString('vi-VN')} VND</p>
                                <button
                                  onClick={() => removeFromCart(item.id)}
                                  className="p-2 text-red-600 hover:bg-red-50 rounded"
                                >
                                  <Trash2 className="w-5 h-5" />
                                </button>
                              </div>
                            ))}
                            <div className="mt-6 flex justify-between items-center">
                              <div>
                                <p className="text-xl font-bold">Total: {cart.totalAmount.toLocaleString('vi-VN')} VND</p>
                              </div>
                              <button
                                onClick={() => setShowCheckout(true)}
                                className="bg-green-600 text-white px-8 py-3 rounded-lg hover:bg-green-700 text-lg"
                              >
                                Checkout
                              </button>
                            </div>

                            {showCheckout && (
                                  <CheckoutModal
                                    cart={cart}
                                    onClose={() => setShowCheckout(false)}
                                    onCheckout={checkout}
                                  />
                            )}

                            {showQRPayment && qrPaymentData && (
                              <QRPaymentModal
                                orderData={qrPaymentData}
                                onClose={() => setShowQRPayment(false)}
                                onPaymentComplete={handlePaymentComplete}
                              />
                            )}
                          </>
                        ) : (
                          <p className="text-center text-gray-500 py-8">Your cart is empty</p>
                        )}
                      </div>
                    )}

                    {view === 'login' && (
                      <div className="max-w-md mx-auto bg-white rounded-lg shadow-lg p-8">
                        <h2 className="text-2xl font-bold mb-6">Login</h2>
                        <div className="space-y-4">
                          <input
                            type="email"
                            placeholder="Email"
                            value={loginForm.email}
                            onChange={(e) => setLoginForm({ ...loginForm, email: e.target.value })}
                            className="w-full p-3 border rounded-lg"
                          />
                          <input
                            type="password"
                            placeholder="Password"
                            value={loginForm.password}
                            onChange={(e) => setLoginForm({ ...loginForm, password: e.target.value })}
                            className="w-full p-3 border rounded-lg"
                          />
                          <button
                            onClick={handleLogin}
                            className="w-full bg-blue-600 text-white py-3 rounded-lg hover:bg-blue-700"
                          >
                            Login
                          </button>
                        </div>
                        <button
                          onClick={() => setView('register')}
                          className="w-full mt-4 text-blue-600 hover:underline"
                        >
                          Don't have an account? Register
                        </button>
                      </div>
                    )}

                    {view === 'register' && (
                      <div className="max-w-md mx-auto bg-white rounded-lg shadow-lg p-8">
                        <h2 className="text-2xl font-bold mb-6">Register</h2>
                        <div className="space-y-4">
                          <input
                            type="text"
                            placeholder="Full Name"
                            value={registerForm.name}
                            onChange={(e) => setRegisterForm({ ...registerForm, name: e.target.value })}
                            className="w-full p-3 border rounded-lg"
                          />
                          <input
                            type="email"
                            placeholder="Email"
                            value={registerForm.email}
                            onChange={(e) => setRegisterForm({ ...registerForm, email: e.target.value })}
                            className="w-full p-3 border rounded-lg"
                          />
                          <input
                            type="password"
                            placeholder="Password"
                            value={registerForm.password}
                            onChange={(e) => setRegisterForm({ ...registerForm, password: e.target.value })}
                            className="w-full p-3 border rounded-lg"
                          />
                          <input
                            type="tel"
                            placeholder="Phone"
                            value={registerForm.phone}
                            onChange={(e) => setRegisterForm({ ...registerForm, phone: e.target.value })}
                            className="w-full p-3 border rounded-lg"
                          />
                          <input
                            type="text"
                            placeholder="Address"
                            value={registerForm.address}
                            onChange={(e) => setRegisterForm({ ...registerForm, address: e.target.value })}
                            className="w-full p-3 border rounded-lg"
                          />
                          <button
                            onClick={handleRegister}
                            className="w-full bg-blue-600 text-white py-3 rounded-lg hover:bg-blue-700"
                          >
                            Register
                          </button>
                        </div>
                        <button
                          onClick={() => setView('login')}
                          className="w-full mt-4 text-blue-600 hover:underline"
                        >
                          Already have an account? Login
                        </button>
                      </div>
                    )}
                  </main>
                </div>
        )}
    </div>
  );
};

export default App;