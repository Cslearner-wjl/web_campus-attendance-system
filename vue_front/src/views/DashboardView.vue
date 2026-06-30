<template>
  <div class="dashboard-page page">
    <section class="dashboard-welcome surface">
      <div class="dashboard-welcome__content">
        <div class="dashboard-kicker">{{ roleLabel }}工作台</div>
        <h1>{{ greeting }}，{{ userStore.displayName }}</h1>
        <p>{{ description }}</p>
        <div class="dashboard-actions">
          <el-button type="primary" @click="router.push(taskPath)">
            <el-icon><Calendar /></el-icon>
            {{ taskActionText }}
          </el-button>
          <el-button @click="router.push('/statistics')">
            <el-icon><DataAnalysis /></el-icon>
            查看统计
          </el-button>
        </div>
      </div>
      <div class="dashboard-focus">
        <div class="dashboard-focus__top">
          <span>{{ focusTitle }}</span>
          <el-icon><Clock /></el-icon>
        </div>
        <div class="dashboard-focus__rows">
          <div v-for="item in focusMetrics" :key="item.label">
            <span>{{ item.label }}</span>
            <strong>{{ item.value }}</strong>
          </div>
        </div>
      </div>
    </section>

    <div class="metric-grid">
      <StatCard
        v-for="item in metrics"
        :key="item.label"
        :label="item.label"
        :value="item.value"
        :hint="item.hint"
        :icon="item.icon"
        :tone="item.tone"
      />
    </div>

    <section class="surface system-flow">
      <div class="system-flow__header">
        <div>
          <strong>系统完整流程</strong>
          <p>从身份认证到签到、结算、补签审核和统计归档，形成可追踪的考勤闭环。</p>
        </div>
        <el-button text type="primary" @click="router.push(taskPath)">
          进入当前任务
          <el-icon><ArrowRight /></el-icon>
        </el-button>
      </div>
      <div class="system-flow__steps">
        <article v-for="(item, index) in systemFlowSteps" :key="item.title" class="system-flow__step">
          <div class="system-flow__top">
            <span>{{ String(index + 1).padStart(2, '0') }}</span>
            <el-icon><component :is="item.icon" /></el-icon>
          </div>
          <h3>{{ item.title }}</h3>
          <p>{{ item.description }}</p>
          <em>{{ item.tag }}</em>
        </article>
      </div>
    </section>

    <div class="dashboard-content-grid">
      <section class="surface dashboard-panel dashboard-panel--tasks">
        <div class="dashboard-panel__toolbar">
          <div>
            <strong>{{ userStore.roleCode === 'STUDENT' ? '近期签到任务' : '近期考勤任务' }}</strong>
            <p>{{ taskPanelHint }}</p>
          </div>
          <el-button text type="primary" @click="router.push(taskPath)">
            查看全部
            <el-icon><ArrowRight /></el-icon>
          </el-button>
        </div>
        <el-table v-loading="loading" :data="tasks">
          <el-table-column prop="title" label="任务名称" min-width="180" show-overflow-tooltip />
          <el-table-column prop="className" label="班级" min-width="120" show-overflow-tooltip />
          <el-table-column label="任务状态" width="110">
            <template #default="{ row }">
              <StatusTag kind="taskDisplay" :value="row.displayStatus" />
            </template>
          </el-table-column>
          <el-table-column label="开始时间" width="150">
            <template #default="{ row }">{{ formatDateTime(row.startTime) }}</template>
          </el-table-column>
          <template #empty>
            <div class="dashboard-empty">
              <span></span>
              <p>暂无任务</p>
            </div>
          </template>
        </el-table>
      </section>

      <section class="surface dashboard-panel">
        <div class="dashboard-panel__toolbar">
          <div>
            <strong>{{ makeupTitle }}</strong>
            <p>{{ makeupPanelHint }}</p>
          </div>
          <el-button text type="primary" @click="router.push('/makeup')">
            进入处理
            <el-icon><ArrowRight /></el-icon>
          </el-button>
        </div>
        <div class="makeup-summary">
          <el-icon><Files /></el-icon>
          <div>
            <strong>{{ pendingMakeupCount }}</strong>
            <span>{{ userStore.roleCode === 'STUDENT' ? '进行中的补签申请' : '待处理申请' }}</span>
          </div>
        </div>
        <el-table v-loading="loading" :data="makeups">
          <el-table-column prop="taskTitle" label="任务" min-width="160" show-overflow-tooltip />
          <el-table-column prop="studentName" label="学生" width="90" />
          <el-table-column label="审核状态" width="130">
            <template #default="{ row }">
              <StatusTag kind="audit" :value="row.auditStatus" />
            </template>
          </el-table-column>
          <template #empty>
            <div class="dashboard-empty">
              <span></span>
              <p>暂无补签申请</p>
            </div>
          </template>
        </el-table>
      </section>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  ArrowRight,
  Calendar,
  CircleCheck,
  Clock,
  DataAnalysis,
  Files,
  School
} from '@element-plus/icons-vue'
import StatCard from '@/components/StatCard.vue'
import StatusTag from '@/components/StatusTag.vue'
import { listTasks } from '@/api/task'
import { listMakeupApplications } from '@/api/makeup'
import { listClasses } from '@/api/class'
import { getMyStatistics } from '@/api/statistics'
import { useUserStore } from '@/store/user'
import { formatDateTime, sameDay, formatPercent } from '@/utils/format'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const tasks = ref([])
const makeups = ref([])
const classTotal = ref(0)
const studentStats = ref(null)

