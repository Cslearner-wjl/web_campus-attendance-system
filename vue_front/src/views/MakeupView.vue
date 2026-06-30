<template>
  <div class="page">
    <PageHeader
      title="补签申请与审核"
      :description="pageDescription"
    />

    <section class="surface filter-bar">
      <el-input v-model.trim="query.taskTitle" placeholder="任务名称" clearable />
      <el-input
        v-if="userStore.roleCode !== 'STUDENT'"
        v-model.trim="query.studentKeyword"
        placeholder="学生姓名/学号"
        clearable
      />
      <el-select v-model="query.auditStatus" placeholder="审核状态" clearable>
        <el-option label="初审待处理" value="TEACHER_PENDING" />
        <el-option label="初审已驳回" value="TEACHER_REJECTED" />
        <el-option label="复核待处理" value="ADMIN_PENDING" />
        <el-option label="复核已通过" value="ADMIN_APPROVED" />
        <el-option label="复核已驳回" value="ADMIN_REJECTED" />
      </el-select>
      <div></div>
      <div>
        <el-button type="primary" @click="search">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </div>
    </section>

    <section class="surface table-card">
      <div class="table-toolbar">
        <strong>{{ tableTitle }}</strong>
        <span class="muted">共 {{ page.total }} 条</span>
      </div>
      <el-table v-loading="loading" :data="applications" empty-text="暂无补签申请">
        <el-table-column prop="taskTitle" label="任务" min-width="180" show-overflow-tooltip />
        <el-table-column prop="className" label="班级" min-width="130" show-overflow-tooltip />
        <el-table-column prop="studentName" label="学生" min-width="100" />
        <el-table-column prop="studentNo" label="学号" min-width="120" />
        <el-table-column label="审核状态" width="130">
          <template #default="{ row }">
            <StatusTag kind="audit" :value="row.auditStatus" />
          </template>
        </el-table-column>
        <el-table-column label="记录状态" width="120">
          <template #default="{ row }">
            <StatusTag kind="record" :value="row.recordStatus" />
          </template>
        </el-table-column>
        <el-table-column label="申请时间" width="150">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">
              {{ canAudit(row) ? '审核' : '详情' }}
            </el-button>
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
          @current-change="loadApplications"
          @size-change="loadApplications"
        />
      </div>
    </section>

    <el-dialog v-model="drawerVisible" title="补签详情" width="680px" align-center>
      <template v-if="current">
        <div class="dialog-scroll-body">
          <el-descriptions :column="1" border>
            <el-descriptions-item label="任务">{{ current.taskTitle }}</el-descriptions-item>
            <el-descriptions-item label="班级">{{ current.className }}</el-descriptions-item>
            <el-descriptions-item label="学生">{{ current.studentName }} {{ current.studentNo }}</el-descriptions-item>
            <el-descriptions-item label="时间窗口">
              {{ formatDateTime(current.startTime) }} 至 {{ formatDateTime(current.endTime) }}
            </el-descriptions-item>
            <el-descriptions-item label="补签原因">{{ current.applicationReason }}</el-descriptions-item>
            <el-descriptions-item label="证明链接">
              <a v-if="current.proofUrl" :href="current.proofUrl" target="_blank" class="link">{{ current.proofUrl }}</a>
              <span v-else>-</span>
            </el-descriptions-item>
            <el-descriptions-item label="驳回原因">{{ current.rejectReason || '-' }}</el-descriptions-item>
          </el-descriptions>

          <el-steps class="audit-steps" :active="activeStep(current.auditStatus)" finish-status="success">
            <el-step title="提交申请" :status="stepStatus(current.auditStatus, 1)" />
            <el-step title="考勤管理员初审" :status="stepStatus(current.auditStatus, 2)" />
            <el-step title="系统管理员复核" :status="stepStatus(current.auditStatus, 3)" />
          </el-steps>

          <el-form
            v-if="canAudit(current)"
            ref="auditFormRef"
            class="audit-form"
            :model="auditForm"
            :rules="auditRules"
            label-width="96px"
          >
            <el-form-item label="审核结果" prop="approved">
              <el-radio-group v-model="auditForm.approved">
                <el-radio-button :label="true">通过</el-radio-button>
                <el-radio-button :label="false">驳回</el-radio-button>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="审核备注">
              <el-input v-model.trim="auditForm.auditRemark" type="textarea" maxlength="255" show-word-limit />
            </el-form-item>
            <el-form-item v-if="auditForm.approved === false" label="驳回原因" prop="rejectReason">
              <el-input v-model.trim="auditForm.rejectReason" type="textarea" maxlength="255" show-word-limit />
            </el-form-item>
          </el-form>
        </div>
      </template>

      <div class="drawer-footer">
        <el-button @click="drawerVisible = false">关闭</el-button>
        <el-button
          v-if="current && canAudit(current)"
          type="primary"
          :loading="saving"
          @click="submitAudit"
        >
          提交审核
        </el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import PageHeader from '@/components/PageHeader.vue'
