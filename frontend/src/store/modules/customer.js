import { defineStore } from 'pinia'
import { userLoginByPassword, userLoginBySms, userRegister, userLogout, getUserInfo } from '@/api/customer'
import { login as adminLogin, getAdminInfo, logout as adminLogout } from '@/api/admin'
import { getToken, setToken, removeToken } from '@/utils/auth'

export const useCustomerStore = defineStore('customer', {
  state: () => ({
    token: getToken(),
    userInfo: null,
    points: 0,
    level: 0,
    permissions: [],
    roleNames: [],
    menus: []
  }),

  getters: {
    isLoggedIn: (state) => !!state.token,
    nickname: (state) => state.userInfo?.nickname || '',
    phone: (state) => state.userInfo?.phone || '',
    avatar: (state) => state.userInfo?.avatar || '',
    role: (state) => state.userInfo?.role || 'user',
    isAdmin: (state) => {
      const role = state.userInfo?.role
      const adminRoles = ['admin', 'manager', 'goods_admin', 'order_admin', 'finance_admin']
      return adminRoles.includes(role)
    }
  },

  actions: {
    async loginByPassword(data) {
      try {
        let loginData
        const adminAccounts = ['admin', 'manager', 'goods_admin', 'order_admin', 'finance_admin']
        if (adminAccounts.includes(data.account)) {
          loginData = await adminLogin({ username: data.account, password: data.password })
        } else {
          loginData = await userLoginByPassword(data)
        }
        this.token = loginData.token
        setToken(loginData.token)
        await this.getUserInfo()
        return loginData
      } catch (error) {
        return Promise.reject(error)
      }
    },

    async loginBySms(data) {
      try {
        const loginData = await userLoginBySms(data)
        this.token = loginData.token
        setToken(loginData.token)
        await this.getUserInfo()
        return loginData
      } catch (error) {
        return Promise.reject(error)
      }
    },

    async register(data) {
      try {
        await userRegister(data)
        return true
      } catch (error) {
        return Promise.reject(error)
      }
    },

    async getUserInfo() {
      try {
        let userData
        try {
          userData = await getAdminInfo()
          userData.role = userData.roles && userData.roles.length > 0 ? userData.roles[0].code : 'admin'
          this.permissions = userData.permissions || []
          this.roleNames = userData.roles ? userData.roles.map(r => r.name) : []
          this.menus = userData.menus || []
        } catch (adminError) {
          try {
            userData = await getUserInfo()
            userData.role = userData.role || 'user'
            this.permissions = []
            this.roleNames = []
            this.menus = []
          } catch (userError) {
            return Promise.reject(userError)
          }
        }
        this.userInfo = userData
        this.points = userData.points || 0
        this.level = userData.level || 0
        localStorage.setItem('userInfo', JSON.stringify(userData))
        localStorage.setItem('permissions', JSON.stringify(this.permissions))
        localStorage.setItem('menus', JSON.stringify(this.menus))
        return userData
      } catch (error) {
        return Promise.reject(error)
      }
    },

    async logout() {
      try {
        if (this.userInfo?.role === 'admin') {
          await adminLogout()
        } else {
          await userLogout()
        }
      } catch (error) {
        if (error.response?.status === 401) {
          // 401 是正常的，可能用户未登录或 token 已失效
        } else {
          console.error('登出失败:', error)
        }
      } finally {
        this.resetState()
      }
    },

    resetState() {
      this.token = ''
      this.userInfo = null
      this.points = 0
      this.level = 0
      this.permissions = []
      this.roleNames = []
      this.menus = []
      removeToken()
      localStorage.removeItem('userInfo')
      localStorage.removeItem('permissions')
      localStorage.removeItem('menus')
    }
  }
})