const taskPath = computed(() => userStore.roleCode === 'STUDENT' ? '/student-tasks' : '/tasks')
const roleLabel = computed(() => {
  if (userStore.roleCode === 'STUDENT') return '学生'
  if (userStore.roleCode === 'TEACHER') return '考勤管理员'
  return '系统管理员'
})
const greeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 12) return '上午好'
  if (hour < 18) return '下午好'
  return '晚上好'
})
const description = computed(() => {
  if (userStore.roleCode === 'STUDENT') {
    return '查看个人签到任务、补签进度和出勤统计。'
  }
  if (userStore.roleCode === 'TEACHER') {
    return '管理负责班级的考勤任务、签到记录和补签初审。'
  }
  return '管理全局用户、班级、考勤任务和补签复核。'
})
const taskActionText = computed(() => userStore.roleCode === 'STUDENT' ? '查看我的签到' : '管理考勤任务')
const taskPanelHint = computed(() => {
  if (userStore.roleCode === 'STUDENT') return '按开始时间展示最近的个人签到任务'
  return '展示当前权限范围内最新考勤任务'
})
const makeupTitle = computed(() => userStore.roleCode === 'STUDENT' ? '我的补签进度' : '补签流程')
const makeupPanelHint = computed(() => {
  if (userStore.roleCode === 'STUDENT') return '查看补签申请审核状态'
  return '跟进初审和复核中的异常记录'
})
const pendingMakeupCount = computed(() => {
  if (userStore.roleCode === 'STUDENT') {
    return makeups.value.filter((item) => !String(item.auditStatus || '').includes('REJECTED') && item.auditStatus !== 'ADMIN_APPROVED').length
  }
  return makeups.value.filter((item) => {
    if (userStore.roleCode === 'TEACHER') return item.auditStatus === 'TEACHER_PENDING'
    return item.auditStatus === 'ADMIN_PENDING'
  }).length
})
const focusTitle = computed(() => userStore.roleCode === 'STUDENT' ? '今日签到关注' : '今日考勤关注')
const focusMetrics = computed(() => metrics.value.slice(0, 2))

