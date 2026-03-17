const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:3000/api'

class ApiClient {
  constructor(baseURL) {
    this.baseURL = baseURL
  }

  async request(endpoint, options = {}) {
    const url = `${this.baseURL}${endpoint}`
    const config = {
      headers: {
        'Content-Type': 'application/json',
        ...options.headers
      },
      ...options
    }

    try {
      const response = await fetch(url, config)
      
      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`)
      }

      return await response.json()
    } catch (error) {
      console.error('API request failed:', error)
      throw error
    }
  }

  get(endpoint, options = {}) {
    return this.request(endpoint, {
      method: 'GET',
      ...options
    })
  }

  post(endpoint, data, options = {}) {
    return this.request(endpoint, {
      method: 'POST',
      body: JSON.stringify(data),
      ...options
    })
  }

  put(endpoint, data, options = {}) {
    return this.request(endpoint, {
      method: 'PUT',
      body: JSON.stringify(data),
      ...options
    })
  }

  delete(endpoint, options = {}) {
    return this.request(endpoint, {
      method: 'DELETE',
      ...options
    })
  }
}

export const apiClient = new ApiClient(API_BASE_URL)

export const api = {
  carousel: {
    getAll: () => apiClient.get('/carousel'),
    getById: (id) => apiClient.get(`/carousel/${id}`)
  },
  
  dailyRecommend: {
    getAll: () => apiClient.get('/daily-recommend'),
    getById: (id) => apiClient.get(`/daily-recommend/${id}`)
  },
  
  latestNews: {
    getAll: () => apiClient.get('/latest-news'),
    getById: (id) => apiClient.get(`/latest-news/${id}`)
  },
  
  user: {
    getProfile: () => apiClient.get('/user/profile'),
    logout: () => apiClient.post('/user/logout')
  }
}
