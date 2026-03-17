# MyBlog Frontend

基于 Vue 3 + Vite + Tailwind CSS 的博客前端项目

## 技术栈

- **Vue**: 3.5.13
- **Vite**: 6.0.5
- **Tailwind CSS**: 3.4.17
- **JavaScript**: ES6+

## 项目特性

- Vue 3 Composition API
- Vue Router 路由管理
- 路由懒加载优化
- 响应式设计
- 组件化开发
- 统一的API请求封装
- 数据转换工具
- 错误处理机制
- 轮播图自动播放
- 懒加载优化

## 项目结构

```
front/
├── src/
│   ├── api/                    # API接口封装
│   │   └── index.js          # API客户端和接口定义
│   ├── components/              # Vue组件
│   │   ├── Banner.vue         # 横幅组件
│   │   ├── Carousel.vue        # 轮播图组件
│   │   ├── CarouselItem.vue    # 轮播项组件
│   │   ├── DailyRecommend.vue  # 每日推荐组件
│   │   ├── LatestNews.vue     # 最新动态组件
│   │   ├── Navbar.vue         # 导航栏组件
│   │   ├── Footer.vue         # 页脚组件
│   │   └── InfoCard.vue       # 信息卡片组件
│   ├── composables/            # 组合式函数
│   │   └── useData.js        # 数据获取逻辑
│   ├── utils/                 # 工具函数
│   │   └── dataTransform.js   # 数据转换工具
│   ├── App.vue                # 根组件
│   ├── main.js                # 应用入口
│   └── style.css             # 全局样式
├── index.html                 # HTML模板
├── package.json               # 项目依赖
├── vite.config.js            # Vite配置
├── tailwind.config.js         # Tailwind配置
├── postcss.config.js          # PostCSS配置
├── .env                     # 环境变量
└── .env.example             # 环境变量示例
```

## 核心模块说明

### 1. API客户端 ([api/index.js](src/api/index.js))

提供统一的HTTP请求封装，支持GET、POST、PUT、DELETE方法。

**特性**:
- 统一的错误处理
- 自动JSON解析
- 环境变量配置
- RESTful API支持

**使用示例**:
```javascript
import { api } from './api'

const data = await api.carousel.getAll()
const item = await api.carousel.getById(1)
```

### 2. 组合式函数 ([composables/useData.js](src/composables/useData.js))

封装数据获取逻辑，提供统一的加载状态和错误处理。

**可用函数**:
- `useCarouselData()` - 获取轮播图数据
- `useDailyRecommendData()` - 获取每日推荐数据
- `useLatestNewsData()` - 获取最新动态数据
- `useUserData()` - 用户数据管理

**使用示例**:
```javascript
import { useCarouselData } from './composables/useData'

const { items, loading, error, fetchData } = useCarouselData()
```

### 3. 数据转换工具 ([utils/dataTransform.js](src/utils/dataTransform.js))

处理后端数据到前端数据的转换，支持多种数据格式。

**转换器**:
- `carousel` - 轮播图数据转换
- `infoCard` - 信息卡片数据转换
- `user` - 用户数据转换

**使用示例**:
```javascript
import { normalizeResponse, handleApiError } from './utils/dataTransform'

const data = normalizeResponse(response, 'carousel')
const error = handleApiError(err)
```

### 4. 组件说明

#### [Banner.vue](src/components/Banner.vue)
- 欢迎横幅
- 渐变背景
- 响应式设计

#### [Carousel.vue](src/components/Carousel.vue)
- 轮播图展示
- 自动播放
- 手动切换
- 过渡动画

#### [Navbar.vue](src/components/Navbar.vue)
- 导航菜单
- 用户下拉菜单
- 响应式布局

#### [InfoCard.vue](src/components/InfoCard.vue)
- 通用信息卡片
- 支持图片和渐变背景
- 悬停效果

## 快速开始

### 前置要求

