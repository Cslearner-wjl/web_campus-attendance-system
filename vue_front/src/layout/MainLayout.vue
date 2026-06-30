<template>
  <el-container class="app-shell">
    <el-aside class="app-aside" width="220px">
      <div class="brand">
        <div class="brand__mark">签</div>
        <div>
          <div class="brand__title">校园考勤</div>
          <div class="brand__subtitle">Attendance System</div>
        </div>
      </div>

      <el-menu
        class="side-menu"
        :default-active="route.path"
        router
        background-color="#E3F3FA"
        text-color="#5F584E"
        active-text-color="#3F3A34"
      >
        <el-menu-item
          v-for="item in visibleMenus"
          :key="item.path"
          :index="item.path"
        >
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.title }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="app-header">
        <div class="header-clock" aria-label="当前时间">
          <el-icon><Clock /></el-icon>
          <span>{{ currentTimeText }}</span>
        </div>
        <div class="user-box">
          <el-tag type="primary" effect="light">{{ userStore.roleName }}</el-tag>
          <el-dropdown trigger="click" @command="handleCommand">
            <button class="user-button">
              <el-avatar :size="32">{{ userStore.displayName.slice(0, 1) }}</el-avatar>
              <span>{{ userStore.displayName }}</span>
              <el-icon><ArrowDown /></el-icon>
            </button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item disabled>{{ userStore.username }}</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="app-main">
        <RouterView />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  ArrowDown,
  Calendar,
  Clock,
  DataAnalysis,
  Files,
  House,
  School,
  User
} from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const now = ref(new Date())
let timerId = null

const menus = [
  { path: '/dashboard', title: '工作台', icon: House, roles: ['ADMIN', 'TEACHER', 'STUDENT'] },
  { path: '/users', title: '用户管理', icon: User, roles: ['ADMIN'] },
  { path: '/classes', title: '班级管理', icon: School, roles: ['ADMIN', 'TEACHER'] },
  { path: '/tasks', title: '考勤任务', icon: Calendar, roles: ['ADMIN', 'TEACHER'] },
  { path: '/student-tasks', title: '我的签到', icon: Calendar, roles: ['STUDENT'] },
  { path: '/makeup', title: '补签申请与审核', icon: Files, roles: ['ADMIN', 'TEACHER', 'STUDENT'] },
  { path: '/statistics', title: '统计分析', icon: DataAnalysis, roles: ['ADMIN', 'TEACHER', 'STUDENT'] }
]

const visibleMenus = computed(() => menus.filter((item) => item.roles.includes(userStore.roleCode)))
const currentTimeText = computed(() => {
  const date = now.value
  const pad = (value) => String(value).padStart(2, '0')
  const weekText = ['周日', '周一', '周二', '周三', '周四', '周五', '周六'][date.getDay()]
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${weekText} ${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
})

onMounted(() => {
  timerId = window.setInterval(() => {
    now.value = new Date()
  }, 1000)
})

onUnmounted(() => {
  if (timerId) {
    window.clearInterval(timerId)
  }
})

async function handleCommand(command) {
  if (command === 'logout') {
    await userStore.logout()
    router.replace('/login')
  }
}
</script>

<style scoped>
.app-shell {
  min-height: 100dvh;
  background:
    radial-gradient(circle at 18% 0%, rgb(192 227 245 / 0.42), transparent 26%),
    linear-gradient(180deg, var(--app-bg-soft), var(--app-bg));
}

.app-aside {
  position: sticky;
  top: 0;
  height: 100dvh;
  overflow: auto;
  border-right: 1px solid var(--app-border-soft);
  color: var(--app-text-secondary);
  background: var(--app-secondary-soft);
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  height: 72px;
  padding: 0 16px;
  border-bottom: 1px solid var(--app-border-soft);
}

.brand__mark {
  display: grid;
  width: 38px;
  height: 38px;
  place-items: center;
  border: 1px solid var(--app-primary-dark);
  border-radius: 12px;
  color: var(--app-text);
  background: var(--app-primary);
  font-size: 20px;
  font-weight: 700;
  box-shadow: var(--app-shadow-primary);
}

.brand__title {
  color: var(--app-text);
  font-size: 16px;
  font-weight: 700;
}

.brand__subtitle {
  margin-top: 2px;
  color: var(--app-muted);
  font-size: 12px;
}

.side-menu {
  border-right: 0;
  padding: 12px;
  background: transparent;
}

.side-menu :deep(.el-menu-item) {
  position: relative;
  height: 42px;
  margin-bottom: 6px;
  border-radius: var(--app-radius-sm);
  color: var(--app-text-secondary);
  font-size: 14px;
  transition: all 160ms ease;
}

.side-menu :deep(.el-menu-item:hover) {
  color: var(--app-text);
  background: rgb(255 236 142 / 0.42);
}

.side-menu :deep(.el-menu-item.is-active) {
  color: var(--app-text);
  background: var(--app-primary-soft);
  font-weight: 600;
}

.side-menu :deep(.el-menu-item.is-active::before) {
  position: absolute;
  left: 0;
  width: 4px;
  height: 20px;
  border-radius: 999px;
  background: var(--app-primary-dark);
  content: "";
}

.app-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 64px;
  border-bottom: 1px solid var(--app-border-soft);
  background: var(--app-surface-warm);
}

.header-clock {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  height: 36px;
  padding: 0 12px;
  border: 1px solid var(--app-border);
  border-radius: var(--app-radius-sm);
  color: var(--app-text-secondary);
  background: rgb(255 255 255 / 0.55);
  font-size: 13px;
  font-weight: 600;
}

.header-clock .el-icon {
  color: var(--app-primary-dark);
}

.user-box {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-button {
  display: flex;
  align-items: center;
  gap: 8px;
  height: 40px;
  padding: 0 10px;
  border: 1px solid var(--app-border);
  border-radius: var(--app-radius-sm);
  color: var(--app-text);
  background: var(--app-surface);
  cursor: pointer;
  transition: all 160ms ease;
}

.user-button:hover {
  border-color: var(--app-secondary-dark);
  background: var(--app-bg-soft);
}

.user-button :deep(.el-avatar) {
  color: var(--app-text);
  background: var(--app-primary-soft);
}

.app-main {
  padding: 24px;
}

@media (max-width: 860px) {
  .app-shell {
    display: block;
  }

  .app-aside {
    position: static;
    width: 100% !important;
    height: auto;
    border-right: 0;
    border-bottom: 1px solid var(--app-border-soft);
  }

  .side-menu {
    display: flex;
    overflow-x: auto;
    padding: 8px 12px 12px;
  }

  .app-header {
    height: auto;
    align-items: stretch;
    flex-direction: column;
    gap: 12px;
    padding: 14px;
  }

  .header-clock {
    justify-content: center;
    width: 100%;
  }

  .app-main {
    padding: 16px;
  }
}
</style>
