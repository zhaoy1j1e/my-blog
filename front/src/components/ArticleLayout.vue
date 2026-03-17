<script setup>
import ArticleContent from './ArticleContent.vue'

const props = defineProps({
  article: {
    type: Object,
    required: true
  }
})
</script>

<template>
  <div class="space-y-6">
    <ArticleContent :article="article" />
  </div>
</template>

<style scoped>
</style>
