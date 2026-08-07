import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', name: 'home', component: () => import('../views/HomeView.vue'), meta: { title: '首页' } },
  { path: '/schools', name: 'schools', component: () => import('../views/SchoolView.vue'), meta: { title: '院校查询' } },
  { path: '/recommend', name: 'recommend', component: () => import('../views/RecommendView.vue'), meta: { title: '冲稳保推荐' } },
  { path: '/policy', name: 'policy', component: () => import('../views/PolicyView.vue'), meta: { title: '政策问答' } },
  { path: '/login', name: 'login', component: () => import('../views/LoginView.vue'), meta: { title: '登录' } },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.afterEach((to) => {
  document.title = to.meta.title ? `${to.meta.title} · 四川高考志愿填报` : '四川高考志愿填报'
})

export default router
