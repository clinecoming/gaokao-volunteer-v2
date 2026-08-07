<template>
  <div>
    <h1 class="page-title">冲稳保推荐</h1>
    <p class="page-subtitle">输入分数，系统按历年数据生成志愿梯度方案</p>

    <div class="app-card">
      <div style="display: flex; gap: 12px; flex-wrap: wrap; align-items: flex-end">
        <div>
          <label style="font-size: 13px; color: var(--text-secondary)">高考分数</label>
          <input v-model.number="form.score" type="number" class="apple-input" style="width: 120px" placeholder="如 580" />
        </div>
        <div>
          <label style="font-size: 13px; color: var(--text-secondary)">科类</label>
          <select v-model="form.subjectType" class="apple-input" style="width: 110px">
            <option value="物理">物理</option>
            <option value="历史">历史</option>
          </select>
        </div>
        <button class="apple-btn" @click="recommend" :disabled="loading">{{ loading ? '生成中...' : '生成推荐' }}</button>
      </div>
      <div v-if="error" style="color: var(--danger); font-size: 13px; margin-top: 10px">{{ error }}</div>
    </div>

    <template v-if="result">
      <div class="app-card">
        <div style="font-weight: 600; font-size: 16px; margin-bottom: 4px">
          为你推荐 <span style="color: var(--accent)">{{ result.userScore }}</span> 分的志愿梯度
        </div>
        <div style="font-size: 12px; color: var(--text-tertiary); margin-bottom: 16px">{{ result.strategyDescription }}</div>

        <h3 style="font-size: 14px; color: #c45500; margin-bottom: 8px">冲 · 有机会冲刺</h3>
        <RecommendList :items="result.chong" strategy="冲" />

        <h3 style="font-size: 14px; color: #248a3d; margin: 16px 0 8px">稳 · 较为稳妥</h3>
        <RecommendList :items="result.wen" strategy="稳" />

        <h3 style="font-size: 14px; color: #0071e3; margin: 16px 0 8px">保 · 保底院校</h3>
        <RecommendList :items="result.bao" strategy="保" />
      </div>
    </template>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { getRecommendations } from '../api/modules'
import RecommendList from '../components/RecommendList.vue'

const form = reactive({ score: 580, subjectType: '物理' })
const result = ref(null)
const loading = ref(false)
const error = ref('')

async function recommend() {
  if (!form.score) { error.value = '请输入分数'; return }
  loading.value = true; error.value = ''
  try {
    const resp = await getRecommendations({ province: '四川', subjectType: form.subjectType, score: form.score })
    result.value = resp.data
  } catch (e) {
    error.value = e.message
  } finally { loading.value = false }
}
</script>
