import api from './api';

export const countdownService = {
  getCountdown: async (planId) => {
    const response = await api.get(`/study-plans/${planId}/countdown`);
    return response.data;
  },
};

