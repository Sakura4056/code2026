<template>
  <el-menu
    :default-active="activeMenu"
    mode="horizontal"
    router
    class="nav-menu"
  >
    <el-menu-item index="/home">
      <el-icon><HomeFilled /></el-icon>
      <span>首页</span>
    </el-menu-item>
    <el-menu-item index="/plant-list">
      <el-icon><Menu /></el-icon>
      <span>植物信息库</span>
    </el-menu-item>
    <el-menu-item index="/my-plants">
      <el-icon><Star /></el-icon>
      <span>我的植物</span>
    </el-menu-item>
    <el-menu-item index="/statistics">
      <el-icon><DataAnalysis /></el-icon>
      <span>数据统计</span>
    </el-menu-item>
    <el-menu-item index="/care-reminds">
      <el-icon><Bell /></el-icon>
      <span>养护提醒</span>
    </el-menu-item>
    <el-menu-item index="/plant-audit" v-if="isAdmin">
      <el-icon><DocumentChecked /></el-icon>
      <span>植物审核</span>
    </el-menu-item>
    <el-menu-item index="/guide">
      <el-icon><QuestionFilled /></el-icon>
      <span>新手教程</span>
    </el-menu-item>
  </el-menu>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '../stores/user'
import { HomeFilled, Menu, Star, DataAnalysis, DocumentChecked, Bell, QuestionFilled } from '@element-plus/icons-vue'

const route = useRoute()
const userStore = useUserStore()

const activeMenu = computed(() => {
  return route.path
})

const isAdmin = computed(() => {
  return userStore.isAdmin()
})
</script>

<style scoped>
.nav-menu {
  border-bottom: 1px solid #e6e6e6;
}
</style>

