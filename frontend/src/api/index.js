import axios from 'axios'
import router from '../router/index.js'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000
})

api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

api.interceptors.response.use(
  response => response,
  error => {
    if (error.response && error.response.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('userId')
      localStorage.removeItem('userName')
      router.push('/login')
    }
    return Promise.reject(error)
  }
)

export const userApi = {
  register: (data) => api.post('/users/register', data),
  login: (data) => api.post('/users/login', data)
}

export const bookApi = {
  getAllBooks: () => api.get('/books'),
  getBookByIsbn: (isbn) => api.get(`/books/${isbn}`)
}

export const borrowApi = {
  borrowBook: (isbn) => api.post('/borrow', { isbn }),
  returnBook: (recordId) => api.post(`/borrow/return/${recordId}`),
  getMyBorrowings: () => api.get('/borrow/mine')
}
