import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  // 管理员工作台
  {
    path: '/admin',
    component: () => import('../layouts/AdminLayout.vue'),
    meta: { requiresAuth: true, role: 'museum_admin' },
    children: [
      {
        path: '',
        redirect: '/admin/dashboard'
      },
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('../views/admin/Dashboard.vue')
      },
      {
        path: 'artifacts',
        name: 'AdminArtifacts',
        component: () => import('../views/admin/Artifacts.vue')
      },
      {
        path: 'halls',
        name: 'AdminHalls',
        component: () => import('../views/admin/Halls.vue')
      },
      {
        path: 'borrow',
        name: 'AdminBorrow',
        component: () => import('../views/admin/Borrow.vue')
      }
    ]
  },
  // 普通用户工作台
  {
    path: '/reader',
    component: () => import('../layouts/ReaderLayout.vue'),
    meta: { requiresAuth: true, role: 'reader' },
    children: [
      {
        path: '',
        redirect: '/reader/dashboard'
      },
      {
        path: 'dashboard',
        name: 'ReaderDashboard',
        component: () => import('../views/reader/Dashboard.vue')
      },
      {
        path: 'artifacts',
        name: 'ReaderArtifacts',
        component: () => import('../views/reader/Artifacts.vue')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 全局路由守卫：检查认证和角色权限
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const role = localStorage.getItem('role')

  // 未登录：只能访问登录页
  if (!token && to.path !== '/login') {
    return next('/login')
  }

  // 已登录但访问登录页：根据角色跳转
  if (token && to.path === '/login') {
    return next(role === 'museum_admin' ? '/admin/dashboard' : '/reader/dashboard')
  }

  // 角色权限检查
  if (to.meta.requiresAuth && to.meta.role) {
    if (role !== to.meta.role) {
      // 角色不匹配：重定向到对应工作台
      return next(role === 'museum_admin' ? '/admin/dashboard' : '/reader/dashboard')
    }
  }

  next()
})

export default router
