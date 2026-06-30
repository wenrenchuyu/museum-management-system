<template>
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <el-aside width="220px" class="sidebar">
      <div class="sidebar-header">
        <el-icon :size="24"><Monitor /></el-icon>
        <span>文物管理系统</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
      >
        <el-menu-item index="/admin/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>控制台概览</span>
        </el-menu-item>
        <el-menu-item index="/admin/artifacts">
          <el-icon><Collection /></el-icon>
          <span>文物全信息管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/halls">
          <el-icon><OfficeBuilding /></el-icon>
          <span>展厅状态管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/borrow">
          <el-icon><Connection /></el-icon>
          <span>借展流转跟踪台账</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <!-- 主内容区 -->
    <el-container>
      <el-header class="top-header">
        <div class="header-left">
          <el-tag type="danger" effect="dark">管理员工作台</el-tag>
          <span class="welcome-text">欢迎，{{ authStore.realName }}</span>
        </div>
        <div class="header-right">
          <span class="role-badge">角色：管理员</span>
          <el-button type="danger" size="small" @click="handleLogout">退出登录</el-button>
        </div>
      </el-header>

      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const activeMenu = computed(() => route.path)

const handleLogout = async () => {
  await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
  authStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.layout-container { height: 100vh; }
.sidebar { background-color: #304156; overflow-y: auto; }
.sidebar-header {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #fff;
  font-size: 16px;
  font-weight: bold;
  border-bottom: 1px solid rgba(255,255,255,0.1);
}
.sidebar .el-menu { border-right: none; }
.top-header {
  background: #fff;
  border-bottom: 1px solid #e6e6e6;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  height: 56px;
}
.header-left { display: flex; align-items: center; gap: 12px; }
.welcome-text { font-size: 14px; color: #606266; }
.header-right { display: flex; align-items: center; gap: 12px; }
.role-badge { font-size: 13px; color: #909399; }
.main-content { background: #f0f2f5; padding: 20px; }
</style>
