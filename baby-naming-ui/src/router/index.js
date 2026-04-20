import Vue from 'vue'
import Router from 'vue-router'

Vue.use(Router)

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    meta: { title: '首页', requiresAuth: true }
  },
  {
    path: '/wuxing',
    name: 'WuxingNaming',
    component: () => import('@/views/WuxingNaming.vue'),
    meta: { title: '五行取名', requiresAuth: true }
  },
  {
    path: '/surname',
    name: 'SurnameNaming',
    component: () => import('@/views/SurnameNaming.vue'),
    meta: { title: '姓氏取名', requiresAuth: true }
  },
  {
    path: '/popular',
    name: 'PopularNaming',
    component: () => import('@/views/PopularNaming.vue'),
    meta: { title: '流行字库', requiresAuth: true }
  },
  {
    path: '/ai',
    name: 'AiNaming',
    component: () => import('@/views/AiNaming.vue'),
    meta: { title: 'AI取名', requiresAuth: true }
  },
  {
    path: '/records',
    name: 'Records',
    component: () => import('@/views/Records.vue'),
    meta: { title: '取名记录', requiresAuth: true }
  },
  {
    path: '/record-detail/:id',
    name: 'RecordDetail',
    component: () => import('@/views/RecordDetail.vue'),
    meta: { title: '名字详情', requiresAuth: true }
  },
  {
    path: '/session-detail/:id',
    name: 'SessionDetail',
    component: () => import('@/views/SessionDetail.vue'),
    meta: { title: '取名详情', requiresAuth: true }
  },
  {
    path: '*',
    redirect: '/'
  }
]

const router = new Router({
  mode: 'history',
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 取名系统` : '取名系统'
  console.log('[Router] 导航:', from.path, '->', to.path, 'requiresAuth:', to.meta.requiresAuth)
  if (to.meta.requiresAuth) {
    const token = localStorage.getItem('token')
    console.log('[Router] token:', token ? '存在' : '不存在')
    if (!token) {
      console.warn('[Router] 无token，跳转登录')
      next('/login')
    } else {
      next()
    }
  } else {
    next()
  }
})

export default router
