import axios from 'axios'

const api = axios.create({
  baseURL: 'http://localhost:5050/api/v1',
  timeout: 15000,
})

// 请求拦截：附加 token
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

// 响应拦截：统一错误提示
api.interceptors.response.use(
  (resp) => resp.data,
  (err) => {
    const msg = err.response?.data?.message || '网络错误，请稍后重试'
    return Promise.reject(new Error(msg))
  }
)

export default api
