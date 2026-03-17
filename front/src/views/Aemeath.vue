<script setup>
import Tech3DModel from '../components/Tech3DModel.vue'
</script>

<template>
  <div class="min-h-screen bg-[#0a0a23] relative overflow-hidden">
    <!-- 背景装饰 -->
    <div class="absolute inset-0 z-0">
      <!-- 科技感网格和几何图形 -->
      <div class="absolute inset-0 bg-tech-pattern opacity-30"></div>
      
      <!-- 发光线条 -->
      <div class="absolute top-0 left-0 right-0 h-1 bg-gradient-to-r from-blue-500 via-purple-500 to-blue-500 opacity-60"></div>
      <div class="absolute bottom-0 left-0 right-0 h-1 bg-gradient-to-r from-purple-500 via-blue-500 to-purple-500 opacity-60"></div>
      <div class="absolute left-0 top-0 bottom-0 w-1 bg-gradient-to-b from-blue-500 via-purple-500 to-blue-500 opacity-60"></div>
      <div class="absolute right-0 top-0 bottom-0 w-1 bg-gradient-to-b from-purple-500 via-blue-500 to-purple-500 opacity-60"></div>
      
      <!-- 光晕效果 -->
      <div class="absolute top-1/4 left-1/4 w-96 h-96 bg-blue-600 rounded-full filter blur-3xl opacity-10 animate-pulse"></div>
      <div class="absolute bottom-1/4 right-1/4 w-96 h-96 bg-purple-600 rounded-full filter blur-3xl opacity-10 animate-pulse"></div>
      <div class="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-96 h-96 bg-blue-700 rounded-full filter blur-3xl opacity-5 animate-pulse"></div>
    </div>
    
    <!-- 主要内容 -->
    <div class="relative z-10 max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-16">
      <div class="max-w-5xl mx-auto">
        <!-- 3D模型组件 -->
        <Tech3DModel 
          container-id="aemeath-3d-container"
          :height="600"
          model-type="glb"
          model-path="/wuwa/aemeath/aemeath.glb"
          :model-scale="1"
          :model-position="{ x: 0, y: 0, z: 0 }"
          :rotation-speed="{
            model: { x: 0, y: 0, z: 0 }
          }"
          background-color="#808080"
          :camera-position="{ x: 0, y: 2, z: 10 }"
          :ambient-light-intensity="0.6"
          :point-lights="[]"
          class="mb-12"
        />
        
        <!-- 卡片 -->
        <div class="bg-white/10 backdrop-blur-lg rounded-2xl shadow-2xl p-8 border border-white/20 hover:shadow-blue-500/20 hover:shadow-pink-500/20 transition-all duration-500">
          <!-- 标题 -->
          <h1 class="text-4xl font-bold text-transparent bg-clip-text bg-gradient-to-r from-pink-300 via-white to-blue-300 mb-8 text-center">
            爱弥斯
          </h1>
          
          <!-- 内容 -->
          <div class="prose max-w-none text-white/90">
            <p class="leading-relaxed font-medium">
              爱弥斯是一个融合了未来科技与少女元素的角色，她与机械龙的羁绊展现了科技与魔法的完美结合。粉色的长发与蓝色的机械元素形成了鲜明而和谐的对比。
            </p>
            <p class="leading-relaxed font-medium mt-4">
              在这个充满未来感的世界中，爱弥斯驾驭着机械龙穿梭于星际之间，她的故事充满了冒险、友谊与成长。每一次战斗都展现着她的勇气与智慧。
            </p>
            <p class="leading-relaxed font-medium mt-4">
              她的设计融合了东方美学与西方科技元素，创造出独特的视觉体验。从她的服装到机械龙的细节，每一处都体现了设计师的匠心独运。
            </p>
          </div>
          
          <!-- 特性网格 -->
          <div class="mt-12 grid grid-cols-1 md:grid-cols-3 gap-6">
            <!-- 特性1 -->
            <div class="bg-gradient-to-br from-blue-900/50 to-blue-700/30 rounded-xl p-6 border border-blue-500/30 hover:border-blue-400/50 transition-all duration-300">
              <div class="w-16 h-16 rounded-full bg-gradient-to-br from-blue-400 to-blue-600 flex items-center justify-center mb-4 mx-auto">
                <svg class="w-8 h-8 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 10V3L4 14h7v7l9-11h-7z"></path>
                </svg>
              </div>
              <h3 class="text-xl font-bold text-blue-300 text-center mb-2">未来科技</h3>
              <p class="text-blue-100/80 text-center text-sm">
                先进的机械设计与能量系统
              </p>
            </div>
            
            <!-- 特性2 -->
            <div class="bg-gradient-to-br from-pink-900/50 to-pink-700/30 rounded-xl p-6 border border-pink-500/30 hover:border-pink-400/50 transition-all duration-300">
              <div class="w-16 h-16 rounded-full bg-gradient-to-br from-pink-400 to-pink-600 flex items-center justify-center mb-4 mx-auto">
                <svg class="w-8 h-8 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4.318 6.318a4.5 4.5 0 000 6.364L12 20.364l7.682-7.682a4.5 4.5 0 00-6.364-6.364L12 7.636l-1.318-1.318a4.5 4.5 0 00-6.364 0z"></path>
                </svg>
              </div>
              <h3 class="text-xl font-bold text-pink-300 text-center mb-2">少女魅力</h3>
              <p class="text-pink-100/80 text-center text-sm">
                优雅的姿态与独特的个性
              </p>
            </div>
            
            <!-- 特性3 -->
            <div class="bg-gradient-to-br from-purple-900/50 to-purple-700/30 rounded-xl p-6 border border-purple-500/30 hover:border-purple-400/50 transition-all duration-300">
              <div class="w-16 h-16 rounded-full bg-gradient-to-br from-purple-400 to-purple-600 flex items-center justify-center mb-4 mx-auto">
                <svg class="w-8 h-8 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 11c0 3.517-1.009 6.799-2.753 9.571m-3.44-2.04l.054-.09A13.916 13.916 0 008 11a4 4 0 118 0c0 1.017-.07 2.019-.203 3m-2.118 6.844A21.88 21.88 0 0015.171 17m3.839 1.132c.645-2.266.99-4.659.99-7.132A8 8 0 008 4.07M3 15.364c.64-1.319 1-2.8 1-4.364 0-1.457.39-2.823 1.07-4"></path>
                </svg>
              </div>
              <h3 class="text-xl font-bold text-purple-300 text-center mb-2">魔法元素</h3>
              <p class="text-purple-100/80 text-center text-sm">
                神秘的能量与魔法能力
              </p>
            </div>
          </div>
          
          <!-- 装饰性元素 -->
          <div class="mt-12 relative">
            <div class="absolute left-0 right-0 h-px bg-gradient-to-r from-transparent via-blue-500 to-transparent"></div>
            <div class="absolute left-0 right-0 top-0 h-px bg-gradient-to-r from-transparent via-pink-500 to-transparent"></div>
          </div>
        </div>
        
        <!-- 底部装饰 -->
        <div class="mt-12 flex justify-center">
          <div class="w-32 h-1 bg-gradient-to-r from-blue-500 via-pink-500 to-blue-500 rounded-full opacity-60"></div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.prose {
  line-height: 1.8;
}

