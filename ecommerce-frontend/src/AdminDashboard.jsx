import React, { useState, useEffect } from 'react';
import { Package, Users, ShoppingBag, DollarSign, AlertTriangle, Plus, Edit, Trash2, X } from 'lucide-react';

import MonthlyRevenueBarChart from './MonthlyRevenueBarChart';
import CategoryPieChart from './CategoryPieChart';
import MonthlyOrdersLineChart from './MonthlyOrdersLineChart';


const API_URL = 'http://localhost:8080/api';
const ANALYTICS_URL = 'http://localhost:8080/api/admin/analytics';

const AdminDashboard = ({ user, onLogout }) => {
  const [adminView, setAdminView] = useState('dashboard');
  const [dashboardStats, setDashboardStats] = useState(null);
  const [products, setProducts] = useState([]);
  const [orders, setOrders] = useState([]);
  const [users, setUsers] = useState([]);
  const [categories, setCategories] = useState([]);
  const [showModal, setShowModal] = useState(false);
  const [editingProduct, setEditingProduct] = useState(null);
  const [productForm, setProductForm] = useState({
    name: '',
    description: '',
    price: '',
    stockQuantity: '',
    imageUrl: '',
    categoryId: ''
  });

  const [monthlyRevenue,setMonthlyRevenue] = useState([]);
  const [quarterlyRevenue,setQuarterlyRevenue] = useState([]);
  const [monthlyOrders, setMonthlyOrders] = useState([]);
  const [topProducts,setTopProducts] = useState([]);
  const [categoryRevenue,setCategoryRevenue] = useState([]);
  const [selectedYear,setSelectedYear] = useState(new Date().getFullYear());

  useEffect(() => {
    if (user && user.role === 'ADMIN') {
      fetchDashboard();
      fetchCategories();
      fetchAnalyticsData();
    }
  }, [user,selectedYear]);

  const fetchAnalyticsData = async()=>{
    try{
        // 1. Doanh thu theo tháng
        const rawMonthly = await fetch(`${ANALYTICS_URL}/revenue/monthly?year=${selectedYear}`,{
                headers:{Authorization:`Bearer ${localStorage.getItem('token')}`}
            });
        const monthlyRevenue = await rawMonthly.json();
        setMonthlyRevenue(monthlyRevenue);

        // 2. Doanh thu theo quý
        const rawQuarterly = await fetch(`${ANALYTICS_URL}/revenue/quaterly?year=${selectedYear}`,{
            headers: {Authorization : `Bearer ${localStorage.getItem('token')}`}
            });
        const quarterlyRevenue = await rawQuarterly.json();
        setQuarterlyRevenue(quarterlyRevenue);

        // 3. Doanh thu theo loại mặt hàng
        const rawCategory = await fetch(`${ANALYTICS_URL}/revenue/by-category`,{
            headers:{Authorization:`Bearer ${localStorage.getItem('token')}`}
            });
        const categoryRevenue = await rawCategory.json();
        setCategoryRevenue(categoryRevenue);

        // 4. Top sản phẩm bán chạy
        const rawTop = await fetch(`${ANALYTICS_URL}/products/top-selling?limit=10`,{
            headers:{Authorization: `Bearer ${localStorage.getItem('token')}`}
            });
        const topProducts = await rawTop.json();
        setTopProducts(topProducts);

        //5. Số đơn hàng theo tháng
        const resOrders = await fetch(`${ANALYTICS_URL}/orders/monthly?year=${selectedYear}`,
            { headers: {Authorization: `Bearer ${localStorage.getItem('token')}`}
            });
        const ordersData = await resOrders.json();
        setMonthlyOrders(ordersData);

    }catch(err){
        console.error('Error fetching analytics data: ',err);
    }
  };

  const fetchDashboard = async () => {
    try {
      const res = await fetch(`${API_URL}/admin/dashboard`, {
        headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
      });
      const data = await res.json();
      setDashboardStats(data);
    } catch (err) {
      console.error('Error:', err);
    }
  };

  const fetchProducts = async () => {
    try {
      const res = await fetch(`${API_URL}/admin/products`, {
        headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
      });
      const data = await res.json();
      setProducts(data);
    } catch (err) {
      console.error('Error:', err);
    }
  };

  const fetchOrders = async () => {
    try {
      const res = await fetch(`${API_URL}/admin/orders`, {
        headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
      });
      const data = await res.json();
      setOrders(data);
    } catch (err) {
      console.error('Error:', err);
    }
  };

  const fetchUsers = async () => {
    try {
      const res = await fetch(`${API_URL}/admin/users`, {
        headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
      });
      const data = await res.json();
      setUsers(data);
    } catch (err) {
      console.error('Error:', err);
    }
  };

  const fetchCategories = async () => {
    try {
      const res = await fetch(`${API_URL}/admin/categories`, {
        headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
      });
      const data = await res.json();
      setCategories(data);
    } catch (err) {
      console.error('Error:', err);
    }
  };

  const handleCreateProduct = async () => {
    try {
      const res = await fetch(`${API_URL}/admin/products`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          Authorization: `Bearer ${localStorage.getItem('token')}`
        },
        body: JSON.stringify(productForm)
      });
      if (res.ok) {
        alert('Product created!');
        setShowModal(false);
        fetchProducts();
        resetForm();
      }
    } catch (err) {
      alert('Error: ' + err.message);
    }
  };

  const handleUpdateProduct = async () => {
    try {
      const res = await fetch(`${API_URL}/admin/products/${editingProduct.id}`, {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json',
          Authorization: `Bearer ${localStorage.getItem('token')}`
        },
        body: JSON.stringify(productForm)
      });
      if (res.ok) {
        alert('Product updated!');
        setShowModal(false);
        fetchProducts();
        resetForm();
      }
    } catch (err) {
      alert('Error: ' + err.message);
    }
  };

  const handleDeleteProduct = async (id) => {
    if (!window.confirm('Delete this product?')) return;
    try {
      const res = await fetch(`${API_URL}/admin/products/${id}`, {
        method: 'DELETE',
        headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
      });
      if (res.ok) {
        alert('Product deleted!');
        fetchProducts();
      }
    } catch (err) {
      alert('Error: ' + err.message);
    }
  };

  const handleDeleteUser = async (id) => {
    if (!window.confirm('Delete this user?')) return;
    try {
      const res = await fetch(`${API_URL}/admin/users/${id}`, {
        method: 'DELETE',
        headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
      });
      if (res.ok) {
        alert('User deleted!');
        fetchUsers();
      }
    } catch (err) {
      alert('Error: ' + err.message);
    }
  };

  const handleUpdateOrderStatus = async (orderId, status) => {
    try {
      const res = await fetch(`${API_URL}/admin/orders/${orderId}`, {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json',
          Authorization: `Bearer ${localStorage.getItem('token')}`
        },
        body: JSON.stringify({ status })
      });
      if (res.ok) {
        alert('Order status updated!');
        fetchOrders();
      }
    } catch (err) {
      alert('Error: ' + err.message);
    }
  };

  const openCreateModal = () => {
    resetForm();
    setEditingProduct(null);
    setShowModal(true);
  };

  const openEditModal = (product) => {
    setEditingProduct(product);
    setProductForm({
      name: product.name,
      description: product.description,
      price: product.price,
      stockQuantity: product.stockQuantity,
      imageUrl: product.imageUrl,
      categoryId: product.category ? product.category.id : ''
    });
    setShowModal(true);
  };

  const resetForm = () => {
    setProductForm({
      name: '',
      description: '',
      price: '',
      stockQuantity: '',
      imageUrl: '',
      categoryId: ''
    });
  };

  return (
    <div className="min-h-screen bg-gray-100">
      <header className="bg-white shadow-sm">
        <div className="max-w-7xl mx-auto px-4 py-4">
          <div className="flex items-center justify-between">
            <h1 className="text-2xl font-bold text-gray-900">Admin Dashboard</h1>
            <div className="flex items-center gap-2">
              <span className="text-sm text-gray-600">Welcome, {user && user.name}</span>
              <button
                onClick={onLogout}
                className="px-4 py-2 bg-red-600 text-white rounded hover:bg-red-700"
              >
                Logout
              </button>
            </div>
          </div>
          <nav className="mt-4 flex gap-2">
            <button
              onClick={() => setAdminView('dashboard')}
              className={`px-4 py-2 rounded capitalize ${
                adminView === 'dashboard' ? 'bg-blue-600 text-white' : 'bg-gray-200 hover:bg-gray-300'
              }`}
            >
              Dashboard
            </button>
            <button
              onClick={() => {
                setAdminView('products');
                fetchProducts();
              }}
              className={`px-4 py-2 rounded capitalize ${
                adminView === 'products' ? 'bg-blue-600 text-white' : 'bg-gray-200 hover:bg-gray-300'
              }`}
            >
              Products
            </button>
            <button
              onClick={() => {
                setAdminView('orders');
                fetchOrders();
              }}
              className={`px-4 py-2 rounded capitalize ${
                adminView === 'orders' ? 'bg-blue-600 text-white' : 'bg-gray-200 hover:bg-gray-300'
              }`}
            >
              Orders
            </button>
            <button
              onClick={() => {
                setAdminView('users');
                fetchUsers();
              }}
              className={`px-4 py-2 rounded capitalize ${
                adminView === 'users' ? 'bg-blue-600 text-white' : 'bg-gray-200 hover:bg-gray-300'
              }`}
            >
              Users
            </button>
          </nav>
        </div>
      </header>

      <main className="max-w-7xl mx-auto px-4 py-8">
        {adminView === 'dashboard' && dashboardStats && (
         <>
          <div>
            <div className="grid grid-cols-1 md:grid-cols-4 gap-6 mb-8">
              <div className="bg-white p-6 rounded-lg shadow">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="text-gray-500 text-sm">Total Orders</p>
                    <p className="text-3xl font-bold">{dashboardStats.totalOrders}</p>
                  </div>
                  <ShoppingBag className="w-12 h-12 text-blue-600" />
                </div>
              </div>

              <div className="bg-white p-6 rounded-lg shadow">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="text-gray-500 text-sm">Revenue</p>
                    <p className="text-2xl font-bold">
                      {dashboardStats.totalRevenue && dashboardStats.totalRevenue.toLocaleString('vi-VN')} VND
                    </p>
                  </div>
                  <DollarSign className="w-12 h-12 text-green-600" />
                </div>
              </div>

              <div className="bg-white p-6 rounded-lg shadow">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="text-gray-500 text-sm">Users</p>
                    <p className="text-3xl font-bold">{dashboardStats.totalUsers}</p>
                  </div>
                  <Users className="w-12 h-12 text-purple-600" />
                </div>
              </div>

              <div className="bg-white p-6 rounded-lg shadow">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="text-gray-500 text-sm">Products</p>
                    <p className="text-3xl font-bold">{dashboardStats.totalProducts}</p>
                  </div>
                  <Package className="w-12 h-12 text-orange-600" />
                </div>
              </div>
            </div>

            {dashboardStats.lowStockProducts && dashboardStats.lowStockProducts.length > 0 && (
              <div className="bg-yellow-50 border-l-4 border-yellow-400 p-4 mb-6">
                <div className="flex items-center">
                  <AlertTriangle className="w-6 h-6 text-yellow-600 mr-3" />
                  <div>
                    <p className="font-bold text-yellow-800">Low Stock Alert</p>
                    <p className="text-sm text-yellow-700">
                      {dashboardStats.lowStockProducts.length} products have low stock
                    </p>
                  </div>
                </div>
              </div>
            )}

            <div className="bg-white rounded-lg shadow p-6">
              <h2 className="text-xl font-bold mb-4">Recent Orders</h2>
              <div className="space-y-2">
                {dashboardStats.recentOrdersDTO && dashboardStats.recentOrdersDTO.slice(0, 5).map((order) => (
                  <div key={order.id} className="flex justify-between items-center border-b pb-2">
                    <div>
                      <span className="font-semibold">Order #{order.id}</span>
                      <span className="text-sm text-gray-600 ml-2">{ order.username}</span>
                    </div>
                    <span className="font-bold">
                      {order.totalAmount.toLocaleString('vi-VN')} VND
                    </span>
                  </div>
                ))}
              </div>
            </div>
          </div>

          <div className="p-6">
                  <h1 className="text-2xl font-bold mb-6">Thống kê & Phân tích</h1>

                  {/* Lựa chọn Năm */}
                  <div className="flex justify-end mb-6">
                      <label className="mr-3 font-semibold">Chọn Năm:</label>
                      <select
                          value={selectedYear}
                          onChange={(e) => setSelectedYear(parseInt(e.target.value))}
                          className="border rounded p-1"
                      >
                          {/* Tạo list năm dynamically hoặc hardcode (ví dụ: 2024, 2025) */}
                          <option value={2025}>2025</option>
                          <option value={2024}>2024</option>
                      </select>
                  </div>

                  {/* ==================== BIỂU ĐỒ THEO THỜI GIAN ==================== */}
                  <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-8">
                      {/* Doanh thu theo Tháng */}
                      <div className="bg-white p-6 rounded-xl shadow-lg">
                          {monthlyRevenue.length > 0 ? (
                              <MonthlyRevenueBarChart data={monthlyRevenue} xAxisKey = "month" title = {`📈 Doanh thu theo Tháng (${selectedYear})`}/>
                          ) : (
                              <p className="text-center text-gray-500">Không có dữ liệu doanh thu tháng cho năm này.</p>
                          )}
                      </div>

                      {/* Doanh thu theo Quý (Dùng lại component MonthlyChart với dữ liệu Quý) */}
                      <div className="bg-white p-6 rounded-xl shadow-lg">
                          {quarterlyRevenue.length > 0 ? (
                              <MonthlyRevenueBarChart data={quarterlyRevenue} xAxisKey="quarter" title={`💰 Doanh thu theo Quý (${selectedYear})`}/>
                          ) : (
                              <p className="text-center text-gray-500">Không có dữ liệu doanh thu quý cho năm này.</p>
                          )}
                      </div>

                      {/* ==================== THỐNG KÊ SỐ ĐƠN HÀNG ==================== */}
                      <div className="bg-white p-6 rounded-xl shadow-lg mb-8">
                          <h2 className="text-xl font-semibold text-orange-600 mb-4">🛒 Số đơn hàng theo Tháng ({selectedYear})</h2>
                          {monthlyOrders.length > 0 ? (
                              <MonthlyOrdersLineChart data={monthlyOrders} />
                          ) : (
                              <p className="text-center text-gray-500">Không có dữ liệu đơn hàng cho năm này.</p>
                          )}
                      </div>
                  </div>

                  {/* ==================== THỐNG KÊ SẢN PHẨM & DANH MỤC ==================== */}
                  <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">

                      {/* Doanh thu theo Category (Biểu đồ tròn) */}
                      <div className="lg:col-span-1 bg-white p-6 rounded-xl shadow-lg">
                          <h2 className="text-xl font-semibold text-pink-600 mb-4">🏷️ Doanh thu theo Danh mục</h2>
                          {categoryRevenue.length > 0 ? (
                              <CategoryPieChart data={categoryRevenue} />
                          ) : (
                              <p className="text-center text-gray-500">Không có dữ liệu danh mục.</p>
                          )}
                      </div>

                      {/* ==================== TOP SẢN PHẨM BÁN CHẠY ==================== */}
                        <div className="bg-white p-6 rounded-xl shadow-lg">
                          <h2 className="text-xl font-semibold text-red-600 mb-4">
                            🏆 Top Sản phẩm Bán chạy (Số lượng)
                          </h2>
                          <div className="space-y-3">
                            {topProducts.length > 0 ? topProducts.map((product, index) => (
                              <div key={product.productId} className="flex justify-between items-center border-b pb-2">
                                <div className="flex items-center gap-3">
                                  <span className="text-2xl font-bold text-gray-400">#{index + 1}</span>
                                  <span className="font-semibold text-gray-700">{product.productName}</span>
                                </div>
                                <div className="text-right">
                                  <span className="block font-bold text-green-600">
                                    {product.revenue.toLocaleString('vi-VN')} VND
                                  </span>
                                  <span className="text-sm text-gray-500">
                                    ({product.quantitySold} sản phẩm)
                                  </span>
                                </div>
                              </div>
                            )) : (
                              <p className="text-center text-gray-500">Không có sản phẩm nào được bán.</p>
                            )}
                          </div>
                        </div>
                  </div>
          </div>
         </>
        )}

        {adminView === 'products' && (
          <div className="bg-white rounded-lg shadow">
            <div className="p-6 border-b flex justify-between items-center">
              <h2 className="text-xl font-bold">Products Management</h2>
              <button
                onClick={openCreateModal}
                className="flex items-center gap-2 bg-blue-600 text-white px-4 py-2 rounded hover:bg-blue-700"
              >
                <Plus className="w-5 h-5" /> Add Product
              </button>
            </div>
            <div className="p-6">
              <table className="w-full">
                <thead>
                  <tr className="border-b">
                    <th className="text-left py-2">ID</th>
                    <th className="text-left py-2">Name</th>
                    <th className="text-left py-2">Price</th>
                    <th className="text-left py-2">Stock</th>
                    <th className="text-left py-2">Category</th>
                    <th className="text-left py-2">Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {products.map((product) => (
                    <tr key={product.id} className="border-b">
                      <td className="py-2">#{product.id}</td>
                      <td className="py-2">{product.name}</td>
                      <td className="py-2">
                        {product.price && product.price.toLocaleString('vi-VN')} VND
                      </td>
                      <td className="py-2">
                        <span className={product.stockQuantity < 10 ? 'text-red-600 font-bold' : ''}>
                          {product.stockQuantity}
                        </span>
                      </td>
                      <td className="py-2">{ product.categoryName}</td>
                      <td className="py-2">
                        <button
                          onClick={() => openEditModal(product)}
                          className="text-blue-600 hover:underline mr-2"
                        >
                          <Edit className="w-4 h-4 inline" />
                        </button>
                        <button
                          onClick={() => handleDeleteProduct(product.id)}
                          className="text-red-600 hover:underline"
                        >
                          <Trash2 className="w-4 h-4 inline" />
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {adminView === 'orders' && (
          <div className="bg-white rounded-lg shadow">
            <div className="p-6 border-b">
              <h2 className="text-xl font-bold">Orders Management</h2>
            </div>
            <div className="p-6">
              <table className="w-full">
                <thead>
                  <tr className="border-b">
                    <th className="text-left py-2">Order ID</th>
                    <th className="text-left py-2">Customer</th>
                    <th className="text-left py-2">Total</th>
                    <th className="text-left py-2">Status</th>
                    <th className="text-left py-2">Date</th>
                  </tr>
                </thead>
                <tbody>
                  {orders.map((order) => (
                    <tr key={order.orderId} className="border-b">
                      <td className="py-2">#{order.orderId}</td>
                      <td className="py-2">{ order.userName}</td>
                      <td className="py-2">
                        {order.totalAmount.toLocaleString('vi-VN')} VND
                      </td>
                      <td className="py-2">
                        <select
                          value={order.status}
                          onChange={(e) => handleUpdateOrderStatus(order.orderId, e.target.value)}
                          className="border rounded px-2 py-1 text-sm"
                        >

                          <option value="PENDING">Pending</option>
                          <option value="AWAITING_PAYMENT">Awaiting Payment</option>
                          <option value="CONFIRMED">Confirmed</option>
                          <option value="PROCESSING">Processing</option>
                          <option value="SHIPPING">Shipping</option>
                          <option value="COMPLETED">Completed</option>
                          <option value="CANCELLED">Cancelled</option>

                        </select>
                      </td>
                      <td className="py-2">{new Date(order.orderDate).toLocaleDateString()}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {adminView === 'users' && (
          <div className="bg-white rounded-lg shadow">
            <div className="p-6 border-b">
              <h2 className="text-xl font-bold">Users Management</h2>
            </div>
            <div className="p-6">
              <table className="w-full">
                <thead>
                  <tr className="border-b">
                    <th className="text-left py-2">ID</th>
                    <th className="text-left py-2">Name</th>
                    <th className="text-left py-2">Email</th>
                    <th className="text-left py-2">Phone</th>
                    <th className="text-left py-2">Role</th>
                    <th className="text-left py-2">Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {users.map((u) => (
                    <tr key={u.id} className="border-b">
                      <td className="py-2">#{u.id}</td>
                      <td className="py-2">{u.name}</td>
                      <td className="py-2">{u.email}</td>
                      <td className="py-2">{u.phone}</td>
                      <td className="py-2">
                        <span className={`px-2 py-1 rounded text-sm ${
                          u.role === 'ADMIN' ? 'bg-red-100 text-red-800' : 'bg-blue-100 text-blue-800'
                        }`}>
                          {u.role}
                        </span>
                      </td>
                      <td className="py-2">
                        {u.role !== 'ADMIN' && (
                          <button
                            onClick={() => handleDeleteUser(u.id)}
                            className="text-red-600 hover:underline"
                          >
                            Delete
                          </button>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}
      </main>

      {showModal && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg p-6 w-full max-w-md">
            <div className="flex justify-between items-center mb-4">
              <h3 className="text-xl font-bold">{editingProduct ? 'Edit' : 'Add'} Product</h3>
              <button onClick={() => setShowModal(false)}>
                <X className="w-6 h-6" />
              </button>
            </div>
            <div className="space-y-4">
              <input
                placeholder="Product Name"
                value={productForm.name}
                onChange={(e) => setProductForm({ ...productForm, name: e.target.value })}
                className="w-full p-2 border rounded"
              />
              <textarea
                placeholder="Description"
                value={productForm.description}
                onChange={(e) => setProductForm({ ...productForm, description: e.target.value })}
                className="w-full p-2 border rounded"
                rows="3"
              />
              <input
                type="number"
                placeholder="Price"
                value={productForm.price}
                onChange={(e) => setProductForm({ ...productForm, price: e.target.value })}
                className="w-full p-2 border rounded"
              />
              <input
                type="number"
                placeholder="Stock Quantity"
                value={productForm.stockQuantity}
                onChange={(e) => setProductForm({ ...productForm, stockQuantity: e.target.value })}
                className="w-full p-2 border rounded"
              />
              <input
                placeholder="Image URL"
                value={productForm.imageUrl}
                onChange={(e) => setProductForm({ ...productForm, imageUrl: e.target.value })}
                className="w-full p-2 border rounded"
              />
              <select
                value={productForm.categoryId}
                onChange={(e) => setProductForm({ ...productForm, categoryId: e.target.value })}
                className="w-full p-2 border rounded"
              >
                <option value="">Select Category</option>
                {categories.map((cat) => (
                  <option key={cat.id} value={cat.id}>{cat.name}</option>
                ))}
              </select>
              <button
                onClick={editingProduct ? handleUpdateProduct : handleCreateProduct}
                className="w-full bg-blue-600 text-white py-2 rounded hover:bg-blue-700"
              >
                {editingProduct ? 'Update' : 'Create'} Product
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default AdminDashboard;