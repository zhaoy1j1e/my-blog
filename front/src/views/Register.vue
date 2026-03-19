<script setup>
import { ref, onMounted, reactive } from 'vue'
import SparkMD5 from 'spark-md5'

const showPassword = ref(false)
const showConfirmPassword = ref(false)
const showExtraFields = ref(false)

// 表单数据
const formData = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  inviteCode: ''
})

// 错误信息
const errors = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  captchaCode: ''
})

const captchaCode = ref('')
const expectedCaptcha = ref('')
const captchaCanvas = ref(null)

// 随机数生成辅助函数
const randomNum = (min, max) => Math.floor(Math.random() * (max - min) + min)
const randomColor = (min, max) => {
  const r = randomNum(min, max)
  const g = randomNum(min, max)
  const b = randomNum(min, max)
  return `rgb(${r},${g},${b})`
}

// 在前端使用 Canvas 生成带混淆的验证码
const refreshCaptcha = () => {
  if (!captchaCanvas.value) return
  
  const canvas = captchaCanvas.value
  const ctx = canvas.getContext('2d')
  const width = canvas.width
  const height = canvas.height
  
  // 1. 填充背景色
  ctx.fillStyle = randomColor(230, 255)
  ctx.fillRect(0, 0, width, height)
  
  // 2. 准备验证码字符集
  const chars = 'ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789'
  let code = ''
  
  // 3. 绘制字符
  for (let i = 0; i < 4; i++) {
    const char = chars[randomNum(0, chars.length)]
    code += char
    ctx.font = randomNum(24, 32) + 'px "Arial"'
    ctx.fillStyle = randomColor(50, 160)
    ctx.textBaseline = 'middle'
    
    const x = (width / 4) * i + randomNum(5, 10)
    const y = height / 2 + randomNum(-5, 5)
    const deg = randomNum(-30, 30)
    
    ctx.translate(x, y)
    ctx.rotate((deg * Math.PI) / 180)
    ctx.fillText(char, 0, 0)
    ctx.rotate((-deg * Math.PI) / 180)
    ctx.translate(-x, -y)
  }
  
  expectedCaptcha.value = code.toLowerCase()

  // 4. 绘制干扰线
  for (let i = 0; i < 4; i++) {
    ctx.strokeStyle = randomColor(100, 200)
    ctx.beginPath()
    ctx.moveTo(randomNum(0, width), randomNum(0, height))
    ctx.lineTo(randomNum(0, width), randomNum(0, height))
    ctx.stroke()
  }
  
  // 5. 绘制干扰点
  for (let i = 0; i < 30; i++) {
    ctx.fillStyle = randomColor(150, 200)
    ctx.beginPath()
    ctx.arc(randomNum(0, width), randomNum(0, height), 1, 0, 2 * Math.PI)
    ctx.fill()
  }
}

// 验证规则（仅允许字母、数字、下划线和连字符）
const isValidInput = (val) => /^[a-zA-Z0-9_-]+$/.test(val)

// 独立验证函数
const validateUsername = () => {
  if (!formData.username) {
    errors.username = '用户名不能为空'
    return false
  } else if (!isValidInput(formData.username)) {
    errors.username = '用户名只能包含字母、数字、下划线或连字符'
    return false
  }
  errors.username = ''
  return true
}

const validatePassword = () => {
  if (!formData.password) {
    errors.password = '密码不能为空'
    return false
  } else if (formData.password.length < 6 || formData.password.length > 18) {
    errors.password = '密码长度必须在 6 到 18 个字符之间'
    return false
  } else if (!isValidInput(formData.password)) {
    errors.password = '密码只能包含字母、数字、下划线或连字符'
    return false
  }
  // 如果确认密码已填写，顺便触发一致性校验
  if (formData.confirmPassword) {
    validateConfirmPassword()
  }
  errors.password = ''
  return true
}

