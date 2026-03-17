<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import CarouselItem from './CarouselItem.vue'
import { useCarouselData } from '../composables/useData'

const { items, loading, error, fetchCarouselData } = useCarouselData()

const currentIndex = ref(0)
const isTransitioning = ref(false)

const prevSlide = () => {
  if (isTransitioning.value) return
  isTransitioning.value = true
  currentIndex.value = currentIndex.value === 0 ? items.value.length - 1 : currentIndex.value - 1
  setTimeout(() => {
    isTransitioning.value = false
  }, 500)
}

const nextSlide = () => {
  if (isTransitioning.value) return
  isTransitioning.value = true
  currentIndex.value = currentIndex.value === items.value.length - 1 ? 0 : currentIndex.value + 1
  setTimeout(() => {
    isTransitioning.value = false
  }, 500)
}

let autoPlayInterval = null

const startAutoPlay = () => {
  autoPlayInterval = setInterval(() => {
    nextSlide()
  }, 4000)
}

const stopAutoPlay = () => {
  if (autoPlayInterval) {
    clearInterval(autoPlayInterval)
    autoPlayInterval = null
  }
}

onMounted(() => {
  fetchCarouselData()
  startAutoPlay()
})

onUnmounted(() => {
  stopAutoPlay()
})
</script>

<template>
  <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
    <h2 class="text-2xl font-bold text-gray-800 mb-4 flex items-center">
      <span class="w-1 h-6 bg-primary mr-3 rounded"></span>
      热门内容
    </h2>
    <div 
      class="carousel-container relative rounded-xl overflow-hidden shadow-lg"
      @mouseenter="stopAutoPlay"
      @mouseleave="startAutoPlay"
    >
      <div class="relative h-64 md:h-80 lg:h-96">
        <transition name="fade">
          <CarouselItem 
            v-if="items[currentIndex]"
            :key="currentIndex"
            :item="items[currentIndex]"
          />
        </transition>
      </div>
      <button 
        @click="prevSlide"
        class="absolute left-4 top-1/2 transform -translate-y-1/2 bg-white/90 hover:bg-white shadow-lg rounded-full p-3 transition-all duration-300 hover:scale-110 z-10"
      >
        <svg class="w-6 h-6 text-gray-700" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7"></path>
        </svg>
      </button>
      <button 
        @click="nextSlide"
        class="absolute right-4 top-1/2 transform -translate-y-1/2 bg-white/90 hover:bg-white shadow-lg rounded-full p-3 transition-all duration-300 hover:scale-110 z-10"
      >
        <svg class="w-6 h-6 text-gray-700" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7"></path>
        </svg>
      </button>
      <div class="absolute bottom-4 left-1/2 transform -translate-x-1/2 flex space-x-2 z-10">
        <button
          v-for="(item, index) in items"
          :key="index"
          @click="currentIndex = index"
          :class="[
            'w-2 h-2 rounded-full transition-all duration-300',
            currentIndex === index ? 'bg-white w-6' : 'bg-white/50 hover:bg-white/80'
          ]"
        ></button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.5s ease-in-out;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>