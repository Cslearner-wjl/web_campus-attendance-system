<template>
  <div class="login-page">
    <main class="login-shell" aria-label="校园考勤登录">
      <section class="login-visual" aria-label="系统介绍">
        <div class="brand-row">
          <span class="brand-icon">
            <el-icon><School /></el-icon>
          </span>
          <span>web应用开发</span>
        </div>

        <div class="dot-matrix" aria-hidden="true"></div>

        <h1>校园签到系统</h1>
        <p>
          进行签到、补签、审批、统计
        </p>

        <div class="illustration-panel">
          <img
            class="campus-illustration"
            :src="campusIllustration"
            alt="学生在校园签到插画"
          >
        </div>
      </section>

      <section class="login-panel" aria-label="登录表单">
        <div class="login-card">
          <div class="login-card__header">
            <h2>登录</h2>
            <p>使用学号 / 工号登录系统</p>
          </div>

          <el-form
            ref="formRef"
            :model="form"
            :rules="rules"
            label-position="top"
            @keyup.enter="handleLogin"
          >
            <el-form-item label="用户名" prop="username">
              <el-input
                v-model.trim="form.username"
                size="large"
                placeholder="请输入学号 / 工号"
                :prefix-icon="UserFilled"
                clearable
              />
            </el-form-item>
            <el-form-item label="密码" prop="password">
              <el-input
                v-model="form.password"
                size="large"
                type="password"
                placeholder="请输入密码"
                :prefix-icon="Lock"
                show-password
              />
            </el-form-item>

            <div class="login-options">
              <el-checkbox v-model="rememberMe">记住我</el-checkbox>
              <button class="forgot-link" type="button" @click="handlePasswordHelp">
                忘记密码？
              </button>
            </div>

            <el-button
              class="login-button"
              type="primary"
              size="large"
              :loading="loading"
              @click="handleLogin"
            >
              登录系统
            </el-button>
          </el-form>

          <div class="role-divider" aria-hidden="true"></div>

          <div class="role-chips" aria-label="系统角色">
            <span class="role-chip role-chip--student">
              <el-icon><School /></el-icon>
              学生
            </span>
            <span class="role-chip role-chip--teacher">
              <el-icon><UserFilled /></el-icon>
              教师
            </span>
            <span class="role-chip role-chip--admin">
              <el-icon><DocumentChecked /></el-icon>
              管理员
            </span>
          </div>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { DocumentChecked, Lock, School, UserFilled } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { defaultPath } from '@/router'
import campusIllustration from '@/assets/login-campus-illustration.png'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)
const savedUsername = localStorage.getItem('attendance_login_username') || ''
const rememberMe = ref(Boolean(savedUsername))

