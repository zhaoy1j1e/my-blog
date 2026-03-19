const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/myblog'

class ApiClient {
  constructor(baseURL) {
    this.baseURL = baseURL
  }

  async request(endpoint, options = {}) {
    const url = `${this.baseURL}${endpoint}`
    
    // 获取本地存储的 token
    const token = localStorage.getItem('token')
    
    // 组装 headers
    const headers = {
      'Content-Type': 'application/json',
      ...options.headers
    }
    
    // 如果有 token，则在请求头中携带凭证 (可以根据后端要求修改 Header Key, 比如 'Authorization' 配合 'Bearer ')
    if (token) {
      headers['Authorization'] = `Bearer ${token}`
      // 或者如果后端使用的是自定义 Header, 例如: headers['token'] = token
    }

    const config = {
      ...options,
      headers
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
    login: (data) => apiClient.post('/login', data),
    getProfile: () => apiClient.get('/user/profile'),
    logout: () => apiClient.post('/user/logout')
  }
}
