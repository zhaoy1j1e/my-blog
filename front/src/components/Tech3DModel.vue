<script setup>
import { onMounted, onUnmounted, ref } from 'vue'
import * as THREE from 'three'
import { MMDLoader } from 'three/examples/jsm/loaders/MMDLoader.js'
import { GLTFLoader } from 'three/examples/jsm/loaders/GLTFLoader.js'
import { OrbitControls } from 'three/examples/jsm/controls/OrbitControls.js'

const props = defineProps({
  containerId: {
    type: String,
    default: 'three-container'
  },
  height: {
    type: Number,
    default: 600
  },
  modelType: {
    type: String,
    default: 'geometric'
  },
  modelPath: {
    type: String,
    default: ''
  },
  outerGeometryType: {
    type: String,
    default: 'icosahedron'
  },
  outerGeometrySize: {
    type: Number,
    default: 1.5
  },
  outerColor: {
    type: String,
    default: '#6366f1'
  },
  outerOpacity: {
    type: Number,
    default: 0.8
  },
  innerGeometryType: {
    type: String,
    default: 'octahedron'
  },
  innerGeometrySize: {
    type: Number,
    default: 0.8
  },
  innerColor: {
    type: String,
    default: '#a855f7'
  },
  innerOpacity: {
    type: Number,
    default: 0.6
  },
  particleCount: {
    type: Number,
    default: 200
  },
  particleColor: {
    type: String,
    default: '#3b82f6'
  },
  particleSize: {
    type: Number,
    default: 0.05
  },
  particleOpacity: {
    type: Number,
    default: 0.6
  },
  particleSpread: {
    type: Number,
    default: 10
  },
  rotationSpeed: {
    type: Object,
    default: () => ({
      outer: { x: 0.003, y: 0.005 },
      inner: { x: -0.005, y: -0.003 },
      particles: { x: 0, y: 0.001, z: 0 },
      model: { x: 0, y: 0.005, z: 0 }
    })
  },
  backgroundColor: {
    type: String,
    default: 'transparent'
  },
  cameraPosition: {
    type: Object,
    default: () => ({ x: 0, y: 0, z: 5 })
  },
  ambientLightIntensity: {
    type: Number,
    default: 0.5
  },
  pointLights: {
    type: Array,
    default: () => [
      { color: '#6366f1', intensity: 1, position: { x: 5, y: 5, z: 5 } },
      { color: '#a855f7', intensity: 1, position: { x: -5, y: -5, z: 5 } }
    ]
  },
  modelScale: {
    type: Number,
    default: 1
  },
  modelPosition: {
    type: Object,
    default: () => ({ x: 0, y: 0, z: 0 })
  }
})

const emit = defineEmits(['ready', 'error'])

let scene, camera, renderer, animationId
const containerRef = ref(null)

function createGeometry(type, size) {
  switch (type) {
    case 'icosahedron':
      return new THREE.IcosahedronGeometry(size, 0)
    case 'octahedron':
      return new THREE.OctahedronGeometry(size, 0)
    case 'tetrahedron':
      return new THREE.TetrahedronGeometry(size, 0)
    case 'dodecahedron':
      return new THREE.DodecahedronGeometry(size, 0)
    case 'sphere':
      return new THREE.SphereGeometry(size, 16, 16)
    case 'box':
      return new THREE.BoxGeometry(size, size, size)
    default:
      return new THREE.IcosahedronGeometry(size, 0)
  }
}

function createMaterial(color, opacity) {
  return new THREE.MeshBasicMaterial({
    color: new THREE.Color(color),
    wireframe: true,
    transparent: true,
    opacity: opacity
  })
}

function createOuterGeometry() {
  const geometry = createGeometry(props.outerGeometryType, props.outerGeometrySize)
  const material = createMaterial(props.outerColor, props.outerOpacity)
  return new THREE.Mesh(geometry, material)
}

function createInnerGeometry() {
  const geometry = createGeometry(props.innerGeometryType, props.innerGeometrySize)
  const material = createMaterial(props.innerColor, props.innerOpacity)
  return new THREE.Mesh(geometry, material)
}

function createParticles() {
  const geometry = new THREE.BufferGeometry()
  const positions = new Float32Array(props.particleCount * 3)
  
  for (let i = 0; i < props.particleCount * 3; i += 3) {
    positions[i] = (Math.random() - 0.5) * props.particleSpread
    positions[i + 1] = (Math.random() - 0.5) * props.particleSpread
    positions[i + 2] = (Math.random() - 0.5) * props.particleSpread
  }
  
  geometry.setAttribute('position', new THREE.BufferAttribute(positions, 3))
  
  const material = new THREE.PointsMaterial({
    color: new THREE.Color(props.particleColor),
    size: props.particleSize,
    transparent: true,
    opacity: props.particleOpacity
  })
  
  return new THREE.Points(geometry, material)
}

