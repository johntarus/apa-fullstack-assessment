import { apiClient } from './apiClient'

// All short-link API calls go through the shared apiClient
export const shortUrlService = {
  async create(originalUrl) {
    const { data } = await apiClient.post('/urls', { originalUrl })
    return data
  },

  async getByCode(code) {
    const { data } = await apiClient.get(`/urls/${encodeURIComponent(code)}`)
    return data
  },

  async list() {
    const { data } = await apiClient.get('/urls')
    return data
  },
}

// Turn an axios error into something safe to show the user
export function toUserError(err) {
  if (err.response) {
    return {
      message: err.response.data?.message || 'The request could not be completed.',
      fieldErrors: err.response.data?.fieldErrors || {},
    }
  }
  // No response: network down, server stopped, or timeout
  return { message: 'Cannot reach the server. Check your connection and try again.', fieldErrors: {} }
}
