<template>
  <div class="page">
    <PageHeader
      title="考勤任务"
      description="创建任务后由后端按当前班级成员生成记录快照，任务展示状态由后端动态计算。"
    >
      <template #actions>
        <el-button type="primary" @click="openCreate">创建任务</el-button>
      </template>
    </PageHeader>

    <section class="surface filter-bar">
      <el-input v-model.trim="query.title" placeholder="任务名称" clearable />
      <el-select v-model="query.classId" placeholder="班级" clearable filterable>
        <el-option
          v-for="clazz in classes"
          :key="clazz.id"
          :label="clazz.className"
          :value="clazz.id"
        />
      </el-select>
      <el-select v-model="query.status" placeholder="持久状态" clearable>
        <el-option label="正常" value="NORMAL" />
        <el-option label="已取消" value="CANCELLED" />
      </el-select>
      <div></div>
      <div>
        <el-button type="primary" @click="search">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </div>
    </section>

    <section class="surface table-card">
      <div class="table-toolbar">
        <strong>任务列表</strong>
        <span class="muted">共 {{ page.total }} 条</span>
      </div>
      <el-table v-loading="loading" :data="tasks" empty-text="暂无任务" style="width: 100%">
        <el-table-column prop="title" label="任务名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="className" label="班级" min-width="130" show-overflow-tooltip />
        <el-table-column label="展示状态" width="110">
          <template #default="{ row }">
            <StatusTag kind="taskDisplay" :value="row.displayStatus" />
          </template>
        </el-table-column>
        <el-table-column label="持久状态" width="110">
          <template #default="{ row }">
            <StatusTag kind="taskPersist" :value="row.status" />
          </template>
        </el-table-column>
        <el-table-column label="时间窗口" min-width="240">
          <template #default="{ row }">
            {{ formatDateTime(row.startTime) }} 至 {{ formatDateTime(row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column label="记录" width="120">
          <template #default="{ row }">
            <span class="success-text">{{ row.signedCount || 0 }}</span>
            /
            <span>{{ row.totalCount || 0 }}</span>
            <span class="muted"> 已签</span>
          </template>
        </el-table-column>
        <el-table-column prop="creatorName" label="创建人" width="96" show-overflow-tooltip />
        <el-table-column label="操作" width="210">
          <template #default="{ row }">
            <div class="task-actions">
              <el-button link type="primary" @click="openRecords(row)">记录</el-button>
              <el-button v-if="canEditTask(row)" link type="primary" @click="openEdit(row)">编辑</el-button>
              <el-button v-if="canSettleTask(row)" link type="warning" @click="settle(row)">结算</el-button>
              <el-button v-if="row.status === 'NORMAL'" link type="danger" @click="openCancel(row)">取消</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-row">
        <el-pagination
          v-model:current-page="page.pageNum"
          v-model:page-size="page.pageSize"
          background
          layout="total, sizes, prev, pager, next, jumper"
          :page-sizes="[10, 20, 50]"
          :total="page.total"
          @current-change="loadTasks"
          @size-change="loadTasks"
        />
      </div>
    </section>

    <el-dialog v-model="taskDrawerVisible" :title="editingId ? '编辑任务' : '创建任务'" width="560px" align-center>
      <el-form ref="taskFormRef" :model="form" :rules="rules" label-width="96px">
        <el-form-item label="班级" prop="classId">
          <el-select v-model="form.classId" placeholder="请选择班级" filterable :disabled="Boolean(editingId)">
            <el-option
              v-for="clazz in classes"
              :key="clazz.id"
              :label="`${clazz.className} (${clazz.memberCount || 0}人)`"
              :value="clazz.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="任务名称" prop="title">
          <el-input v-model.trim="form.title" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker
            v-model="form.startTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            format="YYYY-MM-DD HH:mm"
            placeholder="选择开始时间"
          />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker
            v-model="form.endTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            format="YYYY-MM-DD HH:mm"
            placeholder="选择结束时间"
          />
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model.trim="form.description" type="textarea" maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <div class="drawer-footer">
        <el-button @click="taskDrawerVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitTask">保存</el-button>
      </div>
    </el-dialog>

    <el-dialog
      v-model="recordDrawerVisible"
      :title="recordTitle"
      width="96vw"
      align-center
      class="wide-dialog"
    >
      <div class="dialog-table-body">
        <el-table v-loading="recordLoading" :data="records" empty-text="暂无考勤记录" size="small">
          <el-table-column prop="studentNo" label="学号" width="112" />
          <el-table-column prop="realName" label="姓名" width="96" show-overflow-tooltip />
          <el-table-column label="记录状态" width="104">
            <template #default="{ row }">
              <StatusTag kind="record" :value="row.status" />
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
          <el-table-column prop="signLocation" label="位置" min-width="150" show-overflow-tooltip />
          <el-table-column prop="signDevice" label="设备" min-width="220" show-overflow-tooltip />
        </el-table>
      </div>
    </el-dialog>

    <el-dialog v-model="cancelDialogVisible" title="取消任务" width="420px">
      <el-input
        v-model.trim="cancelReason"
        type="textarea"
        maxlength="255"
        show-word-limit
        placeholder="请输入取消原因，可留空"
      />
      <template #footer>
        <el-button @click="cancelDialogVisible = false">取消</el-button>
        <el-button type="danger" :loading="saving" @click="submitCancel">确认取消</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import PageHeader from '@/components/PageHeader.vue'
import StatusTag from '@/components/StatusTag.vue'
import { listClasses } from '@/api/class'
import {
  cancelTask,
  createTask,
  listTaskRecords,
  listTasks,
  settleTask,
  updateTask
} from '@/api/task'
import { canEditTask, canSettleTask } from '@/utils/status'
import { formatDateTime } from '@/utils/format'

const loading = ref(false)
const saving = ref(false)
const recordLoading = ref(false)
const taskDrawerVisible = ref(false)
const recordDrawerVisible = ref(false)
const cancelDialogVisible = ref(false)
const taskFormRef = ref()
const tasks = ref([])
const classes = ref([])
const records = ref([])
const editingId = ref(null)
const currentTask = ref(null)
const cancelReason = ref('')

const query = reactive({
  title: '',
  classId: null,
  status: ''
})

const page = reactive({
  total: 0,
  pageNum: 1,
  pageSize: 10
})

const form = reactive(defaultForm())
const recordTitle = computed(() => currentTask.value ? `${currentTask.value.title} 签到记录` : '签到记录')

const rules = {
  classId: [{ required: true, message: '请选择班级', trigger: 'change' }],
  title: [
    { required: true, message: '请输入任务名称', trigger: 'blur' },
    { max: 100, message: '长度不能超过100', trigger: 'blur' }
  ],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }]
}

onMounted(async () => {
  await Promise.all([loadClasses(), loadTasks()])
})

function defaultForm() {
  return {
    classId: null,
    title: '',
    description: '',
    startTime: '',
    endTime: ''
  }
}

async function loadClasses() {
  const data = await listClasses({ pageNum: 1, pageSize: 100, status: 1 })
  classes.value = data?.list || []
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
  } finally {
    loading.value = false
  }
}

