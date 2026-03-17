import { ref, onMounted } from 'vue'
import { api } from '../api'
import { normalizeResponse, handleApiError } from '../utils/dataTransform'

function createDataFetcher(apiMethod, dataType, errorMessage) {
  const items = ref([])
  const loading = ref(false)
  const error = ref(null)

  const fetchData = async () => {
    loading.value = true
    error.value = null
    
    try {
      const response = await apiMethod()
      items.value = normalizeResponse(response, dataType)
    } catch (err) {
      error.value = handleApiError(err)
      console.error(errorMessage, err)
    } finally {
      loading.value = false
    }
  }

  onMounted(() => {
    fetchData()
  })

  return {
    items,
    loading,
    error,
    fetchData
  }
}

export function useCarouselData() {
  return createDataFetcher(
    api.carousel.getAll,
    'carousel',
    'Failed to fetch carousel data:'
  )
}

export function useDailyRecommendData() {
  return createDataFetcher(
    api.dailyRecommend.getAll,
    'infoCard',
    'Failed to fetch daily recommend data:'
  )
}

export function useLatestNewsData() {
  return createDataFetcher(
    api.latestNews.getAll,
    'infoCard',
    'Failed to fetch latest news data:'
  )
}

export function useUserData() {
  const user = ref(null)
  const loading = ref(false)
  const error = ref(null)

  const fetchUserProfile = async () => {
    loading.value = true
    error.value = null
    
    try {
      const response = await api.user.getProfile()
      user.value = normalizeResponse(response, 'user')
    } catch (err) {
      error.value = handleApiError(err)
      console.error('Failed to fetch user profile:', err)
    } finally {
      loading.value = false
    }
  }

  const logout = async () => {
    loading.value = true
    error.value = null
    
    try {
      await api.user.logout()
      user.value = null
    } catch (err) {
      error.value = handleApiError(err)
      console.error('Failed to logout:', err)
    } finally {
      loading.value = false
    }
  }

  return {
    user,
    loading,
    error,
    fetchUserProfile,
    logout
  }
}
