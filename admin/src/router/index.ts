import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('../views/login/index.vue'),
      meta: { public: true }
    },
    {
      path: '/',
      name: 'Layout',
      component: () => import('../views/layout/index.vue'),
      redirect: '/dashboard',
      children: [
        {
          path: '/dashboard',
          name: 'Dashboard',
          component: () => import('../views/dashboard/index.vue'),
          meta: { title: '首页' }
        },
        {
          path: '/task',
          name: 'Task',
          component: () => import('../views/task/index.vue'),
          meta: { title: '任务管理' }
        },
        {
          path: '/user',
          name: 'User',
          component: () => import('../views/user/index.vue'),
          meta: { title: '用户管理' }
        },
        {
          path: '/points',
          name: 'Points',
          component: () => import('../views/points/index.vue'),
          meta: { title: '积分管理' }
        },
        {
          path: '/system',
          name: 'System',
          component: () => import('../views/system/index.vue'),
          meta: { title: '系统设置' }
        }
      ]
    }
  ]
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  
  if (to.meta.public) {
    next()
    return
  }
  
  if (!userStore.token) {
    next('/login')
    return
  }
  
  next()
})

export default router