import StatusTag from '@/components/StatusTag.vue'
import {
  adminAudit,
  getMakeupApplication,
  listMakeupApplications,
  teacherAudit
} from '@/api/makeup'
import { useUserStore } from '@/store/user'
import { formatDateTime } from '@/utils/format'

const userStore = useUserStore()
const loading = ref(false)
const saving = ref(false)
const drawerVisible = ref(false)
const auditFormRef = ref()
const applications = ref([])
const current = ref(null)

const query = reactive({
  taskTitle: '',
  studentKeyword: '',
  auditStatus: defaultAuditStatus()
})

const page = reactive({
  total: 0,
  pageNum: 1,
  pageSize: 10
})

const auditForm = reactive({
  approved: true,
  auditRemark: '',
  rejectReason: ''
})

const auditRules = {
  approved: [{ required: true, message: '请选择审核结果', trigger: 'change' }],
  rejectReason: [{ required: true, message: '请输入驳回原因', trigger: 'blur' }]
}

const pageDescription = computed(() => {
  if (userStore.roleCode === 'STUDENT') return '查看自己的补签申请进度，新的补签申请从“我的签到”中发起。'
  if (userStore.roleCode === 'TEACHER') return '只处理负责班级内的补签初审，初审通过后进入管理员复核。'
  return '系统管理员处理补签复核，复核通过后考勤记录变为已签到和补签。'
})

const tableTitle = computed(() => {
  if (userStore.roleCode === 'STUDENT') return '我的补签申请'
  if (userStore.roleCode === 'TEACHER') return '补签初审队列'
  return '补签复核队列'
})

onMounted(loadApplications)

function defaultAuditStatus() {
  if (userStore.roleCode === 'TEACHER') return 'TEACHER_PENDING'
  if (userStore.roleCode === 'ADMIN') return 'ADMIN_PENDING'
  return ''
}

async function loadApplications() {
  loading.value = true
  try {
    const data = await listMakeupApplications({
      ...query,
      pageNum: page.pageNum,
      pageSize: page.pageSize
    })
    applications.value = data?.list || []
    page.total = data?.total || 0
  } finally {
    loading.value = false
  }
}

function search() {
  page.pageNum = 1
  loadApplications()
}

function reset() {
  query.taskTitle = ''
  query.studentKeyword = ''
  query.auditStatus = defaultAuditStatus()
  search()
}

async function openDetail(row) {
  current.value = await getMakeupApplication(row.id)
  auditForm.approved = true
  auditForm.auditRemark = ''
  auditForm.rejectReason = ''
  drawerVisible.value = true
}

function canAudit(row) {
  if (userStore.roleCode === 'TEACHER') return row.auditStatus === 'TEACHER_PENDING'
  if (userStore.roleCode === 'ADMIN') return row.auditStatus === 'ADMIN_PENDING'
  return false
}

async function submitAudit() {
  await auditFormRef.value.validate()
  saving.value = true
  try {
    const action = userStore.roleCode === 'TEACHER' ? teacherAudit : adminAudit
    await action(current.value.id, auditForm)
    ElMessage.success('审核已提交')
    drawerVisible.value = false
    loadApplications()
  } finally {
    saving.value = false
  }
}

function activeStep(status) {
  if (status === 'TEACHER_PENDING') return 1
  if (status === 'ADMIN_PENDING') return 2
  return 3
}

function stepStatus(status, step) {
  if (step === 1) return 'finish'
  if (status === 'TEACHER_PENDING') return step === 2 ? 'process' : 'wait'
  if (status === 'TEACHER_REJECTED') return step === 2 ? 'error' : 'wait'
  if (status === 'ADMIN_PENDING') return step === 2 ? 'finish' : 'process'
  if (status === 'ADMIN_REJECTED') return step === 3 ? 'error' : 'finish'
  if (status === 'ADMIN_APPROVED') return 'finish'
  return 'wait'
}
</script>

<style scoped>
.audit-steps {
  margin: 24px 0;
}

.audit-form {
  padding-top: 14px;
  border-top: 1px solid #e5e7eb;
}

.link {
  color: var(--app-primary);
}

.dialog-scroll-body {
  max-height: 62vh;
  overflow: auto;
  padding-right: 4px;
}
</style>
