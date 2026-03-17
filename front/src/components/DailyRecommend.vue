<script setup>
import InfoCard from './InfoCard.vue'
import { useDailyRecommendData } from '../composables/useData'

const { items, loading, error } = useDailyRecommendData()
</script>

<template>
  <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
    <h2 class="text-2xl font-bold text-gray-800 dark:text-gray-100 mb-4 flex items-center">
      <span class="w-1 h-6 bg-primary mr-3 rounded"></span>
      每日推荐
    </h2>
    <div v-if="loading" class="text-center py-8 text-gray-500 dark:text-gray-400">加载中...</div>
    <div v-else-if="error" class="text-center py-8 text-red-500">{{ error.message }}</div>
    <div v-else class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
      <InfoCard
        v-for="(item, index) in items"
        :key="index"
        :title="item.title"
        :description="item.description"
        :gradient="item.gradient"
        :image="item.image"
      />
    </div>
  </div>
</template>

<style scoped>
</style>