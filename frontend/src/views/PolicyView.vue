<template>
  <div>
    <h1 class="page-title">政策问答</h1>
    <p class="page-subtitle">四川高考招生政策智能问答（检索知识库）</p>

    <div class="app-card">
      <div style="display: flex; gap: 10px">
        <input v-model="question" class="apple-input" placeholder="例如：平行志愿投档规则是什么？" @keyup.enter="ask" />
        <button class="apple-btn" style="flex-shrink: 0" @click="ask" :disabled="loading || !question">
          {{ loading ? '查询中...' : '提问' }}
        </button>
      </div>
      <div class="qa-tips">
        常见问题：
        <a v-for="q in hotQuestions" :key="q" href="#" @click.prevent="question = q; ask()" class="hot-q">{{ q }}</a>
      </div>
    </div>

    <div v-if="answer" class="app-card">
      <div style="font-weight: 700; font-size: 15px; margin-bottom: 12px">回答</div>
      <div class="answer-text">{{ answer }}</div>
      <div v-if="sources.length" class="answer-sources">
        参考来源：{{ sources.join('、') }}
      </div>
      <div v-if="degraded" class="answer-degraded">
        ⚠ 当前为检索模式（未配置大模型 API），仅返回知识库原文片段
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import axios from 'axios'

const question = ref('')
const answer = ref('')
const sources = ref([])
const degraded = ref(false)
const loading = ref(false)

const hotQuestions = [
  '志愿填报时间是什么时候？',
  '平行志愿投档规则？',
  '不服从专业调剂会怎么样？',
  '有哪些高考加分政策？',
]

async function ask() {
  if (!question.value || loading.value) return
  loading.value = true
  answer.value = ''
  try {
    const resp = await axios.post('http://localhost:5051/api/v1/policy-qa', { question: question.value }, { timeout: 15000 })
    answer.value = resp.data.answer
    sources.value = resp.data.sources || []
    degraded.value = !!resp.data.degraded
  } catch (e) {
    answer.value = '政策问答服务暂不可用，请稍后重试。'
    sources.value = []
  } finally { loading.value = false }
}
</script>

<style scoped>
.qa-tips { margin-top: 12px; font-size: 12px; color: var(--text-secondary); }
.hot-q { color: var(--accent); margin-right: 12px; text-decoration: none; }
.answer-text { font-size: 14px; line-height: 1.8; white-space: pre-wrap; }
.answer-sources { margin-top: 12px; font-size: 12px; color: var(--text-secondary); }
.answer-degraded { margin-top: 8px; font-size: 12px; color: var(--warning); }
</style>
