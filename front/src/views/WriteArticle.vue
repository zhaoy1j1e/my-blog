<script setup>
import { ref, watch, nextTick, onMounted, onUnmounted } from 'vue'
import { marked } from 'marked'
import hljs from 'highlight.js'
import Navbar from '../components/Navbar.vue'
import Footer from '../components/Footer.vue'
import WebSocketService from '../services/WebSocketService.js'
import { useTheme } from '../composables/useTheme'

const articleTitle = ref('')
const articleContent = ref('')
const articlePreview = ref('')
const previewRef = ref(null)
const textareaRef = ref(null)
const { isDarkMode } = useTheme()
const imageMap = ref(new Map()) // 存储文件路径和base64的映射
const fileInfoMap = ref(new Map()) // 存储文件路径和文件信息的映射
const separatorRef = ref(null) // 分隔条引用
const isResizing = ref(false) // 是否正在调整大小

// WebSocket上传相关
const uploadProgress = ref({})
const uploadTasks = ref(new Map())
const wsConnected = ref(false)

// 提交相关状态
const submitModalVisible = ref(false)
const submitModalState = ref('uploading') // 'uploading', 'success', 'error'
const submitModalMessage = ref('')
const totalUploadProgress = ref(0)

const closeSubmitModal = () => {
  submitModalVisible.value = false
  // 断开WebSocket连接
  if (WebSocketService.connected) {
    WebSocketService.disconnect()
  }
}

// 分类、标签和封面图
const articleCategory = ref('')
const articleTag = ref('')
const articleCover = ref('')
const categories = ref([])
const tags = ref([])
const coverInputRef = ref(null)
const categoryInputRef = ref(null) // 分类输入框引用
const tagInputRef = ref(null) // 标签输入框引用

// 分类描述
const categoryDescriptions = ref(new Map()) // 存储分类和描述的映射
const showCategoryDescriptionModal = ref(false)
const newCategoryName = ref('')
const newCategoryDescription = ref('')
const hoveredCategory = ref(null) // 当前悬停的分类

// 下拉菜单状态
const showCategoryDropdown = ref(false)
const showTagDropdown = ref(false)
const filteredCategoryOptions = ref([])
const filteredTagOptions = ref([])

// 从后端获取的分类和标签选项
const categoryOptions = ref([])
const tagOptions = ref([])

// 加载分类和标签数据
const loadCategoriesAndTags = async () => {
  try {
    // 这里应该调用后端API获取分类和标签数据
    // 暂时使用模拟数据
    // 实际项目中应该使用axios等HTTP客户端
    const response = await fetch('/api/categories-and-tags')
    const data = await response.json()
    categoryOptions.value = data.categories || []
    tagOptions.value = data.tags || []
    // 加载分类描述
    if (data.categoryDescriptions) {
      data.categoryDescriptions.forEach(item => {
        categoryDescriptions.value.set(item.name, item.description)
      })
    }
  } catch (error) {
    console.error('加载分类和标签失败:', error)
    // 使用模拟数据
    categoryOptions.value = ['技术', '生活', '随笔', '教程']
    tagOptions.value = ['JavaScript', 'Vue', 'React', 'Node.js', 'CSS', 'HTML']
    categoryDescriptions.value.set('技术', '技术相关文章')
    categoryDescriptions.value.set('生活', '生活随笔')
    categoryDescriptions.value.set('随笔', '随想随记')
    categoryDescriptions.value.set('教程', '教程类文章')
  }
}

// 配置marked
marked.setOptions({
  langPrefix: 'hljs language-',
})

// 实时预览
watch(articleContent, async (newContent) => {
  // 将文件路径替换为base64数据或临时URL
  let processedContent = newContent
  imageMap.value.forEach((data, filePath) => {
    processedContent = processedContent.replace(new RegExp(filePath.replace(/[.*+?^${}()|[\]\\]/g, '\\$&'), 'g'), data)
  })
  
  // 处理视频链接
  // 本地视频使用video标签，网页视频使用iframe
  const videoRegex = /\[video\]\(([^)]+)\)/g
  processedContent = processedContent.replace(videoRegex, (match, url) => {
    if (url.startsWith('file://')) {
      // 本地视频 - 使用video标签
      const videoData = imageMap.value.get(url)
      if (videoData) {
        return `<video src="${videoData}" width="100%" height="400" controls style="aspect-ratio: 16/9; object-fit: contain;"></video>`
      }
      return match
    } else if (url.match(/^https?:\/\/(www\.)?(youtube\.com|vimeo\.com|bilibili\.com|youku\.com)/)) {
      // 网页视频 - 使用iframe
      return `<iframe src="${url}" width="100%" height="400" frameborder="0" allowfullscreen style="aspect-ratio: 16/9;"></iframe>`
    } else {
      // 其他视频链接 - 使用video标签
      return `<video src="${url}" width="100%" height="400" controls style="aspect-ratio: 16/9; object-fit: contain;"></video>`
    }
  })
  
  articlePreview.value = marked(processedContent)
  // 等待DOM更新后应用highlight.js
  await nextTick()
  if (previewRef.value) {
    const codeBlocks = previewRef.value.querySelectorAll('pre code')
    codeBlocks.forEach((block) => {
      hljs.highlightElement(block)
    })
    // 为所有链接添加target="_blank"属性
    const links = previewRef.value.querySelectorAll('a')
    links.forEach((link) => {
      link.setAttribute('target', '_blank')
      link.setAttribute('rel', 'noopener noreferrer')
    })
  }
}, { immediate: true })

