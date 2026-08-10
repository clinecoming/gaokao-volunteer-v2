<template>
  <div>
    <h1 class="page-title">院校查询</h1>
    <p class="page-subtitle">四川高考可报考院校 · 共 {{ total }} 所</p>

    <!-- 搜索区：毛玻璃 + 圆润筛选 -->
    <div class="search-card">
      <div class="search-row">
        <input v-model="filters.name" class="search-input" placeholder="🔍 搜索院校名称" @keyup.enter="load" />
        <select v-model="filters.province" class="search-select">
          <option value="">全部省份</option>
          <option value="四川">四川</option>
          <option value="北京">北京</option>
          <option value="上海">上海</option>
        </select>
        <select v-model="filters.level" class="search-select">
          <option value="">全部层次</option>
          <option value="985">985</option>
          <option value="211">211</option>
          <option value="双一流">双一流</option>
          <option value="普通">普通</option>
        </select>
        <button class="search-btn" @click="load">
          <el-icon><Search /></el-icon> 查询
        </button>
      </div>
    </div>

    <div v-if="loading" class="state-tip">加载中...</div>
    <div v-if="error" class="error-tip">{{ error }}</div>

    <!-- 院校列表 -->
    <div class="school-list" v-show="!loading">
      <div v-for="s in schools" :key="s.id" class="school-row">
        <div class="school-main">
          <div class="school-name">{{ s.name }}</div>
          <div class="school-meta">
            <span class="meta-item"><el-icon><Location /></el-icon>{{ s.province }} {{ s.city || '' }}</span>
            <span class="meta-item"><el-icon><Collection /></el-icon>{{ s.type || '综合' }}</span>
          </div>
        </div>
        <div class="school-tags">
          <span v-if="s.is985" class="tag tag-985">985</span>
          <span v-if="s.is211" class="tag tag-211">211</span>
          <span v-if="s.isShuangyiliu" class="tag tag-syl">双一流</span>
          <span v-if="!s.is985 && !s.is211" class="tag tag-normal">普通</span>
        </div>
        <div class="school-score">
          <div class="score-val">{{ scoreMap[s.id] ?? '—' }}</div>
          <div class="score-label">最新最低分</div>
        </div>
        <button class="detail-btn" @click="viewDetail(s)">
          <el-icon><ArrowRight /></el-icon>
        </button>
      </div>

      <div v-if="!schools.length && !loading" class="empty-state">
        <el-icon size="40"><School /></el-icon>
        <p>未找到匹配的院校</p>
      </div>
    </div>

    <!-- 分页 -->
    <div class="pagination" v-if="totalPages > 1">
      <button class="page-btn" :disabled="page <= 1" @click="page--; load()">
        <el-icon><ArrowLeft /></el-icon>
      </button>
      <span class="page-info">{{ page }} / {{ totalPages }}</span>
      <button class="page-btn" :disabled="page >= totalPages" @click="page++; load()">
        <el-icon><ArrowRight /></el-icon>
      </button>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElMessageBox } from 'element-plus'
import { getSchools, getScores } from '../api/modules'

const filters = reactive({ name: '', province: '', level: '' })
const schools = ref([])
const scoreMap = ref({})
const page = ref(1)
const total = ref(0)
const totalPages = ref(1)
const loading = ref(false)
const error = ref('')

async function load() {
  loading.value = true
  error.value = ''
  try {
    const params = { page: page.value, size: 12 }
    if (filters.name) params.name = filters.name
    if (filters.province) params.province = filters.province
    if (filters.level === '985') params.is985 = true
    else if (filters.level === '211') params.is211 = true
    const resp = await getSchools(params)
    schools.value = resp.data.records
    total.value = resp.data.total
    totalPages.value = Math.ceil(resp.data.total / 12)
    loadScores()
  } catch (e) {
    error.value = e.message
  } finally { loading.value = false }
}

async function loadScores() {
  for (const id of schools.value.map(s => s.id).slice(0, 5)) {
    try {
      const resp = await getScores({ schoolId: id, size: 1 })
      const first = resp.data.records[0]
      if (first) scoreMap.value[id] = first.minScore
    } catch (e) { /* 忽略 */ }
  }
}

async function viewDetail(school) {
  try {
    await ElMessageBox.alert(
      `${school.introduction || '暂无院校简介'}\n\n所在地区：${school.province || '—'} ${school.city || ''}\n办学层次：${school.level || '—'} · 类型：${school.type || '—'}\n${school.officialUrl ? '官网：' + school.officialUrl : ''}`,
      `${school.name}`,
      { confirmButtonText: '知道了', customStyle: { fontFamily: 'var(--font-sans)' } }
    )
  } catch (e) { /* 取消 */ }
}

onMounted(load)
</script>

