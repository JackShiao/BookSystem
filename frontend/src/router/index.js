import { createRouter, createWebHistory } from 'vue-router'
import LoginView from '../views/LoginView.vue'
import RegisterView from '../views/RegisterView.vue'
import BookListView from '../views/BookListView.vue'
import MyBorrowingsView from '../views/MyBorrowingsView.vue'

const routes = [
  { path: '/', redirect: '/books' },
  { path: '/login', component: LoginView },
  { path: '/register', component: RegisterView },
  { path: '/books', component: BookListView },
  { path: '/my-borrowings', component: MyBorrowingsView, meta: { requiresAuth: true } }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from) => {
  const token = localStorage.getItem('token')
  if (to.meta.requiresAuth && !token) {
    return '/login'
  }
})

export default router
