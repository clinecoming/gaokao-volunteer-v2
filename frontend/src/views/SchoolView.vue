<template>
  <div>
    <h1 class="page-title">院校查询</h1>
    <p class="page-subtitle">按条件筛选四川高考可报考院校</p>

    <div class="app-card">
      <div style="display: flex; gap: 12px; flex-wrap: wrap; align-items: center">
        <input v-model="filters.name" class="apple-input" style="max-width: 200px" placeholder="院校名称" @keyup.enter="load" />
        <select v-model="filters.province" class="apple-input" style="max-width: 130px">
          <option value="">省份</option>
          <option value="四川">四川</option>
          <option value="北京">北京</option>
          <option value="上海">上海</option>
        </select>
        <select v-model="filters.level" class="apple-input" style="max-width: 130px">
          <option value="">层次</option>
          <option value="985">985</option>
          <option value="211">211</option>
          <option value="双一流">双一流</option>
          <option value="普通">普通</option>
        </select>
        <button class="apple-btn" @click="load">查询</button>
      </div>
    </div>

    <div v-if="loading" class="state-tip">加载中...</div>
    <div v-if="error" class="error-tip">{{ error }}</div>

    <div class="app-card" v-show="!loading">
      <table class="apple-table">
        <thead>
          <tr>
            <th>院校名称</th><th>层次</th><th>省份</th><th>类型</th><th>最新最低分</th><th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="s in schools" :key="s.id">
            <td style="font-weight: 600">{{ s.name }}</td>
            <td>
              <span v-if="s.is985" class="level-tag" style="background:#0a84ff">985</span>
              <span v-if="s.is211" class="level-tag" style="background:#30d158">211</span>
              <span v-if="s.isShuangyiliu" class="level-tag" style="background:#bf5af2">双一流</span>
              <span v-if="!s.is985 && !s.is211" style="color: var(--text-tertiary)">普通</span>
            </td>
            <td>{{ s.province }}</td>
            <td>{{ s.type }}</td>
            <td>{{ scoreMap[s.id] ?? '—' }}</td>
            <td><button class="apple-btn secondary" style="font-size: 12px" @click="viewDetail(s)">详情</button></td>
          </tr>
          <tr v-if="!schools.length"><td colspan="6" style="text-align: center; color: var(--text-tertiary)">暂无数据</td></tr>
        </tbody>
      </table>
      <div style="display: flex; justify-content: center; gap: 10px; margin-top: 16px">
        <button class="apple-btn secondary" :disabled="page <= 1" @click="page--; load()">上一页</button>
        <span style="align-self: center; font-size: 13px; color: var(--text-secondary)">{{ page }} / {{ totalPages }}</span>
        <button class="apple-btn secondary" :disabled="page >= totalPages" @click="page++; load()">下一页</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElMessageBox, ElMessage } from 'element-plus'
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
    const params = { page: page.value, size: 10 }
    if (filters.name) params.name = filters.name
    if (filters.province) params.province = filters.province
    if (filters.level === '985') params.is985 = true
    else if (filters.level === '211') params.is211 = true
    const resp = await getSchools(params)
    schools.value = resp.data.records
    total.value = resp.data.total
    totalPages.value = Math.ceil(resp.data.total / 10)
    loadScores()
  } catch (e) {
    error.value = e.message
  } finally { loading.value = false }
}

async function loadScores() {
  const ids = schools.value.map(s => s.id)
  for (const id of ids.slice(0, 5)) {
    const resp = await getScores({ schoolId: id, size: 1 })
    const first = resp.data.records[0]
    if (first) scoreMap.value[id] = first.minScore
  }
}

async function viewDetail(school) {
  try {
    await ElMessageBox.alert(
      `${school.introduction || '暂无院校简介'}\n\n所在地区：${school.province || '—'} ${school.city || ''}\n办学层次：${school.level || '—'} · 类型：${school.type || '—'}\n${school.officialUrl ? '官网：' + school.officialUrl : ''}`,
      `${school.name} - 院校详情`,
      { confirmButtonText: '知道了', customStyle: { fontFamily: 'var(--font-sans)' } }
    )
  } catch (e) { /* 用户取消 */ }
}

onMounted(load)
</script>

<style scoped>
.level-tag {
  display: inline-block; padding: 1px 8px; border-radius: 980px;
  font-size: 11px; color: #fff; margin-right: 4px;
}
.state-tip { padding: 24px; text-align: center; color: var(--text-tertiary); }
.error-tip { padding: 12px 16px; background: rgba(255,59,48,.08); color: var(--danger); border-radius: var(--radius-md); margin-bottom: 12px; font-size: 13px; }
</style>
