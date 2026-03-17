export const dataTransformers = {
  carousel: {
    toCarouselItem: (backendData) => {
      return {
        title: backendData.title || backendData.name || '',
        description: backendData.description || backendData.content || backendData.summary || '',
        image: backendData.image || backendData.cover_image || backendData.imageUrl || '',
        id: backendData.id || backendData._id
      }
    },
    
    toCarouselItems: (backendDataArray) => {
      return Array.isArray(backendDataArray) 
        ? backendDataArray.map(item => dataTransformers.carousel.toCarouselItem(item))
        : []
    }
  },
  
  infoCard: {
    toInfoCard: (backendData) => {
      return {
        title: backendData.title || backendData.name || backendData.headline || '',
        description: backendData.description || backendData.content || backendData.summary || backendData.excerpt || '',
        gradient: backendData.gradient || backendData.color || 'from-primary to-primary-light',
        image: backendData.image || backendData.cover_image || backendData.imageUrl || '',
        id: backendData.id || backendData._id
      }
    },
    
    toInfoCards: (backendDataArray) => {
      return Array.isArray(backendDataArray)
        ? backendDataArray.map(item => dataTransformers.infoCard.toInfoCard(item))
        : []
    }
  },
  
  user: {
    toUserProfile: (backendData) => {
      return {
        id: backendData.id || backendData._id,
        username: backendData.username || backendData.name || backendData.nickname || '',
        email: backendData.email || '',
        avatar: backendData.avatar || backendData.profile_image || backendData.avatarUrl || '',
        bio: backendData.bio || backendData.introduction || backendData.description || ''
      }
    }
  }
}

export const validateData = {
  carousel: (data) => {
    if (!data) return false
    return typeof data.title === 'string' || typeof data.name === 'string'
  },
  
  infoCard: (data) => {
    if (!data) return false
    return typeof data.title === 'string' || typeof data.name === 'string'
  },
  
  user: (data) => {
    if (!data) return false
    return typeof data.username === 'string' || typeof data.name === 'string'
  }
}

export const normalizeResponse = (response, type) => {
  if (!response) return null
  
  const data = response.data || response
  
  switch (type) {
    case 'carousel':
      return Array.isArray(data) 
        ? dataTransformers.carousel.toCarouselItems(data)
        : dataTransformers.carousel.toCarouselItem(data)
    
    case 'infoCard':
      return Array.isArray(data)
        ? dataTransformers.infoCard.toInfoCards(data)
        : dataTransformers.infoCard.toInfoCard(data)
    
    case 'user':
      return dataTransformers.user.toUserProfile(data)
    
    default:
      return data
  }
}

export const handleApiError = (error) => {
  console.error('API Error:', error)
  
  if (error.response) {
    return {
      success: false,
      message: error.response.data?.message || '请求失败',
      status: error.response.status
    }
  } else if (error.request) {
    return {
      success: false,
      message: '网络错误，请检查连接',
      status: 0
    }
  } else {
    return {
      success: false,
      message: error.message || '未知错误',
      status: -1
    }
  }
}