const validateConfirmPassword = () => {
  if (!formData.confirmPassword) {
    errors.confirmPassword = '确认密码不能为空'
    return false
  } else if (formData.password !== formData.confirmPassword) {
    errors.confirmPassword = '两次输入的密码不一致'
    return false
  }
  errors.confirmPassword = ''
  return true
}

const validateCaptcha = () => {
  if (!captchaCode.value) {
    errors.captchaCode = '验证码不能为空'
    showExtraFields.value = true
    return false
  } else if (captchaCode.value.toLowerCase() !== expectedCaptcha.value) {
    errors.captchaCode = '验证码错误'
    showExtraFields.value = true
    return false
  }
  errors.captchaCode = ''
  return true
}

const handleRegister = (e) => {
  e.preventDefault() // 阻止默认表单提交
  
  // 执行所有验证
  const isUsernameValid = validateUsername()
  const isPasswordValid = validatePassword()
  const isConfirmPasswordValid = validateConfirmPassword()
  const isCaptchaValid = validateCaptcha()
  
  const isValid = isUsernameValid && isPasswordValid && isConfirmPasswordValid && isCaptchaValid

  if (!isCaptchaValid && errors.captchaCode === '验证码错误') {
    captchaCode.value = '' // 验证码错误时清空输入
    refreshCaptcha() // 刷新验证码
  }

  if (isValid) {
    // 密码加密 (使用用户名作为盐值)
    const encryptedPassword = SparkMD5.hash(formData.password + formData.username)
    
    // 这里执行真实的注册逻辑 (例如 API 调用)
    console.log('表单验证通过，准备提交:', {
      username: formData.username,
      password: encryptedPassword,
      inviteCode: formData.inviteCode
    })
    alert('注册验证通过，数据合法！')
  }
}

onMounted(() => {
  refreshCaptcha()
})
</script>

