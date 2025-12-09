<template>
  <div class="not-found-page">
    <div class="error-container">
      <h1>404</h1>
      <p>Page Not Found</p>
      <router-link to="/" class="btn-back">Back to Home</router-link>
    </div>
  </div>
</template>

<script setup lang="ts">
// 简单的 404 页面
</script>

<style scoped lang="scss">
.not-found-page {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
  padding: 20px;

  .error-container {
    text-align: center;

    h1 {
      font-size: 96px;
      margin: 0;
      color: #667eea;
      font-weight: bold;
    }

    p {
      font-size: 24px;
      color: #666;
      margin: 10px 0 30px 0;
    }

    .btn-back {
      display: inline-block;
      background: #667eea;
      color: white;
      padding: 10px 20px;
      border-radius: 4px;
      text-decoration: none;
      transition: all 0.3s;

      &:hover {
        background: #5568d3;
      }
    }
  }
}
</style>
