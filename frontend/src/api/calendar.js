import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  withCredentials: true,
});

export const calendarApi = {
  // 일정 CRUD
  createEvent: (data) => api.post('/calendar/events', data),
  updateEvent: (id, data) => api.put(`/calendar/events/${id}`, data),
  deleteEvent: (id) => api.delete(`/calendar/events/${id}`),
  getEvent: (id) => api.get(`/calendar/events/${id}`),
  getUserEvents: (startDate, endDate) => api.get('/calendar/events', {
    params: { startDate, endDate }
  }),

  // 사용 가능한 시간대
  getAvailableSlots: (date) => api.get('/calendar/available-slots', {
    params: { date }
  }),
  getUserAvailableSlots: (emailId, date, durationMinutes = 30) => api.get(`/calendar/user/${emailId}/available-slots`, {
    params: { date, durationMinutes }
  }),
};

