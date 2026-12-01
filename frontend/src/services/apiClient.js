import axios from 'axios'

// Shared axios instance: one place for base URL, timeout and headers
export const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080/api',
  timeout: 10000, // fail fast on bad connections so we can fall back to offline mode
  headers: { 'Content-Type': 'application/json' },
})
