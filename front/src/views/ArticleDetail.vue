<script setup>
import { ref } from 'vue'
import { Comment } from '../models/Comment'
import { Article } from '../models/Article'
import Navbar from '../components/Navbar.vue'
import Footer from '../components/Footer.vue'
import ArticleLayout from '../components/ArticleLayout.vue'
import CommentList from '../components/CommentList.vue'
import CommentForm from '../components/CommentForm.vue'

// 创建示例文章数据
const article = new Article(
  1,
  'Markdown语法教程',
  '博主',
  `# Markdown语法教程

## 1. 标题

### 1.1 一级标题
使用 # 号标记一级标题

### 1.2 二级标题
使用 ## 号标记二级标题

### 1.3 三级标题
使用 ### 号标记三级标题

## 2. 段落和换行

普通段落直接输入文字即可。

要换行可以在末尾添加两个空格。

## 3. 强调

*斜体文本* 使用单个星号

**粗体文本** 使用两个星号

***粗斜体文本*** 使用三个星号

## 4. 列表

### 4.1 无序列表
- 项目一
- 项目二
- 项目三

### 4.2 有序列表
1. 第一项
2. 第二项
3. 第三项

## 5. 链接

[Google](https://www.google.com)

[GitHub](https://github.com "GitHub官网")

## 6. 图片

![Markdown Logo](https://markdown-here.com/img/icon256.png)

## 7. 代码

### 7.1 行内代码
使用 code 标记行内代码

### 7.2 代码块
function hello() {
  console.log('Hello, Markdown!');
}

## 8. 引用

> 这是一段引用文本
> 可以换行

## 9. 表格

| 姓名 | 年龄 | 职业 |
|------|------|------|
| 张三 | 25 | 工程师 |
| 李四 | 30 | 设计师 |

## 10. 分割线

---

***

___
`
)

article.addTag('Markdown')
article.addTag('教程')
article.addCategory('技术')

// 创建示例评论数据
const comment1 = new Comment(1, 'shi_fengzhang88', '我还是很喜欢多说的，怎么没有公司收购？', null, '2026-02-20T08:46:00')
const comment2 = new Comment(2, '博主', '不知道，就目前为止，多说还是非常不错的，后台设置非常多，能满足大部分人的需要。可能他们没有寻找到比较好的盈利点，其他公司也看不上这种第三方评论系统。只能说，多说关闭了，非常可惜', null, '2026-02-20T09:44:00')
const comment3 = new Comment(3, '博主', '评论系统看似简单，实则有很多的东西需要注意', null, '2026-02-20T22:10:00')
const reply1 = new Comment(4, '博主', '帮不帮', 3, '2026-02-20T22:13:00')
comment3.addReply(reply1)

const comments = ref([comment1, comment2, comment3])

const handleCommentSubmit = (comment) => {
  comments.value.unshift(comment)
}

const handleCommentLike = (commentId) => {
  const findComment = (commentList) => {
    for (const comment of commentList) {
      if (comment.id === commentId) return comment
      const found = findComment(comment.replies)
      if (found) return found
    }
    return null
  }
  
  const comment = findComment(comments.value)
  if (comment) {
    comment.likes++
  }
}

const handleCommentReply = (comment) => {
  console.log('回复评论:', comment)
}

const handleAddReply = (reply) => {
  const findAndAddReply = (commentList) => {
    for (const comment of commentList) {
      if (comment.id === reply.parentId) {
        comment.addReply(reply)
        return true
      }
      if (findAndAddReply(comment.replies)) {
        return true
      }
    }
    return false
  }
  
  findAndAddReply(comments.value)
}
</script>

<template>
  <div class="min-h-screen bg-gray-50 dark:bg-gray-900 transition-colors duration-300">
    <Navbar />
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
      <div class="max-w-4xl mx-auto">
        <div class="bg-white dark:bg-gray-800 rounded-xl shadow-lg p-8 transition-colors duration-300">
          
          <div class="space-y-8">
            <!-- 文章内容 -->
            <ArticleLayout :article="article" />
            
            <!-- 评论区 -->
            <div class="border-t border-gray-200 dark:border-gray-700 pt-8">
              <h2 class="text-2xl font-bold text-gray-800 dark:text-white mb-6">评论</h2>
              
              <CommentList 
                :comments="comments"
                @like="handleCommentLike"
                @reply="handleCommentReply"
                @addReply="handleAddReply"
              />
              
              <CommentForm @submit="handleCommentSubmit" />
            </div>
          </div>
        </div>
      </div>
    </div>
    <Footer />
  </div>
</template>

<style scoped>
</style>
