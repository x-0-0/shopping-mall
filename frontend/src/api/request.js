import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useCustomerStore } from '@/store/modules/customer'
import router from '@/router'

const service = axios.create({
  baseURL: import.meta.env.VITE_APP_BASE_API,
  timeout: 15000
})

const noAuthPaths = [
  '/user/login/password',
  '/user/login/sms',
  '/user/register',
  '/user/sms-code',
  '/product/list',
  '/product/category/tree',
  '/product/',
  '/product/sku/',
  '/seckill/activities',
  '/seckill/skus',
  '/coupon/list',
  '/content/banner/list',
  '/admin/login',
  '/admin/captcha',
  '/captcha'
]

const noLogoutPaths = [
  '/admin/info',
  '/user/info'
]

service.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('Admin-Token')
    if (token) {
      const isNoAuth = noAuthPaths.some(path => config.url.startsWith(path))
      if (!isNoAuth) {
        config.headers['Authorization'] = 'Bearer ' + token
      }
    }
    return config
  },
  (error) => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

service.interceptors.response.use(
  (response) => {
    if (response.config.responseType === 'blob') {
      return response.data
    }
    const res = response.data
    if (res.code !== 200) {
      ElMessage({
        message: res.message || '请求失败',
        type: 'error',
        duration: 3000
      })
      return Promise.reject(new Error(res.message || '请求失败'))
    } else {
      return res.data
    }
  },
  (error) => {
    let message = '网络错误'
    let showError = true
    
    if (error.response) {
      const config = error.response.config
      const isNoAuth = noAuthPaths.some(path => config.url.startsWith(path))
      const isNoLogout = noLogoutPaths.some(path => config.url.startsWith(path))
      
      switch (error.response.status) {
        case 400:
          message = error.response.data?.message || '请求参数错误'
          break
        case 401:
          if (isNoAuth || isNoLogout) {
            showError = false
          } else {
            message = error.response.data?.message || '未授权，请重新登录'
            const customerStore = useCustomerStore()
            customerStore.resetState()
          }
          break
        case 403:
          message = error.response.data?.message || '拒绝访问'
          break
        case 404:
          message = error.response.data?.message || '请求资源不存在'
          break
        case 500:
          message = error.response.data?.message || '服务器内部错误'
          break
        default:
          message = error.response.data?.message || '请求失败'
      }
    } else if (error.message) {
      message = error.message
    }
    
    if (showError) {
      console.error('响应错误:', error)
      ElMessage({
        message: message,
        type: 'error',
        duration: 3000
      })
    }
    
    return Promise.reject(error)
  }
)

export default service