- Node.js 16+
- npm 或 yarn

### 安装依赖

```bash
cd front
npm install
```

### 配置环境变量

复制 `.env.example` 为 `.env` 并配置API地址：

```bash
cp .env.example .env
```

编辑 `.env` 文件：
```env
VITE_API_BASE_URL=http://localhost:8080/api
```

### 开发模式

```bash
npm run dev
```

访问 http://localhost:5173

### 生产构建

```bash
npm run build
```

构建产物在 `dist` 目录

### 预览生产构建

```bash
npm run preview
```

## 配置说明

### vite.config.js

Vite构建工具配置，已集成Vue插件。

### tailwind.config.js

Tailwind CSS配置，包含自定义颜色主题：

```javascript
colors: {
  primary: '#10b981',
  'primary-dark': '#059669',
  'primary-light': '#34d399',
  secondary: '#ecfdf5',
}
```

### postcss.config.js

PostCSS配置，集成Tailwind和Autoprefixer。

## 样式规范

### Tailwind CSS使用

项目使用Tailwind CSS进行样式开发，遵循以下规范：

- 使用语义化的类名
- 优先使用工具类
- 复杂样式使用 `@apply` 指令
- 响应式设计使用断点前缀

### 自定义样式

在组件中使用 `<style scoped>` 添加组件特定样式。

## API接口说明

### 轮播图接口

```javascript
api.carousel.getAll()      // 获取所有轮播图
api.carousel.getById(id)   // 根据ID获取轮播图
```

### 每日推荐接口

```javascript
api.dailyRecommend.getAll()      // 获取所有推荐
api.dailyRecommend.getById(id)   // 根据ID获取推荐
```

### 最新动态接口

```javascript
api.latestNews.getAll()      // 获取所有动态
api.latestNews.getById(id)   // 根据ID获取动态
```

### 用户接口

```javascript
api.user.getProfile()   // 获取用户信息
api.user.logout()       // 用户登出
```

## 数据格式

### 统一响应格式

```javascript
{
  code: 200,
  message: "操作成功",
  data: {}
}
```

### 错误处理

```javascript
{
  success: false,
  message: "错误信息",
  status: 500
}
```

## 开发规范

### 组件命名

- 使用 PascalCase 命名组件文件
- 组件名应具有描述性

### 代码风格

- 使用 Composition API (`<script setup>`)
- 优先使用 `ref` 和 `computed`
- 合理使用 `watch` 和 `onMounted`
- 避免不必要的响应式数据

### 注释规范

- 复杂逻辑添加注释
- 组件功能添加说明
- API接口添加文档

## 性能优化

### 已实现

- 组件懒加载
- 图片懒加载
- 轮播图自动播放
- 过渡动画优化

### 待优化

- 路由懒加载
- 组件缓存
- 虚拟滚动
- 图片压缩

## 浏览器支持

- Chrome (推荐)
- Firefox
- Safari
- Edge

## 常见问题

### 1. 端口被占用

修改 `vite.config.js` 中的端口配置：

```javascript
server: {
  port: 3000
}
```

### 2. API请求失败

检查 `.env` 文件中的 `VITE_API_BASE_URL` 配置是否正确。

### 3. 样式不生效

确保已安装依赖并重启开发服务器：

```bash
npm install
npm run dev
```

## 待实现功能

- [ ] 路由管理（Vue Router）
- [ ] 状态管理（Pinia）
- [ ] 用户认证
- [ ] 文章详情页
- [ ] 评论功能
- [ ] 搜索功能
- [ ] 分页加载
- [ ] 图片上传
- [ ] 富文本编辑器
- [ ] 主题切换

## 贡献指南

1. Fork本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 开启Pull Request

## 许可证

本项目采用 MIT 许可证

## 联系方式

- 项目地址: https://github.com/yourusername/MyBlog
- 问题反馈: https://github.com/yourusername/MyBlog/issues
