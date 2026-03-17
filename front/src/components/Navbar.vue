<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useTheme } from '../composables/useTheme'

const router = useRouter()
const { isDarkMode, toggleTheme } = useTheme()
const showDropdown = ref(false)
const isNavbarVisible = ref(true)
let lastScrollY = 0

// Wiki 下拉菜单标签配置
const wikiMenuItems = ref([
  {
    id: 1,
    name: '爱弥斯',
    href: '/Aemeath'
  },
  {
    id: 2,
    name: '尤诺',
    href: '#'
  }
])

const toggleDropdown = () => {
  showDropdown.value = !showDropdown.value
}

const closeDropdown = () => {
  showDropdown.value = false
}

const handleMenuClick = (href) => {
  console.log('handleMenuClick called with href:', href)
  if (href && href !== '#') {
    console.log('Navigating to:', href)
    router.push(href).then(() => {
      console.log('Navigation successful')
    }).catch(err => {
      console.error('Navigation error:', err)
    })
  }
}

const handleScroll = () => {
  const currentScrollY = window.scrollY
  
  if (currentScrollY > lastScrollY && currentScrollY > 50) {
    isNavbarVisible.value = false
  } else {
    isNavbarVisible.value = true
  }
  
  lastScrollY = currentScrollY
}

const dropdownContainer = ref(null)

const handleClickOutside = (event) => {
  if (showDropdown.value && dropdownContainer.value && !dropdownContainer.value.contains(event.target)) {
    closeDropdown()
  }
}

onMounted(() => {
  window.addEventListener('scroll', handleScroll)
  document.addEventListener('click', handleClickOutside)
})

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll)
  document.removeEventListener('click', handleClickOutside)
})
</script>

<template>
  <nav :class="['bg-white dark:bg-gray-800 shadow-md fixed w-full top-0 z-50 transition-transform duration-300', isNavbarVisible ? 'translate-y-0' : '-translate-y-full']">
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
      <div class="flex justify-between items-center h-16">
        <div class="flex items-center space-x-8">
          <a href="#" class="text-primary-dark hover:text-primary font-bold text-xl dark:text-primary-light">MyBlog</a>
          <div class="hidden md:flex space-x-6">
            <a href="#" class="text-gray-700 hover:text-primary-dark transition-colors font-medium dark:text-gray-300 dark:hover:text-primary-light">首页</a>
            <!-- Wiki 下拉菜单 -->
            <div class="relative group">
              <a href="#" class="text-gray-700 hover:text-primary-dark transition-colors font-medium flex items-center dark:text-gray-300 dark:hover:text-primary-light">
                Wiki
              </a>
              <!-- 下拉菜单 -->
              <div class="absolute left-0 mt-2 w-48 bg-white rounded-lg shadow-xl border border-gray-100 py-2 z-50 opacity-0 invisible group-hover:opacity-100 group-hover:visible transition-all duration-300 transform group-hover:translate-y-0 translate-y-2 dark:bg-gray-800 dark:border-gray-700">
                <div 
                  v-for="item in wikiMenuItems" 
                  :key="item.id"
                  @click.stop="handleMenuClick(item.href)"
                  class="block px-4 py-2 text-gray-700 hover:text-primary-dark transition-all duration-300 hover:bg-secondary hover:shadow-[0_2px_0_0_#10b981] cursor-pointer dark:text-gray-300 dark:hover:bg-gray-700 dark:hover:text-primary-light"
                >
                  {{ item.name }}
                </div>
              </div>
            </div>
            <a href="#" class="text-gray-700 hover:text-primary-dark transition-colors font-medium dark:text-gray-300 dark:hover:text-primary-light">日记</a>
            <a href="#" class="text-gray-700 hover:text-primary-dark transition-colors font-medium dark:text-gray-300 dark:hover:text-primary-light">每日大赛</a>
          </div>
        </div>
        <div class="flex items-center space-x-4">
          <!-- 主题切换按钮 -->
          <button 
            @click="toggleTheme"
            class="p-2 rounded-full hover:bg-gray-100 dark:hover:bg-gray-700 transition-colors focus:outline-none"
            :title="isDarkMode ? '切换到亮色模式' : '切换到深色模式'"
          >
            <svg v-if="isDarkMode" class="w-6 h-6 text-yellow-300" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 3v1m0 16v1m9-9h-1M4 12H3m15.364 6.364l-.707-.707M6.343 6.343l-.707-.707m12.728 0l-.707.707M6.343 17.657l-.707.707M16 12a4 4 0 11-8 0 4 4 0 018 0z"></path>
            </svg>
            <svg v-else class="w-6 h-6 text-gray-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M20.354 15.354A9 9 0 018.646 3.646 9.003 9.003 0 0012 21a9.003 9.003 0 008.354-5.646z"></path>
            </svg>
          </button>
          
          <div class="relative" ref="dropdownContainer">
            <button @click="toggleDropdown" class="flex items-center space-x-2 focus:outline-none">
              <div class="w-10 h-10 rounded-full bg-gradient-to-br from-primary to-primary-light flex items-center justify-center text-white font-bold shadow-lg hover:shadow-xl transition-shadow">
                <span>U</span>
              </div>
            </button>
            <div v-show="showDropdown" class="absolute right-0 mt-2 w-48 bg-white rounded-lg shadow-xl border border-gray-100 py-2 z-50 dark:bg-gray-800 dark:border-gray-700">
              <a href="#" class="block px-4 py-2 text-gray-700 hover:bg-secondary hover:text-primary-dark transition-colors dark:text-gray-300 dark:hover:bg-gray-700 dark:hover:text-primary-light">
                <div class="flex items-center space-x-2">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z"></path>
                  </svg>
                  <span>个人资料</span>
                </div>
              </a>
              <hr class="my-2 border-gray-100 dark:border-gray-700">
              <a href="#" class="block px-4 py-2 text-red-600 hover:bg-red-50 transition-colors dark:text-red-400 dark:hover:bg-red-900/20">
                <div class="flex items-center space-x-2">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1"></path>
                  </svg>
                  <span>退出登录</span>
                </div>
              </a>
            </div>
          </div>
        </div>
      </div>
    </div>
  </nav>
</template>

<style scoped>
/* 二级菜单悬浮效果 */
.group:hover .group-hover\:opacity-100 {
  opacity: 1;
  visibility: visible;
  transform: translateY(0);
}

/* 二级菜单项目悬浮效果 */
.group .block:hover {
  box-shadow: 0 2px 0 0 #10b981;
  text-decoration: underline;
}
</style>