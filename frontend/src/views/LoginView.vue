<template>
  <div style="max-width: 400px; margin: 40px auto">
    <h1 class="page-title" style="text-align: center">登录</h1>
    <div class="app-card">
      <div style="margin-bottom: 14px">
        <label style="font-size: 13px; color: var(--text-secondary)">用户名</label>
        <input v-model="form.username" class="apple-input" placeholder="请输入用户名" />
      </div>
      <div style="margin-bottom: 20px">
        <label style="font-size: 13px; color: var(--text-secondary)">密码</label>
        <input v-model="form.password" type="password" class="apple-input" placeholder="请输入密码" @keyup.enter="doLogin" />
      </div>
      <button class="apple-btn" style="width: 100%" @click="doLogin" :disabled="loading">
        {{ loading ? '登录中...' : '登录' }}
      </button>
      <div style="text-align: center; margin-top: 14px; font-size: 13px; color: var(--text-secondary)">
        没有账号？<a href="#" @click.prevent="doRegister" style="color: var(--accent)">注册</a>
      </div>
      <div v-if="error" style="color: var(--danger); font-size: 13px; margin-top: 12px; text-align: center">{{ error }}</div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { login as apiLogin, register as apiRegister } from '../api/modules'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const auth = useAuthStore()
const form = reactive({ username: '', password: '' })
const loading = ref(false)
const error = ref('')

async function doLogin() {
  if (!form.username || !form.password) { error.value = '请输入用户名和密码'; return }
  loading.value = true; error.value = ''
  try {
    const resp = await apiLogin({ username: form.username, password: form.password })
    auth.setAuth(resp.data.token, resp.data)
    router.push('/')
  } catch (e) {
    error.value = e.message
  } finally { loading.value = false }
}

async function doRegister() {
  if (!form.username || !form.password) { error.value = '请输入用户名和密码'; return }
  loading.value = true; error.value = ''
  try {
    const resp = await apiRegister({ username: form.username, password: form.password })
    auth.setAuth(resp.data.token, resp.data)
    router.push('/')
  } catch (e) {
    error.value = e.message
  } finally { loading.value = false }
}
</script>
