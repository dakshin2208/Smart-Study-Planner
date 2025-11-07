import api from './api';

export const revisionService = {
  scheduleRevision: async (chapterId, userId) => {
    const response = await api.post(`/revisions/schedule/${chapterId}`, null, {
      params: { userId },
    });
    return response.data;
  },

  getPendingRevisions: async (planId) => {
    const response = await api.get(`/revisions/pending/${planId}`);
    return response.data;
  },

  getUpcomingRevisions: async (planId) => {
    const response = await api.get(`/revisions/upcoming/${planId}`);
    return response.data;
  },

  completeRevision: async (revisionId) => {
    await api.put(`/revisions/${revisionId}/complete`);
  },
};