const systemFlowSteps = [
  {
    title: '账号登录',
    description: '用户通过账号密码登录，后端签发 JWT，前端保存登录态并按角色进入对应工作台。',
    tag: '认证入口',
    icon: CircleCheck
  },
  {
    title: '权限校验',
    description: '路由、按钮和接口同时校验角色权限，后端继续校验学生本人和教师负责班级范围。',
    tag: '角色和数据权限',
    icon: School
  },
  {
    title: '班级成员',
    description: '管理员维护全局班级，考勤管理员维护自己负责的班级和学生成员关系。',
    tag: '基础数据',
    icon: Files
  },
  {
    title: '创建任务',
    description: '选择班级和签到时间窗口，事务创建考勤任务，并为当前班级成员生成记录快照。',
    tag: '任务快照',
    icon: Calendar
  },
  {
    title: '限时签到',
    description: '学生只能在开始和结束时间之间签到，后端拦截未开始、已结束、重复签到和越权操作。',
    tag: '时间窗口',
    icon: Clock
  },
  {
    title: '任务结算',
    description: '任务结束后执行结算，把仍为 PENDING 的记录批量更新为 TIMEOUT_UNSIGNED。',
    tag: '超时锁定',
    icon: CircleCheck
  },
  {
    title: '补签申请',
    description: '学生只能对自己的超时未签到记录提交一次补签申请，并填写原因和证明说明。',
    tag: '一次申请',
    icon: Files
  },
  {
    title: '教师初审',
    description: '负责班级的考勤管理员先审核补签申请，通过后进入管理员复核，驳回则记录保持超时未签。',
    tag: '一级审核',
    icon: School
  },
  {
    title: '管理员复核',
    description: '系统管理员复核通过后，考勤记录更新为 SIGNED 和 MAKEUP，驳回则不改变原记录状态。',
    tag: '二级审核',
    icon: CircleCheck
  },
  {
    title: '统计归档',
    description: '系统按班级、任务和学生个人输出统计结果，并保留关键操作日志便于追踪。',
    tag: '分析和日志',
    icon: DataAnalysis
  }
]

const metrics = computed(() => {
  if (userStore.roleCode === 'STUDENT') {
    const todayTasks = tasks.value.filter((item) => sameDay(item.startTime))
    const pendingToday = todayTasks.filter((item) => item.displayStatus === 'IN_PROGRESS').length
    return [
      { label: '今日任务', value: todayTasks.length, hint: '按任务开始日期统计', icon: Calendar, tone: 'primary' },
      { label: '可签到', value: pendingToday, hint: '正在进行的任务', icon: CircleCheck, tone: 'success' },
      { label: '超时未签', value: studentStats.value?.timeoutUnsignedCount || 0, hint: '可申请补签', icon: Files, tone: 'danger' },
      { label: '个人出勤率', value: formatPercent(studentStats.value?.attendanceRate), hint: '来自后端统计接口', icon: School, tone: 'warning' }
    ]
  }
  const pendingAudit = makeups.value.filter((item) => {
    if (userStore.roleCode === 'TEACHER') return item.auditStatus === 'TEACHER_PENDING'
    return item.auditStatus === 'ADMIN_PENDING'
  }).length
  return [
    { label: '班级数量', value: classTotal.value, hint: '当前权限范围内', icon: School, tone: 'primary' },
    { label: '近期任务', value: tasks.value.length, hint: '最新分页记录', icon: Calendar, tone: 'success' },
    { label: '待处理补签', value: pendingAudit, hint: '按角色过滤审核状态', icon: Files, tone: 'warning' },
    { label: '进行中任务', value: tasks.value.filter((item) => item.displayStatus === 'IN_PROGRESS').length, hint: '由后端动态计算状态', icon: CircleCheck, tone: 'danger' }
  ]
})

onMounted(loadData)

