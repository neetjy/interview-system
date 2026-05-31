<!-- src/views/ResumeUpload.vue -->
<template>
  <div class="resume-upload">
    <div class="container">
      <h1 class="title">📄 简历上传与分析</h1>
      <p class="desc">请上传您的PDF简历，AI将自动分析并评判是否通过（需≥70分）</p>

      <div v-if="!result" class="upload-area">
        <a-upload-dragger
          accept=".pdf"
          :before-upload="handleUpload"
          :show-upload-list="false"
          :disabled="loading"
        >
          <p class="ant-upload-drag-icon">
            <inbox-outlined style="font-size: 48px" />
          </p>
          <p class="ant-upload-text">点击或拖拽PDF文件到此区域上传</p>
          <p class="ant-upload-hint">支持单个PDF文件，最大10MB</p>
        </a-upload-dragger>
      </div>

      <div v-else class="result-area">
        <a-card title="简历分析结果">
          <div class="candidate-info">
            <h2>{{ result.candidateName }}</h2>
            <p><strong>邮箱：</strong>{{ result.email }}</p>
            <p><strong>电话：</strong>{{ result.phone }}</p>
          </div>

          <a-divider />

          <div class="score-section">
            <h3>综合评分</h3>
            <a-progress 
              :percent="result.overallScore" 
              :status="result.overallScore >= 70 ? 'success' : 'exception'"
            />
            <p v-if="result.overallScore >= 70" class="pass-tip">
              ✅ 恭喜！简历评分达到要求，可以进入下一环节
            </p>
            <p v-else class="fail-tip">
              ❌ 抱歉，简历评分未达到70分要求，建议优化后重新上传
            </p>
          </div>

          <a-divider />

          <div class="detail-section">
            <h3>教育背景</h3>
            <p>{{ result.education }}</p>

            <h3>工作经验</h3>
            <p>{{ result.experience }}</p>

            <h3>技能清单</h3>
            <p>{{ result.skills }}</p>

            <h3>AI分析</h3>
            <p>{{ result.aiAnalysis }}</p>

            <h3>改进建议</h3>
            <p>{{ result.suggestions }}</p>
          </div>

          <a-button
            v-if="result.overallScore >= 70"
            type="primary"
            size="large"
            block
            @click="$router.push('/code-test')"
            style="margin-top: 20px"
          >
            下一步：代码笔试
          </a-button>

          <a-button
            v-else
            size="large"
            block
            @click="resetUpload"
            style="margin-top: 20px"
          >
            重新上传
          </a-button>
        </a-card>
      </div>

      <div v-if="loading" class="loading-tip">
        <a-spin tip="AI正在分析简历，请稍候..." />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { message } from 'ant-design-vue';
import { InboxOutlined } from '@ant-design/icons-vue';
import { resumeAPI } from '../api';
import { useInterviewStore } from '../stores/interview';

const router = useRouter();
const store = useInterviewStore();

const loading = ref(false);
const result = ref(null);

const handleUpload = async (file) => {
  loading.value = true;
  
  try {
    const response = await resumeAPI.upload(file);
    
    if (response.code === 200) {
      result.value = response.data;
      
      // 判断是否通过（≥70分）
      const passed = response.data.overallScore >= 70;
      store.setResumeResult(passed, response.data.overallScore, response.data);
      
      if (passed) {
        message.success('简历分析成功！评分达标，可以进入下一环节');
      } else {
        message.warning(`简历评分为${response.data.overallScore}分，未达到70分要求`);
      }
    } else {
      message.error(response.message || '分析失败');
    }
  } catch (error) {
    message.error('上传失败，请重试');
    console.error(error);
  } finally {
    loading.value = false;
  }
  
  return false; // 阻止自动上传
};

const resetUpload = () => {
  result.value = null;
};
</script>

<style scoped>
.resume-upload {
  min-height: 100vh;
  padding: 40px 20px;
  background: #f0f2f5;
}

.container {
  max-width: 900px;
  margin: 0 auto;
}

.title {
  font-size: 32px;
  color: #262626;
  margin-bottom: 10px;
}

.desc {
  font-size: 16px;
  color: #8c8c8c;
  margin-bottom: 30px;
}

.upload-area {
  background: white;
  padding: 40px;
  border-radius: 8px;
}

.result-area {
  margin-top: 20px;
}

.candidate-info h2 {
  color: #1890ff;
  margin-bottom: 10px;
}

.candidate-info p {
  margin: 5px 0;
  color: #595959;
}

.score-section {
  margin: 20px 0;
}

.pass-tip {
  color: #52c41a;
  font-weight: bold;
  margin-top: 10px;
}

.fail-tip {
  color: #ff4d4f;
  font-weight: bold;
  margin-top: 10px;
}

.detail-section h3 {
  color: #262626;
  margin: 15px 0 5px 0;
  font-size: 16px;
}

.detail-section p {
  color: #595959;
  line-height: 1.6;
  margin: 5px 0;
}

.loading-tip {
  text-align: center;
  margin-top: 20px;
}
</style>
