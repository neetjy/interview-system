<!-- src/views/AIInterview.vue -->
<template>
  <div class="ai-interview">
    <div class="container">
      <div class="header">
        <h1>🤖 AI模拟面试</h1>
        <a-tag :color="status === 'ongoing' ? 'green' : 'red'">
          {{ status === 'ongoing' ? '进行中' : '已结束' }}
        </a-tag>
      </div>

      <div class="chat-container">
        <div class="messages" ref="messagesRef">
          <div
            v-for="(msg, index) in messages"
            :key="index"
            :class="['message', msg.sender]"
          >
            <div class="message-content">
              <div class="avatar">
                {{ msg.sender === 'user' ? '👤' : '🤖' }}
              </div>
              <div class="bubble">
                <div class="text">{{ msg.content }}</div>
                <div class="time">{{ formatTime(msg.timestamp) }}</div>
              </div>
            </div>
          </div>
        </div>

        <div class="input-area">
          <a-textarea

            :value="inputValue"
            @input="handleInput"
            placeholder="输入你的回答..."
            :auto-size="{ minRows: 2, maxRows: 4 }"
            :disabled="status === 'completed' || loading"
            @keypress="handleKeyPress"
          />
          <a-button
            type="primary"
            @click="handleSend"
            :loading="loading"
            :disabled="status === 'completed'||!(inputValue.trim())"
          >
            发送
          </a-button>
        </div>
      </div>

      <div v-if="status === 'completed'" class="end-card">
        <a-card>
          <h2>面试已结束！</h2>
          <p>点击下方按钮查看综合评估报告</p>
          <a-button type="primary" size="large" block @click="$router.push('/report')">
            查看综合报告
          </a-button>
        </a-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { message } from 'ant-design-vue';
import { interviewAPI } from '../api';
import { useInterviewStore } from '../stores/interview';

const router = useRouter();
const store = useInterviewStore();

const messages = ref([]);
const inputValue = ref('');
const status = ref('ongoing');
const loading = ref(false);
const messagesRef = ref(null);
const sendbutton = ref(true);

onMounted(() => {
  startInterview();
});

function handleInput(e) {
  console.log('输入事件触发:', e.target.value);  // 看控制台有没有输出
  inputValue.value = e.target.value;
}


const startInterview = async () => {
  try {
    const response = await interviewAPI.start({
      jobPosition: 'Java后端开发',
      difficulty: 'medium',
    });
    
    if (response.code === 200) {
      status.value = 'ongoing';
      store.setSessionId(response.data.sessionId);
      messages.value.push({
        sender: 'ai',
        content: response.data.aiMessage,
        timestamp: new Date(),
      });
      scrollToBottom();
    }
  } catch (error) {
    message.error('启动面试失败');
  }
};

const handleSend = async () => {
  if (!inputValue.value.trim() || !store.sessionId) return;

  const userMessage = {
    sender: 'user',
    content: inputValue.value,
    timestamp: new Date(),
  };
  messages.value.push(userMessage);
  inputValue.value = '';
  loading.value = true;
  scrollToBottom();

  try {
    const response = await interviewAPI.send({
      sessionId: store.sessionId,
      message: userMessage.content,
    });

    if (response.code === 200) {
      messages.value.push({
        sender: 'ai',
        content: response.data.aiMessage,
        timestamp: new Date(),
      });
      
      status.value = response.data.status;

      if (response.data.score) {
        store.setInterviewScore(response.data.score);
      }
      
      scrollToBottom();
    }
  } catch (error) {
    message.error('发送消息失败');
  } finally {
    loading.value = false;
  }
};

const handleKeyPress = (e) => {
  if (e.key === 'Enter' && !e.shiftKey) {
    e.preventDefault();
    handleSend();
  }
};

const scrollToBottom = async () => {
  await nextTick();
  if (messagesRef.value) {
    messagesRef.value.scrollTop = messagesRef.value.scrollHeight;
  }
};

const formatTime = (timestamp) => {
  return new Date(timestamp).toLocaleTimeString('zh-CN', {
    hour: '2-digit',
    minute: '2-digit',
  });
};
</script>

<style scoped>
.ai-interview {
  min-height: 100vh;
  padding: 20px;
  background: #f0f2f5;
}

.container {
  max-width: 900px;
  margin: 0 auto;
  height: calc(100vh - 40px);
  display: flex;
  flex-direction: column;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header h1 {
  font-size: 28px;
  color: #262626;
  margin: 0;
}

.chat-container {
  flex: 1;
  background: white;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}

.message {
  margin-bottom: 20px;
}

.message.user {
  display: flex;
  justify-content: flex-end;
}

.message-content {
  display: flex;
  gap: 10px;
  max-width: 70%;
}

.message.user .message-content {
  flex-direction: row-reverse;
}

.avatar {
  font-size: 32px;
  flex-shrink: 0;
}

.bubble {
  padding: 12px 16px;
  border-radius: 8px;
  background: #f0f2f5;
}

.message.user .bubble {
  background: #e6f7ff;
}

.text {
  color: #262626;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-word;
}

.time {
  font-size: 12px;
  color: #8c8c8c;
  margin-top: 5px;
}

.input-area {
  padding: 20px;
  border-top: 1px solid #f0f0f0;
  display: flex;
  gap: 10px;
}

.input-area :deep(.ant-textarea) {
  flex: 1;
}

.end-card {
  margin-top: 20px;
}

.end-card h2 {
  color: #52c41a;
  margin-bottom: 10px;
}

.end-card p {
  color: #595959;
  margin-bottom: 20px;
}
</style>
