// src/api/index.js
import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080',
  timeout: 600000,
});

// 请求拦截器
api.interceptors.request.use(
  config => {
    console.log('请求:', config.method.toUpperCase(), config.url);
    return config;
  },
  error => {
    return Promise.reject(error);
  }
);

// 响应拦截器
api.interceptors.response.use(
  response => {
    return response.data;
  },
  error => {
    console.error('请求错误:', error.message);
    return Promise.reject(error);
  }
);

// 简历API
export const resumeAPI = {
  upload(file) {
    const formData = new FormData();
    formData.append('resumes', file);
    return api.post('/resume/uploadAndAnalyzeResume', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },
};

// 算法题API
export const questionAPI = {
  generate() {
    return api.post('/question/generate');
  },
  getLatest() {
    return api.get('/question/latest');
  },
  submit(data) {
    return api.post('/question/submit', data);
  },
  // 【新增】获取分页题库列表
  getAllQuestion: (params) => {
    // params 包含 pageNum, pageSize 等
    return api.get('/question/getAllQuestion', { params })
  },
   // 【建议新增】根据 ID 获取单个题目详情（用于从列表点击进入详情）
   getQuestionById: (id) => {
    return api.get(`/question/${id}`) 
  },
  // 随机拿取一道题
  getRandomQuestion(){
    return api.get(`/question/getRandomQuestion`) 
  },
  
};

// 面试API
export const interviewAPI = {
  start(data) {
    return api.post('/interview/start', data);
  },
  send(data) {
    return api.post('/interview/send', data);
  },
  getStatus(sessionId) {
    return api.get(`/interview/status/${sessionId}`);
  },
};

export default api;
