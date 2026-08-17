<template>
  <div class="error-page">
    <el-result icon="warning" title="404" sub-title="抱歉，您访问的页面不存在">
      <template #extra>
        <el-button type="primary" @click="goHome">返回首页</el-button>
      </template>
    </el-result>
  </div>
</template>

<script setup>
import { goHome } from './404.js'
</script>

<style scoped lang="scss">
@import './404.css';
</style>