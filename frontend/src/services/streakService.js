import api from './api';

export const streakService = {
  getStreak: async (planId, userId) => {
    const response = await api.get(`/streaks/${planId}`, {
      params: { userId },
    });
    return response.data;
  },

  getAllStreaks: async (userId) => {
    const response = await api.get(`/streaks/user/${userId}`);
    return response.data;
  },
};

