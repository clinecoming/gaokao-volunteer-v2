import axios from 'axios'

// 通过 Vite 环境变量配置，默认本机后端
const API_BASE = import.meta.env.VITE_API_BASE || 'http://localhost:5050/api/v1'

const api = axios.create({
  baseURL: API_BASE,
  timeout: 15000,
})

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

api.interceptors.response.use(
  (resp) => resp.data,
  (err) => {
    const msg = err.response?.data?.message || '网络错误，请稍后重试'
    return Promise.reject(new Error(msg))
  }
)

export default api
