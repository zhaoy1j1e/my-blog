# PMX 模型集成说明

## 当前状态

目前 Tech3DModel 组件已经为 PMX 模型加载做好了准备，但由于 PMX 加载器的依赖问题，暂时使用占位符实现。

## PMX 模型目录

模型文件应放置在：`front/public/wuwa/aemeath/`

## 文件结构

```
front/
└── public/
    └── wuwa/
        └── aemeath/
            ├── model.pmx          # 主模型文件
            ├── model.pmx.x       # 模型扩展文件（可选）
            └── textures/         # 纹理文件夹（可选）
                └── ...
```

## 如何集成真正的 PMX 加载器

### 方法1：使用 three-stdlib（推荐）

```bash
npm install three-stdlib
```

然后在 `Tech3DModel.vue` 中修改导入：

```javascript
import { MMDLoader } from 'three-stdlib'
```

### 方法2：使用官方示例

从 Three.js 官方 GitHub 仓库下载 MMDLoader：

```bash
# 下载 MMDLoader.js
# 放置在 front/src/loaders/MMDLoader.js
```

然后在组件中导入：

```javascript
import MMDLoader from '../loaders/MMDLoader.js'
```

### 方法3：使用 CDN

在 `index.html` 中添加：

```html
<script type="importmap">
  {
    "imports": {
      "three": "https://unpkg.com/three@0.183.1/build/three.module.js",
      "three/addons/": "https://unpkg.com/three@0.183.1/examples/jsm/"
    }
  }
</script>
```

然后在组件中：

```javascript
import { MMDLoader } from 'three/addons/loaders/MMDLoader.js'
```

## 修改 loadPMXModel 函数

替换当前的占位符实现：

```javascript
function loadPMXModel() {
  return new Promise((resolve, reject) => {
    const loader = new MMDLoader()
    
    loader.load(
      props.modelPath,
      (mesh) => {
        mesh.scale.set(props.modelScale, props.modelScale, props.modelScale)
        mesh.position.set(props.modelPosition.x, props.modelPosition.y, props.modelPosition.z)
        
        mesh.traverse((child) => {
          if (child.isMesh) {
            child.castShadow = true
            child.receiveShadow = true
          }
        })
        
        resolve(mesh)
      },
      (progress) => {
        console.log('Loading progress:', (progress.loaded / progress.total * 100) + '%')
      },
      (error) => {
        console.error('Error loading PMX model:', error)
        reject(error)
      }
    )
  })
}
```

## PMX 模型要求

1. **文件格式**：必须是 `.pmx` 格式
2. **编码**：建议使用 UTF-8 编码
3. **纹理**：确保纹理文件路径正确
4. **大小**：建议不超过 50MB
5. **兼容性**：确保模型与 Three.js 版本兼容

## 测试 PMX 模型

1. 将 PMX 模型文件放入 `front/public/wuwa/aemeath/model.pmx`
2. 确保 `modelType="pmx"` 和 `modelPath="/wuwa/aemeath/model.pmx"` 正确设置
3. 启动开发服务器：`npm run dev`
4. 访问 Aemeath 页面查看效果

## 故障排除

### 模型无法加载

1. 检查文件路径是否正确
2. 检查文件名是否为 `model.pmx`
3. 查看浏览器控制台错误信息
4. 确认 PMX 加载器已正确安装

### 模型显示异常

1. 检查模型缩放比例（`modelScale`）
2. 检查相机位置（`cameraPosition`）
3. 检查灯光配置
4. 确认模型文件完整性

### 性能问题

1. 减少模型多边形数量
2. 优化纹理大小
3. 使用压缩格式
4. 启用模型 LOD（细节级别）

## 当前占位符实现

由于 PMX 加载器依赖问题，当前实现使用几何图形作为占位符。当 PMX 加载器集成完成后，可以轻松替换为真正的 PMX 模型加载。

## 资源链接

- Three.js 官方文档：https://threejs.org/
- MMDLoader 示例：https://threejs.org/examples/#webgl_loader_mmd
- PMX 格式说明：https://github.com/mmd-jp/MMD-Format
