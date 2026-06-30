<template>
  <div class="page">
    <PageHeader
      title="我的签到"
      description="学生只能查看和操作自己的考勤记录，时间窗口和重复签到由后端再次校验。"
    />

    <div class="metric-grid">
      <StatCard label="今日任务" :value="todayTasks.length" hint="按开始日期统计" :icon="Calendar" tone="primary" />
      <StatCard label="待签到" :value="pendingCount" hint="进行中且待签到" :icon="Clock" tone="warning" />
      <StatCard label="已签到" :value="signedCount" hint="当前分页个人记录" :icon="CircleCheck" tone="success" />
      <StatCard label="超时未签" :value="timeoutCount" hint="可发起补签申请" :icon="Warning" tone="danger" />
    </div>

    <section class="surface filter-bar">
      <el-input v-model.trim="query.title" placeholder="任务名称" clearable />
      <el-select v-model="query.status" placeholder="持久状态" clearable>
        <el-option label="正常" value="NORMAL" />
        <el-option label="已取消" value="CANCELLED" />
      </el-select>
      <div></div>
      <div></div>
      <div>
        <el-button type="primary" @click="search">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </div>
    </section>

    <section class="task-grid" v-loading="loading">
      <article v-for="task in tasks" :key="task.id" class="task-card surface">
        <div class="task-card__head">
          <div>
            <h3>{{ task.title }}</h3>
            <p>{{ task.className }}</p>
          </div>
          <StatusTag kind="taskDisplay" :value="task.displayStatus" />
        </div>
        <div class="task-card__body">
          <div>
            <span>时间窗口</span>
            <strong>{{ formatDateTime(task.startTime) }} 至 {{ formatDateTime(task.endTime) }}</strong>
          </div>
          <div>
            <span>个人状态</span>
            <StatusTag kind="record" :value="recordOf(task.id)?.status" />
          </div>
          <div>
            <span>签到类型</span>
            <StatusTag kind="signType" :value="recordOf(task.id)?.signType" />
          </div>
        </div>
        <div v-if="task.description" class="task-card__desc">{{ task.description }}</div>
        <div class="task-card__actions">
          <el-button
            v-if="showSign(task)"
            type="primary"
            @click="openSign(task)"
          >
            立即签到
          </el-button>
          <el-button
            v-else-if="showMakeup(task)"
            type="warning"
            @click="openMakeup(task)"
          >
            申请补签
          </el-button>
          <el-tag v-else-if="applicationOf(task.id)" type="warning" effect="light">
            补签{{ statusLabel(applicationOf(task.id).auditStatus) }}
          </el-tag>
          <el-tag v-else type="info" effect="light">
            {{ actionHint(task) }}
          </el-tag>
        </div>
      </article>
    </section>

    <EmptyState v-if="!loading && tasks.length === 0" description="暂无签到任务" />

    <div class="pagination-row">
      <el-pagination
        v-model:current-page="page.pageNum"
        v-model:page-size="page.pageSize"
        background
        layout="total, sizes, prev, pager, next, jumper"
        :page-sizes="[6, 12, 24]"
        :total="page.total"
        @current-change="loadTasks"
        @size-change="loadTasks"
      />
    </div>

    <el-dialog v-model="signDialogVisible" title="签到确认" width="440px">
      <el-form :model="signForm" label-width="86px">
        <el-form-item label="签到位置">
          <el-input v-model.trim="signForm.signLocation" maxlength="255" show-word-limit placeholder="如教学楼A101，可留空" />
        </el-form-item>
        <el-form-item label="签到设备">
          <el-input v-model.trim="signForm.signDevice" maxlength="100" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="signDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitSign">确认签到</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="makeupDrawerVisible" title="提交补签申请" width="540px" align-center>
      <el-form ref="makeupFormRef" :model="makeupForm" :rules="makeupRules" label-width="96px">
        <el-form-item label="任务">
          <span>{{ currentTask?.title }}</span>
        </el-form-item>
        <el-form-item label="补签原因" prop="applicationReason">
          <el-input
            v-model.trim="makeupForm.applicationReason"
            type="textarea"
            maxlength="500"
            show-word-limit
            placeholder="请说明未能正常签到的原因"
          />
        </el-form-item>
        <el-form-item label="证明链接">
          <el-input v-model.trim="makeupForm.proofUrl" maxlength="255" show-word-limit placeholder="可填写图片或材料链接" />
        </el-form-item>
      </el-form>
      <div class="drawer-footer">
        <el-button @click="makeupDrawerVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitApplication">提交申请</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Calendar, CircleCheck, Clock, Warning } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import StatusTag from '@/components/StatusTag.vue'
import StatCard from '@/components/StatCard.vue'
import EmptyState from '@/components/EmptyState.vue'
import { listTaskRecords, listTasks, signTask } from '@/api/task'
import { listMakeupApplications, submitMakeup } from '@/api/makeup'
import { canApplyMakeup, canSignTask, statusMeta } from '@/utils/status'
import { formatDateTime, sameDay } from '@/utils/format'

