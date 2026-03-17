// WebSocket服务类 - 文件分片上传
class WebSocketService {
  constructor() {
    this.ws = null
    this.connected = false
    this.uploadTasks = new Map() // 存储上传任务
    this.uploadProgress = {} // 存储上传进度
    this.showUploadProgress = false // 是否显示上传进度弹窗
    this.onFileUploaded = null // 上传完成回调
    this.onUploadFailed = null // 上传失败回调
    this.callbacks = {
      onOpen: null,
      onClose: null,
      onError: null,
      onMessage: null
    }
    this.CHUNK_SIZE = 5 * 1024 * 1024 // 5MB分片大小
    this.maxRetry = 3 // 最大重试次数
    this.retryInterval = 100 // 重试间隔(ms)
  }

  // 1. 连接WebSocket
  connect(token) {
    // 关闭现有连接
    if (this.ws) {
      this.ws.close()
    }
    
    // 建立新连接
    this.ws = new WebSocket(`ws://localhost:8080/myblog/ws?token=${token}`)
    this.ws.binaryType = 'arraybuffer'
    
    this.ws.onopen = () => {
      console.log('WebSocket连接成功')
      this.connected = true
      if (this.callbacks.onOpen) {
        this.callbacks.onOpen()
      }
    }
    
    this.ws.onmessage = (event) => {
      this.handleMessage(event)
    }
    
    this.ws.onclose = () => {
      console.log('WebSocket连接关闭')
      this.connected = false
      // 连接关闭时自动关闭上传进度弹窗
      this.showUploadProgress = false
      if (this.callbacks.onClose) {
        this.callbacks.onClose()
      }
    }
    
    this.ws.onerror = (error) => {
      console.error('WebSocket错误:', error)
      this.connected = false
      // 连接错误时也关闭上传进度弹窗
      this.showUploadProgress = false
      if (this.callbacks.onError) {
        this.callbacks.onError(error)
      }
    }
  }

  // 断开连接
  disconnect() {
    if (this.ws) {
      this.ws.close()
      this.ws = null
    }
    this.connected = false
  }

  // 注册回调
  on(event, callback) {
    if (this.callbacks.hasOwnProperty(event)) {
      this.callbacks[event] = callback
    }
  }

  // 2. 计算文件Hash (使用SparkMD5)
  async calculateFileHash(file) {
    return new Promise((resolve, reject) => {
      // 动态导入SparkMD5
      import('spark-md5').then(({ default: SparkMD5 }) => {
        const spark = new SparkMD5.ArrayBuffer()
        const reader = new FileReader()
        const chunkSize = this.CHUNK_SIZE
        const chunks = Math.ceil(file.size / chunkSize)
        let currentChunk = 0

        reader.onload = (e) => {
          spark.append(e.target.result)
          currentChunk++
          if (currentChunk < chunks) {
            loadNextChunk()
          } else {
            const hash = spark.end()
            resolve(hash)
          }
        }

        reader.onerror = (e) => reject(e)

        const loadNextChunk = () => {
          const start = currentChunk * chunkSize
          const end = Math.min(start + chunkSize, file.size)
          reader.readAsArrayBuffer(file.slice(start, end))
        }

        loadNextChunk()
      }).catch(reject)
    })
  }

  // 3. 发送预检请求
  sendPreflightRequest(task) {
    if (!this.connected || !this.ws) {
      console.error('WebSocket未连接，无法发送预检请求')
      return false
    }
    
    const { file, hash, chunkCount } = task
    const fileExt = file.name.split('.').pop() || ''
    
    // 创建预检请求对象 - 文本格式
    const preflightData = {
      preCheck: true,
      fileHash: hash,
      fileName: file.name,
      fileSize: file.size,
      fileExt: fileExt,
      totalChunks: chunkCount,
      chunkSize: this.CHUNK_SIZE
    }
    
    // 发送JSON字符串
    const jsonString = JSON.stringify(preflightData)
    this.ws.send(jsonString)
    console.log('发送预检请求:', preflightData)
    return true
  }

  // 处理消息
  handleMessage(event) {
    try {
      let message = null
      
      // 处理文本消息
      if (typeof event.data === 'string') {
        try {
          if (!event.data || event.data.trim() === '') {
            console.log('收到空消息，跳过解析')
            return
          }
          message = JSON.parse(event.data)
          console.log('收到文本消息:', message)
        } catch (error) {
          console.error('解析JSON字符串失败:', error)
          return
        }
      } else if (event.data instanceof ArrayBuffer) {
        // ArrayBuffer消息，转换为文本后解析
        const decoder = new TextDecoder()
        const text = decoder.decode(event.data)
        try {
          if (!text || text.trim() === '') {
            console.log('收到空消息，跳过解析')
            return
          }
          message = JSON.parse(text)
          console.log('收到二进制消息(转文本):', message)
        } catch (error) {
          console.error('解析ArrayBuffer消息失败:', error)
          return
        }
      } else {
        console.log('收到未知类型的消息:', typeof event.data)
        return
      }
      
      // 处理解析后的消息
      if (message) {
        this.processMessage(message)
      }
      
      // 调用onMessage回调
      if (this.callbacks.onMessage) {
        this.callbacks.onMessage(event)
      }
    } catch (error) {
      console.error('处理消息时出错:', error)
    }
  }

