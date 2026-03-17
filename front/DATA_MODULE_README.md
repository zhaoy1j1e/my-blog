# 数据模块使用说明

## 概述

本项目包含完整的数据接收和处理模块，用于从后端获取数据并转换为前端组件需要的格式。

## 目录结构

```
src/
├── api/
│   └── index.js              # API 请求封装
├── utils/
│   └── dataTransform.js       # 数据转换工具
└── composables/
    └── useData.js            # 数据管理 Composable
```

## 模块说明

### 1. API 请求封装 (src/api/index.js)

提供统一的 API 请求接口，支持 GET、POST、PUT、DELETE 方法。

**配置：**
- 通过环境变量 `VITE_API_BASE_URL` 配置 API 基础 URL
- 默认值：`http://localhost:3000/api`

**使用示例：**
```javascript
import { api } from '../api'

// 获取轮播图数据
const carouselData = await api.carousel.getAll()

// 获取单个轮播图
const item = await api.carousel.getById(1)

// 获取用户信息
const userProfile = await api.user.getProfile()
```

### 2. 数据转换工具 (src/utils/dataTransform.js)

将后端返回的数据转换为前端组件需要的格式。

**支持的转换类型：**
- `carousel` - 轮播图数据
- `infoCard` - 信息卡片数据
- `user` - 用户数据

**转换规则：**
```javascript
// 后端数据格式示例
{
  id: 1,
  name: "标题",
  content: "内容描述",
  cover_image: "图片URL"
}

// 转换为轮播图格式
{
  title: "标题",
  description: "内容描述",
  image: "图片URL",
  id: 1
}
```

**使用示例：**
```javascript
import { normalizeResponse, dataTransformers } from '../utils/dataTransform'

// 转换单个数据
const carouselItem = dataTransformers.carousel.toCarouselItem(backendData)

// 转换数组数据
const carouselItems = dataTransformers.carousel.toCarouselItems(backendDataArray)

// 自动转换（推荐）
const normalizedData = normalizeResponse(response, 'carousel')
```

### 3. 数据管理 Composable (src/composables/useData.js)

提供响应式的数据管理功能，自动处理加载状态和错误处理。

**可用的 Composable：**

#### useCarouselData()
```javascript
const { items, loading, error, fetchCarouselData } = useCarouselData()
```

#### useDailyRecommendData()
```javascript
const { items, loading, error, fetchDailyRecommendData } = useDailyRecommendData()
```

#### useLatestNewsData()
```javascript
const { items, loading, error, fetchLatestNewsData } = useLatestNewsData()
```

#### useUserData()
```javascript
const { user, loading, error, fetchUserProfile, logout } = useUserData()
```

**返回值：**
- `items` / `user` - 响应式数据
- `loading` - 加载状态（boolean）
- `error` - 错误信息
- `fetch*` - 手动刷新数据的方法

## 后端接口规范

### 轮播图接口

**GET /api/carousel**
```json
[
  {
    "id": 1,
    "title": "标题",
    "description": "描述",
    "image": "图片URL"
  }
]
```

### 每日推荐接口

**GET /api/daily-recommend**
```json
[
  {
    "id": 1,
    "title": "标题",
    "description": "描述",
    "gradient": "from-primary to-emerald-400",
    "image": "图片URL（可选）"
  }
]
```

### 最新动态接口

**GET /api/latest-news**
```json
[
  {
    "id": 1,
    "title": "标题",
    "description": "描述",
    "gradient": "from-primary to-primary-light",
    "image": "图片URL（可选）"
  }
]
```

### 用户接口

**GET /api/user/profile**
```json
{
  "id": 1,
  "username": "用户名",
  "email": "email@example.com",
  "avatar": "头像URL",
  "bio": "个人简介"
}
```

## 环境配置

创建 `.env` 文件配置 API 地址：

```env
VITE_API_BASE_URL=http://localhost:3000/api
```

## 错误处理

所有 API 请求都会自动处理错误，返回统一的错误格式：

```javascript
{
  success: false,
  message: "错误描述",
  status: 400
}
```

## 开发模式

在没有后端的情况下，可以修改 `composables/useData.js` 中的 fetch 函数返回模拟数据：

```javascript
const fetchCarouselData = async () => {
  loading.value = true
  error.value = null
  
  try {
    // 模拟数据
    items.value = [
      {
        title: '示例标题',
        description: '示例描述',
        image: 'https://example.com/image.jpg'
      }
    ]
  } catch (err) {
    error.value = handleApiError(err)
  } finally {
    loading.value = false
  }
}
```
