import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/LoginView.vue'),
    meta: { public: true, title: '登录' }
  },
  {
    path: '/403',
    name: 'forbidden',
    component: () => import('@/views/ForbiddenView.vue'),
    meta: { public: true, title: '无权限' }
  },
  {
    path: '/',
    component: () => import('@/layout/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'dashboard',
        component: () => import('@/views/DashboardView.vue'),
        meta: { title: '工作台', roles: ['ADMIN', 'TEACHER', 'STUDENT'] }
      },
      {
        path: 'users',
        name: 'users',
        component: () => import('@/views/UserManagementView.vue'),
        meta: { title: '用户管理', roles: ['ADMIN'] }
      },
      {
        path: 'classes',
        name: 'classes',
        component: () => import('@/views/ClassManagementView.vue'),
        meta: { title: '班级管理', roles: ['ADMIN', 'TEACHER'] }
      },
      {
        path: 'tasks',
        name: 'tasks',
        component: () => import('@/views/TaskManagementView.vue'),
        meta: { title: '考勤任务', roles: ['ADMIN', 'TEACHER'] }
      },
      {
        path: 'student-tasks',
        name: 'studentTasks',
        component: () => import('@/views/StudentTasksView.vue'),
        meta: { title: '我的签到', roles: ['STUDENT'] }
      },
      {
        path: 'makeup',
        name: 'makeup',
        component: () => import('@/views/MakeupView.vue'),
        meta: { title: '补签申请与审核', roles: ['ADMIN', 'TEACHER', 'STUDENT'] }
      },
      {
        path: 'statistics',
        name: 'statistics',
        component: () => import('@/views/StatisticsView.vue'),
        meta: { title: '统计分析', roles: ['ADMIN', 'TEACHER', 'STUDENT'] }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'notFound',
    component: () => import('@/views/NotFoundView.vue'),
    meta: { public: true, title: '页面不存在' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to) => {
  document.title = `${to.meta.title || '校园考勤'} - 校园考勤签到管理系统`
  const userStore = useUserStore()

  if (to.meta.public) {
    if (to.path === '/login' && userStore.isLoggedIn) {
      return defaultPath(userStore.roleCode)
    }
    return true
  }

  if (!userStore.isLoggedIn) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }

  if (!userStore.roleCode) {
    try {
      await userStore.fetchCurrentUser()
    } catch {
      userStore.clearSession()
      return { path: '/login', query: { redirect: to.fullPath } }
    }
  }

  const roles = to.meta.roles
  if (Array.isArray(roles) && !roles.includes(userStore.roleCode)) {
    return '/403'
  }

  return true
})

export function defaultPath(roleCode) {
  if (roleCode === 'STUDENT') {
    return '/student-tasks'
  }
  return '/dashboard'
}

export default router