// 监听主题变化，重新高亮代码
watch(isDarkMode, () => {
  nextTick(() => {
    if (previewRef.value) {
      const codeBlocks = previewRef.value.querySelectorAll('pre code')
      codeBlocks.forEach((block) => {
        hljs.highlightElement(block)
      })
    }
  })
})

// 更新上传状态
const updateUploadStatus = () => {
  uploadProgress.value = WebSocketService.getUploadProgress()
  uploadTasks.value = WebSocketService.getUploadTasks()
  
  if (uploadTasks.value.size > 0) {
    let total = 0
    let count = 0
    for (const hash of uploadTasks.value.keys()) {
      total += (uploadProgress.value[hash] || 0)
      count++
    }
    totalUploadProgress.value = count === 0 ? 0 : total / count
  }
}

// 取消上传
const cancelUpload = () => {
  WebSocketService.cancelUpload()
  updateUploadStatus()
  submitModalVisible.value = false
}

// 连接WebSocket
const connectWebSocket = (token) => {
  WebSocketService.connect(token)
  
  // 注册回调
  WebSocketService.on('onOpen', () => {
    wsConnected.value = true
  })
  
  WebSocketService.on('onClose', () => {
    wsConnected.value = false
  })
  
  WebSocketService.on('onError', () => {
    wsConnected.value = false
  })
  
  WebSocketService.on('onMessage', (event) => {
    // 处理消息时更新上传进度和任务
    updateUploadStatus()
  })
  
  // 定期更新上传状态
  const updateInterval = setInterval(updateUploadStatus, 1000)
  
  // 组件销毁时清除定时器
  onUnmounted(() => {
    clearInterval(updateInterval)
  })
}

// 发布文章
const publishArticle = async () => {
  await submitArticle(1)
}

// 保存草稿
const saveDraft = async () => {
  await submitArticle(0)
}

// 提交文章
const submitArticle = async (isPublished) => {
  try {
    // 收集媒体文件信息
    const media = []
    const filesToUpload = new Map() // 需要上传的文件
    
    // 遍历文章内容中的所有图片和视频
    const imageRegex = /!\[([^\]]*)\]\(([^)]+)\)/g
    const videoRegex = /\[video\]\(([^)]+)\)/g
    
    let match
    
    // 收集图片
    while ((match = imageRegex.exec(articleContent.value)) !== null) {
      const filePath = match[2]
      const fileInfo = fileInfoMap.value.get(filePath)
      if (fileInfo && fileInfo.file) {
        media.push({
          file_name: fileInfo.file_name,
          file_path: fileInfo.file_path,
          file_size: fileInfo.file_size,
          file_type: fileInfo.file_type,
          hash: fileInfo.hash
        })
        // 添加到上传列表
        filesToUpload.set(filePath, fileInfo)
      }
    }
    
    // 收集视频（只收集本地视频）
    while ((match = videoRegex.exec(articleContent.value)) !== null) {
      const filePath = match[1]
      const fileInfo = fileInfoMap.value.get(filePath)
      if (fileInfo && fileInfo.file) {
        media.push({
          file_name: fileInfo.file_name,
          file_path: fileInfo.file_path,
          file_size: fileInfo.file_size,
          file_type: fileInfo.file_type,
          hash: fileInfo.hash
        })
        // 添加到上传列表
        filesToUpload.set(filePath, fileInfo)
      }
    }
    
    // 获取封面图数据（如果是本地上传的图片，从imageMap中获取base64）
    let coverImage = articleCover.value || ''
    if (coverImage && imageMap.value.has(coverImage)) {
      coverImage = imageMap.value.get(coverImage)
    }

    // 构建请求数据
    const articleData = {
      article: {
        title: articleTitle.value,
        content: articleContent.value,
        cover_image: coverImage,
        user_id: '1',
        is_published: isPublished.toString()
      },
      category: categories.value.map(cat => ({
        name: cat,
        description: categoryDescriptions.value.get(cat) || ''
      })),
      tag: tags.value,
      media: media
    }
    
    // 发送请求获取token
    const response = await fetch('http://localhost:8080/myblog/article/publish', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(articleData)
    })
    
    if (response.ok) {
      const result = await response.json()
      console.log(isPublished ? '文章发布成功:' : '草稿保存成功:', result)
      
      const successMsg = `《${articleTitle.value || '无标题'}》已成功${isPublished ? '发布' : '保存'}`
      
      // 获取token并建立WebSocket连接
      const token = result.data.token
      if (token && filesToUpload.size > 0) {
        // 连接WebSocket
        connectWebSocket(token)
        
        submitModalVisible.value = true
        submitModalState.value = 'uploading'
        totalUploadProgress.value = 0
        
        // 开始文件上传
        await WebSocketService.startFileUpload(
          filesToUpload, 
          (uploadedFiles) => {
            console.log('所有文件上传完成:', uploadedFiles)
            submitModalState.value = 'success'
            submitModalMessage.value = successMsg
          },
          (error) => {
            console.error('文件上传失败:', error)
            submitModalState.value = 'error'
            submitModalMessage.value = `文件上传失败: ${error}`
          }
        )
      } else {
        submitModalVisible.value = true
        submitModalState.value = 'success'
        submitModalMessage.value = successMsg
      }
    } else {
      console.error(isPublished ? '文章发布失败:' : '草稿保存失败:', response.statusText)
      submitModalVisible.value = true
      submitModalState.value = 'error'
      submitModalMessage.value = isPublished ? '文章发布失败，请重试！' : '草稿保存失败，请重试！'
    }
  } catch (error) {
    console.error(isPublished ? '文章发布失败:' : '草稿保存失败:', error)
    submitModalVisible.value = true
    submitModalState.value = 'error'
    submitModalMessage.value = isPublished ? '文章发布失败，请重试！' : '草稿保存失败，请重试！'
  }
}

