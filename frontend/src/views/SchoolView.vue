<template>
  <div>
    <h1 class="page-title">院校查询</h1>
    <p class="page-subtitle">四川高考可报考院校 · 共 {{ total }} 所</p>

    <!-- 搜索区 -->
    <div class="search-card">
      <div class="search-row">
        <input v-model="filters.name" class="search-input" placeholder="🔍 搜索院校名称" @keyup.enter="load" />
        <select v-model="filters.province" class="search-select">
          <option value="">全部省份</option>
          <option value="四川">四川</option>
        </select>
        <select v-model="filters.level" class="search-select">
          <option value="">全部层次</option>
          <option value="985">985</option>
          <option value="211">211</option>
          <option value="双一流">双一流</option>
          <option value="普通">普通</option>
        </select>
        <button class="search-btn" @click="load"><el-icon><Search /></el-icon> 查询</button>
      </div>
    </div>

    <div v-if="loading" class="state-tip">加载中...</div>
    <div v-if="error" class="error-tip">{{ error }}</div>

    <!-- 院校列表 -->
    <div class="school-list" v-show="!loading">
      <div v-for="s in schools" :key="s.id" class="school-row" @click="openDetail(s)">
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
        <button class="detail-btn" @click.stop="openDetail(s)">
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
      <button class="page-btn" :disabled="page <= 1" @click="page--; load()"><el-icon><ArrowLeft /></el-icon></button>
      <span class="page-info">{{ page }} / {{ totalPages }}</span>
      <button class="page-btn" :disabled="page >= totalPages" @click="page++; load()"><el-icon><ArrowRight /></el-icon></button>
    </div>

    <!-- 院校详情弹窗 -->
    <el-dialog v-model="detailVisible" width="80vw" top="10vh"
               class="school-dialog" destroy-on-close modal-class="school-modal"
               append-to-body :lock-scroll="true">
      <div v-if="detailSchool" class="detail-body">
        <!-- 基本信息 -->
        <div class="detail-header">
          <div class="detail-tags">
            <span v-if="detailSchool.is985" class="tag tag-985">985</span>
            <span v-if="detailSchool.is211" class="tag tag-211">211</span>
            <span v-if="detailSchool.isShuangyiliu" class="tag tag-syl">双一流</span>
            <span v-if="!detailSchool.is985 && !detailSchool.is211" class="tag tag-normal">普通</span>
          </div>
          <div class="detail-basic">
            <span><el-icon><Location /></el-icon> {{ detailSchool.province }} {{ detailSchool.city }}</span>
            <span><el-icon><Collection /></el-icon> {{ detailSchool.type }}</span>
          </div>
        </div>

        <div v-if="detailSchool.introduction" class="detail-intro">{{ detailSchool.introduction }}</div>

        <!-- 专业组 -->
        <div class="detail-section-title">招生专业组（{{ groups.length }}）</div>
        <div v-if="groupsLoading" class="state-tip" style="padding: 16px">加载专业组...</div>
        <div v-else-if="groups.length" class="group-list">
          <div v-for="g in groups" :key="g.id" class="group-item">
            <div class="gi-main">
              <div class="gi-name">{{ g.groupNo }} · {{ g.name }}</div>
              <div class="gi-req">{{ g.subjectReq }}</div>
            </div>
            <div class="gi-stats">
              <div class="gi-stat"><div class="gi-num">{{ g.minScore ?? '—' }}</div><div class="gi-label">最低分</div></div>
              <div class="gi-stat"><div class="gi-num">{{ g.minRank ?? '—' }}</div><div class="gi-label">位次</div></div>
              <div class="gi-stat"><div class="gi-num">{{ g.planCount ?? '—' }}</div><div class="gi-label">计划</div></div>
            </div>
          </div>
        </div>
        <div v-else class="state-tip" style="padding: 16px">暂无专业组数据</div>

        <!-- 历史分数 -->
        <div class="detail-section-title">历年录取分数</div>
        <div v-if="historyLoading" class="state-tip" style="padding: 16px">加载中...</div>
        <div v-else-if="history.length" class="history-list">
          <div v-for="h in history" :key="h.id" class="history-item">
            <span class="hi-year">{{ h.year }}</span>
            <span class="hi-batch">{{ h.batch }}</span>
            <span class="hi-score">{{ h.minScore }}分</span>
          </div>
        </div>
        <div v-else class="state-tip" style="padding: 16px">暂无历史分数</div>
      </div>
      <!-- 滚动进度条（替代原生滚动条） -->
      <div class="dialog-scrollbar" v-if="detailVisible"><div class="bar" ref="scrollBarRef"></div></div>
      <template #header>
        <div class="dialog-header" v-if="detailSchool">
          <div class="school-avatar">
            <el-icon><School /></el-icon>
          </div>
          <div>
            <div class="dialog-title">{{ detailSchool.name }}</div>
            <div class="dialog-subtitle">{{ detailSchool.type }} · {{ detailSchool.province }} {{ detailSchool.city }}</div>
          </div>
        </div>
      </template>
      <template #footer>
        <button class="dialog-close-btn" @click="detailVisible = false">关闭</button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted, nextTick } from 'vue'

