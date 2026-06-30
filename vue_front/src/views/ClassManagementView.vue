<template>
  <div class="page">
    <PageHeader
      title="班级管理"
      description="管理员维护班级基础信息，考勤管理员只能管理自己负责班级的成员。"
    >
      <template #actions>
        <el-button v-if="isAdmin" type="primary" @click="openCreate">新增班级</el-button>
      </template>
    </PageHeader>

    <section class="surface filter-bar">
      <el-input v-model.trim="query.className" placeholder="班级名称" clearable />
      <el-input v-model.trim="query.classCode" placeholder="班级代码" clearable />
      <el-select v-model="query.status" placeholder="状态" clearable>
        <el-option label="启用" :value="1" />
        <el-option label="停用" :value="0" />
      </el-select>
      <el-select v-if="isAdmin" v-model="query.teacherId" placeholder="负责教师" clearable filterable>
        <el-option
          v-for="teacher in teachers"
          :key="teacher.id"
          :label="teacher.realName"
          :value="teacher.id"
        />
      </el-select>
      <div>
        <el-button type="primary" @click="search">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </div>
    </section>

    <section class="surface table-card">
      <div class="table-toolbar">
        <strong>班级列表</strong>
        <span class="muted">共 {{ page.total }} 条</span>
      </div>
      <el-table v-loading="loading" :data="classes" empty-text="暂无班级">
        <el-table-column prop="className" label="班级名称" min-width="160" />
        <el-table-column prop="classCode" label="班级代码" min-width="120" />
        <el-table-column prop="teacherName" label="负责教师" min-width="120" />
        <el-table-column prop="memberCount" label="成员数" width="90" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <StatusTag kind="user" :value="row.status" />
          </template>
        </el-table-column>
        <el-table-column prop="description" label="说明" min-width="180" show-overflow-tooltip />
        <el-table-column label="创建时间" width="150">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="230" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openMembers(row)">成员</el-button>
            <el-button v-if="isAdmin" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-if="isAdmin && row.status === 1" link type="danger" @click="disable(row)">
              停用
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
          @current-change="loadClasses"
          @size-change="loadClasses"
        />
      </div>
    </section>

    <el-dialog v-model="classDrawerVisible" :title="editingId ? '编辑班级' : '新增班级'" width="540px" align-center>
      <el-form ref="classFormRef" :model="form" :rules="rules" label-width="96px">
        <el-form-item label="班级名称" prop="className">
          <el-input v-model.trim="form.className" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="班级代码" prop="classCode">
          <el-input v-model.trim="form.classCode" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="负责教师" prop="teacherId">
          <el-select v-model="form.teacherId" placeholder="请选择考勤管理员" filterable>
            <el-option
              v-for="teacher in teachers"
              :key="teacher.id"
              :label="`${teacher.realName} (${teacher.username})`"
              :value="teacher.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio-button :label="1">启用</el-radio-button>
            <el-radio-button :label="0">停用</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model.trim="form.description" type="textarea" maxlength="255" show-word-limit />
        </el-form-item>
      </el-form>
      <div class="drawer-footer">
        <el-button @click="classDrawerVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitClass">保存</el-button>
      </div>
    </el-dialog>

    <el-dialog v-model="memberDrawerVisible" :title="memberTitle" width="92vw" align-center class="wide-dialog">
      <div class="member-add">
        <el-input-number v-model="memberForm.studentId" :min="1" placeholder="学生ID" />
        <el-button type="primary" :loading="memberSaving" @click="addMember">添加成员</el-button>
        <span class="muted">输入学生用户ID，后端会校验学生身份和重复成员。</span>
      </div>
      <div class="dialog-table-body">
        <el-table v-loading="memberLoading" :data="members" empty-text="暂无成员" size="small">
          <el-table-column prop="studentId" label="学生ID" width="90" />
          <el-table-column prop="studentNo" label="学号" width="112" />
          <el-table-column prop="realName" label="姓名" width="96" show-overflow-tooltip />
          <el-table-column prop="username" label="用户名" width="112" />
          <el-table-column prop="phone" label="电话" min-width="120" show-overflow-tooltip />
          <el-table-column label="加入时间" width="138">
            <template #default="{ row }">{{ formatDateTime(row.joinTime) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="72">
            <template #default="{ row }">
              <el-button link type="danger" @click="removeMember(row)">移除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import PageHeader from '@/components/PageHeader.vue'