const loading = ref(false)
const saving = ref(false)
const signDialogVisible = ref(false)
const makeupDrawerVisible = ref(false)
const makeupFormRef = ref()
const tasks = ref([])
const recordsByTaskId = ref({})
const applications = ref([])
const currentTask = ref(null)

const query = reactive({
  title: '',
  status: ''
})

const page = reactive({
  total: 0,
  pageNum: 1,
  pageSize: 6
})

const signForm = reactive({
  signLocation: '',
  signDevice: ''
})

const makeupForm = reactive({
  recordId: null,
  applicationReason: '',
  proofUrl: ''
})

const makeupRules = {
  applicationReason: [
    { required: true, message: '请输入补签原因', trigger: 'blur' },
    { max: 500, message: '长度不能超过500', trigger: 'blur' }
  ]
}

const todayTasks = computed(() => tasks.value.filter((item) => sameDay(item.startTime)))
const personalRecords = computed(() => Object.values(recordsByTaskId.value).filter(Boolean))
const pendingCount = computed(() => tasks.value.filter((item) => showSign(item)).length)
const signedCount = computed(() => personalRecords.value.filter((item) => item.status === 'SIGNED').length)
const timeoutCount = computed(() => personalRecords.value.filter((item) => item.status === 'TIMEOUT_UNSIGNED').length)

onMounted(loadTasks)

function recordOf(taskId) {
  return recordsByTaskId.value[taskId]
}

function applicationOf(taskId) {
  const record = recordOf(taskId)
  if (!record) return null
  return applications.value.find((item) => item.recordId === record.id)
}

function statusLabel(status) {
  return statusMeta('audit', status).label
}

function showSign(task) {
  const record = recordOf(task.id)
  return canSignTask(task) && record?.status === 'PENDING'
}

function showMakeup(task) {
  const record = recordOf(task.id)
  return task.status === 'NORMAL' && canApplyMakeup(record) && !applicationOf(task.id)
}

function actionHint(task) {
  const record = recordOf(task.id)
  if (task.status === 'CANCELLED') return '任务已取消'
  if (record?.status === 'SIGNED') return '已完成'
  if (task.displayStatus === 'NOT_STARTED') return '未到签到时间'
  if (task.displayStatus === 'ENDED' && record?.status === 'PENDING') return '等待结算'
  if (task.displayStatus === 'ENDED') return '已结束'
  return '暂无可操作'
}

async function loadTasks() {
  loading.value = true
  try {
    const data = await listTasks({
      ...query,
      pageNum: page.pageNum,
      pageSize: page.pageSize
    })
    tasks.value = data?.list || []
    page.total = data?.total || 0
    await Promise.all([loadRecordsForTasks(), loadApplications()])
  } finally {
    loading.value = false
  }
}

async function loadRecordsForTasks() {
  const entries = await Promise.all(tasks.value.map(async (task) => {
    const records = await listTaskRecords(task.id)
    return [task.id, records?.[0] || null]
  }))
  recordsByTaskId.value = Object.fromEntries(entries)
}

async function loadApplications() {
  const data = await listMakeupApplications({ pageNum: 1, pageSize: 100 })
  applications.value = data?.list || []
}

function search() {
  page.pageNum = 1
  loadTasks()
}

function reset() {
  query.title = ''
  query.status = ''
  search()
}

function openSign(task) {
  currentTask.value = task
  signForm.signLocation = ''
  signForm.signDevice = window.navigator.userAgent.slice(0, 100)
  signDialogVisible.value = true
}

async function submitSign() {
  saving.value = true
  try {
    await signTask(currentTask.value.id, signForm)
    ElMessage.success('签到成功')
    signDialogVisible.value = false
    loadTasks()
  } finally {
    saving.value = false
  }
}

function openMakeup(task) {
  currentTask.value = task
  const record = recordOf(task.id)
  makeupForm.recordId = record.id
  makeupForm.applicationReason = ''
  makeupForm.proofUrl = ''
  makeupDrawerVisible.value = true
}

async function submitApplication() {
  await makeupFormRef.value.validate()
  saving.value = true
  try {
    await submitMakeup(makeupForm)
    ElMessage.success('补签申请已提交')
    makeupDrawerVisible.value = false
    loadTasks()
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.task-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.task-card {
  padding: 18px;
}

.task-card__head {
  display: flex;
  justify-content: space-between;
  gap: 12px;
}

.task-card h3 {
  margin: 0;
  color: #0f172a;
  font-size: 18px;
}

.task-card p {
  margin: 8px 0 0;
  color: #64748b;
}

.task-card__body {
  display: grid;
  gap: 10px;
  margin-top: 18px;
}

.task-card__body div {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 10px 0;
  border-top: 1px solid #edf2f7;
}

.task-card__body span {
  color: #64748b;
}

.task-card__body strong {
  text-align: right;
  color: #111827;
  font-weight: 600;
}

.task-card__desc {
  margin-top: 14px;
  padding: 12px;
  border-radius: 8px;
  color: #475569;
  background: #f8fafc;
  font-size: 13px;
}

.task-card__actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

@media (max-width: 900px) {
  .task-grid {
    grid-template-columns: 1fr;
  }
}
</style>
