import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      name: 'Home',
      component: () => import('../views/Home.vue'),
      meta: {
        title: '首页'
      }
    },
    {
      path: '/login',
      name: 'Login',
      component: () => import('../views/Login.vue'),
      meta: {
        title: '登录'
      }
    },
    {
      path: '/register',
      name: 'Register',
      component: () => import('../views/Register.vue'),
      meta: {
        title: '注册'
      }
    },
    {
      path: '/profile',
      name: 'Profile',
      component: () => import('../views/Profile.vue'),
      meta: {
        title: '个人中心',
        requiresAuth: true
      }
    },
    {
      path: '/article/:id',
      name: 'ArticleDetail',
      component: () => import('../views/ArticleDetail.vue'),
      meta: {
        title: '文章详情'
      }
    },
    {
      path: '/Aemeath',
      name: 'Aemeath',
      component: () => import('../views/Aemeath.vue'),
      meta: {
        title: '爱弥斯'
      }
    },
    {
      path: '/write',
      name: 'WriteArticle',
      component: () => import('../views/WriteArticle.vue'),
      meta: {
        title: '写文章',
        requiresAuth: false
      }
    }
  ]
})

router.beforeEach((to, from, next) => {
  document.title = `${to.meta.title || 'MyBlog'} - MyBlog`
  
  const requiresAuth = to.matched.some(record => record.meta.requiresAuth)
  const token = localStorage.getItem('token')
  
  if (requiresAuth && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
