<template>
  <div class="not-found">
    <div class="code">404</div>
    <h2>页面走丢了</h2>
    <p class="muted">你访问的页面不存在或已被移动。</p>
    <el-button type="primary" @click="$router.push('/dashboard')">返回工作台</el-button>
  </div>
</template>

<script setup lang="ts">
</script>

<style scoped>
.not-found {
  position: relative;
  z-index: 1;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  text-align: center;
  padding: 24px;
}

.code {
  font-size: 96px;
  font-weight: 850;
  letter-spacing: 6px;
  line-height: 1;
  background: linear-gradient(120deg, #6366f1, #22d3ee);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

h2 {
  margin: 6px 0 0;
  font-size: 22px;
  color: #1e293b;
}

p {
  margin: 0 0 10px;
}
</style>