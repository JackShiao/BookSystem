<template>
  <div class="auth-container">
    <h2>註冊</h2>
    <form @submit.prevent="handleRegister">
      <div class="form-group">
        <label>手機號碼</label>
        <input v-model="form.phoneNumber" type="tel" placeholder="09xxxxxxxx" required />
      </div>
      <div class="form-group">
        <label>使用者名稱</label>
        <input v-model="form.userName" type="text" required />
      </div>
      <div class="form-group">
        <label>密碼（至少 8 碼）</label>
        <input v-model="form.password" type="password" minlength="8" required />
      </div>
      <p v-if="errorMessage" class="msg-error">{{ errorMessage }}</p>
      <p v-if="successMessage" class="msg-success">{{ successMessage }}</p>
      <button type="submit" :disabled="loading">{{ loading ? '註冊中...' : '註冊' }}</button>
    </form>
    <p class="auth-link">已有帳號？<router-link to="/login">立即登入</router-link></p>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { userApi } from '../api/index.js'

const router = useRouter()

const form = ref({ phoneNumber: '', userName: '', password: '' })
const errorMessage = ref('')
const successMessage = ref('')
const loading = ref(false)

const handleRegister = async () => {
  errorMessage.value = ''
  successMessage.value = ''
  loading.value = true
  try {
    await userApi.register(form.value)
    successMessage.value = '註冊成功！即將跳轉至登入頁面...'
    setTimeout(() => router.push('/login'), 1500)
  } catch (error) {
    errorMessage.value = error.response?.data?.message || '註冊失敗，請稍後再試'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-container { max-width: 400px; margin: 60px auto; background: #fff; padding: 32px; border-radius: 8px; box-shadow: 0 2px 8px rgba(0,0,0,.1); }
h2 { margin-bottom: 24px; }
.form-group { margin-bottom: 16px; display: flex; flex-direction: column; gap: 4px; }
input { padding: 8px; border: 1px solid #ccc; border-radius: 4px; font-size: 14px; }
button { width: 100%; padding: 10px; background: #1976d2; color: #fff; border: none; border-radius: 4px; cursor: pointer; font-size: 15px; }
button:disabled { opacity: .6; cursor: not-allowed; }
.msg-error { color: #d32f2f; margin-bottom: 8px; font-size: 14px; }
.msg-success { color: #388e3c; margin-bottom: 8px; font-size: 14px; }
.auth-link { margin-top: 16px; text-align: center; font-size: 14px; }
</style>