// 计算MD5 hash
const calculateMD5 = async (file) => {
  const buffer = await file.arrayBuffer()
  const hashBuffer = await crypto.subtle.digest('SHA-256', buffer)
  const hashArray = Array.from(new Uint8Array(hashBuffer))
  const hashHex = hashArray.map(b => b.toString(16).padStart(2, '0')).join('')
  return hashHex.substring(0, 32)
}

// 插入图片
const insertImage = () => {
  const input = document.createElement('input')
  input.type = 'file'
  input.accept = 'image/*'
  input.onchange = async (e) => {
    const file = e.target.files[0]
    if (file) {
      const reader = new FileReader()
      reader.onload = async (event) => {
        const base64 = event.target.result
        const filePath = `file://${file.name}`
        // 存储文件路径和base64的映射
        imageMap.value.set(filePath, base64)
        // 计算文件hash
        const hash = await calculateMD5(file)
        // 存储文件信息
        fileInfoMap.value.set(filePath, {
          file_name: file.name,
          file_path: filePath,
          file_size: file.size,
          file_type: file.type,
          hash: hash,
          file: file // 保存文件对象用于上传
        })
        // 在编辑器中显示文件路径
        const imageMarkdown = `![${file.name}](${filePath})`
        // 在光标位置插入图片
        const textarea = textareaRef.value
        const start = textarea.selectionStart
        const end = textarea.selectionEnd
        const text = articleContent.value
        articleContent.value = text.substring(0, start) + imageMarkdown + text.substring(end)
        // 恢复光标位置
        nextTick(() => {
          textarea.selectionStart = textarea.selectionEnd = start + imageMarkdown.length
          textarea.focus()
        })
      }
      reader.readAsDataURL(file)
    }
  }
  input.click()
}

// 插入本地视频
const insertVideo = () => {
  const input = document.createElement('input')
  input.type = 'file'
  input.accept = 'video/*'
  input.onchange = async (e) => {
    const file = e.target.files[0]
    if (file) {
      // 使用URL.createObjectURL生成本地临时URL
      const videoUrl = URL.createObjectURL(file)
      const filePath = `file://${file.name}`
      // 存储文件路径和本地临时URL的映射
      imageMap.value.set(filePath, videoUrl)
      // 计算文件hash
      const hash = await calculateMD5(file)
      // 存储文件信息
      fileInfoMap.value.set(filePath, {
        file_name: file.name,
        file_path: filePath,
        file_size: file.size,
        file_type: file.type,
        hash: hash,
        file: file // 保存文件对象用于上传
      })
      // 在编辑器中显示文件路径
      const videoMarkdown = `[video](${filePath})`
      // 在光标位置插入视频
      const textarea = textareaRef.value
      const start = textarea.selectionStart
      const end = textarea.selectionEnd
      const text = articleContent.value
      articleContent.value = text.substring(0, start) + videoMarkdown + text.substring(end)
      // 恢复光标位置
      nextTick(() => {
        textarea.selectionStart = textarea.selectionEnd = start + videoMarkdown.length
        textarea.focus()
      })
    }
  }
  input.click()
}

// 处理封面图上传
const handleCoverUpload = () => {
  coverInputRef.value.click()
}

