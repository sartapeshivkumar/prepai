import api from './api';

export const authService = {
  async register(payload) {
    const { data } = await api.post('/auth/register', payload);
    return data;
  },
  async login(payload) {
    const { data } = await api.post('/auth/login', payload);
    return data;
  },
  async forgotPassword(email) {
    const { data } = await api.post('/auth/forgot-password', { email });
    return data;
  },
  async resetPassword(token, newPassword) {
    const { data } = await api.post('/auth/reset-password', { token, newPassword });
    return data;
  },
  async getHealth() {
    const { data } = await api.get('/health');
    return data;
  },
};

export const profileService = {
  async getProfile() {
    const { data } = await api.get('/profile');
    return data;
  },
  async updateProfile(payload) {
    const { data } = await api.put('/profile', payload);
    return data;
  },
  async getJobRoles() {
    const { data } = await api.get('/job-roles');
    return data;
  },
};

export const interviewService = {
  async listSessions() {
    const { data } = await api.get('/interviews');
    return data;
  },
  async getSession(id) {
    const { data } = await api.get(`/interviews/${id}`);
    return data;
  },
  async createSession(payload) {
    const { data } = await api.post('/interviews', payload);
    return data;
  },
  async submitAnswer(sessionId, questionId, payload) {
    const { data } = await api.post(`/interviews/${sessionId}/questions/${questionId}/answer`, payload);
    return data;
  },
  async deleteSession(id) {
    await api.delete(`/interviews/${id}`);
  },
};

export const questionService = {
  async getTechnologies() {
    const { data } = await api.get('/questions/technologies');
    return data;
  },
  async listQuestions(params = {}) {
    const { data } = await api.get('/questions', { params });
    return data;
  },
  async generateQuestions(payload) {
    const { data } = await api.post('/questions/generate', payload);
    return data;
  },
};

export const resumeService = {
  async listResumes() {
    const { data } = await api.get('/resumes');
    return data;
  },
  async analyze({ file, resumeText, targetRole }) {
    const formData = new FormData();
    if (file) formData.append('file', file);
    if (resumeText) formData.append('resumeText', resumeText);
    if (targetRole) formData.append('targetRole', targetRole);
    const { data } = await api.post('/resumes/analyze', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
    return data;
  },
  async compareJd(resumeId, jobDescription) {
    const { data } = await api.post(`/resumes/${resumeId}/compare-jd`, { jobDescription });
    return data;
  },
  async deleteResume(id) {
    await api.delete(`/resumes/${id}`);
  },
};

export const codingService = {
  async listProblems(params = {}) {
    const { data } = await api.get('/coding/problems', { params });
    return data;
  },
  async getProblem(id) {
    const { data } = await api.get(`/coding/problems/${id}`);
    return data;
  },
  async runCode(problemId, payload) {
    const { data } = await api.post(`/coding/problems/${problemId}/run`, payload);
    return data;
  },
  async submitCode(problemId, payload) {
    const { data } = await api.post(`/coding/problems/${problemId}/submit`, payload);
    return data;
  },
  async listSubmissions(problemId) {
    const { data } = await api.get('/coding/submissions', { params: problemId ? { problemId } : {} });
    return data;
  },
};

export const communicationService = {
  async getPrompts() {
    const { data } = await api.get('/communication/prompts');
    return data;
  },
  async evaluate(payload) {
    const { data } = await api.post('/communication/evaluate', payload);
    return data;
  },
};

export const analyticsService = {
  async getAnalytics() {
    const { data } = await api.get('/analytics');
    return data;
  },
};

export const roadmapService = {
  async listRoadmaps() {
    const { data } = await api.get('/roadmaps');
    return data;
  },
  async generateRoadmap(payload) {
    const { data } = await api.post('/roadmaps/generate', payload);
    return data;
  },
  async updateTopic(topicId, payload) {
    const { data } = await api.patch(`/roadmaps/topics/${topicId}`, payload);
    return data;
  },
  async deleteRoadmap(id) {
    await api.delete(`/roadmaps/${id}`);
  },
};

export const adminService = {
  async getStats() {
    const { data } = await api.get('/admin/stats');
    return data;
  },
  async listUsers() {
    const { data } = await api.get('/admin/users');
    return data;
  },
  async updateUser(userId, payload) {
    const { data } = await api.patch(`/admin/users/${userId}`, payload);
    return data;
  },
  async createQuestion(payload) {
    const { data } = await api.post('/admin/questions', payload);
    return data;
  },
  async deleteQuestion(id) {
    await api.delete(`/admin/questions/${id}`);
  },
  async createCodingProblem(payload) {
    const { data } = await api.post('/admin/coding-problems', payload);
    return data;
  },
  async deleteCodingProblem(id) {
    await api.delete(`/admin/coding-problems/${id}`);
  },
};
