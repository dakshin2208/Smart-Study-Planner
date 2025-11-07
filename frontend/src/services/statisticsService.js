import api from './api';

export const statisticsService = {
  getStatistics: async (planId) => {
    const response = await api.get(`/statistics/${planId}`);
    return response.data;
  },

  getDailyStatistics: async (planId) => {
    const response = await api.get(`/statistics/${planId}/daily`);
    return response.data;
  },

  getWeeklyStatistics: async (planId) => {
    const response = await api.get(`/statistics/${planId}/weekly`);
    return response.data;
  },

  getMonthlyStatistics: async (planId) => {
    const response = await api.get(`/statistics/${planId}/monthly`);
    return response.data;
  },
};