  // 处理后端返回的消息
  processMessage(message) {
    if (message.code === 200) {
      // 4. 预检响应 - 包含已上传分片信息
      if (message.fileHash && message.uploadedChunks !== undefined) {
        this.handlePreflightResponse(message)
      } 
      // 上传进度
      else if (message.chunkIndex !== undefined && message.progress !== undefined) {
        this.handleUploadProgress(message)
      } 
      // 10. 上传完成 - 返回上传结果
      else if (message.filePath) {
        this.handleUploadCompleted(message)
      }
    } else if (message.code === 500) {
      // 6. 分片上传失败→通知前端重传
      if (message.chunkIndex !== undefined) {
        this.handleUploadFailed(message)
      } else {
        // 预检失败或其他通用错误
        this.handleGeneralError(message)
      }
    }
  }

  // 处理通用错误（如预检失败）
  handleGeneralError(message) {
    console.error('上传发生错误:', message.message || '未知错误')
    this.showUploadProgress = false
    
    if (this.onUploadFailed) {
      this.onUploadFailed(message.message || '上传失败')
    }
    
    // 清空任务
    this.uploadTasks.clear()
    this.uploadProgress = {}
  }

  // 4. 处理预检响应 - 获取已上传分片，实现断点续传
  handlePreflightResponse(message) {
    const { fileHash, uploadedChunks, totalChunks } = message
    const task = this.uploadTasks.get(fileHash)
    
    if (task) {
      // 更新总分片数
      task.chunkCount = totalChunks
      
      // 解析已上传的分片
      let parsedChunks = []
      if (Array.isArray(uploadedChunks)) {
        parsedChunks = uploadedChunks
      } else if (typeof uploadedChunks === 'string') {
        try {
          parsedChunks = JSON.parse(uploadedChunks)
        } catch (error) {
          console.error('解析uploadedChunks失败:', error)
          parsedChunks = []
        }
      }
      
      task.uploadedChunks = new Set(parsedChunks)
      console.log(`已上传分片：${[...task.uploadedChunks]}，开始上传剩余分片`)
      
      // 5. 只上传未完成的分片（断点续传）
      this.uploadRemainingChunks(task)
    }
  }

  // 5. 上传剩余未完成的分片
  uploadRemainingChunks(task) {
    if (!this.connected || !this.ws) {
      console.error('WebSocket未连接，无法上传分片')
      return
    }
    
    const { chunkCount, uploadedChunks } = task
    let hasUnuploaded = false
    for (let i = 0; i < chunkCount; i++) {
      if (!uploadedChunks.has(i)) {
        hasUnuploaded = true
        this.uploadChunk(task, i)
      }
    }
    
    if (!hasUnuploaded) {
      console.log('所有分片已上传完成')
    }
  }

  // 上传单个分片（二进制格式）
  uploadChunk(task, chunkIndex, retryCount = 0) {
    if (retryCount > this.maxRetry) {
      console.log(`分片${chunkIndex}重传${this.maxRetry}次失败，终止上传`)
      return
    }
    if (!this.connected || !this.ws) {
      console.error('WebSocket未连接，无法上传分片')
      return
    }
    
    const { file } = task
    const start = chunkIndex * this.CHUNK_SIZE
    const end = Math.min(start + this.CHUNK_SIZE, file.size)
    const chunk = file.slice(start, end)
    const reader = new FileReader()
  
    reader.onload = (e) => {
      // 拼接 hash（32字节）+ 分片索引（4字节）+ 分片数据
      const chunkData = new Uint8Array(e.target.result)
      const hashBytes = new TextEncoder().encode(task.hash) // hash长度通常为32位字符
      const buffer = new ArrayBuffer(32 + 4 + chunkData.length)
      const view = new DataView(buffer)
      
      // 1. 写入 hash (32字节)
      new Uint8Array(buffer, 0, 32).set(hashBytes)
      // 2. 写入分片索引（大端序，偏移32字节）
      view.setInt32(32, chunkIndex, false) 
      // 3. 复制分片数据（偏移36字节）
      new Uint8Array(buffer, 36).set(chunkData)
      
      // 发送二进制数据
      if (this.connected && this.ws) {
        if (buffer instanceof ArrayBuffer) {
          this.ws.send(buffer)
          console.log(`发送分片${chunkIndex}，数据:`, new Uint8Array(buffer))
        } else {
          console.error('发送的数据不是ArrayBuffer类型')
        }
      }
    }

    reader.onerror = () => {
      console.log(`分片${chunkIndex}读取失败，${this.retryInterval}ms后重传（第${retryCount + 1}次）`)
      setTimeout(() => this.uploadChunk(task, chunkIndex, retryCount + 1), this.retryInterval)
    }

    reader.readAsArrayBuffer(chunk)
  }