function createLights() {
  const lights = []
  
  const ambientLight = new THREE.AmbientLight(0xffffff, props.ambientLightIntensity)
  lights.push(ambientLight)
  
  props.pointLights.forEach(lightConfig => {
    const pointLight = new THREE.PointLight(
      new THREE.Color(lightConfig.color),
      lightConfig.intensity,
      100
    )
    pointLight.position.set(
      lightConfig.position.x,
      lightConfig.position.y,
      lightConfig.position.z
    )
    lights.push(pointLight)
  })
  
  return lights
}

function loadPMXModel() {
  return new Promise((resolve, reject) => {
    console.log('开始加载 PMX 模型:', props.modelPath)
    
    const loader = new MMDLoader()
    
    const basePath = props.modelPath.substring(0, props.modelPath.lastIndexOf('/'))
    const fileName = props.modelPath.substring(props.modelPath.lastIndexOf('/') + 1)
    
    console.log('模型基础路径:', basePath)
    console.log('模型文件名:', fileName)
    
    loader.setPath(basePath + '/')
    loader.setResourcePath(basePath + '/')
    loader.setCrossOrigin('anonymous')
    
    const manager = loader.manager
    const originalGetHandler = manager.getHandler
    
    manager.getHandler = function(url) {
      console.log('尝试加载纹理:', url)
      
      const textureLoader = new THREE.TextureLoader()
      textureLoader.setCrossOrigin('anonymous')
      
      return textureLoader
    }
    
    loader.load(
      fileName,
      (mesh) => {
        console.log('PMX 模型加载成功')
        
        mesh.traverse((child) => {
          if (child.isMesh) {
            child.castShadow = true
            child.receiveShadow = true
            
            if (child.material) {
              console.log('材质信息:', {
                name: child.material.name,
                type: child.material.type,
                map: child.material.map ? '已加载' : '未加载',
                mapUrl: child.material.map ? child.material.map.image?.src : 'N/A',
                normalMap: child.material.normalMap ? '已加载' : '未加载',
                emissiveMap: child.material.emissiveMap ? '已加载' : '未加载'
              })
              
              if (child.material.map && !child.material.map.image) {
                console.warn('材质贴图未加载:', child.material.name)
              }
            }
          }
        })
        
        mesh.scale.set(props.modelScale, props.modelScale, props.modelScale)
        mesh.position.set(props.modelPosition.x, props.modelPosition.y, props.modelPosition.z)
        
        console.log('PMX 模型设置完成')
        resolve(mesh)
      },
      (progress) => {
        if (progress.total > 0) {
          const percent = Math.round((progress.loaded / progress.total) * 100)
          console.log('PMX 模型加载进度:', percent + '%')
        } else {
          console.log('PMX 模型已加载:', progress.loaded, '字节')
        }
      },
      (error) => {
        console.error('加载 PMX 模型失败:', error)
        console.error('错误详情:', {
          message: error.message,
          target: error.target,
          type: error.type
        })
        reject(error)
      }
    )
  })
}

function loadGLBModel() {
  return new Promise((resolve, reject) => {
    console.log('开始加载 GLB 模型:', props.modelPath)
    
    const loader = new GLTFLoader()
    loader.setCrossOrigin('anonymous')
    
    loader.load(
      props.modelPath,
      (gltf) => {
        console.log('GLB 模型加载成功')
        
        const model = gltf.scene
        
        model.traverse((child) => {
          if (child.isMesh) {
            child.castShadow = true
            child.receiveShadow = true
            
            if (child.material) {
              console.log('材质信息:', {
                name: child.material.name,
                type: child.material.type,
                map: child.material.map ? '已加载' : '未加载',
                mapUrl: child.material.map ? child.material.map.image?.src : 'N/A',
                normalMap: child.material.normalMap ? '已加载' : '未加载',
                emissiveMap: child.material.emissiveMap ? '已加载' : '未加载'
              })
              
              if (child.material.map && !child.material.map.image) {
                console.warn('材质贴图未加载:', child.material.name)
              }
            }
          }
        })
        
        model.scale.set(props.modelScale, props.modelScale, props.modelScale)
        model.position.set(props.modelPosition.x, props.modelPosition.y, props.modelPosition.z)
        
        console.log('GLB 模型设置完成')
        resolve(model)
      },
      (progress) => {
        if (progress.total > 0) {
          const percent = Math.round((progress.loaded / progress.total) * 100)
          console.log('GLB 模型加载进度:', percent + '%')
        } else {
          console.log('GLB 模型已加载:', progress.loaded, '字节')
        }
      },
      (error) => {
        console.error('加载 GLB 模型失败:', error)
        console.error('错误详情:', {
          message: error.message,
          target: error.target,
          type: error.type
        })
        reject(error)
      }
    )
  })
}

