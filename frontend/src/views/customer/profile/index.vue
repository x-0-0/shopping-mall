<template>
  <div class="customer-profile">
    <div class="profile-header">
      <div class="user-info">
        <el-image :src="userInfo.avatar || '/api/placeholder/avatar'" class="avatar" fit="cover" />
        <div class="user-detail">
          <p class="user-name">{{ userInfo.nickname || '未登录' }}</p>
          <p class="user-level">会员等级: {{ userInfo.level || '普通会员' }}</p>
          <p class="user-points">积分: {{ userInfo.points || 0 }}</p>
        </div>
      </div>
      <el-button type="primary" @click="handleLogin" v-if="!isLoggedIn">登录/注册</el-button>
      <el-button type="text" @click="goEditProfile" v-else>编辑资料</el-button>
    </div>

    <div class="profile-content">
      <div class="menu-section">
        <div class="menu-title">我的订单</div>
        <div class="menu-grid">
          <div class="menu-item" @click="goOrderList('all')">
            <el-icon :size="24"><ShoppingCart /></el-icon>
            <span>全部订单</span>
            <span class="badge" v-if="orderCounts.all > 0">{{ orderCounts.all }}</span>
          </div>
          <div class="menu-item" @click="goOrderList('pending_payment')">
            <el-icon :size="24"><Clock /></el-icon>
            <span>待付款</span>
            <span class="badge" v-if="orderCounts.pending_payment > 0">{{ orderCounts.pending_payment }}</span>
          </div>
          <div class="menu-item" @click="goOrderList('pending_shipment')">
            <el-icon :size="24"><Van /></el-icon>
            <span>待发货</span>
            <span class="badge" v-if="orderCounts.pending_shipment > 0">{{ orderCounts.pending_shipment }}</span>
          </div>
          <div class="menu-item" @click="goOrderList('pending_receipt')">
            <el-icon :size="24"><Box /></el-icon>
            <span>待收货</span>
            <span class="badge" v-if="orderCounts.pending_receipt > 0">{{ orderCounts.pending_receipt }}</span>
          </div>
          <div class="menu-item" @click="goOrderList('pending_review')">
            <el-icon :size="24"><Message /></el-icon>
            <span>待评价</span>
            <span class="badge" v-if="orderCounts.pending_review > 0">{{ orderCounts.pending_review }}</span>
          </div>
          <div class="menu-item" @click="goOrderList('after_sale')">
            <el-icon :size="24"><HelpFilled /></el-icon>
            <span>售后</span>
            <span class="badge" v-if="orderCounts.after_sale > 0">{{ orderCounts.after_sale }}</span>
          </div>
        </div>
      </div>

      <div class="menu-section">
        <div class="menu-title">资产权益</div>
        <div class="menu-list">
          <div class="menu-row" @click="goCoupons">
            <div class="menu-icon"><Ticket /></div>
            <span>我的优惠券</span>
            <span class="menu-value">{{ couponCount }}张可用</span>
            <el-icon><ArrowRight /></el-icon>
          </div>
          <div class="menu-row" @click="goFavorites">
            <div class="menu-icon"><Star /></div>
            <span>我的收藏</span>
            <span class="menu-value">{{ favoriteCount }}件商品</span>
            <el-icon><ArrowRight /></el-icon>
          </div>
          <div class="menu-row" @click="goHistory">
            <div class="menu-icon"><Document /></div>
            <span>浏览足迹</span>
            <span class="menu-value">{{ historyCount }}件商品</span>
            <el-icon><ArrowRight /></el-icon>
          </div>
        </div>
      </div>

      <div class="menu-section">
        <div class="menu-title">账户管理</div>
        <div class="menu-list">
          <div class="menu-row" @click="goAddresses">
            <div class="menu-icon"><MapLocation /></div>
            <span>收货地址</span>
            <el-icon><ArrowRight /></el-icon>
          </div>
          <div class="menu-row" @click="goMessages">
            <div class="menu-icon"><Bell /></div>
            <span>消息通知</span>
            <span class="badge" v-if="unreadMessageCount > 0">{{ unreadMessageCount }}</span>
            <el-icon><ArrowRight /></el-icon>
          </div>
          <div class="menu-row" @click="goSettings">
            <div class="menu-icon"><Setting /></div>
            <span>设置</span>
            <el-icon><ArrowRight /></el-icon>
          </div>
        </div>
      </div>

      <div class="logout-section" v-if="isLoggedIn">
        <el-button type="danger" plain @click="handleLogout" :loading="logoutLoading">
          <el-icon><SwitchButton /></el-icon>
          <span>退出登录</span>
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import router from '@/router'
import { ElMessageBox, ElMessage } from 'element-plus'
import { ShoppingCart, Clock, Van, Box, Message, HelpFilled, Ticket, Star, Document, MapLocation, Bell, Setting, ArrowRight, SwitchButton } from '@element-plus/icons-vue'
import { useCustomerStore } from '@/store/modules/customer'
import { getUserInfo, getOrderCount, getCouponList, getFavorites } from '@/api/customer'

