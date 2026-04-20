import axios from 'axios'
import router from '@/router'

// 开发环境走 webpack 代理（/api → http://localhost:8091），生产环境使用相对路径
const baseURL = '/api'

const service = axios.create({
  baseURL: baseURL,
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json;charset=UTF-8'
  },
  withCredentials: true
})

// Spring Boot 3.x 请求拦截器
service.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token') || sessionStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = 'Bearer ' + token
    }
    
    // 确保请求头正确设置
    if (!config.headers['Accept']) {
      config.headers['Accept'] = 'application/json'
    }
    
    var method = config.method || ''
    console.log('[Request]', method.toUpperCase(), config.url, config.data || config.params)
    return config
  },
  error => {
    console.error('[Request Error]', error)
    return Promise.reject(error)
  }
)

// Spring Boot 3.x 响应拦截器
service.interceptors.response.use(
  response => {
    console.log('[Response]', response.status, response.config.url, response.data)
    
    const res = response.data
    
    // Spring Boot 3.x 统一响应格式处理
    if (res.code !== undefined && res.code !== 200 && res.code !== 0) {
      console.warn('[Response Warning]', res.message || 'Unknown error')
      
      // 处理常见错误码
      if (res.code === 401) {
        localStorage.removeItem('token')
        sessionStorage.removeItem('token')
        router.push('/login')
      }
      
      return Promise.reject(new Error(res.msg || 'Error'))
    }
    
    return res
  },
  error => {
    console.error('[Response Error]', error)
    
    if (error.response) {
      var status = error.response.status
      var data = error.response.data || {}
      var message = data.message || error.message
      
      switch (status) {
        case 400:
          console.error('Bad Request:', message)
          break
        case 401:
          console.error('Unauthorized:', message)
          localStorage.removeItem('token')
          sessionStorage.removeItem('token')
          router.push('/login')
          break
        case 403:
          console.error('Forbidden:', message)
          break
        case 404:
          console.error('Not Found:', message)
          break
        case 500:
          console.error('Internal Server Error:', message)
          break
        case 502:
          console.error('Bad Gateway:', message)
          break
        case 503:
          console.error('Service Unavailable:', message)
          break
        default:
          console.error('Error:', message)
      }
    } else if (error.request) {
      console.error('Network Error:', error.message)
    } else {
      console.error('Error:', error.message)
    }
    
    return Promise.reject(error)
  }
)

export default service