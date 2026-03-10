import axios from 'axios';

const API_URL = 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_URL,
});

// Add JWT token to every request
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
}, (error) => {
  return Promise.reject(error);
});

export const authService = {
  login: (email, password) => api.post('/auth/login', { email, password }),
  register: (userData) => api.post('/auth/register', userData),
  getProfile: () => api.get('/users/me'),
};

export const groupService = {
  list: () => api.get('/groups'),
  create: (data) => api.post('/groups', data),
  getMessages: (groupId) => api.get(`/groups/${groupId}/messages`),
  join: (groupId) => api.post(`/groups/${groupId}/join`),
};

export const recipeService = {
  search: (keyword, cuisineType) => api.get('/recipes/search', { params: { keyword, cuisineType } }),
  scrape: (url, cuisineType) => api.post('/recipes/scrape', null, { params: { url, cuisineType } }),
  getSaved: () => api.get('/recipes/saved'),
  save: (id) => api.post(`/recipes/${id}/save`),
};

export default api;