import StatusTag from '@/components/StatusTag.vue'
import {
  addClassMember,
  createClass,
  disableClass,
  listClassMembers,
  listClasses,
  removeClassMember,
  updateClass
} from '@/api/class'
import { listUsers } from '@/api/user'
import { useUserStore } from '@/store/user'
import { formatDateTime } from '@/utils/format'

const userStore = useUserStore()
const isAdmin = computed(() => userStore.roleCode === 'ADMIN')
const loading = ref(false)
const saving = ref(false)
const memberLoading = ref(false)
const memberSaving = ref(false)
const classDrawerVisible = ref(false)
const memberDrawerVisible = ref(false)
const classFormRef = ref()
const classes = ref([])
const teachers = ref([])
const members = ref([])
const currentClass = ref(null)
const editingId = ref(null)

const query = reactive({
  className: '',
  classCode: '',
  teacherId: null,
  status: null
})

const page = reactive({
  total: 0,
  pageNum: 1,
  pageSize: 10
})

const form = reactive(defaultForm())
const memberForm = reactive({ studentId: null })

const memberTitle = computed(() => currentClass.value ? `${currentClass.value.className} 成员` : '班级成员')

const rules = {
  className: [
    { required: true, message: '请输入班级名称', trigger: 'blur' },
    { max: 100, message: '长度不能超过100', trigger: 'blur' }
  ],
  classCode: [
    { required: true, message: '请输入班级代码', trigger: 'blur' },
    { max: 50, message: '长度不能超过50', trigger: 'blur' }
  ],
  teacherId: [{ required: true, message: '请选择负责教师', trigger: 'change' }]
}

onMounted(async () => {
  if (isAdmin.value) {
    await loadTeachers()
  }
  await loadClasses()
})

function defaultForm() {
  return {
    className: '',
    classCode: '',
    teacherId: null,
    description: '',
    status: 1
  }
}

async function loadTeachers() {
  const data = await listUsers({ roleCode: 'TEACHER', status: 1, pageNum: 1, pageSize: 100 })
  teachers.value = data?.list || []
}

async function loadClasses() {
  loading.value = true
  try {
    const data = await listClasses({
      ...query,
      pageNum: page.pageNum,
      pageSize: page.pageSize
    })
    classes.value = data?.list || []
    page.total = data?.total || 0
  } finally {
    loading.value = false
  }
}

function search() {
  page.pageNum = 1
  loadClasses()
}

function reset() {
  query.className = ''
  query.classCode = ''
  query.teacherId = null
  query.status = null
  search()
}

function openCreate() {
  editingId.value = null
  Object.assign(form, defaultForm())
  classDrawerVisible.value = true
}

function openEdit(row) {
  editingId.value = row.id
  Object.assign(form, {
    className: row.className,
    classCode: row.classCode,
    teacherId: row.teacherId,
    description: row.description || '',
    status: row.status ?? 1
  })
  classDrawerVisible.value = true
}

async function submitClass() {
  await classFormRef.value.validate()
  saving.value = true
  try {
    if (editingId.value) {
      await updateClass(editingId.value, form)
    } else {
      await createClass(form)
    }
    ElMessage.success('保存成功')
    classDrawerVisible.value = false
    loadClasses()
  } finally {
    saving.value = false
  }
}

async function disable(row) {
  await ElMessageBox.confirm(`确定停用班级“${row.className}”吗？`, '确认操作', { type: 'warning' })
  await disableClass(row.id)
  ElMessage.success('班级已停用')
  loadClasses()
}

async function openMembers(row) {
  currentClass.value = row
  memberDrawerVisible.value = true
  memberForm.studentId = null
  await loadMembers()
}

async function loadMembers() {
  if (!currentClass.value) return
  memberLoading.value = true
  try {
    members.value = await listClassMembers(currentClass.value.id)
  } finally {
    memberLoading.value = false
  }
}

async function addMember() {
  if (!memberForm.studentId) {
    ElMessage.warning('请输入学生ID')
    return
  }
  memberSaving.value = true
  try {
    await addClassMember(currentClass.value.id, { studentId: memberForm.studentId })
    ElMessage.success('成员已添加')
    memberForm.studentId = null
    loadMembers()
    loadClasses()
  } finally {
    memberSaving.value = false
  }
}

async function removeMember(row) {
  await ElMessageBox.confirm(`确定移除学生“${row.realName}”吗？`, '确认操作', { type: 'warning' })
  await removeClassMember(currentClass.value.id, row.studentId)
  ElMessage.success('成员已移除')
  loadMembers()
  loadClasses()
}
</script>

<style scoped>
.member-add {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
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

@media (max-width: 720px) {
  .member-add {
    align-items: stretch;
    flex-direction: column;
  }
}
</style>
