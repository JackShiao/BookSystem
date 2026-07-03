<template>
  <div class="page-container">
    <h2>我的借閱紀錄</h2>
    <div v-if="loading" class="loading">載入中...</div>
    <div v-else-if="borrowings.length === 0" class="empty">目前沒有借閱紀錄</div>
    <table v-else class="borrow-table">
      <thead>
        <tr>
          <th>書名</th>
          <th>作者</th>
          <th>ISBN</th>
          <th>借閱時間</th>
          <th>歸還時間</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="record in borrowings" :key="record.recordId">
          <td>{{ record.bookName }}</td>
          <td>{{ record.author }}</td>
          <td>{{ record.isbn }}</td>
          <td>{{ formatDate(record.borrowingTime) }}</td>
          <td>{{ record.returnTime ? formatDate(record.returnTime) : '—' }}</td>
          <td>
            <button
              v-if="!record.returnTime"
              @click="returnBook(record.recordId)"
              :disabled="returningId === record.recordId"
            >
              {{ returningId === record.recordId ? '處理中...' : '還書' }}
            </button>
            <span v-else class="returned">已歸還</span>
          </td>
        </tr>
      </tbody>
    </table>
    <p v-if="message" :class="messageClass">{{ message }}</p>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { borrowApi } from '../api/index.js'

const borrowings = ref([])
const loading = ref(true)
const message = ref('')
const messageClass = ref('')
const returningId = ref(null)

onMounted(async () => {
  await loadBorrowings()
})

const loadBorrowings = async () => {
  loading.value = true
  try {
    const response = await borrowApi.getMyBorrowings()
    borrowings.value = response.data.data
  } catch {
    message.value = '載入借閱紀錄失敗'
    messageClass.value = 'msg-error'
  } finally {
    loading.value = false
  }
}

const returnBook = async (recordId) => {
  message.value = ''
  returningId.value = recordId
  try {
    await borrowApi.returnBook(recordId)
    message.value = '還書成功！'
    messageClass.value = 'msg-success'
    await loadBorrowings()
  } catch (error) {
    message.value = error.response?.data?.message || '還書失敗'
    messageClass.value = 'msg-error'
  } finally {
    returningId.value = null
  }
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleString('zh-TW')
}
</script>

<style scoped>
.page-container { padding: 24px; }
h2 { margin-bottom: 20px; }
.loading, .empty { padding: 40px; text-align: center; color: #888; }
.borrow-table { width: 100%; border-collapse: collapse; background: #fff; border-radius: 8px; overflow: hidden; box-shadow: 0 2px 6px rgba(0,0,0,.1); }
.borrow-table th { background: #1976d2; color: #fff; padding: 12px 16px; text-align: left; font-size: 14px; }
.borrow-table td { padding: 12px 16px; border-bottom: 1px solid #eee; font-size: 14px; }
.borrow-table tr:last-child td { border-bottom: none; }
button { padding: 5px 14px; background: #388e3c; color: #fff; border: none; border-radius: 4px; cursor: pointer; }
button:disabled { background: #ccc; cursor: not-allowed; }
.returned { color: #888; font-size: 13px; }
.msg-error { color: #d32f2f; margin-top: 16px; }
.msg-success { color: #388e3c; margin-top: 16px; }
</style>