const form = reactive({
  username: savedUsername,
  password: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { max: 50, message: '用户名长度不能超过50', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { max: 100, message: '密码长度不能超过100', trigger: 'blur' }
  ]
}

async function handleLogin() {
  await formRef.value.validate()
  loading.value = true
  try {
    await userStore.login(form)
    if (rememberMe.value && form.username) {
      localStorage.setItem('attendance_login_username', form.username)
    } else {
      localStorage.removeItem('attendance_login_username')
    }
    ElMessage.success('登录成功')
    router.replace(route.query.redirect || defaultPath(userStore.roleCode))
  } finally {
    loading.value = false
  }
}

function handlePasswordHelp() {
  ElMessage.info('请联系系统管理员重置密码')
}
</script>

<style scoped>
.login-page {
  position: relative;
  display: grid;
  isolation: isolate;
  height: 100dvh;
  min-height: 0;
  place-items: center;
  overflow: hidden;
  padding: clamp(12px, 2.8dvh, 32px) clamp(18px, 4vw, 56px);
  background:
    radial-gradient(circle at 18% 15%, rgb(255 255 255 / 0.92), transparent 27%),
    radial-gradient(circle at 78% 80%, rgb(198 226 246 / 0.62), transparent 34%),
    linear-gradient(135deg, #f5fbff 0%, #e9f5ff 48%, #dceeff 100%);
}

.login-shell {
  position: relative;
  display: grid;
  width: min(100%, 1300px);
  height: min(760px, calc(100dvh - 24px));
  min-height: 0;
  grid-template-columns: minmax(0, 1fr) minmax(420px, 496px);
  gap: clamp(30px, 4vw, 64px);
  align-items: center;
  overflow: hidden;
  padding: clamp(28px, 4.5dvh, 54px) clamp(34px, 5vw, 78px);
  border: 1px solid rgb(255 255 255 / 0.86);
  border-radius: 40px;
  background:
    linear-gradient(90deg, rgb(255 253 248 / 0.96), rgb(255 253 248 / 0.9)),
    #fffdf8;
  box-shadow:
    0 28px 88px rgb(91 127 158 / 0.2),
    inset 0 1px 0 rgb(255 255 255 / 0.96);
}

.login-shell::before,
.login-shell::after {
  position: absolute;
  content: "";
  pointer-events: none;
}

.login-shell::before {
  width: 330px;
  height: 330px;
  right: -92px;
  bottom: -44px;
  border-radius: 50%;
  background: rgb(199 224 244 / 0.58);
}

.login-shell::after {
  width: 270px;
  height: 270px;
  left: -126px;
  bottom: 140px;
  border-radius: 50%;
  background: rgb(247 220 166 / 0.46);
}

.login-visual {
  position: relative;
  z-index: 1;
  display: flex;
  min-width: 0;
  min-height: 0;
  height: 100%;
  flex-direction: column;
  justify-content: flex-start;
}

.brand-row {
  display: inline-flex;
  align-items: center;
  gap: 14px;
  width: fit-content;
  color: #2f3338;
  font-size: 22px;
  font-weight: 600;
}

.brand-icon {
  display: grid;
  width: 42px;
  height: 42px;
  place-items: center;
  color: #8fb8df;
  font-size: 32px;
}

.login-visual h1 {
  max-width: 650px;
  margin: clamp(28px, 5dvh, 46px) 0 0;
  color: #2f3338;
  font-size: clamp(34px, 3.2vw, 44px);
  font-weight: 800;
  line-height: 1.18;
  letter-spacing: 0;
}

.login-visual p {
  max-width: 500px;
  margin: clamp(14px, 2.6dvh, 22px) 0 0;
  color: #65707b;
  font-size: 19px;
  line-height: 1.65;
}

.dot-matrix {
  position: absolute;
  top: 2px;
  right: 18px;
  width: 86px;
  height: 64px;
  opacity: 0.82;
  background-image: radial-gradient(circle, #96bee3 2px, transparent 2.6px);
  background-position: 0 0;
  background-size: 16px 16px;
}

.illustration-panel {
  position: relative;
  z-index: 1;
  display: flex;
  flex: 1;
  align-items: flex-end;
  width: min(100%, 660px);
  min-height: 0;
  margin-top: clamp(18px, 4dvh, 32px);
}

.campus-illustration {
  display: block;
  width: 100%;
  max-height: min(390px, 46dvh);
  object-fit: contain;
  object-position: left bottom;
  filter: drop-shadow(0 18px 18px rgb(91 127 158 / 0.08));
}

.login-panel {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
}

.login-card {
  position: relative;
  width: 100%;
  max-width: 496px;
  max-height: 100%;
  padding: clamp(30px, 4.2dvh, 38px) 48px clamp(26px, 3.4dvh, 32px);
  border: 1px solid rgb(226 235 242 / 0.82);
  border-radius: 28px;
  background: rgb(255 255 255 / 0.9);
  backdrop-filter: blur(18px);
  box-shadow:
    0 26px 70px rgb(91 127 158 / 0.18),
    inset 0 1px 0 rgb(255 255 255 / 0.92);
}

.login-card__header {
  margin-bottom: clamp(24px, 4dvh, 30px);
}

.login-card h2 {
  margin: 0;
  color: #2f3338;
  font-size: clamp(34px, 4.8dvh, 40px);
  font-weight: 800;
  line-height: 1.15;
}

.login-card p {
  margin: 10px 0 0;
  color: #737b85;
  font-size: 16px;
  line-height: 1.6;
}

.login-options {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin: -2px 0 clamp(18px, 2.8dvh, 22px);
}

.forgot-link {
  padding: 0;
  border: 0;
  color: #74a9da;
  background: transparent;
  cursor: pointer;
  font: inherit;
  font-size: 14px;
  font-weight: 600;
}

.forgot-link:hover,
.forgot-link:focus-visible {
  color: #4f8fc6;
  outline: none;
  text-decoration: underline;
}

.login-button {
  width: 100%;
  height: clamp(52px, 6.4dvh, 58px);
  border: 0;
  border-radius: 8px;
  color: #ffffff;
  background: linear-gradient(135deg, #8dbbe6 0%, #a5cdf1 100%);
  box-shadow: 0 12px 26px rgb(116 169 218 / 0.28);
  font-size: 20px;
  font-weight: 700;
}

.login-button:hover,
.login-button:focus {
  color: #ffffff;
  background: linear-gradient(135deg, #79adde 0%, #97c5ed 100%);
  box-shadow: 0 14px 30px rgb(116 169 218 / 0.34);
}

.role-divider {
  height: 1px;
  margin: clamp(24px, 4dvh, 30px) -20px clamp(20px, 3.2dvh, 24px);
  background: linear-gradient(90deg, transparent, #d7e0e8 10%, #d7e0e8 90%, transparent);
}

.role-chips {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
}

.role-chip {
  display: inline-flex;
  min-height: 52px;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 0 10px;
  border-radius: 9px;
  font-size: 14px;
  font-weight: 700;
  line-height: 1;
  white-space: nowrap;
}

.role-chip .el-icon {
  font-size: 20px;
}

.role-chip--student {
  color: #5d96cf;
  background: #edf6ff;
}

.role-chip--teacher {
  color: #cf9a26;
  background: #fff7df;
}

.role-chip--admin {
  color: #70856c;
  background: #f0f3e8;
}

.login-card :deep(.el-form-item) {
  margin-bottom: clamp(20px, 3dvh, 24px);
}

.login-card :deep(.el-form-item__label) {
  margin-bottom: 8px;
  color: #2f3338;
  font-size: 16px;
  font-weight: 700;
}

.login-card :deep(.el-input__wrapper) {
  min-height: clamp(52px, 6.4dvh, 58px);
  border-radius: 7px;
  background: rgb(255 255 255 / 0.8);
  box-shadow: 0 0 0 1px #d9e0e7 inset;
}

.login-card :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #a7c8e8 inset;
}

.login-card :deep(.el-input__wrapper.is-focus) {
  box-shadow:
    0 0 0 1px #83b4e0 inset,
    0 0 0 3px rgb(141 187 230 / 0.2);
}

.login-card :deep(.el-input__inner) {
  color: #30343a;
  font-size: 15px;
}

.login-card :deep(.el-input__inner::placeholder),
.login-card :deep(.el-input__prefix),
.login-card :deep(.el-input__suffix) {
  color: #b7bdc4;
}

.login-card :deep(.el-checkbox__label) {
  color: #525961;
  font-size: 14px;
}

.login-card :deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
  border-color: #83b4e0;
  background: #83b4e0;
}

.login-card :deep(.el-checkbox__input.is-checked + .el-checkbox__label) {
  color: #525961;
}

.login-card :deep(.el-form-item.is-error .el-input__wrapper) {
  box-shadow: 0 0 0 1px #d7a1a1 inset;
}

.login-card :deep(.el-form-item__error) {
  color: #9d5f5f;
  font-weight: 600;
}

@media (prefers-reduced-motion: no-preference) {
  .login-card,
  .login-visual {
    animation: login-rise 0.62s cubic-bezier(0.16, 1, 0.3, 1) both;
  }

  .login-card {
    animation-delay: 0.08s;
  }
}

@keyframes login-rise {
  from {
    opacity: 0;
    transform: translateY(18px);
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@media (max-width: 1100px) {
  .login-page {
    height: auto;
    min-height: 100dvh;
    overflow: auto;
  }

  .login-shell {
    grid-template-columns: 1fr;
    gap: 32px;
    overflow: visible;
    padding: 42px;
  }

  .login-visual {
    min-height: auto;
  }

  .dot-matrix {
    right: 0;
  }

  .login-panel {
    justify-content: flex-start;
  }

  .login-card {
    max-width: 560px;
  }
}

@media (max-width: 720px) {
  .login-page {
    height: auto;
    min-height: 100dvh;
    align-items: stretch;
    overflow: auto;
    padding: 12px;
  }

  .login-shell {
    display: block;
    width: 100%;
    min-height: auto;
    height: auto;
    gap: 24px;
    padding: 12px;
    border-radius: 24px;
  }

  .login-visual,
  .dot-matrix {
    display: none;
  }

  .login-card {
    max-width: none;
    padding: 30px 22px 24px;
    border-radius: 22px;
  }

  .login-card h2 {
    font-size: 34px;
  }

  .login-card__header {
    margin-bottom: 26px;
  }

  .login-card :deep(.el-input__wrapper) {
    min-height: 54px;
  }

  .login-button {
    height: 54px;
    font-size: 17px;
  }

  .role-divider {
    margin: 28px -8px 22px;
  }

  .role-chips {
    grid-template-columns: 1fr;
  }
}
</style>
