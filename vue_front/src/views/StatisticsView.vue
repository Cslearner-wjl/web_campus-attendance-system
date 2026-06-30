<template>
  <div class="page">
    <PageHeader
      title="统计分析"
      :description="userStore.roleCode === 'STUDENT' ? '查看个人出勤汇总和考勤明细。' : '按班级、任务和学生维度查询后端统计结果。'"
    />

    <template v-if="userStore.roleCode === 'STUDENT'">
      <div class="metric-grid">
        <StatCard label="总记录" :value="studentStats?.totalCount || 0" hint="个人考勤记录数" :icon="DataLine" tone="primary" />
        <StatCard label="已签到" :value="studentStats?.signedCount || 0" hint="包含正常签到和补签" :icon="CircleCheck" tone="success" />
        <StatCard label="超时未签" :value="studentStats?.timeoutUnsignedCount || 0" hint="未通过补签的记录" :icon="Warning" tone="danger" />
        <StatCard label="出勤率" :value="formatPercent(studentStats?.attendanceRate)" hint="由后端统计接口返回" :icon="TrendCharts" tone="warning" />
      </div>
      <section class="surface table-card">
        <div class="table-toolbar">
          <strong>个人考勤明细</strong>
        </div>
        <el-table v-loading="loading" :data="studentStats?.details || []" empty-text="暂无明细">
          <el-table-column prop="taskTitle" label="任务" min-width="180" show-overflow-tooltip />
          <el-table-column prop="className" label="班级" min-width="130" />
          <el-table-column label="记录状态" width="120">
            <template #default="{ row }">
              <StatusTag kind="record" :value="row.recordStatus" />
            </template>
          </el-table-column>
          <el-table-column label="签到类型" width="120">
            <template #default="{ row }">
              <StatusTag kind="signType" :value="row.signType" />
            </template>
          </el-table-column>
          <el-table-column label="签到时间" width="150">
            <template #default="{ row }">{{ formatDateTime(row.signTime) }}</template>
          </el-table-column>
          <el-table-column label="任务时间" min-width="260">
            <template #default="{ row }">
              {{ formatDateTime(row.startTime) }} 至 {{ formatDateTime(row.endTime) }}
            </template>
          </el-table-column>
        </el-table>
      </section>
    </template>

    <template v-else>
      <section class="surface section-panel section-panel--student">
        <div class="section-heading">
          <div>
            <strong>学生明细查询</strong>
            <span>独立查询学生全部考勤记录，不受班级和任务筛选影响</span>
          </div>
        </div>
        <div class="student-query-bar">
          <el-input v-model.trim="studentKeyword" placeholder="学生ID / 学号 / 姓名" clearable />
          <div class="student-query-actions">
            <el-button type="primary" @click="loadStudentStatistics">查询学生</el-button>
            <el-button @click="clearStudentStatistics">清空学生</el-button>
          </div>
        </div>
      </section>

      <section class="surface stats-area">
        <div class="stats-area__accent"></div>
        <div class="stats-area__body">
          <div class="section-heading">
            <div>
              <strong>班级任务统计</strong>
              <span>按班级或任务查看出勤率、签到构成和任务图表</span>
            </div>
          </div>
          <div class="stats-filter-row">
            <el-select v-model="selectedClassId" placeholder="选择班级统计" clearable filterable>
              <el-option
                v-for="clazz in classes"
                :key="clazz.id"
                :label="clazz.className"
                :value="clazz.id"
              />
            </el-select>
            <el-select
              v-model="selectedTaskId"
              :placeholder="selectedClassId ? '选择该班级任务' : '选择任务统计'"
              clearable
              filterable
            >
              <el-option
                v-for="task in filteredTasks"
                :key="task.id"
                :label="`${task.title}（${task.className}）`"
                :value="task.id"
              />
            </el-select>
            <div class="stats-filter-actions">
              <el-button type="primary" @click="loadSelectedStatistics">查询统计</el-button>
              <el-button @click="reset">重置</el-button>
            </div>
          </div>

          <div class="metric-grid stats-metrics">
            <StatCard label="班级出勤率" :value="formatPercent(classStats?.attendanceRate)" hint="选择班级后展示" :icon="School" tone="primary" />
            <StatCard label="任务出勤率" :value="formatPercent(taskStats?.attendanceRate)" hint="选择任务后展示" :icon="DataLine" tone="success" />
            <StatCard label="正常签到" :value="activeStats?.normalCount || 0" hint="当前统计对象" :icon="CircleCheck" tone="warning" />
            <StatCard label="补签通过" :value="activeStats?.makeupCount || 0" hint="当前统计对象" :icon="TrendCharts" tone="danger" />
          </div>

          <div class="two-column stats-content" :class="{ 'stats-content--single': !selectedTaskId }">
            <section class="surface table-card stats-detail-card">
              <div class="table-toolbar">
                <strong>统计详情</strong>
              </div>
              <el-descriptions v-loading="loading" class="stats-description" :column="1" border>
                <el-descriptions-item label="统计对象">
                  {{ activeStatsTitle }}
                </el-descriptions-item>
                <el-descriptions-item label="总记录">{{ activeStats?.totalCount ?? '-' }}</el-descriptions-item>
                <el-descriptions-item label="已签到">{{ activeStats?.signedCount ?? '-' }}</el-descriptions-item>
                <el-descriptions-item label="待签到">{{ activeStats?.pendingCount ?? '-' }}</el-descriptions-item>
                <el-descriptions-item label="超时未签">{{ activeStats?.timeoutUnsignedCount ?? '-' }}</el-descriptions-item>
                <el-descriptions-item label="正常签到">{{ activeStats?.normalCount ?? '-' }}</el-descriptions-item>
                <el-descriptions-item label="补签">{{ activeStats?.makeupCount ?? '-' }}</el-descriptions-item>
                <el-descriptions-item label="出勤率">{{ formatPercent(activeStats?.attendanceRate) }}</el-descriptions-item>
              </el-descriptions>
            </section>

            <section v-if="selectedTaskId" v-loading="loading" class="surface chart-card">
              <div class="table-toolbar">
                <strong>任务图表</strong>
                <span class="muted">选择任务后显示</span>
              </div>
              <div v-show="taskChart" ref="chartRef" class="chart"></div>
              <EmptyState v-if="!taskChart && !loading" description="暂无任务图表数据" />
            </section>
          </div>
        </div>
      </section>

      <el-dialog
        v-model="studentDetailDialogVisible"
        :title="studentDetailTitle"
        width="92vw"
        align-center
        class="wide-dialog"
      >
        <div class="student-detail-summary">
          <span class="muted">共 {{ studentStats?.details?.length || 0 }} 条记录</span>
        </div>
        <div class="dialog-table-body">
          <el-table :data="studentStats?.details || []" empty-text="该学生暂无考勤记录" size="small">
            <el-table-column prop="taskTitle" label="任务" min-width="220" show-overflow-tooltip />
            <el-table-column prop="className" label="班级" width="120" />
            <el-table-column label="记录状态" width="104">
              <template #default="{ row }">
                <StatusTag kind="record" :value="row.recordStatus" />
              </template>
            </el-table-column>
            <el-table-column label="签到类型" width="104">
              <template #default="{ row }">
                <StatusTag kind="signType" :value="row.signType" />
              </template>
            </el-table-column>
            <el-table-column label="签到时间" width="138">
              <template #default="{ row }">{{ formatDateTime(row.signTime) }}</template>
            </el-table-column>
            <el-table-column label="任务时间" min-width="260">
              <template #default="{ row }">
                {{ formatDateTime(row.startTime) }} 至 {{ formatDateTime(row.endTime) }}
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-dialog>
    </template>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts/core'