// 处理封面图选择
const handleCoverSelect = async (e) => {
  const file = e.target.files[0]
  if (file) {
    const reader = new FileReader()
    reader.onload = async (event) => {
      const base64 = event.target.result
      articleCover.value = `file://${file.name}`
      // 存储封面图
      imageMap.value.set(articleCover.value, base64)
      // 计算文件hash
      const hash = await calculateMD5(file)
      // 存储文件信息
      fileInfoMap.value.set(articleCover.value, {
        file_name: file.name,
        file_path: articleCover.value,
        file_size: file.size,
        file_type: file.type,
        hash: hash,
        file: file,
        is_cover: true
      })
    }
    reader.readAsDataURL(file)
  }
}

// 添加分类
const addCategory = () => {
  if (articleCategory.value && !categories.value.includes(articleCategory.value)) {
    categories.value.push(articleCategory.value)
    articleCategory.value = ''
    showCategoryDropdown.value = false
  }
}

// 移除分类
const removeCategory = (category) => {
  const index = categories.value.indexOf(category)
  if (index > -1) {
    categories.value.splice(index, 1)
  }
}

// 添加标签
const addTag = () => {
  if (articleTag.value && !tags.value.includes(articleTag.value)) {
    tags.value.push(articleTag.value)
    articleTag.value = ''
    showTagDropdown.value = false
  }
}

// 移除标签
const removeTag = (tag) => {
  const index = tags.value.indexOf(tag)
  if (index > -1) {
    tags.value.splice(index, 1)
  }
}

// 过滤分类选项
const filterCategoryOptions = () => {
  if (articleCategory.value) {
    filteredCategoryOptions.value = categoryOptions.value.filter(
      option => option.toLowerCase().includes(articleCategory.value.toLowerCase()) && 
                !categories.value.includes(option)
    )
  } else {
    filteredCategoryOptions.value = categoryOptions.value.filter(
      option => !categories.value.includes(option)
    )
  }
  showCategoryDropdown.value = true
}

// 过滤标签选项
const filterTagOptions = () => {
  if (articleTag.value) {
    filteredTagOptions.value = tagOptions.value.filter(
      option => option.toLowerCase().includes(articleTag.value.toLowerCase()) && 
                !tags.value.includes(option)
    )
  } else {
    filteredTagOptions.value = tagOptions.value.filter(
      option => !tags.value.includes(option)
    )
  }
  showTagDropdown.value = true
}

// 选择分类
const selectCategory = (category) => {
  if (!categories.value.includes(category)) {
    categories.value.push(category)
  }
  articleCategory.value = ''
  showCategoryDropdown.value = false
}

// 选择标签
const selectTag = (tag) => {
  if (!tags.value.includes(tag)) {
    tags.value.push(tag)
  }
  articleTag.value = ''
  showTagDropdown.value = false
}

// 显示添加新分类弹窗
const showAddCategoryModal = () => {
  if (articleCategory.value && !categoryOptions.value.includes(articleCategory.value)) {
    newCategoryName.value = articleCategory.value
    newCategoryDescription.value = ''
    showCategoryDescriptionModal.value = true
  }
}

// 确认添加新分类
const confirmAddCategory = () => {
  if (newCategoryName.value && newCategoryDescription.value) {
    categoryOptions.value.push(newCategoryName.value)
    categoryDescriptions.value.set(newCategoryName.value, newCategoryDescription.value)
    categories.value.push(newCategoryName.value)
    articleCategory.value = ''
    showCategoryDescriptionModal.value = false
  }
}

// 取消添加新分类
const cancelAddCategory = () => {
  showCategoryDescriptionModal.value = false
}

// 点击外部关闭下拉框
const handleClickOutside = (event) => {
  // 检查点击是否在分类输入框外部
  if (categoryInputRef.value && !categoryInputRef.value.contains(event.target)) {
    showCategoryDropdown.value = false
  }
  // 检查点击是否在标签输入框外部
  if (tagInputRef.value && !tagInputRef.value.contains(event.target)) {
    showTagDropdown.value = false
  }
}

// 处理拖拽调整大小
const handleMouseDown = (e) => {
  e.preventDefault()
  isResizing.value = true
  document.body.style.cursor = 'col-resize'
  document.body.style.userSelect = 'none'
}

const handleMouseMove = (e) => {
  if (!isResizing.value) return
  
  const container = separatorRef.value.parentElement
  const containerRect = container.getBoundingClientRect()
  const containerWidth = containerRect.width
  const mouseX = e.clientX - containerRect.left
  
  const leftWidthPercent = (mouseX / containerWidth) * 100
  
  if (leftWidthPercent > 20 && leftWidthPercent < 80) {
    const leftPanel = separatorRef.value.previousElementSibling
    const rightPanel = separatorRef.value.nextElementSibling
    
    leftPanel.style.flex = `0 0 ${leftWidthPercent}%`
    rightPanel.style.flex = `0 0 ${100 - leftWidthPercent}%`
  }
}

const handleMouseUp = () => {
  isResizing.value = false
  document.body.style.cursor = ''
  document.body.style.userSelect = ''
}

// 组件挂载时加载主题和添加事件监听器
onMounted(() => {
  loadCategoriesAndTags()
  
  document.addEventListener('mousemove', handleMouseMove)
  document.addEventListener('mouseup', handleMouseUp)
  document.addEventListener('click', handleClickOutside)
})