const customerStore = useCustomerStore()

const userInfo = ref({})
const orderCounts = ref({
  all: 0,
  pending_payment: 0,
  pending_shipment: 0,
  pending_receipt: 0,
  pending_review: 0,
  after_sale: 0
})
const couponCount = ref(0)
const favoriteCount = ref(0)
const historyCount = ref(0)
const unreadMessageCount = ref(3)
const logoutLoading = ref(false)

const isLoggedIn = computed(() => {
  return customerStore.isLoggedIn
})

const goOrderList = (status) => {
  router.push(`/customer/order/list?status=${status}`)
}

const goCoupons = () => {
  router.push('/customer/coupons')
}

const goFavorites = () => {
  router.push('/customer/favorites')
}

const goHistory = () => {
  router.push('/customer/history')
}

const goAddresses = () => {
  router.push('/customer/addresses')
}

const goMessages = () => {
  router.push('/customer/messages')
}

const goSettings = () => {
  router.push('/customer/settings')
}

const goEditProfile = () => {
  router.push('/customer/profile/edit')
}

const handleLogin = () => {
  router.push('/login')
}

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    logoutLoading.value = true
    await customerStore.logout()
    ElMessage.success('退出登录成功')
    router.replace('/login')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('退出登录失败:', error)
    }
  } finally {
    logoutLoading.value = false
  }
}

const handleApiError = (error, message) => {
  if (error.response?.status === 401) {
    return
  }
  console.error(message, error)
}

const fetchUserInfo = async () => {
  if (!isLoggedIn.value) return
  try {
    const res = await getUserInfo()
    userInfo.value = res
  } catch (error) {
    handleApiError(error, '获取用户信息失败:')
  }
}

const fetchOrderCount = async () => {
  if (!isLoggedIn.value) return
  try {
    const res = await getOrderCount()
    orderCounts.value = {
      all: res.total || 0,
      pending_payment: res.pendingPayment || 0,
      pending_shipment: res.pendingDelivery || 0,
      pending_receipt: res.shipped || 0,
      pending_review: 0,
      after_sale: 0
    }
  } catch (error) {
    handleApiError(error, '获取订单数量失败:')
  }
}

const fetchCouponCount = async () => {
  if (!isLoggedIn.value) return
  try {
    const res = await getCouponList()
    const list = res.list || res
    couponCount.value = list.filter(c => !c.used && c.status === 'active').length
  } catch (error) {
    handleApiError(error, '获取优惠券失败:')
  }
}

const fetchFavoriteCount = async () => {
  if (!isLoggedIn.value) return
  try {
    const res = await getFavorites()
    favoriteCount.value = res.total || 0
  } catch (error) {
    handleApiError(error, '获取收藏失败:')
  }
}

const fetchHistoryCount = () => {
  const history = localStorage.getItem('browseHistory')
  if (history) {
    historyCount.value = JSON.parse(history).length
  }
}

onMounted(() => {
  fetchUserInfo()
  fetchOrderCount()
  fetchCouponCount()
  fetchFavoriteCount()
  fetchHistoryCount()
})
</script>

<style scoped lang="scss">
@import './index.css';
</style>
