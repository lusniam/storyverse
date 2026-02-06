import axios from 'axios';

// Use production URL - environment variables don't work at runtime with Vite dev server
const API_URL = 'http://localhost:8080/api';//'https://story-backend.wwservices.org/api';

const api = axios.create({
  baseURL: API_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Add token to requests if available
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

// Auth API
export const authAPI = {
  register: (data) => api.post('/auth/register', data),
  login: (data) => api.post('/auth/login', data),
  getCurrentUser: () => api.get('/auth/me'),
};

// User API
export const userAPI = {
  getProfile: (username) => api.get(`/users/profile/${username}`),
  updateProfile: (data) => api.put('/users/profile', data),
  followUser: (userId) => api.post(`/users/follow/${userId}`),
  unfollowUser: (userId) => api.delete(`/users/follow/${userId}`),
  getFollowers: (userId) => api.get(`/users/${userId}/followers`),
  getFollowing: (userId) => api.get(`/users/${userId}/following`),
  searchUsers: (query) => api.get('/users/search', { params: { query } }),
  changePassword: (data) => api.put('/users/password', data),
  updateSettings: (settings) => api.put('/users/settings', settings),
  getSettings: () => api.get('/users/settings'),
  getUserSettings: (userId) => api.get(`/users/${userId}/settings`),
};

// Story API
export const storyAPI = {
  createStory: (data) => api.post('/stories', data),
  updateStory: (id, data) => api.put(`/stories/${id}`, data),
  deleteStory: (id) => api.delete(`/stories/${id}`),
  getStory: (id) => api.get(`/stories/${id}`),
  getPublicStories: (params) => api.get('/stories/public', { params }),
  getStoriesByAuthor: (authorId, params) => api.get(`/stories/author/${authorId}`, { params }),
  searchStories: (params) => api.get('/stories/search', { params }),
};

// Chapter API
export const chapterAPI = {
  createChapter: (storyId, data) => api.post(`/chapters/story/${storyId}`, data),
  updateChapter: (id, data) => api.put(`/chapters/${id}`, data),
  deleteChapter: (id) => api.delete(`/chapters/${id}`),
  getChapter: (id) => api.get(`/chapters/${id}`),
  getChaptersByStory: (storyId) => api.get(`/chapters/story/${storyId}`),
};

// Comment API
export const commentAPI = {
  createComment: (chapterId, data) => api.post(`/comments/chapter/${chapterId}`, data),
  updateComment: (id, data) => api.put(`/comments/${id}`, data),
  deleteComment: (id) => api.delete(`/comments/${id}`),
  getCommentsByChapter: (chapterId, params) => api.get(`/comments/chapter/${chapterId}`, { params }),
};

// Rating API
export const ratingAPI = {
  // Chapter ratings
  rateChapter: (chapterId, rating) => api.post(`/ratings/chapter/${chapterId}`, { rating }),
  getChapterRatings: (chapterId, page = 0, size = 10) => api.get(`/ratings/chapter/${chapterId}`, { params: { page, size } }),
  getMyRating: (chapterId) => api.get(`/ratings/chapter/${chapterId}/my`),
  getAverageRating: (chapterId) => api.get(`/ratings/chapter/${chapterId}/average`),
  
  // Story ratings
  rateStory: (storyId, rating) => api.post(`/ratings/story/${storyId}`, { rating }),
  getStoryRatings: (storyId, page = 0, size = 10) => api.get(`/ratings/story/${storyId}`, { params: { page, size } }),
  getMyStoryRating: (storyId) => api.get(`/ratings/story/${storyId}/my`),
  getStoryAverageRating: (storyId) => api.get(`/ratings/story/${storyId}/average`),
};

// Library API
export const libraryAPI = {
  getMyLibrary: () => api.get('/library'),
  addToLibrary: (storyId, status) => api.post(`/library/${storyId}`, { status }),
  updateLibraryItem: (storyId, status) => api.put(`/library/${storyId}`, { status }),
  removeFromLibrary: (storyId) => api.delete(`/library/${storyId}`),
  checkInLibrary: (storyId) => api.get(`/library/${storyId}/check`),
};

// Notification API
export const notificationAPI = {
  getMyNotifications: (params) => api.get('/notifications', { params }),
  getUnreadNotifications: () => api.get('/notifications/unread'),
  getUnreadCount: () => api.get('/notifications/unread/count'),
  markAsRead: (id) => api.put(`/notifications/${id}/read`),
  markAllAsRead: () => api.put('/notifications/read-all'),
  deleteNotification: (id) => api.delete(`/notifications/${id}`),
};

// Admin API
export const adminAPI = {
  banUser: (userId) => api.put(`/admin/users/${userId}/ban`),
  unbanUser: (userId) => api.put(`/admin/users/${userId}/unban`),
  deleteUser: (userId) => api.delete(`/admin/users/${userId}`),
  updateUser: (userId, data) => api.put(`/admin/users/${userId}`, data),
  resetUserPassword: (userId, newPassword) => api.put(`/admin/users/${userId}/reset-password`, { newPassword }),
  getAllUsers: (search = '') => api.get(`/admin/users?search=${search}`),
  getAllStories: (search = '') => api.get(`/admin/stories?search=${search}`),
  deleteStory: (storyId) => api.delete(`/admin/stories/${storyId}`),
  updateStoryVisibility: (storyId, visibility) => api.put(`/admin/stories/${storyId}/visibility`, { visibility }),
  createAnnouncement: (data) => api.post('/admin/announcements', data),
  getAnnouncements: () => api.get('/admin/announcements'),
  deleteAnnouncement: (id) => api.delete(`/admin/announcements/${id}`),
  getStatistics: () => api.get('/admin/stats'),
};

// Announcement API (public)
export const announcementAPI = {
  getActiveAnnouncements: () => api.get('/announcements/active'),
};

// File Upload API
export const fileAPI = {
  uploadFile: (file, type = 'general') => {
    const formData = new FormData();
    formData.append('file', file);
    formData.append('type', type);
    
    return api.post('/files/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
  },
  getFileUrl: (type, fileName) => `${API_URL}/files/${type}/${fileName}`,
  deleteFile: (type, fileName) => api.delete(`/files/${type}/${fileName}`),
};

export default api;