// 组件卸载时移除事件监听器
onUnmounted(() => {
  document.removeEventListener('mousemove', handleMouseMove)
  document.removeEventListener('mouseup', handleMouseUp)
  document.removeEventListener('click', handleClickOutside)
})
</script>

<template>
  <div :class="['min-h-screen', isDarkMode ? 'bg-gray-900' : 'bg-gray-50']">
    <Navbar />
    
    <!-- 主体内容区域 -->
    <div class="pt-20 pb-6">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="max-w-6xl mx-auto">
          <div :class="['rounded-xl shadow-lg overflow-hidden', isDarkMode ? 'bg-gray-800' : 'bg-white']">
            <!-- 标题输入区 -->
            <div :class="['p-6 border-b', isDarkMode ? 'border-gray-700' : 'border-gray-200']">
              <div class="flex justify-between items-center">
                <textarea 
                  v-model="articleTitle"
                  placeholder="请输入文章标题"
                  rows="1"
                  :class="['w-full text-2xl font-bold focus:outline-none resize-none overflow-hidden', isDarkMode ? 'bg-gray-800 text-white placeholder-gray-400' : 'bg-white text-gray-800 placeholder-gray-400']"
                  style="min-height: 2.5rem;"
                  @input="(e) => { e.target.style.height = 'auto'; e.target.style.height = e.target.scrollHeight + 'px' }"
                ></textarea>
              </div>
            </div>
            
            <!-- 分类、标签、封面图区域 -->
            <div :class="['px-6 py-4 border-b grid grid-cols-2 gap-4', isDarkMode ? 'border-gray-700' : 'border-gray-200']">
              <!-- 左侧：分类和标签 -->
              <div class="flex flex-col space-y-4">
                <!-- 分类 -->
                <div class="flex items-start space-x-2">
                  <span :class="['text-sm font-medium w-12 flex-shrink-0', isDarkMode ? 'text-gray-300' : 'text-gray-600']">分类</span>
                  <div ref="categoryInputRef" class="flex-1 relative">
                    <div class="flex flex-wrap gap-2 mb-2">
                      <span 
                        v-for="category in categories" 
                        :key="category"
                        :class="['px-2 py-1 rounded-full text-xs flex items-center space-x-1', isDarkMode ? 'bg-blue-900 text-blue-200' : 'bg-blue-100 text-blue-800']"
                        @mouseenter="hoveredCategory = category"
                        @mouseleave="hoveredCategory = null"
                      >
                        <span>{{ category }}</span>
                        <button @click="removeCategory(category)" class="hover:text-red-500">×</button>
                        <!-- 分类描述提示 -->
                        <div 
                          v-if="hoveredCategory === category && categoryDescriptions.get(category)"
                          :class="['absolute z-30 p-2 rounded-lg text-xs max-w-xs -mt-1', isDarkMode ? 'bg-gray-700 text-gray-200' : 'bg-white text-gray-700 shadow-lg border']"
                          style="top: 100%; left: 0; transform: translateY(-100%);"
                        >
                          {{ categoryDescriptions.get(category) }}
                        </div>
                      </span>
                    </div>
                    <div class="relative">
                      <input 
                        v-model="articleCategory"
                        type="text"
                        placeholder="输入分类名称"
                        :class="['w-full px-3 py-2 rounded-lg border focus:outline-none focus:ring-2 focus:ring-primary text-sm', isDarkMode ? 'bg-gray-700 border-gray-600 text-white placeholder-gray-400' : 'bg-white border-gray-300 text-gray-800 placeholder-gray-400']"
                        @input="filterCategoryOptions"
                        @focus="filterCategoryOptions"
                        @keydown.enter="addCategory"
                      />
                      <!-- 分类下拉选项 -->
                      <div 
                        v-if="showCategoryDropdown && filteredCategoryOptions.length > 0"
                        :class="['absolute z-20 w-full mt-1 rounded-lg border shadow-lg max-h-40 overflow-y-auto', isDarkMode ? 'bg-gray-700 border-gray-600' : 'bg-white border-gray-200']"
                      >
                        <div 
                          v-for="option in filteredCategoryOptions" 
                          :key="option"
                          :class="['px-3 py-2 cursor-pointer text-sm', isDarkMode ? 'hover:bg-gray-600 text-gray-200' : 'hover:bg-gray-100 text-gray-700']"
                          @click="selectCategory(option)"
                        >
                          {{ option }}
                        </div>
                      </div>
                      <!-- 添加新分类提示 -->
                      <div 
                        v-if="showCategoryDropdown && articleCategory && !categoryOptions.includes(articleCategory)"
                        :class="['absolute z-20 w-full mt-1 rounded-lg border shadow-lg', isDarkMode ? 'bg-gray-700 border-gray-600' : 'bg-white border-gray-200']"
                      >
                        <div 
                          :class="['px-3 py-2 cursor-pointer text-sm', isDarkMode ? 'hover:bg-gray-600 text-blue-400' : 'hover:bg-gray-100 text-blue-600']"
                          @click="showAddCategoryModal"
                        >
                          添加新分类 "{{ articleCategory }}"
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
                
                <!-- 标签 -->
                <div class="flex items-start space-x-2">
                  <span :class="['text-sm font-medium w-12 flex-shrink-0', isDarkMode ? 'text-gray-300' : 'text-gray-600']">标签</span>
                  <div ref="tagInputRef" class="flex-1 relative">
                    <div class="flex flex-wrap gap-2 mb-2">
                      <span 
                        v-for="tag in tags" 
                        :key="tag"
                        :class="['px-2 py-1 rounded-full text-xs flex items-center space-x-1', isDarkMode ? 'bg-green-900 text-green-200' : 'bg-green-100 text-green-800']"
                      >
                        <span>{{ tag }}</span>
                        <button @click="removeTag(tag)" class="hover:text-red-500">×</button>
                      </span>
                    </div>
                    <div class="relative">
                      <input 
                        v-model="articleTag"
                        type="text"
                        placeholder="输入标签名称"
                        :class="['w-full px-3 py-2 rounded-lg border focus:outline-none focus:ring-2 focus:ring-primary text-sm', isDarkMode ? 'bg-gray-700 border-gray-600 text-white placeholder-gray-400' : 'bg-white border-gray-300 text-gray-800 placeholder-gray-400']"
                        @input="filterTagOptions"
                        @focus="filterTagOptions"
                        @keydown.enter="addTag"
                      />
                      <!-- 标签下拉选项 -->
                      <div 
                        v-if="showTagDropdown && filteredTagOptions.length > 0"
                        :class="['absolute z-20 w-full mt-1 rounded-lg border shadow-lg max-h-40 overflow-y-auto', isDarkMode ? 'bg-gray-700 border-gray-600' : 'bg-white border-gray-200']"
                      >
                        <div 
                          v-for="option in filteredTagOptions" 
                          :key="option"
                          :class="['px-3 py-2 cursor-pointer text-sm', isDarkMode ? 'hover:bg-gray-600 text-gray-200' : 'hover:bg-gray-100 text-gray-700']"
                          @click="selectTag(option)"
                        >
                          {{ option }}
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
              
              <!-- 右侧：封面图 -->
              <div class="flex items-start space-x-2">
                <span :class="['text-sm font-medium w-12 flex-shrink-0', isDarkMode ? 'text-gray-300' : 'text-gray-600']">封面</span>
                <div class="flex-1">
                  <div 
                    @click="handleCoverUpload"
                    :class="['w-full aspect-video rounded-lg border-2 border-dashed cursor-pointer flex items-center justify-center overflow-hidden', isDarkMode ? 'border-gray-600 hover:border-gray-500' : 'border-gray-300 hover:border-gray-400', articleCover ? '' : 'bg-gray-50']"
                  >
                    <img 
                      v-if="articleCover && imageMap.get(articleCover)"
                      :src="imageMap.get(articleCover)"
                      class="w-full h-full object-contain"
                      alt="封面图"
                    />
                    <div v-else class="text-center">
                      <svg class="w-12 h-12 mx-auto text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z"></path>
                      </svg>
                      <span :class="['text-sm mt-2 block', isDarkMode ? 'text-gray-400' : 'text-gray-500']">点击上传封面图</span>
                    </div>
                  </div>
                  <input 
                    ref="coverInputRef"
                    type="file"
                    accept="image/*"
                    class="hidden"
                    @change="handleCoverSelect"
                  />
                </div>
              </div>
            </div>
            
            <!-- 编辑和预览区 -->
            <div class="flex flex-col md:flex-row h-[70vh] p-4 gap-4">
              <!-- 左侧编辑区 -->
              <div :class="['flex-1', isDarkMode ? 'bg-gray-700' : 'bg-white']" style="min-width: 300px;">
                <div class="h-full flex flex-col rounded-lg overflow-hidden border" :class="isDarkMode ? 'border-gray-600' : 'border-gray-200'">
                  <div :class="['p-4 border-b flex items-center justify-between', isDarkMode ? 'bg-gray-600 border-gray-500' : 'bg-gray-50 border-gray-200']">
                    <span :class="['text-sm font-medium', isDarkMode ? 'text-gray-300' : 'text-gray-600']">Markdown 编辑器</span>
                    <div class="flex items-center space-x-2">
                      <button 
                        @click="insertImage"
                        :class="['p-2 rounded-lg transition-all', isDarkMode ? 'hover:bg-gray-500 text-gray-300' : 'hover:bg-gray-200 text-gray-600']"
                        title="插入图片"
                      >
                        <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z"></path>
                        </svg>
                      </button>
                      <button 
                        @click="insertVideo"
                        :class="['p-2 rounded-lg transition-all', isDarkMode ? 'hover:bg-gray-500 text-gray-300' : 'hover:bg-gray-200 text-gray-600']"
                        title="插入本地视频"
                      >
                        <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 10l4.553-2.276A1 1 0 0121 8.618v6.764a1 1 0 01-1.447.894L15 14M5 18h8a2 2 0 002-2V8a2 2 0 00-2-2H5a2 2 0 00-2 2v8a2 2 0 002 2z"></path>
                        </svg>
                      </button>
                    </div>
                  </div>
                  <textarea
                    ref="textareaRef"
                    v-model="articleContent"
                    placeholder="请使用 Markdown 格式编写文章..."
                    :class="['flex-1 w-full p-6 font-mono text-sm focus:outline-none resize-none', isDarkMode ? 'bg-gray-700 text-gray-200 placeholder-gray-500' : 'bg-white text-gray-800 placeholder-gray-400']"
                  ></textarea>
                </div>
              </div>
              
              <!-- 分隔条 -->
              <div 
                ref="separatorRef"
                @mousedown="handleMouseDown"
                class="w-1 md:w-1 cursor-col-resize" 
                :class="isDarkMode ? 'bg-gray-600' : 'bg-gray-200'" 
                style="touch-action: none;"
              ></div>
              
              <!-- 右侧预览区 -->
              <div class="flex-1" style="min-width: 300px;">
                <div class="h-full flex flex-col rounded-lg overflow-hidden border" :class="isDarkMode ? 'border-gray-600' : 'border-gray-200'">
                  <div :class="['p-4 border-b flex items-center justify-between', isDarkMode ? 'bg-gray-600 border-gray-500' : 'bg-gray-50 border-gray-200']">
                    <span :class="['text-sm font-medium', isDarkMode ? 'text-gray-300' : 'text-gray-600']">实时预览</span>
                  </div>
                  <div 
                    ref="previewRef"
                    :class="['flex-1 p-6 overflow-auto', isDarkMode ? 'bg-gray-700 text-gray-200 dark' : 'bg-white text-gray-800']"
                    v-html="articlePreview"
                  ></div>
                </div>
              </div>
            </div>
            
            <!-- 底部操作区 -->
            <div :class="['p-6 border-t flex justify-end space-x-4', isDarkMode ? 'border-gray-700' : 'border-gray-200']">
              <button 
                @click="saveDraft"
                :class="['px-6 py-3 border rounded-lg transition-all', isDarkMode ? 'border-gray-600 text-gray-300 hover:bg-gray-700' : 'border-gray-300 text-gray-700 hover:bg-gray-50']"
              >
                保存草稿
              </button>
              <button 
                @click="publishArticle"
                class="px-6 py-3 bg-gradient-to-r from-primary to-primary-light text-white font-bold rounded-lg hover:shadow-lg transition-all duration-300"
              >
                发布文章
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <Footer />
    
    <!-- 分类描述弹窗 -->
    <div v-if="showCategoryDescriptionModal" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
      <div :class="['p-6 rounded-lg max-w-md w-full', isDarkMode ? 'bg-gray-800 text-white' : 'bg-white text-gray-800']">
        <h3 class="text-lg font-medium mb-4">添加新分类</h3>
        <div class="space-y-4">
          <div>
            <label class="block text-sm font-medium mb-1">分类名称</label>
            <input 
              v-model="newCategoryName"
              type="text"
              readonly
              :class="['w-full px-3 py-2 rounded-lg border bg-gray-100', isDarkMode ? 'border-gray-600 text-gray-400' : 'border-gray-300 text-gray-500']"
            />
          </div>
          <div>
            <label class="block text-sm font-medium mb-1">分类描述</label>
            <textarea 
              v-model="newCategoryDescription"
              placeholder="请输入分类描述..."
              rows="3"
              :class="['w-full px-3 py-2 rounded-lg border focus:outline-none focus:ring-2 focus:ring-primary', isDarkMode ? 'bg-gray-700 border-gray-600 text-white placeholder-gray-400' : 'bg-white border-gray-300 text-gray-800 placeholder-gray-400']"
            ></textarea>
          </div>
        </div>
        <div class="mt-6 flex justify-end space-x-3">
          <button 
            @click="cancelAddCategory"
            :class="['px-4 py-2 rounded-lg', isDarkMode ? 'bg-gray-700 text-white hover:bg-gray-600' : 'bg-gray-100 text-gray-700 hover:bg-gray-200']"
          >
            取消
          </button>
          <button 
            @click="confirmAddCategory"
            :class="['px-4 py-2 rounded-lg bg-primary text-white hover:bg-primary-dark']"
          >
            确认
          </button>
        </div>
      </div>
    </div>
    
    <!-- 提交状态弹窗 -->
    <div v-if="submitModalVisible" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
      <div :class="['p-6 rounded-lg max-w-md w-full text-center', isDarkMode ? 'bg-gray-800 text-white' : 'bg-white text-gray-800']">
        
        <!-- 上传中状态 -->
        <template v-if="submitModalState === 'uploading'">
          <h3 class="text-lg font-medium mb-4">正在上传媒体文件...</h3>
          <div class="mb-2 text-sm text-right">{{ Math.round(totalUploadProgress) }}%</div>
          <div :class="['w-full h-2 rounded-full overflow-hidden mb-6', isDarkMode ? 'bg-gray-700' : 'bg-gray-200']">
            <div 
              :class="['h-full transition-all duration-300', isDarkMode ? 'bg-blue-500' : 'bg-blue-600']"
              :style="{ width: `${totalUploadProgress}%` }"
            ></div>
          </div>
          <div class="flex justify-end">
            <button 
              @click="cancelUpload"
              :class="['px-4 py-2 rounded-lg', isDarkMode ? 'bg-gray-700 text-white hover:bg-gray-600' : 'bg-gray-200 text-gray-700 hover:bg-gray-300']"
            >
              取消上传
            </button>
          </div>
        </template>

        <!-- 成功状态 -->
        <template v-else-if="submitModalState === 'success'">
          <div class="text-green-500 mb-4">
            <svg class="w-16 h-16 mx-auto" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"></path>
            </svg>
          </div>
          <h3 class="text-xl font-medium mb-6">{{ submitModalMessage }}</h3>
          <button 
            @click="closeSubmitModal"
            :class="['px-6 py-2 rounded-lg text-white transition-colors', isDarkMode ? 'bg-blue-600 hover:bg-blue-500' : 'bg-blue-500 hover:bg-blue-600']"
          >
            确认
          </button>
        </template>

        <!-- 失败状态 -->
        <template v-else-if="submitModalState === 'error'">
          <div class="text-red-500 mb-4">
            <svg class="w-16 h-16 mx-auto" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path>
            </svg>
          </div>
          <h3 class="text-xl font-medium mb-2">操作失败</h3>
          <p class="mb-6 text-sm opacity-80">{{ submitModalMessage }}</p>
          <button 
            @click="closeSubmitModal"
            :class="['px-6 py-2 rounded-lg text-white transition-colors', isDarkMode ? 'bg-blue-600 hover:bg-blue-500' : 'bg-blue-500 hover:bg-blue-600']"
          >
            关闭
          </button>
        </template>
        
      </div>
    </div>
  </div>
