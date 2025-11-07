import api from './api';

export const timerService = {
  startTimer: async (dailyScheduleId, durationMinutes = 25) => {
    const response = await api.post('/timer/start', {
      dailyScheduleId,
      durationMinutes,
    });
    return response.data;
  },

  pauseTimer: async (timerId) => {
    const response = await api.put(`/timer/${timerId}/pause`);
    return response.data;
  },

  resumeTimer: async (timerId) => {
    const response = await api.put(`/timer/${timerId}/resume`);
    return response.data;
  },

  completeTimer: async (timerId) => {
    const response = await api.put(`/timer/${timerId}/complete`);
    return response.data;
  },

  getActiveTimer: async (planId) => {
    try {
      const response = await api.get('/timer/active', {
        params: { planId },
      });
      return response.data;
    } catch (error) {
      if (error.response?.status === 404) {
        return null;
      }
      throw error;
    }
  },

  getTimerHistory: async (planId) => {
    const response = await api.get(`/timer/sessions/${planId}`);
    return response.data;
  },
};

