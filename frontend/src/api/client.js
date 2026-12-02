import axios from 'axios';

const baseURL = import.meta.env.VITE_API_URL || '/api';

const api = axios.create({ baseURL });

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

api.interceptors.response.use(
  (res) => res,
  (error) => {
    if (error.response?.status === 401 && localStorage.getItem('token')) {
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      if (!window.location.pathname.startsWith('/login')) {
        window.location.href = '/login';
      }
    }
    return Promise.reject(error);
  }
);

export function errMessage(error, fallback = 'Something went wrong') {
  const data = error?.response?.data;
  if (data?.message) return data.message;
  if (data?.fieldErrors) return Object.values(data.fieldErrors)[0];
  return error?.message || fallback;
}

export const authApi = {
  login: (payload) => api.post('/auth/login', payload).then((r) => r.data),
  register: (payload) => api.post('/auth/register', payload).then((r) => r.data),
  verifyOtp: (payload) => api.post('/auth/verify-otp', payload).then((r) => r.data),
  forgotPassword: (payload) => api.post('/auth/forgot-password', payload).then((r) => r.data),
  resetPassword: (payload) => api.post('/auth/reset-password', payload).then((r) => r.data),
};

export const fruitApi = {
  list: (params) => api.get('/fruits', { params }).then((r) => r.data),
  get: (id) => api.get(`/fruits/${id}`).then((r) => r.data),
  reviews: (id) => api.get(`/fruits/${id}/reviews`).then((r) => r.data),
  addReview: (id, payload) => api.post(`/fruits/${id}/reviews`, payload).then((r) => r.data),
  // admin
  listAll: () => api.get('/admin/fruits').then((r) => r.data),
  create: (payload) => api.post('/admin/fruits', payload).then((r) => r.data),
  update: (id, payload) => api.put(`/admin/fruits/${id}`, payload).then((r) => r.data),
  remove: (id) => api.delete(`/admin/fruits/${id}`).then((r) => r.data),
  adjustStock: (id, payload) => api.post(`/admin/fruits/${id}/stock`, payload).then((r) => r.data),
  inventory: (id) => api.get(`/admin/fruits/${id}/inventory`).then((r) => r.data),
};

export const categoryApi = {
  list: () => api.get('/categories').then((r) => r.data),
  listAll: () => api.get('/admin/categories').then((r) => r.data),
  create: (payload) => api.post('/admin/categories', payload).then((r) => r.data),
  update: (id, payload) => api.put(`/admin/categories/${id}`, payload).then((r) => r.data),
  remove: (id) => api.delete(`/admin/categories/${id}`).then((r) => r.data),
};

export const cartApi = {
  get: () => api.get('/cart').then((r) => r.data),
  add: (fruitId, quantityKg) => api.post('/cart', { fruitId, quantityKg }).then((r) => r.data),
  update: (fruitId, quantityKg) =>
    api.put(`/cart/${fruitId}`, null, { params: { quantityKg } }).then((r) => r.data),
  saveForLater: (fruitId, saved) =>
    api.put(`/cart/${fruitId}/save-for-later`, null, { params: { saved } }).then((r) => r.data),
  remove: (fruitId) => api.delete(`/cart/${fruitId}`).then((r) => r.data),
  clear: () => api.delete('/cart').then((r) => r.data),
};

export const wishlistApi = {
  list: () => api.get('/wishlist').then((r) => r.data),
  add: (fruitId) => api.post(`/wishlist/${fruitId}`).then((r) => r.data),
  remove: (fruitId) => api.delete(`/wishlist/${fruitId}`).then((r) => r.data),
};

export const addressApi = {
  list: () => api.get('/addresses').then((r) => r.data),
  create: (payload) => api.post('/addresses', payload).then((r) => r.data),
  update: (id, payload) => api.put(`/addresses/${id}`, payload).then((r) => r.data),
  remove: (id) => api.delete(`/addresses/${id}`).then((r) => r.data),
};

export const orderApi = {
  place: (payload) => api.post('/orders', payload).then((r) => r.data),
  mine: () => api.get('/orders').then((r) => r.data),
  get: (id) => api.get(`/orders/${id}`).then((r) => r.data),
  cancel: (id) => api.put(`/orders/${id}/cancel`).then((r) => r.data),
  all: () => api.get('/admin/orders').then((r) => r.data),
  updateStatus: (id, status, adminNote) =>
    api.put(`/admin/orders/${id}/status`, { status, adminNote }).then((r) => r.data),
};

export const couponApi = {
  validate: (code, subtotal) =>
    api.get('/coupons/validate', { params: { code, subtotal } }).then((r) => r.data),
  list: () => api.get('/admin/coupons').then((r) => r.data),
  create: (payload) => api.post('/admin/coupons', payload).then((r) => r.data),
  update: (id, payload) => api.put(`/admin/coupons/${id}`, payload).then((r) => r.data),
  remove: (id) => api.delete(`/admin/coupons/${id}`).then((r) => r.data),
};

export const paymentApi = {
  razorpay: (orderId) => api.post(`/payments/razorpay/${orderId}`).then((r) => r.data),
  verify: (payload) => api.post('/payments/verify', payload).then((r) => r.data),
  mine: () => api.get('/payments').then((r) => r.data),
  all: () => api.get('/admin/payments').then((r) => r.data),
};

export const userApi = {
  profile: () => api.get('/user/profile').then((r) => r.data),
  updateProfile: (payload) => api.put('/user/profile', payload).then((r) => r.data),
  changePassword: (payload) => api.put('/user/password', payload).then((r) => r.data),
  all: () => api.get('/admin/users').then((r) => r.data),
  setBlocked: (id, blocked) =>
    api.put(`/admin/users/${id}/block`, null, { params: { blocked } }).then((r) => r.data),
  setAdmin: (id, admin) =>
    api.put(`/admin/users/${id}/admin`, null, { params: { admin } }).then((r) => r.data),
  remove: (id) => api.delete(`/admin/users/${id}`).then((r) => r.data),
};

export const dashboardApi = {
  admin: () => api.get('/admin/dashboard').then((r) => r.data),
  user: () => api.get('/user/dashboard').then((r) => r.data),
};

export const notificationApi = {
  list: () => api.get('/notifications').then((r) => r.data),
  unreadCount: () => api.get('/notifications/unread-count').then((r) => r.data),
  markRead: (id) => api.put(`/notifications/${id}/read`).then((r) => r.data),
  markAllRead: () => api.put('/notifications/read-all').then((r) => r.data),
};

export default api;
