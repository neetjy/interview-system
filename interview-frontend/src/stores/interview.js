// src/stores/interview.js
import { defineStore } from 'pinia';
import { ref, computed } from 'vue';

export const useInterviewStore = defineStore('interview', () => {
  // State
  const resumePassed = ref(false);
  const resumeScore = ref(0);
  const codeScore = ref(0);
  const interviewScore = ref(0);
  const sessionId = ref(null);
  const candidateName = ref('');
  const resumeData = ref(null);

  // Getters - 综合评分（笔试30% + 面试70%）
  const totalScore = computed(() => {
    return Math.round(codeScore.value * 0.3 + interviewScore.value * 0.7 * 10) / 10;
  });

  // Actions
  function setResumeResult(passed, score, data) {
    resumePassed.value = passed;
    resumeScore.value = score;
    if (data) {
      resumeData.value = data;
      candidateName.value = data.candidateName || '';
    }
  }

  function setCodeScore(score) {
    codeScore.value = score;
  }

  function setInterviewScore(score) {
    interviewScore.value = score;
  }

  function setSessionId(id) {
    sessionId.value = id;
  }

  function setCandidateName(name) {
    candidateName.value = name;
  }

  function reset() {
    resumePassed.value = false;
    resumeScore.value = 0;
    codeScore.value = 0;
    interviewScore.value = 0;
    sessionId.value = null;
    candidateName.value = '';
    resumeData.value = null;
  }

  return {
    resumePassed,
    resumeScore,
    codeScore,
    interviewScore,
    sessionId,
    candidateName,
    resumeData,
    totalScore,
    setResumeResult,
    setCodeScore,
    setInterviewScore,
    setSessionId,
    setCandidateName,
    reset,
  };
});