</template>

<style scoped>
/* 自定义滚动条 */
::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}

::-webkit-scrollbar-track {
  background: #f1f1f1;
}

::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 4px;
}

::-webkit-scrollbar-thumb:hover {
  background: #a1a1a1;
}

/* 深色模式下的滚动条 */
.dark ::-webkit-scrollbar-track {
  background: #1f2937;
}

.dark ::-webkit-scrollbar-thumb {
  background: #4b5563;
}

.dark ::-webkit-scrollbar-thumb:hover {
  background: #6b7280;
}

/* 预览区样式 */
:deep(h1),
:deep(h2),
:deep(h3),
:deep(h4),
:deep(h5),
:deep(h6) {
  margin-top: 1.5rem;
  margin-bottom: 1rem;
  font-weight: 600;
  line-height: 1.25;
}

:deep(h1) {
  font-size: 1.875rem;
}

:deep(h2) {
  font-size: 1.5rem;
}

:deep(h3) {
  font-size: 1.25rem;
}

:deep(p) {
  margin-bottom: 1rem;
  line-height: 1.5;
}

:deep(ul),
:deep(ol) {
  margin-bottom: 1rem;
  padding-left: 1.5rem;
}

:deep(li) {
  margin-bottom: 0.5rem;
}

:deep(code:not(.hljs)) {
  background-color: #f3f4f6;
  padding: 0.2em 0.4em;
  border-radius: 3px;
  font-family: monospace;
  font-size: 0.875em;
}

