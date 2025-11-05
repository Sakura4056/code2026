import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

const routes = [
  {
    path: '/',
    redirect: '/home'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue')
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('../views/Home.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/plant-list',
    name: 'PlantList',
    component: () => import('../views/PlantList.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/my-plants',
    name: 'MyPlants',
    component: () => import('../views/MyPlants.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/plant-detail/:id',
    name: 'PlantDetail',
    component: () => import('../views/PlantDetail.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/user-profile',
    name: 'UserProfile',
    component: () => import('../views/UserProfile.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/statistics',
    name: 'Statistics',
    component: () => import('../views/Statistics.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/plant-audit',
    name: 'PlantAudit',
    component: () => import('../views/PlantAudit.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/care-reminds',
    name: 'CareReminds',
    component: () => import('../views/CareReminds.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/guide',
    name: 'Guide',
    component: () => import('../views/Guide.vue'),
    meta: { requiresAuth: false }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  if (to.meta.requiresAuth && !userStore.token) {
    next('/login')
  } else if (to.meta.requiresAdmin && !userStore.isAdmin()) {
    // 非管理员访问管理员页面，重定向到首页
    next('/home')
  } else {
    next()
  }
})

export default router