function search() {
  page.pageNum = 1
  loadTasks()
}

function reset() {
  query.title = ''
  query.classId = null
  query.status = ''
  search()
}

function openCreate() {
  editingId.value = null
  Object.assign(form, defaultForm())
  taskDrawerVisible.value = true
}

function openEdit(row) {
  editingId.value = row.id
  Object.assign(form, {
    classId: row.classId,
    title: row.title,
    description: row.description || '',
    startTime: normalizeDateTime(row.startTime),
    endTime: normalizeDateTime(row.endTime)
  })
  taskDrawerVisible.value = true
}

async function submitTask() {
  await taskFormRef.value.validate()
  if (new Date(form.startTime.replace(' ', 'T')) >= new Date(form.endTime.replace(' ', 'T'))) {
    ElMessage.warning('结束时间必须晚于开始时间')
    return
  }
  saving.value = true
  try {
    if (editingId.value) {
      await updateTask(editingId.value, form)
    } else {
      await createTask(form)
    }
    ElMessage.success('保存成功')
    taskDrawerVisible.value = false
    loadTasks()
  } finally {
    saving.value = false
  }
}

async function openRecords(row) {
  currentTask.value = row
  recordDrawerVisible.value = true
  recordLoading.value = true
  try {
    records.value = await listTaskRecords(row.id)
  } finally {
    recordLoading.value = false
  }
}

async function settle(row) {
  await ElMessageBox.confirm(`确定结算任务“${row.title}”的超时未签到记录吗？`, '确认结算', { type: 'warning' })
  const result = await settleTask(row.id)
  ElMessage.success(`结算完成，更新 ${result?.settledCount || 0} 条记录`)
  loadTasks()
}

function openCancel(row) {
  currentTask.value = row
  cancelReason.value = ''
  cancelDialogVisible.value = true
}

async function submitCancel() {
  saving.value = true
  try {
    await cancelTask(currentTask.value.id, { cancelReason: cancelReason.value })
    ElMessage.success('任务已取消')
    cancelDialogVisible.value = false
    loadTasks()
  } finally {
    saving.value = false
  }
}

function normalizeDateTime(value) {
  if (!value) return ''
  return String(value).replace('T', ' ').slice(0, 19)
}
</script>

<style scoped>
.task-actions {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px 12px;
}

.task-actions :deep(.el-button) {
  margin-left: 0;
  padding: 0;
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
</style>
