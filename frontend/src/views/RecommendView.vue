<template>
  <div>
    <h1 class="page-title">冲稳保推荐</h1>
    <p class="page-subtitle">按四川新高考规则（3+1+2 选科 · 院校专业组 · 位次法）生成志愿方案</p>

    <div class="app-card">
      <div class="card-tip">
        <el-icon><InfoFilled /></el-icon>
        按四川 2025 新高考规则推荐：3+1+2 选科 · 院校专业组 · 位次法冲稳保
      </div>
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
            <label v-for="s in electives" :key="s" class="elective-chip"
                   :class="{ active: form.electives.includes(s), disabled: !form.electives.includes(s) && form.electives.length >= 2 }">
              <input type="checkbox" :value="s" v-model="form.electives" style="display:none" @change="onElectiveChange(s, $event)" />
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

    <!-- 未生成时的引导 -->
    <div v-if="!result && !loading" class="guide-card">
      <div class="guide-icon"><el-icon size="48"><TrendCharts /></el-icon></div>
      <div class="guide-title">生成你的冲稳保志愿方案</div>
      <div class="guide-desc">
        输入高考分数、选择首选与再选科目，系统将依据<br/>
        历年录取位次为你推荐「冲、稳、保」三档院校专业组
      </div>
      <div class="guide-hint">
        <span class="hint-item"><span class="dot" style="background:#b95000"></span>冲：位次差 -5% 内</span>
        <span class="hint-item"><span class="dot" style="background:#1e7a3c"></span>稳：位次富余 20% 内</span>
        <span class="hint-item"><span class="dot" style="background:#0058b5"></span>保：位次富余超 20%</span>
      </div>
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
import { ElMessage } from 'element-plus'
import { getRecommendations } from '../api/modules'
import RecommendSection from '../components/RecommendSection.vue'

const electives = ['化学', '生物', '政治', '地理']
const form = reactive({ score: 600, subjectType: '物理', electives: ['化学'], rank: null })
const result = ref(null)
const loading = ref(false)
const error = ref('')

function onElectiveChange(subject, event) {
  // 最多选 2 个再选科目
  if (form.electives.includes(subject) && form.electives.length > 2) {
    form.electives = form.electives.filter(s => s !== subject)
    ElMessage.warning('再选科目最多选 2 个（3+1+2 模式）')
  }
}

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
.elective-chip.disabled { opacity: 0.4; cursor: not-allowed; }
.error-msg { color: var(--danger); font-size: 13px; margin-top: 10px; }
.card-tip {
  display: flex; align-items: center; gap: 8px;
  font-size: 13px; color: var(--text-secondary);
  background: var(--bg-subtle); border-radius: 10px;
  padding: 10px 14px; margin-bottom: 16px;
}
.guide-card {
  text-align: center; padding: 48px 30px;
  background: rgba(255,255,255,0.72);
  backdrop-filter: saturate(180%) blur(20px);
  border-radius: 20px;
  border: 1px solid rgba(255,255,255,0.6);
  box-shadow: var(--shadow-sm);
}
.guide-icon { color: var(--accent); opacity: 0.7; }
.guide-title { font-size: 20px; font-weight: 700; margin: 14px 0 8px; }
.guide-desc { font-size: 13px; color: var(--text-secondary); line-height: 1.8; margin-bottom: 20px; }
.guide-hint { display: flex; justify-content: center; gap: 24px; flex-wrap: wrap; }
.hint-item { display: flex; align-items: center; gap: 6px; font-size: 12px; color: var(--text-secondary); }
.dot { width: 8px; height: 8px; border-radius: 50%; display: inline-block; }
.result-head { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 20px; }
.result-score { font-size: 28px; font-weight: 700; }
.result-meta { color: var(--text-secondary); font-size: 13px; margin-top: 4px; }
.result-tip { font-size: 12px; color: var(--text-tertiary); text-align: right; max-width: 260px; }
</style>
