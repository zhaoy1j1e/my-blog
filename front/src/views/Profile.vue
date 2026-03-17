<script setup>
import Navbar from '../components/Navbar.vue'
import Footer from '../components/Footer.vue'
</script>

<template>
  <div class="min-h-screen bg-gray-50">
    <Navbar />
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
      <div class="max-w-4xl mx-auto">
        <div class="bg-white rounded-xl shadow-lg p-8">
          <h1 class="text-3xl font-bold text-gray-800 mb-8">个人中心</h1>
          
          <div class="space-y-8">
            <div class="flex items-center space-x-6">
              <div class="w-24 h-24 rounded-full bg-gradient-to-br from-primary to-primary-light flex items-center justify-center text-white font-bold text-3xl">
                U
              </div>
              <div>
                <h2 class="text-xl font-bold text-gray-800">用户名</h2>
                <p class="text-gray-600">user@example.com</p>
              </div>
            </div>
            
            <div class="border-t border-gray-200 pt-8">
              <h3 class="text-lg font-bold text-gray-800 mb-4">个人信息</h3>
              <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-2">用户名</label>
                  <input 
                    type="text" 
                    class="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary focus:border-transparent transition-all"
                    value="用户名"
                  />
                </div>
                
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-2">邮箱</label>
                  <input 
                    type="email" 
                    class="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary focus:border-transparent transition-all"
                    value="user@example.com"
                  />
                </div>
                
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-2">个人简介</label>
                  <textarea 
                    class="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary focus:border-transparent transition-all h-32"
                    placeholder="请输入个人简介"
                  ></textarea>
                </div>
              </div>
            </div>
            
            <div class="flex justify-end space-x-4">
              <button 
                class="px-6 py-3 border border-gray-300 rounded-lg text-gray-700 hover:bg-gray-50 transition-all"
              >
                取消
              </button>
              <button 
                class="px-6 py-3 bg-gradient-to-r from-primary to-primary-light text-white font-bold rounded-lg hover:shadow-lg transition-all duration-300"
              >
                保存
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
    <Footer />
  </div>
</template>

<style scoped>
</style>
