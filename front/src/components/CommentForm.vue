<script setup>
import { ref } from 'vue'
import { Comment } from '../models/Comment'

const emit = defineEmits(['submit'])

const username = ref('')
const content = ref('')

const handleSubmit = () => {
  if (content.value.trim()) {
    const comment = new Comment(
      Date.now(),
      username.value || '匿名用户',
      content.value,
      null
    )
    emit('submit', comment)
    content.value = ''
    username.value = ''
  }
}
</script>

<template>
  <div class="mt-8">
    <h3 class="text-lg font-bold text-gray-800 mb-4">发表评论</h3>
    
    <div class="space-y-4">
      <!-- 用户名输入 -->
      <div>
        <label class="block text-sm font-medium text-gray-700 mb-2">用户名</label>
        <input
          v-model="username"
          type="text"
          class="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary focus:border-transparent transition-all"
          placeholder="请输入用户名（可选）"
        />
      </div>
      
      <!-- 评论内容输入 -->
      <div>
        <label class="block text-sm font-medium text-gray-700 mb-2">评论内容</label>
        <textarea
          v-model="content"
          rows="4"
          class="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary focus:border-transparent transition-all resize-none"
          placeholder="请输入您的评论..."
        ></textarea>
      </div>
      
      <!-- 提交按钮 -->
      <div class="flex justify-end">
        <button
          type="button"
          @click="handleSubmit"
          :disabled="!content.trim()"
          class="px-6 py-3 bg-gradient-to-r from-primary to-primary-light text-white font-bold rounded-lg hover:shadow-lg transition-all duration-300 disabled:opacity-50 disabled:cursor-not-allowed"
        >
          发表评论
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped>
input:focus,
textarea:focus {
  outline: none;
  border-color: #3b82f6;
}
</style>
