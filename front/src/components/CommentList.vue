<script setup>
import { ref, computed } from 'vue'
import CommentItem from './CommentItem.vue'
import { sortCommentsByDate } from '../models/Comment'

const props = defineProps({
  comments: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['like', 'reply', 'addReply'])

const sortedComments = computed(() => {
  return sortCommentsByDate([...props.comments])
})

const handleLike = (commentId) => {
  emit('like', commentId)
}

const handleReply = (comment) => {
  emit('reply', comment)
}

const handleAddReply = (reply) => {
  emit('addReply', reply)
}
</script>

<template>
  <div class="space-y-6">
    <!-- 空状态 -->
    <div v-if="comments.length === 0" class="text-center text-gray-500 dark:text-gray-400 py-8">
      暂无评论，快来发表第一条评论吧！
    </div>
    
    <!-- 评论列表 -->
    <div v-else class="space-y-6">
      <CommentItem
        v-for="comment in sortedComments"
        :key="comment.id"
        :comment="comment"
        :is-reply="false"
        @like="handleLike"
        @reply="handleReply"
        @addReply="handleAddReply"
      />
    </div>
  </div>
</template>

<style scoped>
</style>
