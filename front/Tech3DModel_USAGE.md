# Tech3DModel 组件使用文档

## 概述

`Tech3DModel` 是一个高度可配置的科技感3D模型组件，基于 Three.js 构建，支持多种几何体、PMX 模型、颜色、动画效果和灯光配置。

## 基本用法

### 几何图形模式（默认）

```vue
<script setup>
import Tech3DModel from '../components/Tech3DModel.vue'
</script>

<template>
  <Tech3DModel />
</template>
```

### PMX 模型模式

```vue
<script setup>
import Tech3DModel from '../components/Tech3DModel.vue'
</script>

<template>
  <Tech3DModel 
    model-type="pmx"
    model-path="/wuwa/aemeath/model.pmx"
  />
</template>
```

## Props 配置

### 模型类型配置

| 属性 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| `model-type` | String | `'geometric'` | 模型类型：`'geometric'`（几何图形）或 `'pmx'`（PMX模型） |
| `model-path` | String | `''` | PMX 模型文件路径（相对于 public 目录） |
| `model-scale` | Number | `1` | 模型缩放比例 |
| `model-position` | Object | `{ x: 0, y: 0, z: 0 }` | 模型位置 |

### 基础配置

| 属性 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| `container-id` | String | `'three-container'` | 容器ID |
| `height` | Number | `600` | 容器高度（像素） |
| `background-color` | String | `'transparent'` | 背景颜色 |

### 外层几何体配置

| 属性 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| `outer-geometry-type` | String | `'icosahedron'` | 几何体类型 |
| `outer-geometry-size` | Number | `1.5` | 几何体大小 |
| `outer-color` | String | `'#6366f1'` | 颜色 |
| `outer-opacity` | Number | `0.8` | 不透明度 (0-1) |

### 内层几何体配置

| 属性 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| `inner-geometry-type` | String | `'octahedron'` | 几何体类型 |
| `inner-geometry-size` | Number | `0.8` | 几何体大小 |
| `inner-color` | String | `'#a855f7'` | 颜色 |
| `inner-opacity` | Number | `0.6` | 不透明度 (0-1) |

### 粒子系统配置

| 属性 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| `particle-count` | Number | `200` | 粒子数量 |
| `particle-color` | String | `'#3b82f6'` | 粒子颜色 |
| `particle-size` | Number | `0.05` | 粒子大小 |
| `particle-opacity` | Number | `0.6` | 粒子不透明度 (0-1) |
| `particle-spread` | Number | `10` | 粒子分布范围 |

### 动画配置

| 属性 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| `rotation-speed` | Object | 见下方 | 旋转速度配置 |

```javascript
rotationSpeed: {
  outer: { x: 0.003, y: 0.005 },
  inner: { x: -0.005, y: -0.003 },
  particles: { x: 0, y: 0.001, z: 0 },
  model: { x: 0, y: 0.005, z: 0 }
}
```

**注意：**
- `outer`、`inner`、`particles` 仅在几何图形模式下使用
- `model` 在 PMX 模式下使用

### 相机配置

| 属性 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| `camera-position` | Object | `{ x: 0, y: 0, z: 5 }` | 相机位置 |

### 灯光配置

| 属性 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| `ambient-light-intensity` | Number | `0.5` | 环境光强度 (0-1) |
| `point-lights` | Array | 见下方 | 点光源配置数组 |

```javascript
pointLights: [
  { color: '#6366f1', intensity: 1, position: { x: 5, y: 5, z: 5 } },
  { color: '#a855f7', intensity: 1, position: { x: -5, y: -5, z: 5 } }
]
```

## 支持的几何体类型

- `icosahedron` - 二十面体
- `octahedron` - 八面体
- `tetrahedron` - 四面体
- `dodecahedron` - 十二面体
- `sphere` - 球体
- `box` - 立方体

## 事件

| 事件名 | 参数 | 说明 |
|--------|------|------|
| `ready` | `{ scene, camera, renderer }` | 3D场景初始化完成 |
| `error` | `error` | 初始化错误 |

## 暴露的方法

通过 `ref` 可以访问以下方法：

```vue
<script setup>
import { ref } from 'vue'
import Tech3DModel from '../components/Tech3DModel.vue'

const modelRef = ref(null)
</script>

<template>
  <Tech3DModel ref="modelRef" />
</template>
```

可访问的属性：
- `scene` - Three.js 场景对象
- `camera` - Three.js 相机对象
- `renderer` - Three.js 渲染器对象
- `initThreeJS()` - 初始化方法
- `cleanupThreeJS()` - 清理方法

## 使用示例

### 示例1：基本使用（几何图形模式）

```vue
<Tech3DModel />
```

### 示例2：PMX 模型模式

```vue
<Tech3DModel 
  model-type="pmx"
  model-path="/wuwa/aemeath/model.pmx"
  :model-scale="1"
  :model-position="{ x: 0, y: 0, z: 0 }"
  :rotation-speed="{
    model: { x: 0, y: 0.005, z: 0 }
  }"
/>
```

### 示例3：自定义颜色和大小（几何图形模式）

```vue
<Tech3DModel 
  outer-color="#ff6b6b"
  inner-color="#4ecdc4"
  :outer-geometry-size="2"
  :inner-geometry-size="1"
/>
```

### 示例3：自定义几何体类型

```vue
<Tech3DModel 
  outer-geometry-type="dodecahedron"
  inner-geometry-type="tetrahedron"
/>
```

### 示例4：调整动画速度

```vue
<Tech3DModel 
  :rotation-speed="{
    outer: { x: 0.01, y: 0.01 },
    inner: { x: -0.01, y: -0.01 },
    particles: { x: 0.002, y: 0.002, z: 0 }
  }"
/>
```

### 示例5：自定义灯光

```vue
<Tech3DModel 
  :point-lights="[
    { color: '#ff0000', intensity: 2, position: { x: 10, y: 10, z: 10 } },
    { color: '#00ff00', intensity: 2, position: { x: -10, y: -10, z: 10 } },
    { color: '#0000ff', intensity: 2, position: { x: 0, y: 0, z: 10 } }
  ]"
/>
```

### 示例6：监听事件

```vue
<script setup>
import Tech3DModel from '../components/Tech3DModel.vue'

function onReady({ scene, camera, renderer }) {
  console.log('3D场景已就绪', { scene, camera, renderer })
}

function onError(error) {
  console.error('3D场景初始化失败', error)
}
</script>

<template>
  <Tech3DModel @ready="onReady" @error="onError" />
</template>
```

## 样式定制

组件使用 Tailwind CSS 类，可以通过 `class` 属性添加自定义样式：

```vue
<Tech3DModel class="my-custom-class" />
```

## 注意事项

1. 组件会自动处理响应式，无需手动调整大小
2. 组件卸载时会自动清理资源，避免内存泄漏
3. 建议不要同时创建过多的3D模型实例，可能影响性能
4. 在移动设备上，建议减少粒子数量以提高性能

## 性能优化建议

- 减少粒子数量（`particle-count`）
- 降低几何体复杂度
- 使用简单的几何体类型
- 避免过多的点光源

## 浏览器兼容性

支持所有现代浏览器，需要 WebGL 支持。
