<!-- src/views/Home.vue -->
<template>
  <div class="home">
    <div class="container">
      <h1 class="title">🎯 AI模拟面试系统</h1>
      <p class="subtitle">智能简历筛选 · 代码能力测试 · AI模拟面试</p>

      <div class="steps">
        <a-card class="step-card" hoverable @click="$router.push('/resume')">
          <div class="step-content">
            <file-pdf-outlined class="step-icon" style="color: #1890ff" />
            <div class="step-info">
              <h2>1. 简历上传</h2>
              <p>上传PDF简历，AI自动分析并评判是否通过</p>
            </div>
          </div>
        </a-card>

        <a-card class="step-card" hoverable @click="$router.push('/code-test')">
          <div class="step-content">
            <code-outlined class="step-icon" style="color: #52c41a" />
            <div class="step-info">
              <h2>2. 代码笔试</h2>
              <p>在线编程，AI评测代码质量（占30%）</p>
            </div>
          </div>
        </a-card>

        <a-card class="step-card" hoverable @click="$router.push('/interview')">
          <div class="step-content">
            <robot-outlined class="step-icon" style="color: #722ed1" />
            <div class="step-info">
              <h2>3. AI面试</h2>
              <p>聊天式面试，智能评估综合能力（占70%）</p>
            </div>
          </div>
        </a-card>
      </div>

      <div class="action">
        <a-button type="primary" size="large" @click="$router.push('/resume')">
          开始面试流程
        </a-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { FilePdfOutlined, CodeOutlined, RobotOutlined } from '@ant-design/icons-vue';
</script>

<style scoped>
.home {
  min-height: 100vh;
  padding: 60px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.container {
  max-width: 1000px;
  margin: 0 auto;
}

.title {
  text-align: center;
  color: white;
  font-size: 48px;
  margin-bottom: 10px;
  text-shadow: 2px 2px 4px rgba(0,0,0,0.1);
}

.subtitle {
  text-align: center;
  color: rgba(255,255,255,0.9);
  font-size: 20px;
  margin-bottom: 50px;
}

.steps {
  display: flex;
  flex-direction: column;
  gap: 20px;
  margin-bottom: 40px;
}

.step-card {
  cursor: pointer;
  transition: transform 0.3s;
}

.step-card:hover {
  transform: translateY(-5px);
}

.step-content {
  display: flex;
  align-items: center;
  gap: 20px;
}

.step-icon {
  font-size: 48px;
}

.step-info h2 {
  margin-bottom: 5px;
  color: #262626;
}

.step-info p {
  color: #8c8c8c;
  margin: 0;
}

.action {
  text-align: center;
}

.action :deep(.ant-btn) {
  padding: 0 40px;
  height: 50px;
  font-size: 18px;
}
</style>