async function loadData() {
  loading.value = true
  try {
    const taskPage = await listTasks({ pageNum: 1, pageSize: 8 })
    tasks.value = taskPage?.list || []

    const makeupPage = await listMakeupApplications({ pageNum: 1, pageSize: 8 })
    makeups.value = makeupPage?.list || []

    if (userStore.roleCode === 'STUDENT') {
      studentStats.value = await getMyStatistics()
    } else {
      const classPage = await listClasses({ pageNum: 1, pageSize: 1 })
      classTotal.value = classPage?.total || 0
    }
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.dashboard-page {
  max-width: 1280px;
  margin: 0 auto;
}

.dashboard-welcome {
  position: relative;
  display: grid;
  grid-template-columns: minmax(0, 1fr) 310px;
  gap: 24px;
  overflow: hidden;
  padding: 28px;
  border-radius: var(--app-radius-xl);
  background:
    radial-gradient(circle at 72% 14%, rgb(255 236 142 / 0.6), transparent 24%),
    radial-gradient(circle at 8% 16%, rgb(192 227 245 / 0.72), transparent 30%),
    var(--app-secondary-soft);
}

.dashboard-welcome::after {
  position: absolute;
  right: -46px;
  bottom: -62px;
  width: 220px;
  height: 220px;
  border-radius: 999px;
  background: rgb(255 244 184 / 0.58);
  content: "";
  pointer-events: none;
}

.dashboard-welcome__content {
  position: relative;
  z-index: 1;
}

.dashboard-kicker {
  display: inline-flex;
  margin-bottom: 12px;
  padding: 6px 10px;
  border: 1px solid var(--app-border);
  border-radius: 999px;
  color: var(--app-secondary-dark);
  background: var(--app-surface-warm);
  font-size: 12px;
  font-weight: 600;
}

.dashboard-welcome h1 {
  margin: 0;
  color: var(--app-text);
  font-size: clamp(26px, 3vw, 36px);
  font-weight: 700;
  line-height: 1.25;
}

.dashboard-welcome p {
  max-width: 620px;
  margin: 10px 0 0;
  color: var(--app-text-secondary);
  font-size: 15px;
  line-height: 1.75;
}

.dashboard-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 22px;
}

.dashboard-focus {
  position: relative;
  z-index: 1;
  align-self: stretch;
  padding: 18px;
  border: 1px solid var(--app-border-soft);
  border-radius: var(--app-radius-lg);
  background: rgb(255 253 244 / 0.82);
  box-shadow: var(--app-shadow-soft);
}

.dashboard-focus__top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  color: var(--app-muted);
  font-size: 13px;
  font-weight: 600;
}

.dashboard-focus__top .el-icon {
  display: grid;
  width: 34px;
  height: 34px;
  place-items: center;
  border-radius: 999px;
  color: var(--app-primary-dark);
  background: var(--app-primary-soft);
  font-size: 18px;
}

.dashboard-focus__rows {
  display: grid;
  gap: 12px;
  margin-top: 18px;
}

.dashboard-focus__rows div {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 12px;
  border: 1px solid var(--app-border-soft);
  border-radius: var(--app-radius-md);
  background: var(--app-surface);
}

.dashboard-focus__rows span {
  color: var(--app-muted);
  font-size: 13px;
}

.dashboard-focus__rows strong {
  color: var(--app-text);
  font-size: 22px;
  line-height: 1;
}

.dashboard-content-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.35fr) minmax(340px, 0.65fr);
  gap: 16px;
}

.system-flow {
  overflow: hidden;
  padding: 22px;
}

.system-flow__header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
}

.system-flow__header strong {
  color: var(--app-text);
  font-size: 18px;
}

.system-flow__header p {
  max-width: 640px;
  margin: 6px 0 0;
  color: var(--app-muted);
  font-size: 13px;
  line-height: 1.7;
}

.system-flow__steps {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 12px;
}

.system-flow__step {
  position: relative;
  min-height: 176px;
  padding: 15px;
  border: 1px solid var(--app-border-soft);
  border-radius: var(--app-radius-md);
  background:
    linear-gradient(180deg, rgb(255 253 244 / 0.92), rgb(255 249 230 / 0.76)),
    var(--app-surface-warm);
}

