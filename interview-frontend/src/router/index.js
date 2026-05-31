// src/router/index.js
import { createRouter, createWebHistory } from 'vue-router';
import Home from '../views/Home.vue';
import ResumeUpload from '../views/ResumeUpload.vue';
import CodeTest from '../views/CodeTest.vue';
import AIInterview from '../views/AIInterview.vue';
import Report from '../views/Report.vue';

const routes = [
  { path: '/', name: 'Home', component: Home },
  { path: '/resume', name: 'ResumeUpload', component: ResumeUpload },
  { path: '/code-test', name: 'CodeTest', component: CodeTest },
  { path: '/interview', name: 'AIInterview', component: AIInterview },
  { path: '/report', name: 'Report', component: Report },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

export default router;
