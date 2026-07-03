<template>
  <div class="auth-container">
    <h2>登入</h2>
    <form @submit.prevent="handleLogin">
      <div class="form-group">
        <label>手機號碼</label>
        <input v-model="form.phoneNumber" type="tel" placeholder="09xxxxxxxx" required />
      </div>
      <div class="form-group">
        <label>密碼</label>
        <input v-model="form.password" type="password" required />
      </div>
      <p v-if="errorMessage" class="msg-error">{{ errorMessage }}</p>
      <button type="submit" :disabled="loading">{{ loading ? '登入中...' : '登入' }}</button>
    </form>
    <p class="auth-link">還沒有帳號？<router-link to="/register">立即註冊</router-link></p>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { userApi } from '../api/index.js'

const router = useRouter()

const form = ref({ phoneNumber: '', password: '' })
const errorMessage = ref('')
const loading = ref(false)

const handleLogin = async () => {
  errorMessage.value = ''
  loading.value = true
  try {
    const response = await userApi.login(form.value)
    const { token, userId, userName } = response.data.data
    localStorage.setItem('token', token)
    localStorage.setItem('userId', String(userId))
    localStorage.setItem('userName', userName)
    router.push('/books')
  } catch (error) {
    errorMessage.value = error.response?.data?.message || '登入失敗，請稍後再試'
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
.auth-link { margin-top: 16px; text-align: center; font-size: 14px; }
</style>
