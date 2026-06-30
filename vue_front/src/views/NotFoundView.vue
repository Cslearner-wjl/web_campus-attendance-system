<template>
  <div class="state-page">
    <el-result
      icon="info"
      title="404 页面不存在"
      sub-title="请检查访问地址，或返回系统工作台继续操作。"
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