<style scoped>
/* 搜索区 */
.search-card {
  background: rgba(255,255,255,0.75);
  backdrop-filter: saturate(180%) blur(20px);
  -webkit-backdrop-filter: saturate(180%) blur(20px);
  border-radius: 20px;
  padding: 18px 22px;
  margin-bottom: 22px;
  border: 1px solid rgba(255,255,255,0.6);
  box-shadow: 0 2px 12px rgba(0,0,0,0.05);
}
.search-row { display: flex; gap: 12px; flex-wrap: wrap; }
.search-input {
  flex: 1; min-width: 200px;
  padding: 11px 18px;
  border: 1px solid var(--separator);
  border-radius: 12px;
  font-size: 14px; font-family: var(--font-sans);
  background: var(--bg-subtle); outline: none;
  transition: all 0.2s;
}
.search-input:focus { border-color: var(--accent); box-shadow: 0 0 0 4px var(--accent-soft); }
.search-select {
  padding: 11px 30px 11px 14px;
  border: 1px solid var(--separator);
  border-radius: 12px;
  font-size: 14px; font-family: var(--font-sans);
  background: var(--bg-subtle); outline: none; cursor: pointer;
  appearance: none;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='12' height='8'%3E%3Cpath d='M1 1l5 5 5-5' stroke='%236e6e73' stroke-width='2' fill='none'/%3E%3C/svg%3E");
  background-repeat: no-repeat; background-position: right 12px center;
}
.search-btn {
  display: flex; align-items: center; gap: 6px;
  background: var(--accent); color: #fff; border: none;
  border-radius: 12px; padding: 10px 22px;
  font-size: 14px; font-weight: 500; cursor: pointer;
  transition: all 0.2s;
}
.search-btn:hover { background: var(--accent-press); }

/* 院校列表 */
.school-list {
  background: rgba(255,255,255,0.72);
  backdrop-filter: saturate(180%) blur(20px);
  -webkit-backdrop-filter: saturate(180%) blur(20px);
  border-radius: 20px;
  border: 1px solid rgba(255,255,255,0.6);
  box-shadow: 0 2px 12px rgba(0,0,0,0.05);
  overflow: hidden;
}
.school-row {
  display: flex; align-items: center; gap: 16px;
  padding: 18px 24px;
  border-bottom: 1px solid rgba(0,0,0,0.05);
  transition: background 0.15s;
}
.school-row:last-child { border-bottom: none; }
.school-row:hover { background: var(--bg-subtle); }
.school-main { flex: 1; }
.school-name { font-size: 16px; font-weight: 700; margin-bottom: 5px; }
.school-meta { display: flex; gap: 14px; }
.meta-item { display: flex; align-items: center; gap: 4px; font-size: 12px; color: var(--text-secondary); }
.meta-item .el-icon { font-size: 13px; }

/* 层次标签：Apple 柔和配色 */
.school-tags { display: flex; gap: 6px; }
.tag { padding: 3px 12px; border-radius: 980px; font-size: 11px; font-weight: 600; letter-spacing: 0.02em; }
.tag-985 { background: #e8f2ff; color: #0058b5; }
.tag-211 { background: #e8f8ee; color: #1e7a3c; }
.tag-syl { background: #f3e8ff; color: #7a3bbd; }
.tag-normal { background: #f2f2f7; color: #6e6e73; }

/* 分数 */
.school-score { text-align: center; min-width: 70px; }
.score-val { font-size: 20px; font-weight: 700; color: var(--accent); }
.score-label { font-size: 11px; color: var(--text-tertiary); margin-top: 2px; }

/* 详情按钮 */
.detail-btn {
  width: 34px; height: 34px; border-radius: 50%;
  border: none; background: rgba(0,0,0,0.05);
  color: var(--text-secondary); cursor: pointer;
  display: flex; align-items: center; justify-content: center;
  transition: all 0.2s; flex-shrink: 0;
}
.detail-btn:hover { background: var(--accent); color: #fff; }

/* 空态 / 状态 */
.empty-state { padding: 60px 20px; text-align: center; color: var(--text-tertiary); }
.empty-state p { margin-top: 12px; font-size: 14px; }
.state-tip { padding: 30px; text-align: center; color: var(--text-tertiary); }
.error-tip { padding: 12px 16px; background: rgba(255,59,48,.08); color: var(--danger); border-radius: 16px; margin-bottom: 12px; font-size: 13px; }

/* 分页 */
.pagination { display: flex; justify-content: center; align-items: center; gap: 16px; margin-top: 20px; }
.page-btn {
  width: 38px; height: 38px; border-radius: 50%;
  border: none; background: rgba(255,255,255,0.8);
  color: var(--text-primary); cursor: pointer;
  display: flex; align-items: center; justify-content: center;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  transition: all 0.2s;
}
.page-btn:hover:not(:disabled) { background: var(--accent); color: #fff; }
.page-btn:disabled { opacity: 0.4; cursor: not-allowed; }
.page-info { font-size: 14px; font-weight: 600; color: var(--text-secondary); }

@media (max-width: 768px) {
  .search-row { flex-direction: column; }
  .school-row { flex-wrap: wrap; padding: 16px; }
  .school-score { min-width: auto; }
}
</style>
