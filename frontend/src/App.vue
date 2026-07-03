<template>
  <div id="app">
    <nav class="navbar">
      <router-link to="/books" class="brand">📚 線上圖書借閱系統</router-link>
      <template v-if="isLoggedIn">
        <span class="welcome">歡迎，{{ userName }}</span>
        <router-link to="/books">書籍列表</router-link>
        <router-link to="/my-borrowings">我的借閱</router-link>
        <button @click="logout">登出</button>
      </template>
      <template v-else>
        <span class="spacer"></span>
        <router-link to="/login">登入</router-link>
        <router-link to="/register">註冊</router-link>
      </template>
    </nav>
    <router-view />
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'

const router = useRouter()
const route = useRoute()

const isLoggedIn = ref(!!localStorage.getItem('token'))
const userName = ref(localStorage.getItem('userName') || '')

watch(route, () => {
  isLoggedIn.value = !!localStorage.getItem('token')
  userName.value = localStorage.getItem('userName') || ''
})

const logout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('userId')
  localStorage.removeItem('userName')
  isLoggedIn.value = false
  userName.value = ''
  router.push('/login')
}
</script>

<style>
* {
  box-sizing: border-box;
  margin: 0;
  padding: 0;
}

body {
  font-family: sans-serif;
  background: #f5f5f5;
}

.navbar {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px 24px;
  background: #1976d2;
  color: #fff;
}

.navbar a {
  color: #fff;
  text-decoration: none;
}

.navbar .brand {
  font-weight: bold;
  font-size: 18px;
}

.navbar .welcome {
  margin-right: auto;
}

.navbar .spacer {
  flex: 1;
}

.navbar button {
  background: transparent;
  color: #fff;
  border: 1px solid #fff;
  padding: 4px 12px;
  cursor: pointer;
  border-radius: 4px;
}
</style>
