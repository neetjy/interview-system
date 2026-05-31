<!-- src/views/Report.vue -->
<template>
  <div class="report">
    <div class="container">
      <h1 class="title">🏆 综合评估报告</h1>

      <a-card class="total-score-card">
        <div class="score-display">
          <div class="score-number" :style="{ color: getColor(store.totalScore) }">
            {{ store.totalScore }}
          </div>
          <div class="score-label">综合评分 / 100</div>
          <div class="grade" :style="{ color: getColor(store.totalScore) }">
            等级：{{ getGrade(store.totalScore) }}
          </div>
        </div>
        <div class="candidate-name">
          候选人：<strong>{{ store.candidateName || '未知' }}</strong>
        </div>
      </a-card>

      <a-row :gutter="[20, 20]" class="score-cards">
        <a-col :span="12">
          <a-card title="💻 代码笔试" class="score-card">
            <div class="circular-progress">
              <a-progress
                type="dashboard"
                :percent="store.codeScore"
                :stroke-color="getColor(store.codeScore)"
              />
              <div class="weight">权重：30%</div>
            </div>
          </a-card>
        </a-col>
        <a-col :span="12">
          <a-card title="🤖 AI面试" class="score-card">
            <div class="circular-progress">
              <a-progress
                type="dashboard"
                :percent="store.interviewScore"
                :stroke-color="getColor(store.interviewScore)"
              />
              <div class="weight">权重：70%</div>
            </div>
          </a-card>
        </a-col>
      </a-row>

      <a-card title="评估总结" class="summary-card">
        <div class="summary-content">
          <p>
            <check-circle-outlined style="color: #52c41a" />
            恭喜完成所有面试环节！系统已根据您的表现生成综合评估报告。
          </p>
          
          <p>
            <strong>优势：</strong>根据各项评分，您在
            <span v-if="store.codeScore >= 80">编程能力、</span>
            <span v-if="store.interviewScore >= 80">面试表现、</span>
            方面表现优秀。
          </p>
          
          <p>
            <strong>建议：</strong>
            <span v-if="store.codeScore < 70">加强算法和数据结构练习；</span>
            <span v-if="store.interviewScore < 70">提升沟通表达能力；</span>
            <span v-if="store.codeScore >= 70 && store.interviewScore >= 70">
              继续保持，可以考虑挑战更高难度的岗位！
            </span>
          </p>
        </div>
      </a-card>

      <div class="actions">
        <a-button size="large" @click="$router.push('/')">
          返回首页
        </a-button>
        <a-button type="primary" size="large" @click="handleDownload">
          下载报告（待实现）
        </a-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { CheckCircleOutlined } from '@ant-design/icons-vue';
import { useRouter } from 'vue-router';
import { useInterviewStore } from '../stores/interview';

const router = useRouter();
const store = useInterviewStore();

const getGrade = (score) => {
  if (score >= 90) return 'A+';
  if (score >= 80) return 'A';
  if (score >= 70) return 'B';
  if (score >= 60) return 'C';
  return 'D';
};

const getColor = (score) => {
  if (score >= 90) return '#52c41a';
  if (score >= 80) return '#1890ff';
  if (score >= 70) return '#faad14';
  if (score >= 60) return '#ff7a45';
  return '#ff4d4f';
};

const handleDownload = () => {
  alert('报告下载功能待实现');
};
</script>

<style scoped>
.report {
  min-height: 100vh;
  padding: 40px 20px;
  background: #f0f2f5;
}

.container {
  max-width: 1000px;
  margin: 0 auto;
}

.title {
  text-align: center;
  font-size: 36px;
  color: #262626;
  margin-bottom: 30px;
}

.total-score-card {
  text-align: center;
  margin-bottom: 30px;
  padding: 40px;
}

.score-display {
  margin-bottom: 20px;
}

.score-number {
  font-size: 72px;
  font-weight: bold;
  line-height: 1;
}

.score-label {
  font-size: 18px;
  color: #8c8c8c;
  margin-top: 10px;
}

.grade {
  font-size: 32px;
  font-weight: bold;
  margin-top: 10px;
}

.candidate-name {
  font-size: 18px;
  color: #595959;
}

.score-cards {
  margin-bottom: 30px;
}

.score-card {
  text-align: center;
}

.circular-progress {
  padding: 20px;
}

.weight {
  margin-top: 10px;
  color: #8c8c8c;
  font-size: 14px;
}

.summary-card {
  margin-bottom: 30px;
}

.summary-content {
  line-height: 2;
  color: #595959;
}

.summary-content p {
  margin: 10px 0;
}

.actions {
  text-align: center;
  display: flex;
  justify-content: center;
  gap: 20px;
}
</style>
