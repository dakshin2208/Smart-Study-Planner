import api from './api';

export const studyPlanService = {
  createStudyPlan: async (data) => {
    const response = await api.post('/study-plans', data);
    return response.data;
  },

  getStudyPlan: async (id) => {
    const response = await api.get(`/study-plans/${id}`);
    return response.data;
  },

  getDashboard: async (id, date) => {
    const params = date ? { date } : {};
    const response = await api.get(`/study-plans/${id}/dashboard`, { params });
    return response.data;
  },

  getProgress: async (id) => {
    const response = await api.get(`/study-plans/${id}/progress`);
    return response.data;
  },

  markChapterComplete: async (chapterId) => {
    await api.put(`/study-plans/chapters/${chapterId}/complete`);
  },
};