  // 处理上传进度
  handleUploadProgress(message) {
    const { fileHash, progress, chunkIndex } = message
    if (fileHash) {
      this.uploadProgress[fileHash] = progress
      console.log(`文件${fileHash}上传进度：${progress.toFixed(2)}%，当前分片：${chunkIndex}`)
    }
  }

  // 6&7. 处理上传失败 - 自动重传
  handleUploadFailed(message) {
    const { chunkIndex, fileHash } = message
    console.log(`分片${chunkIndex}上传失败，准备重传`)
    
    const task = this.uploadTasks.get(fileHash)
    if (task) {
      // 8. 重传失败分片
      const currentRetries = task.retries.get(chunkIndex) || 0
      if (currentRetries < this.maxRetry) {
        task.retries.set(chunkIndex, currentRetries + 1)
        console.log(`分片${chunkIndex}第${currentRetries + 1}次重传`)
        setTimeout(() => this.uploadChunk(task, chunkIndex, currentRetries + 1), this.retryInterval)
      } else {
        console.error(`分片${chunkIndex}重传${this.maxRetry}次失败，终止上传`)
      }
    }
  }

  // 10. 处理上传完成
  handleUploadCompleted(message) {
    const { fileHash, filePath } = message
    const task = this.uploadTasks.get(fileHash)
    
    if (task) {
      task.filePath = filePath
      task.completed = true
      this.uploadProgress[fileHash] = 100
      console.log(`文件上传完成: ${filePath}`)
      
      // 检查是否所有文件都上传完成
      let allCompleted = true
      for (const [hash, t] of this.uploadTasks.entries()) {
        if (!t.completed) {
          allCompleted = false
          break
        }
      }
      
      // 所有文件上传完成，关闭弹窗并调用回调
      if (allCompleted) {
        this.showUploadProgress = false
        if (this.onFileUploaded) {
          const uploadedFiles = new Map()
          for (const [hash, t] of this.uploadTasks.entries()) {
            uploadedFiles.set(t.filePath, t.filePath)
          }
          this.onFileUploaded(uploadedFiles)
        }
      }
    }
  }

  // 开始上传文件 - 完整流程
  async startFileUpload(fileInfoMap, onFileUploaded, onUploadFailed) {
    // 清空之前的上传任务和进度
    this.uploadTasks.clear()
    this.uploadProgress = {}
    this.onFileUploaded = onFileUploaded
    this.onUploadFailed = onUploadFailed
    
    const tasks = []
    
    // 收集所有需要上传的文件
    for (const [filePath, fileInfo] of fileInfoMap.entries()) {
      if (fileInfo.file) {
        const { file } = fileInfo
        
        // 2. 计算文件Hash
        console.log(`开始计算文件Hash: ${file.name}`)
        const hash = await this.calculateFileHash(file)
        console.log(`文件Hash计算完成: ${hash}`)
        
        // 计算分片信息
        const chunkCount = Math.ceil(file.size / this.CHUNK_SIZE)
        
        const task = {
          file: file,
          filePath: filePath,
          hash: hash,
          chunkCount: chunkCount,
          uploadedChunks: new Set(),
          retries: new Map(),
          completed: false
        }
        
        this.uploadTasks.set(hash, task)
        this.uploadProgress[hash] = 0
        tasks.push(task)
        
        // 更新fileInfoMap中的hash
        fileInfo.hash = hash
      }
    }
    
    console.log('准备上传的文件数量:', tasks.length)
    
    // 显示上传进度弹窗
    if (tasks.length > 0) {
      this.showUploadProgress = true
      console.log('显示上传进度弹窗')
      
      // 等待连接成功后发送预检请求
      const sendPreflight = () => {
        if (this.connected) {
          tasks.forEach(task => {
            // 3. 发送预检请求
            this.sendPreflightRequest(task)
          })
        } else {
          setTimeout(sendPreflight, 100)
        }
      }
      
      sendPreflight()
    } else {
      console.log('没有需要上传的文件')
    }
    
    return tasks
  }

  // 取消上传
  cancelUpload() {
    // 发送取消上传请求到后端
    if (this.connected && this.ws) {
      const firstTask = this.uploadTasks.values().next().value
      if (firstTask) {
        const cancelData = {
          cancelUpload: true,
          fileHash: firstTask.hash
        }
        this.ws.send(JSON.stringify(cancelData))
        console.log('发送取消上传请求')
      }
    }
    
    // 关闭WebSocket连接
    this.disconnect()
    
    // 清空上传任务和进度
    this.uploadTasks.clear()
    this.uploadProgress = {}
    this.showUploadProgress = false
    console.log('取消上传，清空所有上传任务')
  }

  // 获取上传进度
  getUploadProgress() {
    return this.uploadProgress
  }

  // 获取上传任务
  getUploadTasks() {
    return this.uploadTasks
  }

  // 是否显示上传进度
  isShowUploadProgress() {
    return this.showUploadProgress
  }

  // 设置是否显示上传进度
  setShowUploadProgress(show) {
    this.showUploadProgress = show
  }
}

// 导出单例
export default new WebSocketService()