:deep(pre) {
  margin-bottom: 1rem;
}

:deep(.hljs) {
  padding: 1rem;
  border-radius: 0.375rem;
  overflow-x: auto;
}

/* 图片样式 */
:deep(img) {
  max-width: 100%;
  height: auto;
  aspect-ratio: 16/9;
  object-fit: contain;
}

:deep(blockquote) {
  border-left: 4px solid #e5e7eb;
  padding-left: 1rem;
  margin-bottom: 1rem;
  color: #4b5563;
}

:deep(a) {
  color: #10b981;
  text-decoration: none;
}

:deep(a:hover) {
  text-decoration: underline;
}

/* 深色模式下的预览区样式 */
:deep(.dark h1),
:deep(.dark h2),
:deep(.dark h3),
:deep(.dark h4),
:deep(.dark h5),
:deep(.dark h6) {
  color: #f3f4f6;
}

:deep(.dark p) {
  color: #e5e7eb;
}

:deep(.dark ul),
:deep(.dark ol) {
  color: #e5e7eb;
}

:deep(.dark code:not(.hljs)) {
  background-color: #374151;
  color: #e5e7eb;
}

:deep(.dark blockquote) {
  border-left: 4px solid #374151;
  color: #9ca3af;
}

:deep(.dark a) {
  color: #34d399;
}
</style>
