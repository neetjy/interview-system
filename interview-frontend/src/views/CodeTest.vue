<!-- src/views/CodeTest.vue -->
<template>
  <div class="code-test">
    <div class="container">
      <h1 class="title">💻 代码能力测试</h1>

      <div v-if="!question" class="loading">
        <a-spin tip="加载题目中..." />
      </div>

      <template v-else>
        <a-card :title="question.title" class="question-card">
          <div class="question-meta">
            <a-tag :color="getDifficultyColor(question.difficulty)">
              {{ question.difficulty }}
            </a-tag>
            <a-tag color="blue">{{ question.category }}</a-tag>
          </div>
          
          <div class="question-desc">{{ question.description }}</div>
          
          <div class="test-cases">
            <h4>测试用例</h4>
            <pre>{{ formatTestCases(question.testCases) }}</pre>
          </div>
        </a-card>

        <a-card class="editor-card">
          <div class="editor-header">
            <a-select v-model="language" style="width: 120px">
              <a-select-option value="java">Java</a-select-option>
              <a-select-option value="python">Python</a-select-option>
            </a-select>
          </div>
          
          <div ref="editorRef" class="monaco-editor"></div>

          <a-button
            type="primary"
            size="large"
            block
            @click="handleSubmit"
            :loading="loading"
            style="margin-top: 20px"
          >
            提交代码
          </a-button>
        </a-card>

        <a-card v-if="result" title="评测结果" class="result-card">
          <a-descriptions bordered :column="2">
            <a-descriptions-item label="是否通过">
              <a-tag :color="result.passed ? 'success' : 'error'">
                {{ result.passed ? '✅ 通过' : '❌ 未通过' }}
              </a-tag>
            </a-descriptions-item>
            <a-descriptions-item label="得分">
              <strong style="color: #1890ff; font-size: 18px">{{ result.score }}</strong>
            </a-descriptions-item>
            <a-descriptions-item label="测试用例">
              {{ result.testCasePassed }} / {{ result.testCaseTotal }}
            </a-descriptions-item>
          </a-descriptions>

          <div class="result-section">
            <h4>执行结果</h4>
            <pre class="result-pre">{{ result.executionResult }}</pre>
          </div>

          <div class="result-section">
            <h4>AI评价</h4>
            <p>{{ result.aiFeedback }}</p>
          </div>

          <div class="result-section">
            <h4>优化建议</h4>
            <p>{{ result.optimizationSuggestions }}</p>
          </div>

          <div class="result-section">
            <h4>参考答案</h4>
            <pre class="result-pre">{{ result.referenceAnswer }}</pre>
          </div>

          <a-button
            type="primary"
            size="large"
            block
            @click="$router.push('/interview')"
            style="margin-top: 20px"
          >
            下一步：AI面试
          </a-button>
        </a-card>
      </template>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue';
import { useRouter } from 'vue-router';
import { message } from 'ant-design-vue';
import * as monaco from 'monaco-editor';
import { questionAPI } from '../api';
import { useInterviewStore } from '../stores/interview';

const router = useRouter();
const store = useInterviewStore();

const question = ref(null);
const language = ref('java');
const loading = ref(false);
const result = ref(null);
const editorRef = ref(null);
let editor = null;

onMounted(async () => {
  await loadQuestion();
  initEditor();
});

onBeforeUnmount(() => {
  if (editor) {
    editor.dispose();
  }
});

const loadQuestion = async () => {
  try {
    const response = await questionAPI.getRandomQuestion();
    if (response.code === 200) {
      question.value = response.data;
    }
  } catch (error) {
    message.error('加载题目失败');
  }
};

const initEditor = () => {
  if (!editorRef.value) return;
  
  editor = monaco.editor.create(editorRef.value, {
    value: getDefaultCode(language.value),
    language: language.value,
    theme: 'vs-dark',
    minimap: { enabled: false },
    fontSize: 14,
    lineNumbers: 'on',
    automaticLayout: true,
  });
};

const getDefaultCode = (lang) => {
  if (lang === 'java') {
    return `public class Solution {
    public static void main(String[] args) {
        // 在这里编写你的代码
        
    }
}`;
  } else {
    return `# 在这里编写你的代码\n`;
  }
};

const handleSubmit = async () => {
  if (!question.value) return;
  
  const code = editor.getValue();
  if (!code.trim()) {
    message.warning('请先编写代码');
    return;
  }
  
  loading.value = true;
  
  try {
    const response = await questionAPI.submit({
      questionId: question.value.questionId,
      code: code,
      language: language.value,
    });
    
    if (response.code === 200) {
      result.value = response.data;
      store.setCodeScore(response.data.score || 0);
      message.success('代码提交成功！');
    }
  } catch (error) {
    message.error('提交失败，请重试');
  } finally {
    loading.value = false;
  }
};

const getDifficultyColor = (difficulty) => {
  const colors = {
    easy: 'green',
    medium: 'orange',
    hard: 'red',
  };
  return colors[difficulty] || 'default';
};

const formatTestCases = (testCases) => {
  try {
    return JSON.stringify(JSON.parse(testCases || '[]'), null, 2);
  } catch {
    return testCases;
  }
};
</script>

<style scoped>
.code-test {
  min-height: 100vh;
  padding: 30px 20px;
  background: #f0f2f5;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
}

.title {
  font-size: 32px;
  color: #262626;
  margin-bottom: 20px;
}

.loading {
  text-align: center;
  padding: 60px;
  background: white;
  border-radius: 8px;
}

.question-card {
  margin-bottom: 20px;
}

.question-meta {
  margin-bottom: 15px;
}

.question-desc {
  line-height: 1.8;
  color: #595959;
  margin-bottom: 20px;
  white-space: pre-wrap;
}

.test-cases {
  background: #f5f5f5;
  padding: 15px;
  border-radius: 4px;
}

.test-cases h4 {
  margin-bottom: 10px;
  color: #262626;
}

.test-cases pre {
  margin: 0;
  color: #595959;
}

.editor-card {
  margin-bottom: 20px;
}

.editor-header {
  margin-bottom: 15px;
}

.monaco-editor {
  height: 400px;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
}

.result-card {
  margin-top: 20px;
}

.result-section {
  margin-top: 20px;
}

.result-section h4 {
  color: #262626;
  margin-bottom: 10px;
}

.result-section p {
  color: #595959;
  line-height: 1.6;
}

.result-pre {
  background: #f5f5f5;
  padding: 15px;
  border-radius: 4px;
  overflow-x: auto;
  color: #595959;
}
</style>