import { BarChart, PieChart } from 'echarts/charts'
import { GridComponent, LegendComponent, TooltipComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { CircleCheck, DataLine, School, TrendCharts, Warning } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import StatCard from '@/components/StatCard.vue'
import StatusTag from '@/components/StatusTag.vue'
import EmptyState from '@/components/EmptyState.vue'
import { listClasses } from '@/api/class'
import { listTasks } from '@/api/task'
import {
  getClassStatistics,
  getMyStatistics,
  searchStudentStatistics,
  getTaskChart,
  getTaskStatistics
} from '@/api/statistics'
import { useUserStore } from '@/store/user'
import { formatDateTime, formatPercent } from '@/utils/format'
import { statusMeta } from '@/utils/status'

echarts.use([BarChart, PieChart, GridComponent, LegendComponent, TooltipComponent, CanvasRenderer])

const userStore = useUserStore()
const loading = ref(false)
const classes = ref([])
const tasks = ref([])
const selectedClassId = ref(null)
const selectedTaskId = ref(null)
const studentKeyword = ref('')
const classStats = ref(null)
const taskStats = ref(null)
const studentStats = ref(null)
const studentDetailDialogVisible = ref(false)
const taskChart = ref(null)
const chartRef = ref()
let chartInstance = null

const selectedClass = computed(() => classes.value.find((item) => sameId(item.id, selectedClassId.value)))
const studentDetailTitle = computed(() => {
  if (!studentStats.value) {
    return '学生考勤明细'
  }
  return `${studentStats.value.realName} 的全部考勤明细`
})
const activeStats = computed(() => taskStats.value || classStats.value)
const activeStatsTitle = computed(() => {
  if (taskStats.value) return taskStats.value.taskTitle || '任务统计'
  if (classStats.value) return classStats.value.className || '班级统计'
  return '请选择查询条件'
})
const filteredTasks = computed(() => {
  if (!selectedClassId.value) {
    return tasks.value
  }
  return tasks.value.filter((task) => sameId(task.classId, selectedClassId.value))
})

onMounted(async () => {
  if (userStore.roleCode === 'STUDENT') {
    await loadStudentSelf()
  } else {
    await Promise.all([loadClasses(), loadTasksForSelect()])
  }
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeChart)
  disposeChart()
})

