export class Article {
  constructor(id, title, author, content, date = null) {
    this.id = id
    this.title = title
    this.author = author
    this.content = content
    this.date = date || new Date().toISOString()
    this.views = 0
    this.tags = []
    this.categories = []
  }

  static fromJSON(json) {
    const article = new Article(
      json.id,
      json.title,
      json.author,
      json.content,
      json.date
    )
    article.views = json.views || 0
    article.tags = json.tags || []
    article.categories = json.categories || []
    return article
  }

  toJSON() {
    return {
      id: this.id,
      title: this.title,
      author: this.author,
      content: this.content,
      date: this.date,
      views: this.views,
      tags: this.tags,
      categories: this.categories
    }
  }

  formatDate() {
    const date = new Date(this.date)
    return date.toLocaleDateString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit'
    })
  }

  addTag(tag) {
    if (!this.tags.includes(tag)) {
      this.tags.push(tag)
    }
  }

  addCategory(category) {
    if (!this.categories.includes(category)) {
      this.categories.push(category)
    }
  }

  getOutline() {
    const outline = []
    const lines = this.content.split('\n')
    
    lines.forEach((line, index) => {
      const match = line.match(/^(#{1,6})\s+(.*)$/)
      if (match) {
        const level = match[1].length
        const text = match[2].trim()
        outline.push({
          level,
          text,
          index
        })
      }
    })
    
    return outline
  }
}
