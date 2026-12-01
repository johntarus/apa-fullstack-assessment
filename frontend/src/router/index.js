import { createRouter, createWebHistory } from 'vue-router'
import ShortenerView from '../views/ShortenerView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/', name: 'shortener', component: ShortenerView },
  ],
})

export default router
