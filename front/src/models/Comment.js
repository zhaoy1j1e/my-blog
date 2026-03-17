export class Comment {
  constructor(id, username, content, parentId = null, date = null) {
    this.id = id
    this.username = username
    this.content = content
    this.parentId = parentId
    this.date = date || new Date().toISOString()
    this.likes = 0
    this.replies = []
  }

  static fromJSON(json) {
    const comment = new Comment(
      json.id,
      json.username,
      json.content,
      json.parentId,
      json.date
    )
    comment.likes = json.likes || 0
    if (json.replies) {
      comment.replies = json.replies.map(reply => Comment.fromJSON(reply))
    }
    return comment
  }

  toJSON() {
    return {
      id: this.id,
      username: this.username,
      content: this.content,
      parentId: this.parentId,
      date: this.date,
      likes: this.likes,
      replies: this.replies.map(reply => reply.toJSON())
    }
  }

  formatDate() {
    const date = new Date(this.date)
    return date.toLocaleString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit'
    })
  }

  getInitials() {
    return this.username ? this.username.charAt(0).toUpperCase() : 'U'
  }

  addReply(reply) {
    this.replies.push(reply)
    this.replies.sort((a, b) => new Date(a.date) - new Date(b.date))
  }

  getReplyCount() {
    let count = this.replies.length
    for (const reply of this.replies) {
      count += reply.getReplyCount()
    }
    return count
  }

  isReply() {
    return this.parentId !== null
  }
}

// 辅助函数：扁平化评论树为列表
export function flattenComments(comments) {
  const result = []
  
  function traverse(comment) {
    result.push(comment)
    for (const reply of comment.replies) {
      traverse(reply)
    }
  }
  
  for (const comment of comments) {
    traverse(comment)
  }
  
  return result
}

// 辅助函数：按时间排序评论
export function sortCommentsByDate(comments) {
  return comments.sort((a, b) => new Date(a.date) - new Date(b.date))
}