.prose p {
  margin-bottom: 1.2em;
}

/* 科技感背景图案 */
.bg-tech-pattern {
  background-image: 
    /* 圆形和曲线 */
    radial-gradient(circle at 30% 20%, rgba(100, 149, 237, 0.1) 0%, transparent 50%),
    radial-gradient(circle at 70% 80%, rgba(147, 112, 219, 0.1) 0%, transparent 50%),
    /* 线条 */
    linear-gradient(to right, rgba(100, 149, 237, 0.1) 1px, transparent 1px),
    linear-gradient(to bottom, rgba(147, 112, 219, 0.1) 1px, transparent 1px),
    /* 几何图形 */
    linear-gradient(45deg, transparent 49%, rgba(100, 149, 237, 0.05) 49%, rgba(100, 149, 237, 0.05) 51%, transparent 51%),
    linear-gradient(-45deg, transparent 49%, rgba(147, 112, 219, 0.05) 49%, rgba(147, 112, 219, 0.05) 51%, transparent 51%);
  background-size: 
    300px 300px,
    400px 400px,
    40px 40px,
    40px 40px,
    50px 50px,
    50px 50px;
  animation: pattern-move 30s linear infinite;
}

/* 动画效果 */
@keyframes pulse {
  0%, 100% {
    transform: scale(1);
    opacity: 0.1;
  }
  50% {
    transform: scale(1.1);
    opacity: 0.15;
  }
}

@keyframes pattern-move {
  0% {
    background-position: 
      0% 0%,
      0% 0%,
      0% 0%,
      0% 0%,
      0% 0%,
      0% 0%;
  }
  100% {
    background-position: 
      100% 100%,
      100% 100%,
      100% 100%,
      100% 100%,
      100% 100%,
      100% 100%;
  }
}

/* 响应式调整 */
@media (max-width: 768px) {
  .max-w-5xl {
    padding: 0 1rem;
  }
  
  h1 {
    font-size: 2.5rem !important;
  }
  
  .grid-cols-1 md:grid-cols-3 {
    grid-template-columns: 1fr;
  }
}
</style>
