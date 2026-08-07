<template>
  <div>
    <h1 class="page-title">冲稳保推荐</h1>
    <p class="page-subtitle">按四川新高考规则（3+1+2 选科 · 院校专业组 · 位次法）生成志愿方案</p>

    <div class="app-card">
      <div class="form-grid">
        <div>
          <label class="field-label">高考分数</label>
          <input v-model.number="form.score" type="number" class="apple-input" placeholder="如 600" />
        </div>
        <div>
          <label class="field-label">首选科目</label>
          <select v-model="form.subjectType" class="apple-input">
            <option value="物理">物理</option>
            <option value="历史">历史</option>
          </select>
        </div>
        <div>
          <label class="field-label">再选科目（4选2）</label>
          <div class="elective-group">
            <label v-for="s in electives" :key="s" class="elective-chip" :class="{ active: form.electives.includes(s) }">
              <input type="checkbox" :value="s" v-model="form.electives" style="display:none" />
              {{ s }}
            </label>
          </div>
        </div>
        <div>
          <label class="field-label">位次（选填，不填按一分一段推算）</label>
          <input v-model.number="form.rank" type="number" class="apple-input" placeholder="如 30000" />
        </div>
      </div>
      <div style="margin-top: 16px">
        <button class="apple-btn" @click="recommend" :disabled="loading">
          {{ loading ? '生成中...' : '生成推荐方案' }}
        </button>
      </div>
      <div v-if="error" class="error-msg">{{ error }}</div>
    </div>

    <template v-if="result">
      <div class="app-card">
        <div class="result-head">
          <div>
            <div class="result-score">{{ result.userScore }} 分</div>
            <div class="result-meta">估算位次约 {{ result.userRank || '—' }} · {{ form.subjectType }}类</div>
          </div>
          <div class="result-tip">冲稳保规则：按位次差判定 · 总志愿上限 45</div>
        </div>

        <RecommendSection title="冲" color="#c45500" :items="result.chong" empty="暂无冲刺院校（可适当扩大地域/专业范围）" />
        <RecommendSection title="稳" color="#248a3d" :items="result.wen" empty="暂无稳妥院校" />
        <RecommendSection title="保" color="#0071e3" :items="result.bao" empty="暂无保底院校" />
      </div>
    </template>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { getRecommendations } from '../api/modules'
import RecommendSection from '../components/RecommendSection.vue'

const electives = ['化学', '生物', '政治', '地理']
const form = reactive({ score: 600, subjectType: '物理', electives: ['化学'], rank: null })
const result = ref(null)
const loading = ref(false)
const error = ref('')

async function recommend() {
  if (!form.score) { error.value = '请输入分数'; return }
  loading.value = true; error.value = ''
  try {
    const payload = {
      province: '四川',
      subjectType: form.subjectType,
      electives: form.electives,
      score: form.score,
      rank: form.rank || undefined,
    }
    const resp = await getRecommendations(payload)
    result.value = resp.data
  } catch (e) {
    error.value = e.message
  } finally { loading.value = false }
}
</script>

<style scoped>
.form-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(160px, 1fr)); gap: 14px; }
.field-label { display: block; font-size: 13px; color: var(--text-secondary); margin-bottom: 6px; }
.elective-group { display: flex; gap: 6px; flex-wrap: wrap; }
.elective-chip {
  padding: 6px 12px; border-radius: 980px; border: 1px solid var(--separator);
  font-size: 13px; cursor: pointer; color: var(--text-secondary); transition: all .2s;
}
.elective-chip.active { background: var(--accent); color: #fff; border-color: var(--accent); }
.error-msg { color: var(--danger); font-size: 13px; margin-top: 10px; }
.result-head { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 20px; }
.result-score { font-size: 28px; font-weight: 700; }
.result-meta { color: var(--text-secondary); font-size: 13px; margin-top: 4px; }
.result-tip { font-size: 12px; color: var(--text-tertiary); text-align: right; max-width: 260px; }
</style>
