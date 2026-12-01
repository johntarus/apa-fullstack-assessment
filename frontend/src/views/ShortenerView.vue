<script setup>
import { ref, onMounted } from 'vue'
import { Link2, Copy, Check, ExternalLink, LoaderCircle, Search } from 'lucide-vue-next'
import { shortUrlService, toUserError } from '../services/shortUrlService'

// Form state
const originalUrl = ref('')
const submitting = ref(false)
const formError = ref('')
const fieldError = ref('')
const result = ref(null) // last created / returned link
const resultIsNew = ref(false)

// List state
const links = ref([])
const loadingList = ref(true)
const listError = ref('')

// Lookup state
const lookupInput = ref('')
const lookingUp = ref(false)
const lookupResult = ref(null)
const lookupError = ref('')

// Which code was just copied (for the check icon)
const copiedCode = ref(null)

async function loadLinks() {
  loadingList.value = true
  listError.value = ''
  try {
    links.value = await shortUrlService.list()
  } catch (err) {
    listError.value = toUserError(err).message
  } finally {
    loadingList.value = false
  }
}

async function shorten() {
  formError.value = ''
  fieldError.value = ''
  result.value = null

  if (!originalUrl.value.trim()) {
    fieldError.value = 'URL is required'
    return
  }

  submitting.value = true
  try {
    const link = await shortUrlService.create(originalUrl.value.trim())
    const alreadyListed = links.value.some((l) => l.id === link.id)
    resultIsNew.value = !alreadyListed
    result.value = link
    if (!alreadyListed) links.value.unshift(link)
    originalUrl.value = ''
  } catch (err) {
    const { message, fieldErrors } = toUserError(err)
    if (fieldErrors.originalUrl) fieldError.value = fieldErrors.originalUrl
    else formError.value = message
  } finally {
    submitting.value = false
  }
}

// Accepts a bare code ("aB3xY9") or a full short URL ("http://localhost:8080/r/aB3xY9")
async function lookup() {
  lookupError.value = ''
  lookupResult.value = null
  const code = lookupInput.value.trim().replace(/\/+$/, '').split('/').pop()
  if (!code) {
    lookupError.value = 'Enter a short code or short link'
    return
  }

  lookingUp.value = true
  try {
    lookupResult.value = await shortUrlService.getByCode(code)
  } catch (err) {
    lookupError.value = toUserError(err).message
  } finally {
    lookingUp.value = false
  }
}

async function copy(link) {
  try {
    await navigator.clipboard.writeText(link.shortUrl)
    copiedCode.value = link.shortCode
    setTimeout(() => (copiedCode.value = null), 1500)
  } catch {
    formError.value = 'Could not copy to clipboard. Please copy the link manually.'
  }
}

function formatDate(iso) {
  return new Date(iso).toLocaleString()
}

onMounted(loadLinks)
</script>