async function initThreeJS() {
  try {
    const container = containerRef.value
    if (!container) return

    const width = container.clientWidth
    const height = Math.min(props.height, window.innerHeight * 0.6)

    container.style.height = `${height}px`

    scene = new THREE.Scene()
    scene.background = new THREE.Color(props.backgroundColor)

    camera = new THREE.PerspectiveCamera(75, width / height, 0.1, 1000)
    camera.position.set(props.cameraPosition.x, props.cameraPosition.y, props.cameraPosition.z)

    renderer = new THREE.WebGLRenderer({ antialias: true, alpha: props.backgroundColor === 'transparent' })
    renderer.setSize(width, height)
    renderer.setPixelRatio(window.devicePixelRatio)
    renderer.shadowMap.enabled = true
    renderer.shadowMap.type = THREE.PCFSoftShadowMap
    container.appendChild(renderer.domElement)

    const controls = new OrbitControls(camera, renderer.domElement)
    controls.enableDamping = true
    controls.dampingFactor = 0.05
    controls.enableZoom = true
    controls.enableRotate = true
    controls.enablePan = true
    scene.userData.controls = controls

    const lights = createLights()
    lights.forEach(light => scene.add(light))

    if (props.modelType === 'glb' && props.modelPath) {
      try {
        const model = await loadGLBModel()
        scene.add(model)
        scene.userData.model = model
      } catch (error) {
        console.error('Failed to load GLB model, falling back to geometric shapes:', error)
        const outerMesh = createOuterGeometry()
        scene.add(outerMesh)
        scene.userData.outerMesh = outerMesh
      }
    } else if (props.modelType === 'pmx' && props.modelPath) {
      try {
        const model = await loadPMXModel()
        scene.add(model)
        scene.userData.model = model
      } catch (error) {
        console.error('Failed to load PMX model, falling back to geometric shapes:', error)
        const outerMesh = createOuterGeometry()
        scene.add(outerMesh)
        scene.userData.outerMesh = outerMesh
      }
    } else {
      const outerMesh = createOuterGeometry()
      scene.add(outerMesh)
      scene.userData.outerMesh = outerMesh

      const innerMesh = createInnerGeometry()
      scene.add(innerMesh)
      scene.userData.innerMesh = innerMesh

      const particles = createParticles()
      scene.add(particles)
      scene.userData.particles = particles
    }

    animate()

    window.addEventListener('resize', onWindowResize)
    
    emit('ready', { scene, camera, renderer })
  } catch (error) {
    emit('error', error)
  }
}

function animate() {
  animationId = requestAnimationFrame(animate)
  
  if (scene.userData.controls) {
    scene.userData.controls.update()
  }
  
  if (scene.userData.outerMesh) {
    scene.userData.outerMesh.rotation.x += props.rotationSpeed.outer.x
    scene.userData.outerMesh.rotation.y += props.rotationSpeed.outer.y
  }
  
  if (scene.userData.innerMesh) {
    scene.userData.innerMesh.rotation.x += props.rotationSpeed.inner.x
    scene.userData.innerMesh.rotation.y += props.rotationSpeed.inner.y
  }
  
  if (scene.userData.particles) {
    scene.userData.particles.rotation.x += props.rotationSpeed.particles.x
    scene.userData.particles.rotation.y += props.rotationSpeed.particles.y
    scene.userData.particles.rotation.z += props.rotationSpeed.particles.z
  }
  
  renderer.render(scene, camera)
}

function onWindowResize() {
  const container = containerRef.value
  if (!container || !camera || !renderer) return

  const width = container.clientWidth
  const height = Math.min(props.height, window.innerHeight * 0.6)
  
  container.style.height = `${height}px`
  
  camera.aspect = width / height
  camera.updateProjectionMatrix()
  renderer.setSize(width, height)
}

function cleanupThreeJS() {
  if (animationId) {
    cancelAnimationFrame(animationId)
  }
  
  window.removeEventListener('resize', onWindowResize)
  
  if (renderer) {
    renderer.dispose()
    const container = containerRef.value
    if (container && renderer.domElement) {
      container.removeChild(renderer.domElement)
    }
  }
}

onMounted(() => {
  initThreeJS()
})

onUnmounted(() => {
  cleanupThreeJS()
})

defineExpose({
  scene,
  camera,
  renderer,
  initThreeJS,
  cleanupThreeJS
})
</script>

<template>
  <div 
    :id="containerId" 
    ref="containerRef"
    class="rounded-2xl overflow-hidden shadow-2xl border border-white/20 bg-gradient-to-br from-blue-900/20 to-purple-900/20 relative"
  >
  </div>
</template>