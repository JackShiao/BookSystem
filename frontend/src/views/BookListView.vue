<template>
  <div class="page-container">
    <h2>書籍列表</h2>
    <div v-if="loading" class="loading">載入中...</div>
    <div v-else-if="books.length === 0" class="empty">目前沒有書籍資料</div>
    <div v-else class="book-grid">
      <div v-for="book in books" :key="book.isbn" class="book-card">
        <h3>{{ book.name }}</h3>
        <p class="author">{{ book.author }}</p>
        <p class="isbn">ISBN：{{ book.isbn }}</p>
        <p class="intro">{{ book.introduction }}</p>
        <div class="book-footer">
          <span :class="book.availableCount > 0 ? 'available' : 'unavailable'">
            可借：{{ book.availableCount }} / {{ book.totalCount }}
          </span>
          <template v-if="isLoggedIn">
            <button
              @click="borrowBook(book.isbn)"
              :disabled="book.availableCount === 0 || borrowingIsbn === book.isbn"
            >
              {{ borrowingIsbn === book.isbn ? '處理中...' : (book.availableCount === 0 ? '無庫存' : '借閱') }}
            </button>
          </template>
          <router-link v-else to="/login" class="login-hint">登入後借閱</router-link>
        </div>
      </div>
    </div>
    <p v-if="message" :class="messageClass">{{ message }}</p>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { bookApi, borrowApi } from '../api/index.js'

const books = ref([])
const loading = ref(true)
const message = ref('')
const messageClass = ref('')
const borrowingIsbn = ref(null)

const isLoggedIn = computed(() => !!localStorage.getItem('token'))

onMounted(async () => {
  await loadBooks()
})

const loadBooks = async () => {
  loading.value = true
  try {
    const response = await bookApi.getAllBooks()
    books.value = response.data.data
  } catch {
    message.value = '載入書籍失敗'
    messageClass.value = 'msg-error'
  } finally {
    loading.value = false
  }
}

const borrowBook = async (isbn) => {
  message.value = ''
  borrowingIsbn.value = isbn
  try {
    await borrowApi.borrowBook(isbn)
    message.value = '借閱成功！'
    messageClass.value = 'msg-success'
    await loadBooks()
  } catch (error) {
    message.value = error.response?.data?.message || '借閱失敗'
    messageClass.value = 'msg-error'
  } finally {
    borrowingIsbn.value = null
  }
}
</script>

<style scoped>
.page-container { padding: 24px; }
h2 { margin-bottom: 20px; }
.loading, .empty { padding: 40px; text-align: center; color: #888; }
.book-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); gap: 20px; }
.book-card { background: #fff; border-radius: 8px; padding: 20px; box-shadow: 0 2px 6px rgba(0,0,0,.1); display: flex; flex-direction: column; gap: 8px; }
.book-card h3 { font-size: 16px; }
.author { color: #555; font-size: 14px; }
.isbn { color: #888; font-size: 12px; }
.intro { font-size: 13px; color: #444; flex: 1; }
.book-footer { display: flex; justify-content: space-between; align-items: center; margin-top: 8px; }
.available { color: #388e3c; font-size: 13px; }
.unavailable { color: #888; font-size: 13px; }
button { padding: 6px 16px; background: #1976d2; color: #fff; border: none; border-radius: 4px; cursor: pointer; }
button:disabled { background: #ccc; cursor: not-allowed; }
.login-hint { color: #1976d2; text-decoration: none; font-size: 14px; font-weight: 500; }
.login-hint:hover { text-decoration: underline; }
.msg-error { color: #d32f2f; margin-top: 16px; }
.msg-success { color: #388e3c; margin-top: 16px; }
</style>
