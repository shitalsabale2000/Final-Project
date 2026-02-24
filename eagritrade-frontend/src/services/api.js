import axios from 'axios';

const API_BASE_URL = 'http://localhost:5125/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor to add token to requests
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Response interceptor to handle errors
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

// Auth APIs
export const authAPI = {
  register: (data) => {
    console.log('authAPI.register called with:', data);
    return api.post('/Auth/register', data);
  },
  login: (data) => {
    console.log('authAPI.login called with:', data);
    console.log('Calling:', API_BASE_URL + '/Auth/login');
    return api.post('/Auth/login', data);
  },
  sendOtp: (data) => api.post('/Auth/send-otp', data),
  verifyOtp: (data) => api.post('/Auth/verify-otp', data),
};

// Product APIs
export const productAPI = {
  getAll: () => api.get('/Products'),
  getById: (id) => api.get(`/Products/${id}`),
  getByFarmer: (farmerId) => api.get(`/Products/farmer/${farmerId}`),
  getMyProducts: () => api.get('/Products/farmer/my-products'),
  create: (data) => api.post('/Products', data),
  update: (id, data) => api.put(`/Products/${id}`, data),
  delete: (id) => api.delete(`/Products/${id}`),
};

// Admin APIs
export const adminAPI = {
  getUsers: () => api.get('/Admin/users'),
  updateUser: (id, data) => api.put(`/Admin/users/${id}`, data),
  deleteUser: (id) => api.delete(`/Admin/users/${id}`),
  getOrders: () => api.get('/Admin/orders'),
  updateOrder: (id, data) => api.put(`/Admin/orders/${id}`, data),
  deleteOrder: (id) => api.delete(`/Admin/orders/${id}`),
  getBids: () => api.get('/Admin/bids'),
  updateBid: (id, data) => api.put(`/Admin/bids/${id}`, data),
  deleteBid: (id) => api.delete(`/Admin/bids/${id}`),
  getProducts: () => api.get('/Admin/products'),
  updateProduct: (id, data) => api.put(`/Admin/products/${id}`, data),
  deleteProduct: (id) => api.delete(`/Admin/products/${id}`),
  getStatistics: () => api.get('/Admin/statistics'),
};

// Bid APIs
export const bidAPI = {
  getForProduct: (productId) => api.get(`/Bids/product/${productId}`),
  getMyBids: () => api.get('/Bids/my-bids'),
  getFarmerBids: () => api.get('/Bids/farmer/my-bids'),
  create: (data) => api.post('/Bids', data),
  updateStatus: (id, status) => api.put(`/Bids/${id}/status`, { status }),
};

// Order APIs
export const orderAPI = {
  getMyOrders: () => api.get('/Orders/buyer/my-orders'),
  getFarmerOrders: () => api.get('/Orders/farmer/my-orders'),
  getById: (id) => api.get(`/Orders/${id}`),
  create: (data) => api.post('/Orders', data),
  updateStatus: (id, data) => api.put(`/Orders/${id}/status`, data),
};

// Payment APIs
export const paymentAPI = {
  initiatePayment: (data) => api.post('/Payment/initiate', data),
  completePayment: (data) => api.post('/Payment/complete', data),
  getPendingPayments: () => api.get('/Payment/pending-payments'),
};

export default api;
