<template>
  <div class="page">
    <PageHeader
      title="用户管理"
      description="管理学生、考勤管理员和系统管理员账号，用户名唯一，角色权限由后端校验。"
    >
      <template #actions>
        <el-button type="primary" @click="openCreate">新增用户</el-button>
      </template>
    </PageHeader>

    <section class="surface filter-bar">
      <el-input v-model.trim="query.username" placeholder="用户名" clearable />
      <el-input v-model.trim="query.realName" placeholder="姓名" clearable />
      <el-select v-model="query.roleCode" placeholder="角色" clearable>
        <el-option label="学生" value="STUDENT" />
        <el-option label="考勤管理员" value="TEACHER" />
        <el-option label="系统管理员" value="ADMIN" />
      </el-select>
      <el-select v-model="query.status" placeholder="状态" clearable>
        <el-option label="启用" :value="1" />
        <el-option label="停用" :value="0" />
      </el-select>
      <div>
        <el-button type="primary" @click="search">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </div>
    </section>

    <section class="surface table-card">
      <div class="table-toolbar">
        <strong>用户列表</strong>
        <span class="muted">共 {{ page.total }} 条</span>
      </div>
      <el-table v-loading="loading" :data="users" empty-text="暂无用户">
        <el-table-column prop="username" label="用户名" min-width="130" />
        <el-table-column prop="realName" label="姓名" min-width="110" />
        <el-table-column label="角色" width="130">
          <template #default="{ row }">
            <StatusTag kind="role" :value="row.roleCode" />
          </template>
        </el-table-column>
        <el-table-column prop="studentNo" label="学号" min-width="120" show-overflow-tooltip />
        <el-table-column prop="phone" label="电话" min-width="120" show-overflow-tooltip />
        <el-table-column prop="email" label="邮箱" min-width="170" show-overflow-tooltip />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <StatusTag kind="user" :value="row.status" />
          </template>
        </el-table-column>
        <el-table-column label="最近登录" width="150">
          <template #default="{ row }">{{ formatDateTime(row.lastLoginTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="170" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button
              link
              :type="row.status === 1 ? 'warning' : 'success'"
              @click="toggleStatus(row)"
            >
              {{ row.status === 1 ? '停用' : '启用' }}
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
          @current-change="loadUsers"
          @size-change="loadUsers"
        />
      </div>
    </section>

    <el-dialog v-model="drawerVisible" :title="editingId ? '编辑用户' : '新增用户'" width="540px" align-center>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="92px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model.trim="form.username" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            maxlength="100"
            show-password
            :placeholder="editingId ? '不填写则不修改密码' : '请输入初始密码'"
          />
        </el-form-item>
        <el-form-item label="姓名" prop="realName">
          <el-input v-model.trim="form.realName" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="角色" prop="roleId">
          <el-select v-model="form.roleId" placeholder="请选择角色">
            <el-option
              v-for="role in roles"
              :key="role.id"
              :label="role.roleName"
              :value="role.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="学号">
          <el-input v-model.trim="form.studentNo" maxlength="32" show-word-limit />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model.trim="form.phone" maxlength="20" show-word-limit />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model.trim="form.email" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio-button :label="1">启用</el-radio-button>
            <el-radio-button :label="0">停用</el-radio-button>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <div class="drawer-footer">
        <el-button @click="drawerVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import PageHeader from '@/components/PageHeader.vue'
import StatusTag from '@/components/StatusTag.vue'
import { createUser, listUsers, updateUser, updateUserStatus } from '@/api/user'
import { listRoles } from '@/api/role'
import { formatDateTime } from '@/utils/format'

const loading = ref(false)
const saving = ref(false)
const drawerVisible = ref(false)
const formRef = ref()
const editingId = ref(null)
const users = ref([])
const roles = ref([])

const query = reactive({
  username: '',
  realName: '',
  roleCode: '',
  status: null
})

const page = reactive({
  total: 0,
  pageNum: 1,
  pageSize: 10
})

const form = reactive(defaultForm())

const rules = computed(() => ({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { max: 50, message: '长度不能超过50', trigger: 'blur' }
  ],
  password: [
    { required: !editingId.value, message: '请输入密码', trigger: 'blur' },
    { max: 100, message: '长度不能超过100', trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入姓名', trigger: 'blur' },
    { max: 50, message: '长度不能超过50', trigger: 'blur' }
  ],
  roleId: [{ required: true, message: '请选择角色', trigger: 'change' }]
}))

onMounted(async () => {
  await Promise.all([loadRoles(), loadUsers()])
})

function defaultForm() {
  return {
    username: '',
    password: '',
    realName: '',
    roleId: null,
    studentNo: '',
    phone: '',
    email: '',
    status: 1
  }
}

async function loadRoles() {
  roles.value = await listRoles()
}

async function loadUsers() {
  loading.value = true
  try {
    const data = await listUsers({
      ...query,
      pageNum: page.pageNum,
      pageSize: page.pageSize
    })
    users.value = data?.list || []
    page.total = data?.total || 0
  } finally {
    loading.value = false
  }
}

function search() {
  page.pageNum = 1
  loadUsers()
}

function reset() {
  query.username = ''
  query.realName = ''
  query.roleCode = ''
  query.status = null
  search()
}

function openCreate() {
  editingId.value = null
  Object.assign(form, defaultForm())
  drawerVisible.value = true
}

function openEdit(row) {
  editingId.value = row.id
  Object.assign(form, {
    username: row.username,
    password: '',
    realName: row.realName,
    roleId: row.roleId,
    studentNo: row.studentNo || '',
    phone: row.phone || '',
    email: row.email || '',
    status: row.status ?? 1
  })
  drawerVisible.value = true
}

async function submit() {
  await formRef.value.validate()
  saving.value = true
  try {
    const payload = { ...form }
    if (editingId.value && !payload.password) {
      delete payload.password
    }
    if (editingId.value) {
      await updateUser(editingId.value, payload)
    } else {
      await createUser(payload)
    }
    ElMessage.success('保存成功')
    drawerVisible.value = false
    loadUsers()
  } finally {
    saving.value = false
  }
}

async function toggleStatus(row) {
  const nextStatus = row.status === 1 ? 0 : 1
  await ElMessageBox.confirm(
    `确定要${nextStatus === 1 ? '启用' : '停用'}用户“${row.realName || row.username}”吗？`,
    '确认操作',
    { type: 'warning' }
  )
  await updateUserStatus(row.id, { status: nextStatus })
  ElMessage.success('状态已更新')
  loadUsers()
}
</script>
