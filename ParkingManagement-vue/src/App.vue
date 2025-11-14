<!--
  App.vue - 应用根组件
  这是Vue应用的根组件，所有页面都会在RouterView中渲染
-->
<template>
  <div id="app">
    <!-- 路由视图，所有页面组件都会在这里渲染 -->
    <router-view />
  </div>
</template>

<script setup>
// 无需额外的脚本，路由会自动处理页面切换
</script>

<style>
/* 全局样式已在 main.js 中引入 */
#app {
  width: 100%;
  min-height: 100vh;
}
</style>
