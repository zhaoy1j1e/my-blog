<script setup>
import Footer from '../components/Footer.vue'
</script>

<template>
  <div class="min-h-screen bg-gray-50 dark:bg-gray-900 flex flex-col transition-colors duration-300">
    <div class="flex-1 flex items-center justify-center px-4 py-12">
      <div class="w-full max-w-md">
        <div class="bg-white dark:bg-gray-800 rounded-xl shadow-lg p-8 transition-colors duration-300">
          <h1 class="text-3xl font-bold text-gray-800 dark:text-white mb-8 text-center">用户登录</h1>
          
          <form class="space-y-6">
            <div>
              <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">用户名</label>
              <input 
                type="text" 
                class="w-full px-4 py-3 border border-gray-300 dark:border-gray-600 dark:bg-gray-700 dark:text-white rounded-lg focus:ring-2 focus:ring-primary focus:border-transparent transition-all"
                placeholder="请输入用户名"
              />
            </div>
            
            <div>
              <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">密码</label>
              <input 
                type="password" 
                class="w-full px-4 py-3 border border-gray-300 dark:border-gray-600 dark:bg-gray-700 dark:text-white rounded-lg focus:ring-2 focus:ring-primary focus:border-transparent transition-all"
                placeholder="请输入密码"
              />
            </div>
            
            <button 
              type="submit" 
              class="w-full bg-gradient-to-r from-primary to-primary-light text-white font-bold py-3 rounded-lg hover:shadow-lg transition-all duration-300"
            >
              登录
            </button>
          </form>
          
          <div class="mt-6 text-center">
            <p class="text-gray-600 dark:text-gray-400">
              还没有账号？
              <a href="/register" class="text-primary-dark hover:text-primary dark:text-primary-light font-medium">立即注册</a>
            </p>
          </div>
        </div>
      </div>
    </div>
    <Footer />
  </div>
</template>

<style scoped>
</style>