<template>
  <div class="max-w-3xl space-y-6">
    <h1 class="text-2xl font-bold text-slate-900">URL Shortener</h1>

    <!-- Create form -->
    <form @submit.prevent="shorten" class="bg-white border border-slate-200 rounded-xl p-5 space-y-3" novalidate>
      <label for="url" class="block text-sm font-medium text-slate-700">Long URL</label>
      <div class="flex flex-col gap-3 sm:flex-row">
        <input
          id="url"
          v-model="originalUrl"
          type="url"
          placeholder="https://example.com/a/very/long/path"
          class="flex-1 min-w-0 rounded-lg border px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
          :class="fieldError ? 'border-red-400' : 'border-slate-300'"
          :disabled="submitting"
        />
        <button
          type="submit"
          class="inline-flex items-center justify-center gap-2 rounded-lg bg-blue-600 px-4 py-2 text-sm font-medium text-white hover:bg-blue-700 disabled:opacity-60"
          :disabled="submitting"
        >
          <LoaderCircle v-if="submitting" class="animate-spin" :size="16" />
          <Link2 v-else :size="16" />
          {{ submitting ? 'Shortening...' : 'Shorten' }}
        </button>
      </div>
      <p v-if="fieldError" class="text-sm text-red-600">{{ fieldError }}</p>
      <p v-if="formError" class="text-sm text-red-600">{{ formError }}</p>

      <!-- Success -->
      <div v-if="result" class="rounded-lg bg-green-50 border border-green-200 p-3 text-sm space-y-2">
        <p class="text-green-800">
          {{ resultIsNew ? 'Short link created:' : 'This URL was already shortened:' }}
        </p>
        <div class="flex flex-wrap items-center gap-3">
          <a :href="result.shortUrl" target="_blank" rel="noopener" class="font-medium text-blue-700 hover:underline break-all">
            {{ result.shortUrl }}
          </a>
          <button type="button" @click="copy(result)" class="inline-flex items-center gap-1 text-slate-600 hover:text-slate-900">
            <Check v-if="copiedCode === result.shortCode" :size="16" class="text-green-600" />
            <Copy v-else :size="16" />
            {{ copiedCode === result.shortCode ? 'Copied' : 'Copy' }}
          </button>
        </div>
      </div>
    </form>

    <!-- Lookup by code -->
    <form @submit.prevent="lookup" class="bg-white border border-slate-200 rounded-xl p-5 space-y-3" novalidate>
      <label for="code" class="block text-sm font-medium text-slate-700">Look up a short link</label>
      <div class="flex flex-col gap-3 sm:flex-row">
        <input
          id="code"
          v-model="lookupInput"
          type="text"
          placeholder="aB3xY9 or http://localhost:8080/r/aB3xY9"
          class="flex-1 min-w-0 rounded-lg border border-slate-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
          :disabled="lookingUp"
        />
        <button
          type="submit"
          class="inline-flex items-center justify-center gap-2 rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50 disabled:opacity-60"
          :disabled="lookingUp"
        >
          <LoaderCircle v-if="lookingUp" class="animate-spin" :size="16" />
          <Search v-else :size="16" />
          {{ lookingUp ? 'Looking up...' : 'Look up' }}
        </button>
      </div>
      <p v-if="lookupError" class="text-sm text-red-600">{{ lookupError }}</p>

      <div v-if="lookupResult" class="rounded-lg bg-slate-50 border border-slate-200 p-3 text-sm space-y-1">
        <a :href="lookupResult.shortUrl" target="_blank" rel="noopener" class="inline-flex items-center gap-1 font-medium text-blue-700 hover:underline">
          {{ lookupResult.shortUrl }} <ExternalLink :size="14" />
        </a>
        <p class="text-slate-600 break-all">Redirects to: {{ lookupResult.originalUrl }}</p>
        <p class="text-xs text-slate-400">Created {{ formatDate(lookupResult.createdAt) }}</p>
      </div>
    </form>

    <!-- List -->
    <section class="space-y-3">
      <h2 class="text-lg font-semibold text-slate-900">Your links</h2>

      <div v-if="loadingList" class="flex items-center gap-2 text-sm text-slate-500">
        <LoaderCircle class="animate-spin" :size="16" /> Loading links...
      </div>

      <div v-else-if="listError" class="rounded-lg bg-red-50 border border-red-200 p-3 text-sm text-red-700 flex items-center justify-between gap-3">
        <span>{{ listError }}</span>
        <button @click="loadLinks" class="font-medium underline">Retry</button>
      </div>

      <p v-else-if="links.length === 0" class="text-sm text-slate-500">
        No links yet. Shorten your first URL above.
      </p>

      <ul v-else class="space-y-2">
        <li
          v-for="link in links"
          :key="link.id"
          class="bg-white border border-slate-200 rounded-xl p-4 flex flex-col gap-2 sm:flex-row sm:items-center sm:justify-between"
        >
          <div class="min-w-0">
            <a :href="link.shortUrl" target="_blank" rel="noopener" class="inline-flex items-center gap-1 font-medium text-blue-700 hover:underline">
              {{ link.shortUrl }} <ExternalLink :size="14" />
            </a>
            <p class="text-sm text-slate-600 truncate" :title="link.originalUrl">{{ link.originalUrl }}</p>
            <p class="text-xs text-slate-400">{{ formatDate(link.createdAt) }}</p>
          </div>
          <button @click="copy(link)" class="inline-flex items-center gap-1 self-start text-sm text-slate-600 hover:text-slate-900 sm:self-center">
            <Check v-if="copiedCode === link.shortCode" :size="16" class="text-green-600" />
            <Copy v-else :size="16" />
            {{ copiedCode === link.shortCode ? 'Copied' : 'Copy' }}
          </button>
        </li>
      </ul>
    </section>
  </div>
</template>
