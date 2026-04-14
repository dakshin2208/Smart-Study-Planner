import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8088/api',
  headers: {
    'Content-Type': 'application/json',
  },
});

// For simplicity, we assume the study plan ID is 1 for now, or passed from props
export const getStudyPlanDetail = async (studyPlanId: number) => {
  const response = await api.get(`/study-plans/${studyPlanId}`);
  return response.data;
};

export const generateAIPlan = async (studyPlanId: number) => {
  const response = await api.post(`/study-plans/${studyPlanId}/generate-ai-plan`);
  return response.data;
};

export const getLatestPlan = async (studyPlanId: number) => {
  const response = await api.get(`/study-plans/${studyPlanId}/latest-plan`);
  return response.data;
};

export const getProgress = async (studyPlanId: number) => {
  const response = await api.get(`/study-plans/${studyPlanId}/progress`);
  return response.data;
};

export const getCountdown = async (studyPlanId: number) => {
  const response = await api.get(`/study-plans/${studyPlanId}/countdown`);
  return response.data;
};

// New endpoints for the Wizard
export const suggestSubject = async (subjectName: string) => {
  const response = await api.get(`/ai-planner/suggest`, {
    params: { subjectName }
  });
  return response.data;
};

export const addSubject = async (subjectData: any) => {
  const response = await api.post(`/subjects`, subjectData);
  return response.data;
};

export const markChapterComplete = async (chapterId: number) => {
  const response = await api.put(`/study-plans/chapters/${chapterId}/complete`);
  return response.data;
};

// Interview Preparation endpoints
export const getInterviewTopics = async (subjectType: string) => {
  const response = await api.get(`/topics/${subjectType}`);
  return response.data;
};

export const toggleTopicProgress = async (topicId: number) => {
  const response = await api.post(`/topics/progress/toggle`, { userId: 1, topicId });
  return response.data;
};

export const getInterviewProgressSummary = async (subjectType: string) => {
  const response = await api.get(`/topics/progress/${subjectType}`);
  return response.data;
};

export const generateInterviewAIPlan = async (subject: string) => {
  const response = await api.post(`/plan/generate`, { subject });
  return response.data;
};

// Manual Task endpoints
export const getManualTasks = async (userId: number) => {
  const response = await api.get(`/manual-tasks/${userId}`);
  return response.data;
};

export const createManualTask = async (task: any) => {
  const response = await api.post(`/manual-tasks`, task);
  return response.data;
};

export const toggleManualTask = async (taskId: number) => {
  const response = await api.post(`/manual-tasks/${taskId}/toggle`);
  return response.data;
};

export const deleteManualTask = async (taskId: number) => {
  const response = await api.delete(`/manual-tasks/${taskId}`);
  return response.data;
};

export const reOptimizePlan = async (studyPlanId: number) => {
  const response = await api.post(`/study-plans/${studyPlanId}/generate-ai-plan`);
  return response.data;
};

export default api;
