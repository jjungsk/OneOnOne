import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  withCredentials: true,
});

export const oneOnOneApi = {
  // OneOnOne CRUD
  create: (data) => api.post('/oneonones', data),
  update: (id, data) => api.put(`/oneonones/${id}`, data),
  delete: (id) => api.delete(`/oneonones/${id}`),
  getOne: (id) => api.get(`/oneonones/${id}`),
  getRequested: () => api.get('/oneonones/requested'),
  getReceived: () => api.get('/oneonones/received'),
  getHistory: () => api.get('/oneonones/history'),
  accept: (id) => api.post(`/oneonones/${id}/accept`),
  reject: (id) => api.post(`/oneonones/${id}/reject`),

  // Notes
  getNotes: (oneOnOneId) => api.get(`/oneonones/${oneOnOneId}/notes`),
  createNote: (oneOnOneId, data) => api.post(`/oneonones/${oneOnOneId}/notes`, data),
  updateNote: (oneOnOneId, noteId, data) => api.put(`/oneonones/${oneOnOneId}/notes/${noteId}`, data),
  deleteNote: (oneOnOneId, noteId) => api.delete(`/oneonones/${oneOnOneId}/notes/${noteId}`),
};

export const userApi = {
  search: (name) => api.get('/users/search', { params: { name } }),
};