const scrollBarRef = ref(null)
import { getSchools, getScores, getSchoolGroups } from '../api/modules'

const filters = reactive({ name: '', province: '', level: '' })
const schools = ref([])
const scoreMap = ref({})
const page = ref(1)
const total = ref(0)
const totalPages = ref(1)
const loading = ref(false)
const error = ref('')

// 详情弹窗状态
const detailVisible = ref(false)
const detailSchool = ref(null)
const groups = ref([])
const groupsLoading = ref(false)
const history = ref([])
const historyLoading = ref(false)

async function load() {
  loading.value = true
  error.value = ''
  try {
    const params = { page: page.value, size: 12 }
    if (filters.name) params.name = filters.name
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

async function openDetail(school) {
  detailSchool.value = school
  detailVisible.value = true
  groups.value = []
  history.value = []
  // 等弹窗渲染后绑定滚动进度
  await nextTick()
  setTimeout(() => {
    const body = document.querySelector('.school-dialog .el-dialog__body')
    if (body) {
      body.addEventListener('scroll', updateScrollBar)
      updateScrollBar()
    }
  }, 100)
  // 加载专业组
  groupsLoading.value = true
  try {
    const resp = await getSchoolGroups(school.id)
    groups.value = resp.data
  } catch (e) { /* 忽略 */ } finally { groupsLoading.value = false }
  // 加载历史分数
  historyLoading.value = true
  try {
    const resp = await getScores({ schoolId: school.id, size: 5 })
    history.value = resp.data.records
  } catch (e) { /* 忽略 */ } finally { historyLoading.value = false }
}

function updateScrollBar() {
  const body = document.querySelector('.school-dialog .el-dialog__body')
  if (!body || !scrollBarRef.value) return
  const max = body.scrollHeight - body.clientHeight
  const pct = max > 0 ? (body.scrollTop / max) * 100 : 0
  scrollBarRef.value.style.width = pct + '%'
}

onMounted(load)
</script>

<style scoped>
.search-card {
  background: rgba(255,255,255,0.75);
  backdrop-filter: saturate(180%) blur(20px);
  -webkit-backdrop-filter: saturate(180%) blur(20px);
  border-radius: 20px;
  padding: 18px 22px; margin-bottom: 22px;
  border: 1px solid rgba(255,255,255,0.6);
  box-shadow: 0 2px 12px rgba(0,0,0,0.05);
}
.search-row { display: flex; gap: 12px; flex-wrap: wrap; }
.search-input {
  flex: 1; min-width: 200px; padding: 11px 18px;
  border: 1px solid var(--separator); border-radius: 12px;
  font-size: 14px; font-family: var(--font-sans);
  background: var(--bg-subtle); outline: none; transition: all 0.2s;
}
.search-input:focus { border-color: var(--accent); box-shadow: 0 0 0 4px var(--accent-soft); }
.search-select {
  padding: 11px 30px 11px 14px; border: 1px solid var(--separator);
  border-radius: 12px; font-size: 14px; font-family: var(--font-sans);
  background: var(--bg-subtle); outline: none; cursor: pointer; appearance: none;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='12' height='8'%3E%3Cpath d='M1 1l5 5 5-5' stroke='%236e6e73' stroke-width='2' fill='none'/%3E%3C/svg%3E");
  background-repeat: no-repeat; background-position: right 12px center;
}
.search-btn {
  display: flex; align-items: center; gap: 6px;
  background: var(--accent); color: #fff; border: none;
  border-radius: 12px; padding: 10px 22px;
  font-size: 14px; font-weight: 500; cursor: pointer; transition: all 0.2s;
}
.search-btn:hover { background: var(--accent-press); }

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
  transition: background 0.15s; cursor: pointer;
}
.school-row:last-child { border-bottom: none; }
.school-row:hover { background: var(--bg-subtle); }
.school-main { flex: 1; }
.school-name { font-size: 16px; font-weight: 700; margin-bottom: 5px; }
.school-meta { display: flex; gap: 14px; }
.meta-item { display: flex; align-items: center; gap: 4px; font-size: 12px; color: var(--text-secondary); }
.meta-item .el-icon { font-size: 13px; }

.school-tags { display: flex; gap: 6px; }
.tag { padding: 3px 12px; border-radius: 980px; font-size: 11px; font-weight: 600; }
.tag-985 { background: #e8f2ff; color: #0058b5; }
.tag-211 { background: #e8f8ee; color: #1e7a3c; }
.tag-syl { background: #f3e8ff; color: #7a3bbd; }
.tag-normal { background: #f2f2f7; color: #6e6e73; }

.school-score { text-align: center; min-width: 70px; }
.score-val { font-size: 20px; font-weight: 700; color: var(--accent); }
.score-label { font-size: 11px; color: var(--text-tertiary); margin-top: 2px; }

.detail-btn {
  width: 34px; height: 34px; border-radius: 50%;
  border: none; background: rgba(0,0,0,0.05);
  color: var(--text-secondary); cursor: pointer;
  display: flex; align-items: center; justify-content: center;
  transition: all 0.2s; flex-shrink: 0;
}
.detail-btn:hover { background: var(--accent); color: #fff; }

.empty-state { padding: 60px 20px; text-align: center; color: var(--text-tertiary); }
.empty-state p { margin-top: 12px; font-size: 14px; }
.state-tip { padding: 30px; text-align: center; color: var(--text-tertiary); }
.error-tip { padding: 12px 16px; background: rgba(255,59,48,.08); color: var(--danger); border-radius: 16px; margin-bottom: 12px; font-size: 13px; }

.pagination { display: flex; justify-content: center; align-items: center; gap: 16px; margin-top: 20px; }
.page-btn {
  width: 38px; height: 38px; border-radius: 50%;
  border: none; background: rgba(255,255,255,0.8);
  color: var(--text-primary); cursor: pointer;
  display: flex; align-items: center; justify-content: center;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08); transition: all 0.2s;
}
.page-btn:hover:not(:disabled) { background: var(--accent); color: #fff; }
.page-btn:disabled { opacity: 0.4; cursor: not-allowed; }
.page-info { font-size: 14px; font-weight: 600; color: var(--text-secondary); }

/* ===== 详情弹窗 ===== */
.detail-header { margin-bottom: 14px; }
.detail-tags { display: flex; gap: 6px; margin-bottom: 10px; }
.detail-basic { display: flex; gap: 16px; font-size: 13px; color: var(--text-secondary); }
.detail-basic span { display: flex; align-items: center; gap: 4px; }
.detail-intro { font-size: 13px; color: var(--text-secondary); line-height: 1.7; margin-bottom: 18px; padding: 12px 16px; background: var(--bg-subtle); border-radius: 12px; }
.detail-section-title { font-size: 14px; font-weight: 700; margin: 18px 0 10px; color: var(--text-primary); }

.group-list { display: flex; flex-direction: column; gap: 8px; }
.group-item {
  display: flex; justify-content: space-between; align-items: center;
  padding: 12px 16px;
  background: var(--bg-subtle); border-radius: 12px;
  border: 1px solid rgba(0,0,0,0.04);
}
.gi-name { font-size: 13px; font-weight: 600; }
.gi-req { font-size: 11px; color: var(--text-secondary); margin-top: 3px; }
.gi-stats { display: flex; gap: 18px; text-align: center; }
.gi-stat .gi-num { font-size: 15px; font-weight: 700; color: var(--accent); }
.gi-stat .gi-label { font-size: 10px; color: var(--text-tertiary); }

.history-list { display: flex; gap: 10px; flex-wrap: wrap; }
.history-item {
  display: flex; align-items: center; gap: 8px;
  padding: 8px 14px; background: var(--bg-subtle);
  border-radius: 10px; font-size: 12px;
}
.hi-year { font-weight: 700; }
.hi-batch { color: var(--text-secondary); }
.hi-score { color: var(--accent); font-weight: 600; }

.dialog-close-btn {
  background: var(--accent); color: #fff; border: none;
  border-radius: 980px; padding: 8px 24px;
  font-size: 13px; font-weight: 500; cursor: pointer; transition: all 0.2s;
}
.dialog-close-btn:hover { background: var(--accent-press); }

:deep(.school-dialog .el-dialog) {
  border-radius: 24px;
  max-height: 80vh;
  display: flex;
  flex-direction: column;
}
:deep(.school-dialog .el-dialog__header) {
  padding: 24px 32px 16px;
  margin: 0;
  flex-shrink: 0;
  border-bottom: 1px solid var(--separator);
}
:deep(.school-dialog .el-dialog__body) { padding-top: 20px; }
.dialog-header {
  display: flex; align-items: center; gap: 14px;
  padding: 24px 32px 0;
}
.school-avatar {
  width: 48px; height: 48px; border-radius: 12px;
  background: linear-gradient(135deg, var(--accent), #5ac8fa);
  color: #fff; display: flex; align-items: center; justify-content: center;
  font-size: 24px; box-shadow: 0 4px 12px rgba(0,113,227,0.3);
  flex-shrink: 0;
}
.dialog-title { font-size: 22px; font-weight: 700; }
.dialog-subtitle { font-size: 13px; color: var(--text-secondary); margin-top: 3px; }
:deep(.school-dialog .el-dialog__body) {
  padding: 20px 32px;
  overflow-y: auto !important;
  overflow-x: hidden;
  flex: 1;
  max-height: calc(80vh - 120px);
}
:deep(.school-dialog .el-dialog__footer) { padding: 0 32px 24px; flex-shrink: 0; }
/* 全屏遮罩：绝对固定 + 深色模糊 */
:deep(.school-modal) {
  position: fixed !important;
  inset: 0 !important;
  background: rgba(0, 0, 0, 0.55) !important;
  backdrop-filter: blur(6px);
  -webkit-backdrop-filter: blur(6px);
  overflow: hidden;
}
/* 弹窗外层容器固定：彻底阻止滚动（覆盖 Element 内联样式） */
body .el-overlay-dialog {
  position: fixed !important;
  top: 0 !important;
  left: 0 !important;
  right: 0 !important;
  bottom: 0 !important;
  overflow: hidden !important;
  overflow-y: hidden !important;
}
body > .el-overlay-dialog {
  position: fixed !important;
  inset: 0 !important;
  overflow: hidden !important;
}
/* 弹窗本身固定居中 */
:deep(.school-dialog) {
  position: fixed !important;
  margin: 0 auto !important;
  top: 10vh !important;
}
:deep(.school-dialog .el-dialog) {
  margin: 0 auto !important;
  max-height: 80vh;
}

@media (max-width: 768px) {
  .search-row { flex-direction: column; }
  .school-row { flex-wrap: wrap; padding: 16px; }
  .school-score { min-width: auto; }
}
</style>
