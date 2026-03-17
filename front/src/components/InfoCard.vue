<script setup>
import { computed } from 'vue'

const props = defineProps({
  title: {
    type: String,
    required: true
  },
  description: {
    type: String,
    required: true
  },
  gradient: {
    type: String,
    default: 'from-primary to-primary-light'
  },
  image: {
    type: String,
    default: ''
  }
})

const hasImage = computed(() => props.image.length > 0)
</script>

<template>
  <div class="bg-white dark:bg-gray-800 rounded-xl shadow-md hover:shadow-xl transition-all duration-300 overflow-hidden cursor-pointer group">
    <div 
      v-if="hasImage"
      class="h-32 relative overflow-hidden"
    >
      <img 
        :src="image" 
        :alt="title"
        class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-300"
      />
    </div>
    <div 
      v-else
      :class="`h-32 bg-gradient-to-br ${gradient} group-hover:scale-105 transition-transform duration-300`"
    ></div>
    <div class="p-4">
      <h3 class="font-bold text-gray-800 dark:text-gray-100 mb-1 group-hover:text-primary-dark dark:group-hover:text-primary-light transition-colors">{{ title }}</h3>
      <p class="text-gray-500 dark:text-gray-400 text-sm">{{ description }}</p>
    </div>
  </div>
</template>

<style scoped>
</style>