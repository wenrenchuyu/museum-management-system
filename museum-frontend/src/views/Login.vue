<template>
  <div class="login-container">
    <div class="login-card">
      <h1 class="system-title">博物馆文物数字化管理系统</h1>
      <p class="system-subtitle">Museum Artifact Digital Management System</p>
      <el-divider />
      <el-form ref="formRef" :model="form" :rules="rules" label-width="0" size="large">
        <el-form-item prop="account">
          <el-input
            v-model="form.account"
            placeholder="请输入登录账号"
            :prefix-icon="User"
            clearable
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            :prefix-icon="Lock"
            show-password
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" class="login-btn" @click="handleLogin">
            登 录
          </el-button>
        </el-form-item>
      </el-form>
      <div class="login-tips">
        <p>为博物馆进行更好的管理</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import request from '../utils/request'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const authStore = useAuthStore()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  account: '',
  password: ''
})

const rules = {
  account: [{ required: true, message: '请输入登录账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const res = await request.post('/auth/login', {
      account: form.account,
      password: form.password
    })
    const { token, role, realName, staffId } = res.data

    authStore.setAuth({ token, role, realName, staffId })

    ElMessage.success(`欢迎，${realName}！`)
    router.push(role === 'museum_admin' ? '/admin/dashboard' : '/reader/dashboard')
  } catch (e) {
    // 错误已在拦截器中处理
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
}
.login-card {
  width: 460px;
  padding: 40px 48px;
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}
.system-title {
  font-size: 22px;
  color: #303133;
  text-align: center;
  margin-bottom: 4px;
  letter-spacing: 2px;
}
.system-subtitle {
  font-size: 12px;
  color: #909399;
  text-align: center;
  margin-bottom: 8px;
  font-style: italic;
}
.login-btn {
  width: 100%;
}
.login-tips {
  margin-top: 16px;
  text-align: center;
  font-size: 14px;
  color: #909399;
  letter-spacing: 4px;
}
</style>
