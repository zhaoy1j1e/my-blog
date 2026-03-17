<script setup>
import { ref } from 'vue'
import { Comment } from '../models/Comment'

const props = defineProps({
  comment: {
    type: Comment,
    required: true
  },
  isReply: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['like', 'reply', 'addReply'])

const showReplies = ref(props.comment.replies.length > 0)
const showReplyForm = ref(false)
const replyContent = ref('')

const handleLike = () => {
  emit('like', props.comment.id)
}

const handleReply = () => {
  showReplyForm.value = !showReplyForm.value
  replyContent.value = ''
}

const handleSubmitReply = () => {
  if (replyContent.value.trim()) {
    const reply = new Comment(
      Date.now(),
      '当前用户',
      replyContent.value,
      props.comment.id
    )
    emit('addReply', reply)
    showReplyForm.value = false
    replyContent.value = ''
  }
}

const toggleReplies = () => {
  showReplies.value = !showReplies.value
}
</script>

<template>
  <div class="mb-4">
    <!-- 评论内容 -->
    <div :class="['bg-gray-50 dark:bg-gray-700 rounded-lg p-4 transition-colors duration-300', isReply ? 'ml-8 border-l-2 border-gray-300 dark:border-gray-600' : '']">
      <div class="flex items-start space-x-3">
        <!-- 用户头像 -->
        <div class="w-8 h-8 rounded-full bg-gradient-to-br from-primary to-primary-light flex items-center justify-center text-white font-bold flex-shrink-0">
          {{ comment.getInitials() }}
        </div>
        
        <!-- 评论内容 -->
        <div class="flex-1 min-w-0">
          <!-- 用户名和内容 -->
          <div class="flex items-start space-x-2">
            <span class="font-medium text-gray-800 dark:text-white">{{ comment.username }}</span>
            <span v-if="comment.parentId" class="text-primary text-sm">
              回复 {{ comment.parentUsername || '用户' }}
            </span>
          </div>
          <p class="text-gray-700 dark:text-gray-300 mt-1">{{ comment.content }}</p>
          
          <!-- 时间和操作 -->
          <div class="flex items-center space-x-4 mt-2">
            <span class="text-gray-500 dark:text-gray-400 text-sm">{{ comment.formatDate() }}</span>
            
            <button 
              @click="handleLike"
              class="text-gray-500 dark:text-gray-400 hover:text-primary dark:hover:text-primary-light transition-colors text-sm"
            >
              <span class="mr-1">👍</span> {{ comment.likes }}
            </button>
            
            <button 
              @click="handleReply"
              class="text-gray-500 dark:text-gray-400 hover:text-primary dark:hover:text-primary-light transition-colors text-sm"
            >
              回复
            </button>
            
            <button 
              v-if="comment.replies.length > 0"
              @click="toggleReplies"
              class="text-gray-500 dark:text-gray-400 hover:text-primary dark:hover:text-primary-light transition-colors text-sm"
            >
              {{ showReplies ? '收起回复' : `回复(${comment.getReplyCount()})` }}
            </button>
          </div>
          
          <!-- 回复表单 -->
          <div v-if="showReplyForm" class="mt-4 space-y-2">
            <textarea
              v-model="replyContent"
              rows="2"
              class="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 dark:bg-gray-600 dark:text-white rounded-lg focus:ring-2 focus:ring-primary focus:border-transparent transition-all resize-none"
              placeholder="请输入回复内容..."
            ></textarea>
            <div class="flex justify-end space-x-2">
              <button
                @click="showReplyForm = false"
                class="px-3 py-1 bg-gray-200 dark:bg-gray-600 text-gray-700 dark:text-gray-300 rounded-lg hover:bg-gray-300 dark:hover:bg-gray-500 transition-colors text-sm"
              >
                取消
              </button>
              <button
                @click="handleSubmitReply"
                :disabled="!replyContent.trim()"
                class="px-3 py-1 bg-primary text-white rounded-lg hover:bg-primary-dark transition-colors text-sm disabled:opacity-50 disabled:cursor-not-allowed"
              >
                回复
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 回复列表 -->
    <div v-if="showReplies && comment.replies.length > 0" class="mt-3">
      <CommentItem
        v-for="reply in comment.replies"
        :key="reply.id"
        :comment="reply"
        :is-reply="true"
        @like="emit('like', reply.id)"
        @reply="handleReply"
        @addReply="emit('addReply', $event)"
      />
    </div>
  </div>
</template>

<style scoped>
textarea:focus {
  outline: none;
  border-color: #3b82f6;
}

button:focus {
  outline: none;
}
</style>
