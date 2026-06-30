<template>
  <div class="state-page">
    <el-result
      icon="warning"
      title="403 无访问权限"
      sub-title="当前账号没有访问该页面或执行该操作的权限。"
    >
      <template #extra>
        <el-button type="primary" @click="router.replace('/')">返回工作台</el-button>
      </template>
    </el-result>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()
</script>

<style scoped>
.state-page {
  min-height: 100dvh;
  display: grid;
  place-items: center;
  background: #f8fafc;
}
</style>
