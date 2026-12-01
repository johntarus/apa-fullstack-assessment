<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { LayoutDashboard, ShieldCheck, Menu } from 'lucide-vue-next'

const isOnline = ref(navigator.onLine)
const menuOpen = ref(false)

const updateOnlineStatus = () => {
  isOnline.value = navigator.onLine
}

onMounted(() => {
  window.addEventListener('online', updateOnlineStatus)
  window.addEventListener('offline', updateOnlineStatus)
})

onUnmounted(() => {
  window.removeEventListener('online', updateOnlineStatus)
  window.removeEventListener('offline', updateOnlineStatus)
})

// Add nav items here once the system is known
const navItems = [
  { to: '/', label: 'Dashboard', icon: LayoutDashboard },
]
</script>

<template>
  <div class="min-h-screen bg-slate-50 md:flex">
    <!-- Sidebar (desktop) / dropdown (mobile) -->
    <aside class="bg-slate-900 text-white md:w-64 md:min-h-screen md:flex md:flex-col">
      <div class="p-4 md:p-6 flex items-center justify-between">
        <div class="flex items-center gap-3">
          <ShieldCheck class="text-blue-400" :size="28" />
          <span class="text-xl font-bold">APA Portal</span>
        </div>
        <button class="md:hidden" @click="menuOpen = !menuOpen" aria-label="Toggle menu">
          <Menu :size="24" />
        </button>
      </div>

      <nav :class="menuOpen ? 'block' : 'hidden'" class="px-4 pb-4 space-y-2 md:block">
        <RouterLink
          v-for="item in navItems"
          :key="item.to"
          :to="item.to"
          @click="menuOpen = false"
          class="flex items-center gap-3 p-3 rounded-lg hover:bg-slate-800"
          active-class="bg-slate-800"
        >
          <component :is="item.icon" :size="20" />
          {{ item.label }}
        </RouterLink>
      </nav>
    </aside>

    <main class="flex-1 min-w-0">
      <div v-if="!isOnline" class="bg-amber-100 text-amber-800 px-6 py-3 text-sm">
        You are offline. Changes will be saved on this device and synced when you reconnect.
      </div>

      <section class="p-4 md:p-6">
        <RouterView />
      </section>
    </main>
  </div>
</template>
