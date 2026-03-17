<script setup>
import { ref } from 'vue'

const props = defineProps({
  outline: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['navigate'])

const handleNavigate = (item) => {
  emit('navigate', item)
}
</script>

<template>
  <div class="bg-white rounded-xl shadow-lg p-4 max-h-[50vh] overflow-y-auto">
    <h3 class="text-lg font-bold text-gray-800 mb-4">文章大纲</h3>
    
    <div v-if="outline.length === 0" class="text-gray-500 text-sm">
      暂无大纲
    </div>
    
    <ul v-else class="space-y-2">
      <li 
        v-for="(item, index) in outline" 
        :key="index"
        class="cursor-pointer hover:text-primary transition-colors"
        :style="{ paddingLeft: ((item.level - 1) * 1) + 'rem' }"
        @click="handleNavigate(item)"
      >
        <span :class="'text-sm' + (item.level === 1 ? ' font-bold' : '')">
          {{ item.text }}
        </span>
      </li>
    </ul>
  </div>
</template>

<style scoped>
/* 自定义滚动条 */
::-webkit-scrollbar {
  width: 6px;
}

::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}

::-webkit-scrollbar-thumb {
  background: #ccc;
  border-radius: 3px;
}

::-webkit-scrollbar-thumb:hover {
  background: #aaa;
}
</style>