<template>
  <div class="min-h-screen relative flex flex-col transition-colors duration-300 bg-pink-50/50 dark:bg-gray-900 overflow-hidden">
    <!-- 背景装饰 (樱粉色渐变模糊) -->
    <div class="absolute top-[-10%] left-[-10%] w-96 h-96 bg-pink-300/40 rounded-full mix-blend-multiply filter blur-3xl opacity-70 animate-blob dark:bg-pink-900/40 dark:mix-blend-overlay pointer-events-none"></div>
    <div class="absolute top-[20%] right-[-10%] w-96 h-96 bg-rose-300/40 rounded-full mix-blend-multiply filter blur-3xl opacity-70 animate-blob animation-delay-2000 dark:bg-rose-900/40 dark:mix-blend-overlay pointer-events-none"></div>
    <div class="absolute bottom-[-10%] left-[20%] w-96 h-96 bg-pink-400/40 rounded-full mix-blend-multiply filter blur-3xl opacity-70 animate-blob animation-delay-4000 dark:bg-pink-800/40 dark:mix-blend-overlay pointer-events-none"></div>

    <div class="flex-1 flex items-center justify-center px-4 py-12 z-10">
      <div class="w-full max-w-md">
        <!-- 毛玻璃表单容器 -->
        <div class="bg-white/60 dark:bg-gray-800/60 backdrop-blur-xl rounded-2xl shadow-[0_8px_32px_0_rgba(255,183,197,0.3)] dark:shadow-[0_8px_32px_0_rgba(0,0,0,0.3)] border border-white/50 dark:border-gray-700/50 p-8 transition-all duration-300">
          <div class="text-center mb-8">
            <h1 class="text-3xl font-bold text-gray-800 dark:text-white mb-2">用户注册</h1>
            <p class="text-pink-500/80 dark:text-pink-400/80 text-sm font-medium">遇见樱花，遇见你</p>
          </div>
          
          <form @submit="handleRegister" class="space-y-6">
            <div>
              <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">用户名</label>
              <input 
                type="text" 
                v-model="formData.username"
                @input="errors.username = ''"
                @blur="validateUsername"
                class="w-full px-4 py-3 bg-white/50 dark:bg-gray-900/50 border dark:text-white rounded-xl focus:ring-2 focus:border-transparent transition-all placeholder-gray-400"
                :class="errors.username ? 'border-red-400 focus:ring-red-400' : 'border-pink-200 dark:border-gray-600 focus:ring-pink-400'"
                placeholder="请输入用户名"
              />
              <p v-if="errors.username" class="mt-1 text-sm text-red-500">{{ errors.username }}</p>
            </div>
            
            <div>
              <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">密码</label>
              <div class="relative">
                <input 
                  :type="showPassword ? 'text' : 'password'" 
                  v-model="formData.password"
                  @input="errors.password = ''"
                  @blur="validatePassword"
                  class="w-full px-4 py-3 bg-white/50 dark:bg-gray-900/50 border dark:text-white rounded-xl focus:ring-2 focus:border-transparent transition-all placeholder-gray-400 pr-12"
                  :class="errors.password ? 'border-red-400 focus:ring-red-400' : 'border-pink-200 dark:border-gray-600 focus:ring-pink-400'"
                  placeholder="请输入密码"
                />
                <button 
                  type="button"
                  @click="showPassword = !showPassword"
                  class="absolute inset-y-0 right-0 pr-3 flex items-center text-gray-400 hover:text-pink-500 dark:hover:text-pink-400 transition-colors focus:outline-none"
                >
                  <svg v-if="!showPassword" xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
                  </svg>
                  <svg v-else xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13.875 18.825A10.05 10.05 0 0112 19c-4.478 0-8.268-2.943-9.543-7a9.97 9.97 0 011.563-3.029m5.858.908a3 3 0 114.243 4.243M9.878 9.878l4.242 4.242M9.88 9.88l-3.29-3.29m7.532 7.532l3.29 3.29M3 3l3.59 3.59m0 0A9.953 9.953 0 0112 5c4.478 0 8.268 2.943 9.543 7a10.025 10.025 0 01-4.132 5.411m0 0L21 21" />
                  </svg>
                </button>
              </div>
              <p v-if="errors.password" class="mt-1 text-sm text-red-500">{{ errors.password }}</p>
            </div>
            
            <div>
              <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">确认密码</label>
              <div class="relative">
                <input 
                  :type="showConfirmPassword ? 'text' : 'password'" 
                  v-model="formData.confirmPassword"
                  @focus="showExtraFields = true"
                  @input="errors.confirmPassword = ''"
                  @blur="validateConfirmPassword"
                  class="w-full px-4 py-3 bg-white/50 dark:bg-gray-900/50 border dark:text-white rounded-xl focus:ring-2 focus:ring-pink-400 focus:border-transparent transition-all placeholder-gray-400 pr-12"
                  :class="errors.confirmPassword ? 'border-red-400 focus:ring-red-400' : 'border-pink-200 dark:border-gray-600 focus:ring-pink-400'"
                  placeholder="请再次输入密码"
                />
                <button 
                  type="button"
                  @click="showConfirmPassword = !showConfirmPassword"
                  class="absolute inset-y-0 right-0 pr-3 flex items-center text-gray-400 hover:text-pink-500 dark:hover:text-pink-400 transition-colors focus:outline-none"
                >
                  <svg v-if="!showConfirmPassword" xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
                  </svg>
                  <svg v-else xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13.875 18.825A10.05 10.05 0 0112 19c-4.478 0-8.268-2.943-9.543-7a9.97 9.97 0 011.563-3.029m5.858.908a3 3 0 114.243 4.243M9.878 9.878l4.242 4.242M9.88 9.88l-3.29-3.29m7.532 7.532l3.29 3.29M3 3l3.59 3.59m0 0A9.953 9.953 0 0112 5c4.478 0 8.268 2.943 9.543 7a10.025 10.025 0 01-4.132 5.411m0 0L21 21" />
                  </svg>
                </button>
              </div>
              <p v-if="errors.confirmPassword" class="mt-1 text-sm text-red-500">{{ errors.confirmPassword }}</p>
            </div>

            <!-- 隐藏的验证码和邀请码区域，添加平滑过渡动画 -->
            <transition 
              enter-active-class="transition-all duration-500 ease-out"
              enter-from-class="opacity-0 max-h-0 -translate-y-4"
              enter-to-class="opacity-100 max-h-[200px] translate-y-0"
              leave-active-class="transition-all duration-300 ease-in"
              leave-from-class="opacity-100 max-h-[200px] translate-y-0"
              leave-to-class="opacity-0 max-h-0 -translate-y-4"
            >
              <div v-show="showExtraFields" class="space-y-6 overflow-hidden">
                <div>
                  <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">验证码</label>
                  <div class="flex space-x-4">
                    <input 
                      type="text" 
                      v-model="captchaCode"
                      @input="errors.captchaCode = ''"
                      class="flex-1 px-4 py-3 bg-white/50 dark:bg-gray-900/50 border dark:text-white rounded-xl focus:ring-2 focus:border-transparent transition-all placeholder-gray-400"
                      :class="errors.captchaCode ? 'border-red-400 focus:ring-red-400' : 'border-pink-200 dark:border-gray-600 focus:ring-pink-400'"
                      placeholder="请输入验证码"
                    />
                    <div class="h-[50px] w-[120px] rounded-xl overflow-hidden shadow-sm hover:opacity-80 transition-opacity cursor-pointer flex-shrink-0" @click="refreshCaptcha" title="点击刷新验证码">
                      <canvas ref="captchaCanvas" width="120" height="50" class="w-full h-full block"></canvas>
                    </div>
                  </div>
                  <p v-if="errors.captchaCode" class="mt-1 text-sm text-red-500">{{ errors.captchaCode }}</p>
                </div>

                <div>
                  <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">邀请码 <span class="text-xs text-gray-400 font-normal">(可选)</span></label>
                  <input 
                    type="text" 
                    v-model="formData.inviteCode"
                    class="w-full px-4 py-3 bg-white/50 dark:bg-gray-900/50 border border-pink-200 dark:border-gray-600 dark:text-white rounded-xl focus:ring-2 focus:ring-pink-400 focus:border-transparent transition-all placeholder-gray-400"
                    placeholder="请输入邀请码"
                  />
                </div>
              </div>
            </transition>
            
            <button 
              type="submit" 
              class="w-full bg-gradient-to-r from-pink-400 to-rose-400 hover:from-pink-500 hover:to-rose-500 text-white font-bold py-3 rounded-xl shadow-lg shadow-pink-300/50 dark:shadow-pink-900/50 transform hover:-translate-y-0.5 transition-all duration-300"
            >
              注 册
            </button>
          </form>
          
          <div class="mt-6 text-center">
            <p class="text-gray-600 dark:text-gray-400">
              已有账号？
              <a href="/login" class="text-pink-500 hover:text-pink-600 dark:text-pink-400 font-medium transition-colors">立即登录</a>
            </p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* 隐藏 Edge/IE 等浏览器原生的密码显示和清除按钮，避免与自定义图标冲突 */
input[type="password"]::-ms-reveal,
input[type="password"]::-ms-clear {
  display: none;
}
input[type="password"]::-webkit-reveal {
  display: none;
}

@keyframes blob {
  0% { transform: translate(0px, 0px) scale(1); }
  33% { transform: translate(30px, -50px) scale(1.1); }
  66% { transform: translate(-20px, 20px) scale(0.9); }
  100% { transform: translate(0px, 0px) scale(1); }
}
.animate-blob {
  animation: blob 7s infinite;
}
.animation-delay-2000 {
  animation-delay: 2s;
}
.animation-delay-4000 {
  animation-delay: 4s;
}
</style>
