import { ref, watch } from 'vue'

const isDarkMode = ref(false)

const initTheme = () => {
  const savedTheme = localStorage.getItem('theme')
  if (savedTheme) {
    isDarkMode.value = savedTheme === 'dark'
  } else {
    isDarkMode.value = window.matchMedia('(prefers-color-scheme: dark)').matches
  }
  applyTheme()
}

const toggleTheme = () => {
  isDarkMode.value = !isDarkMode.value
  applyTheme()
}

const applyTheme = () => {
  const theme = isDarkMode.value ? 'dark' : 'light'
  localStorage.setItem('theme', theme)

  if (isDarkMode.value) {
    document.documentElement.classList.add('dark')
  } else {
    document.documentElement.classList.remove('dark')
  }
  
  // Handle highlight.js theme
  const oldStyle = document.getElementById('hljs-style')
  if (oldStyle) {
    oldStyle.remove()
  }
  
  const style = document.createElement('link')
  style.id = 'hljs-style'
  style.rel = 'stylesheet'
  style.href = isDarkMode.value 
    ? 'https://cdn.jsdelivr.net/npm/highlight.js@11.11.1/styles/github-dark.css' 
    : 'https://cdn.jsdelivr.net/npm/highlight.js@11.11.1/styles/github.css'
  document.head.appendChild(style)
}

export function useTheme() {
  return {
    isDarkMode,
    toggleTheme,
    initTheme
  }
}
