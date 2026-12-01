<script setup>
import { ref, onMounted } from 'vue'
import { apiClient } from '../services/apiClient'

const apiStatus = ref('checking...')

onMounted(async () => {
  try {
    const { data } = await apiClient.get('/health')
    apiStatus.value = typeof data === 'string' ? data : JSON.stringify(data)
  } catch {
    apiStatus.value = 'unreachable'
  }
})
</script>

<template>
  <div class="space-y-4">
    <h1 class="text-2xl font-bold text-slate-900">Dashboard</h1>
    <div class="bg-white border border-slate-200 rounded-xl p-5 text-sm text-slate-600">
      API status: <span class="font-medium text-slate-900">{{ apiStatus }}</span>
    </div>
  </div>
</template>
