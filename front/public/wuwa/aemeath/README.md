# Aemeath 3D模型目录

此目录用于存放爱弥斯（Aemeath）的 PMX 格式 3D 模型文件。

## 文件说明

请将您的 PMX 模型文件放在此目录下，并命名为 `model.pmx`。

## 目录结构

```
wuwa/
└── aemeath/
    ├── model.pmx          # 主模型文件（必需）
    ├── model.pmx.x       # 模型扩展文件（可选）
    └── textures/         # 纹理文件夹（可选）
        └── ...
```

## 支持的文件格式

- `.pmx` - MikuMikuDance PMX 模型文件
- `.pmx.x` - PMX 扩展文件（包含额外数据）
- 纹理文件：`.png`, `.jpg`, `.tga`, `.bmp` 等

## 注意事项

1. 确保模型文件命名正确为 `model.pmx`
2. 如果模型有纹理文件，请确保纹理文件路径正确
3. 建议模型文件大小不超过 50MB 以获得最佳加载性能
4. 支持的 Three.js 版本：r128+
5. 确保模型文件使用 UTF-8 编码

## 模型配置

在 `Aemeath.vue` 页面中，可以通过以下 props 配置模型：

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

### 配置参数说明

- `model-type`: 模型类型，设置为 `'pmx'` 以加载 PMX 模型
- `model-path`: 模型文件路径，相对于 `public` 目录
- `model-scale`: 模型缩放比例，默认为 1
- `model-position`: 模型位置，默认为 `{ x: 0, y: 0, z: 0 }`
- `rotation-speed.model`: 模型旋转速度

## 故障排除

如果模型无法加载，请检查：

1. 文件路径是否正确
2. 文件名是否为 `model.pmx`
3. 浏览器控制台是否有错误信息
4. 网络连接是否正常（如果从服务器加载）
5. 模型文件是否损坏

## 示例模型

如果没有 PMX 模型文件，组件会自动回退到几何图形模式（二十面体、八面体、粒子系统）。

## 技术支持

如有问题，请查看：
- Three.js 官方文档：https://threejs.org/
- MMDLoader 文档：https://github.com/mrdoob/three.js/tree/dev/examples/jsm/loaders/MMDLoader.js