.system-flow__step::after {
  position: absolute;
  top: 34px;
  right: -12px;
  width: 12px;
  height: 1px;
  background: var(--app-divider);
  content: "";
}

.system-flow__step:nth-child(5)::after,
.system-flow__step:nth-child(10)::after {
  display: none;
}

.system-flow__top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.system-flow__top span {
  color: var(--app-faint);
  font-size: 12px;
  font-weight: 700;
}

.system-flow__top .el-icon {
  display: grid;
  width: 34px;
  height: 34px;
  place-items: center;
  border-radius: 12px;
  color: var(--app-secondary-dark);
  background: var(--app-secondary-soft);
  font-size: 18px;
}

.system-flow__step h3 {
  margin: 14px 0 0;
  color: var(--app-text);
  font-size: 15px;
  font-weight: 700;
}

.system-flow__step p {
  margin: 8px 0 0;
  color: var(--app-text-secondary);
  font-size: 12px;
  line-height: 1.65;
}

.system-flow__step em {
  display: inline-flex;
  margin-top: 12px;
  padding: 4px 8px;
  border-radius: 999px;
  color: #8a6a24;
  background: var(--app-warning-soft);
  font-size: 12px;
  font-style: normal;
  font-weight: 600;
}

.dashboard-panel {
  overflow: hidden;
  padding: 4px 16px 16px;
}

.dashboard-panel__toolbar {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 14px;
  padding: 14px 0;
}

.dashboard-panel__toolbar strong {
  color: var(--app-text);
  font-size: 16px;
}

.dashboard-panel__toolbar p {
  margin: 5px 0 0;
  color: var(--app-muted);
  font-size: 12px;
  line-height: 1.5;
}

.makeup-summary {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 14px;
  padding: 14px;
  border: 1px solid var(--app-warning);
  border-radius: var(--app-radius-md);
  background: var(--app-warning-soft);
}

.makeup-summary .el-icon {
  display: grid;
  width: 40px;
  height: 40px;
  place-items: center;
  border-radius: 12px;
  color: #8a6a24;
  background: var(--app-surface-warm);
  font-size: 22px;
}

.makeup-summary strong,
.makeup-summary span {
  display: block;
}

.makeup-summary strong {
  color: var(--app-text);
  font-size: 26px;
  line-height: 1.1;
}

.makeup-summary span {
  margin-top: 2px;
  color: #8a6a24;
  font-size: 13px;
}

.dashboard-empty {
  display: grid;
  min-height: 132px;
  place-items: center;
  color: var(--app-muted);
}

.dashboard-empty span {
  width: 54px;
  height: 54px;
  border-radius: 999px 999px 18px 999px;
  background:
    linear-gradient(135deg, var(--app-secondary-soft) 0 52%, var(--app-primary-soft) 52% 100%);
}

.dashboard-empty p {
  margin: 8px 0 0;
  font-size: 13px;
}

@media (max-width: 1080px) {
  .dashboard-welcome,
  .dashboard-content-grid {
    grid-template-columns: 1fr;
  }

  .dashboard-focus {
    max-width: 520px;
  }

  .system-flow__steps {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .system-flow__step::after {
    display: none;
  }
}

@media (max-width: 720px) {
  .dashboard-welcome {
    padding: 22px;
  }

  .dashboard-actions .el-button {
    width: 100%;
  }

  .dashboard-panel__toolbar {
    align-items: stretch;
    flex-direction: column;
  }

  .system-flow {
    padding: 18px;
  }

  .system-flow__header {
    flex-direction: column;
  }

  .system-flow__header .el-button {
    width: 100%;
  }

  .system-flow__steps {
    grid-template-columns: 1fr;
  }

  .system-flow__step {
    min-height: auto;
  }
}
</style>