watch(taskChart, renderChart, { flush: 'post' })
watch(selectedClassId, () => {
  classStats.value = null
  if (selectedTaskId.value && !taskBelongsToSelectedClass(selectedTaskId.value)) {
    clearTaskStatistics()
    selectedTaskId.value = null
  }
})

watch(selectedTaskId, () => {
  clearTaskStatistics()
})

watch(studentKeyword, () => {
  studentStats.value = null
  studentDetailDialogVisible.value = false
})

async function loadStudentSelf() {
  loading.value = true
  try {
    studentStats.value = await getMyStatistics()
  } finally {
    loading.value = false
  }
}

async function loadClasses() {
  const data = await listClasses({ pageNum: 1, pageSize: 100, status: 1 })
  classes.value = data?.list || []
}

async function loadTasksForSelect() {
  const data = await listTasks({ pageNum: 1, pageSize: 100, status: 'NORMAL' })
  tasks.value = data?.list || []
}

async function loadSelectedStatistics() {
  if (selectedTaskId.value && !taskBelongsToSelectedClass(selectedTaskId.value)) {
    ElMessage.warning('当前任务不属于所选班级，请重新选择任务')
    clearTaskStatistics()
    selectedTaskId.value = null
    return
  }
  loading.value = true
  try {
    classStats.value = selectedClassId.value ? await getClassStatistics(selectedClassId.value) : null
    taskStats.value = selectedTaskId.value ? await getTaskStatistics(selectedTaskId.value) : null
    taskChart.value = selectedTaskId.value ? await getTaskChart(selectedTaskId.value) : null
  } finally {
    loading.value = false
  }
}

async function loadStudentStatistics() {
  if (!studentKeyword.value) {
    ElMessage.warning('请输入学生ID、学号或姓名')
    return
  }
  loading.value = true
  try {
    studentStats.value = await searchStudentStatistics(studentKeyword.value)
    studentDetailDialogVisible.value = true
  } finally {
    loading.value = false
  }
}

function reset() {
  selectedClassId.value = null
  selectedTaskId.value = null
  classStats.value = null
  taskStats.value = null
  taskChart.value = null
  disposeChart()
}

function clearStudentStatistics() {
  studentKeyword.value = ''
  studentStats.value = null
  studentDetailDialogVisible.value = false
}

function clearTaskStatistics() {
  taskStats.value = null
  taskChart.value = null
  disposeChart()
}

function sameId(left, right) {
  return String(left) === String(right)
}

function taskBelongsToSelectedClass(taskId) {
  if (!selectedClassId.value || !taskId) {
    return true
  }
  const task = tasks.value.find((item) => sameId(item.id, taskId))
  return Boolean(task && sameId(task.classId, selectedClassId.value))
}

function chartValue(items, name) {
  return Number((items || []).find((item) => item.name === name)?.value || 0)
}

function buildAttendanceResultChartData() {
  const signTypeItems = taskChart.value?.signTypeItems || []
  const statusItems = taskChart.value?.statusItems || []
  return [
    { name: '正常签到', value: chartValue(signTypeItems, 'NORMAL') },
    { name: '补签', value: chartValue(signTypeItems, 'MAKEUP') },
    { name: '超时未签', value: chartValue(statusItems, 'TIMEOUT_UNSIGNED') },
    { name: '待签到', value: chartValue(statusItems, 'PENDING') }
  ].filter((item) => item.value > 0)
}

