<template>
  <div class="app-layout">
    <aside class="app-sidebar">
      <div class="logo">四川高考<span>志愿</span></div>
      <nav>
        <RouterLink to="/" class="nav-item" active-class="router-link-active" exact-active-class="router-link-active">
          <el-icon><HomeFilled /></el-icon> 首页
        </RouterLink>
        <RouterLink to="/schools" class="nav-item">
          <el-icon><School /></el-icon> 院校查询
        </RouterLink>
        <RouterLink to="/recommend" class="nav-item">
          <el-icon><TrendCharts /></el-icon> 冲稳保推荐
        </RouterLink>
        <RouterLink to="/policy" class="nav-item">
          <el-icon><ChatLineSquare /></el-icon> 政策问答
        </RouterLink>
      </nav>
      <div style="flex: 1"></div>
      <div v-if="user" class="nav-item" style="cursor: default">
        <el-icon><User /></el-icon> {{ user.nickname || user.username }}
      </div>
      <RouterLink v-else to="/login" class="nav-item">
        <el-icon><User /></el-icon> 登录
      </RouterLink>
    </aside>
    <main class="app-main">
      <RouterView />
    </main>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useAuthStore } from './stores/auth'

const auth = useAuthStore()
const user = computed(() => auth.user)
</script>
