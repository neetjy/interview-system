// src/main.js
import { createApp } from 'vue';
import { createPinia } from 'pinia';
import Antd from 'ant-design-vue';
import App from './App.vue';
import router from './router';
import 'ant-design-vue/dist/reset.css';

const app = createApp(App);
const pinia = createPinia();

app.use(pinia);
app.use(router);
app.use(Antd);

// 开发环境启用 DevTools 调试
if (import.meta.env.MODE === 'development') {
    app.config.devtools = true
    app.config.performance = true  // 开启性能追踪
  }

app.mount('#app');
