import api from './index'

// 学校
export const getSchools = (params) => api.get('/schools', { params })
export const getSchool = (id) => api.get(`/schools/${id}`)
// 专业
export const getMajors = (params) => api.get('/majors', { params })
// 分数线
export const getScores = (params) => api.get('/scores', { params })
// 专业组
export const getSchoolGroups = (schoolId) => api.get(`/schools/${schoolId}/groups`)
// 推荐
export const getRecommendations = (data) => api.post('/recommendations', data)
// 认证
export const login = (data) => api.post('/auth/login', data)
export const register = (data) => api.post('/auth/register', data)
// 政策问答
export const askPolicy = (data) => api.post('/policy-qa', data)