async function renderChart() {
  await nextTick()
  if (!chartRef.value) {
    return
  }
  if (!taskChart.value) {
    disposeChart()
    return
  }
  if (chartInstance && chartInstance.getDom() !== chartRef.value) {
    disposeChart()
  }
  if (!chartInstance) {
    chartInstance = echarts.init(chartRef.value)
    window.addEventListener('resize', resizeChart)
  }
  const resultData = buildAttendanceResultChartData()
  const hasResultData = resultData.length > 0
  const series = [
    {
      name: '记录状态',
      type: 'bar',
      barWidth: 34,
      data: (taskChart.value.statusItems || []).map((item) => item.value)
    }
  ]
  if (hasResultData) {
    series.push({
      name: '考勤结果',
      type: 'pie',
      radius: ['32%', '48%'],
      center: ['76%', '42%'],
      avoidLabelOverlap: true,
      label: {
        formatter: '{b}'
      },
      labelLine: {
        length: 12,
        length2: 8
      },
      data: resultData
    })
  }
  chartInstance.setOption({
    color: ['#b45309', '#16a34a', '#dc2626', '#f59e0b', '#64748b'],
    tooltip: { trigger: 'item' },
    legend: { bottom: 0 },
    grid: {
      left: 44,
      right: hasResultData ? '52%' : 24,
      top: 32,
      bottom: 56
    },
    xAxis: {
      type: 'category',
      data: (taskChart.value.statusItems || []).map((item) => statusMeta('record', item.name).label)
    },
    yAxis: { type: 'value', minInterval: 1 },
    series
  }, true)
  resizeChart()
}

function resizeChart() {
  chartInstance?.resize()
}

function disposeChart() {
  if (!chartInstance) {
    return
  }
  window.removeEventListener('resize', resizeChart)
  chartInstance.dispose()
  chartInstance = null
}
</script>

<style scoped>
.chart-card {
  height: 100%;
  min-height: 360px;
  padding: 4px 16px 16px;
  border-color: #d6a35f;
  background: #fffaf0;
  box-shadow: 0 8px 24px rgb(120 53 15 / 0.08);
}

.chart-card .table-toolbar strong {
  color: #78350f;
}

.chart {
  width: 100%;
  height: 280px;
}

.section-panel {
  padding: 18px 20px;
}

.section-panel--student {
  border-left: 5px solid #b45309;
  background: linear-gradient(90deg, #fff7ed 0, #fff 42%);
}

.section-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
}

.section-heading strong {
  display: block;
  color: #111827;
  font-size: 18px;
}

.section-heading span {
  display: block;
  margin-top: 4px;
  color: var(--app-muted);
}

.student-query-bar,
.stats-filter-row {
  display: grid;
  grid-template-columns: minmax(240px, 340px) auto;
  gap: 12px;
  align-items: center;
}

.student-query-actions,
.stats-filter-actions {
  display: flex;
  justify-content: flex-start;
  gap: 8px;
}

.stats-filter-row {
  grid-template-columns: minmax(220px, 360px) minmax(260px, 420px) auto;
}

.stats-area {
  display: grid;
  grid-template-columns: 8px minmax(0, 1fr);
  overflow: hidden;
  background: #fffdf5;
}

.stats-area__accent {
  background: #fde68a;
}

.stats-area__body {
  display: flex;
  flex-direction: column;
  gap: 18px;
  padding: 18px 20px 20px;
  background: linear-gradient(90deg, #fffbeb 0, #fffdf5 34%, #fff 100%);
}

.stats-area .section-heading {
  margin-bottom: 0;
}

.stats-metrics {
  padding-top: 0;
}

.stats-content {
  align-items: stretch;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  padding-top: 0;
}

.stats-content--single {
  grid-template-columns: 1fr;
}

.stats-detail-card {
  height: 100%;
  border-color: #d6a35f;
  background: #fffaf0;
  box-shadow: 0 8px 24px rgb(120 53 15 / 0.08);
}

.stats-detail-card .table-toolbar strong {
  color: #78350f;
}

.stats-description :deep(.el-descriptions__table) {
  border-color: #d6a35f;
}

.stats-description :deep(.el-descriptions__cell) {
  border-color: #ead7b8;
}

.stats-description :deep(.el-descriptions__label) {
  width: 160px;
  color: #78350f;
  font-weight: 700;
  background: #fef3c7;
}

.stats-description :deep(.el-descriptions__content) {
  color: #3f2a12;
  background: #fffdf5;
}

.student-detail-summary {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 10px;
}

.dialog-table-body {
  max-height: 70vh;
  overflow-y: auto;
  overflow-x: hidden;
}

.wide-dialog :deep(.el-dialog__body) {
  padding-top: 8px;
}

.wide-dialog :deep(.el-table .cell) {
  padding: 0 8px;
}

@media (max-width: 900px) {
  .student-query-bar,
  .stats-filter-row {
    grid-template-columns: 1fr;
  }

  .student-query-actions,
  .stats-filter-actions {
    justify-content: flex-start;
  }
}
</style>
