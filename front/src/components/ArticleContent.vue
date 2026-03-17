<script setup>
import { computed } from 'vue'
import { marked } from 'marked'

const props = defineProps({
  article: {
    type: Object,
    required: true
  }
})

const renderedContent = computed(() => {
  return marked(props.article.content || '')
})
</script>

<template>
  <div class="bg-white dark:bg-gray-800 rounded-xl shadow-lg p-6 transition-colors duration-300">
    <!-- 文章标题 -->
    <h1 class="text-3xl font-bold text-gray-800 dark:text-white mb-4">{{ article.title }}</h1>
    
    <!-- 文章元信息 -->
    <div class="flex items-center space-x-4 text-gray-600 dark:text-gray-400 mb-6">
      <span>作者：{{ article.author }}</span>
      <span>•</span>
      <span>{{ article.formatDate() }}</span>
      <span>•</span>
      <span>阅读量：{{ article.views }}</span>
    </div>
    
    <!-- 标签和分类 -->
    <div v-if="article.tags.length > 0 || article.categories.length > 0" class="flex flex-wrap gap-2 mb-6">
      <span 
        v-for="tag in article.tags" 
        :key="tag"
        class="px-3 py-1 bg-gray-100 dark:bg-gray-700 text-gray-700 dark:text-gray-300 rounded-full text-sm transition-colors duration-300"
      >
        {{ tag }}
      </span>
      <span 
        v-for="category in article.categories" 
        :key="category"
        class="px-3 py-1 bg-primary-light/20 dark:bg-primary-light/10 text-primary-dark dark:text-primary-light rounded-full text-sm transition-colors duration-300"
      >
        {{ category }}
      </span>
    </div>
    
    <!-- 文章内容 -->
    <div class="prose dark:prose-invert max-w-none" v-html="renderedContent"></div>
  </div>
</template>

<style scoped>
.prose {
  line-height: 1.75;
  color: #374151;
}

:global(.dark) .prose {
  color: #d1d5db;
}

.prose h1 {
  font-size: 2em;
  margin-top: 0;
  margin-bottom: 0.5em;
  color: #111827;
}

:global(.dark) .prose h1 {
  color: #f3f4f6;
}

.prose h2 {
  font-size: 1.5em;
  margin-top: 1.5em;
  margin-bottom: 0.5em;
  color: #1f2937;
}

:global(.dark) .prose h2 {
  color: #e5e7eb;
}

.prose h3 {
  font-size: 1.25em;
  margin-top: 1.5em;
  margin-bottom: 0.5em;
  color: #374151;
}

:global(.dark) .prose h3 {
  color: #d1d5db;
}

.prose p {
  margin-bottom: 1em;
}

.prose code {
  background-color: #f6f8fa;
  padding: 0.2em 0.4em;
  border-radius: 3px;
  font-family: 'Courier New', Courier, monospace;
}

:global(.dark) .prose code {
  background-color: #374151;
  color: #e5e7eb;
}

.prose pre {
  background-color: #f6f8fa;
  padding: 1em;
  border-radius: 6px;
  overflow-x: auto;
  margin-bottom: 1em;
}

:global(.dark) .prose pre {
  background-color: #1f2937;
}

.prose pre code {
  background-color: transparent;
  padding: 0;
}

.prose ul,
.prose ol {
  margin-bottom: 1em;
  padding-left: 2em;
}

.prose li {
  margin-bottom: 0.5em;
}

.prose a {
  color: #3b82f6;
  text-decoration: none;
}

:global(.dark) .prose a {
  color: #60a5fa;
}

.prose a:hover {
  text-decoration: underline;
}

.prose img {
  max-width: 100%;
  height: auto;
  border-radius: 6px;
  margin: 1em 0;
}
</style>
