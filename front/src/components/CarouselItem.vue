<script setup>
const props = defineProps({
  item: {
    type: Object,
    required: true
  }
})
</script>

<template>
  <div class="absolute inset-0">
    <img 
      :src="item.image" 
      :alt="item.title"
      class="w-full h-full object-cover"
    />
    <div class="absolute inset-0 bg-gradient-to-t from-black/70 via-black/20 to-transparent"></div>
    <div class="absolute bottom-0 left-0 right-0 p-6 md:p-8">
      <h3 class="text-white text-2xl md:text-3xl font-bold mb-2">{{ item.title }}</h3>
      <p class="text-gray-200 text-sm md:text-base">{{ item.description }}</p>
    </div>
  </div>
</template>

<style scoped>
</style>