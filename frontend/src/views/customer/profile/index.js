import { ref, computed, onMounted } from 'vue'
import router from '@/router'
import { ElMessageBox, ElMessage } from 'element-plus'
import { useCustomerStore } from '@/store/modules/customer'
import { ShoppingCart, Clock, Van, Box, Message, HelpFilled, Ticket, Star, Document, MapLocation, Bell, Setting, ArrowRight, SwitchButton } from '@element-plus/icons-vue'
import { getUserInfo, getOrderCount, getCouponList, getFavorites, getCartList } from '@/api/customer'
const customerStore = useCustomerStore()

export const userInfo = ref({})
export const orderCounts = ref({
  all: 0,
  pending_payment: 0,
  pending_shipment: 0,
  pending_receipt: 0,
  pending_review: 0,
  after_sale: 0
})
export const couponCount = ref(0)
export const favoriteCount = ref(0)
export const historyCount = ref(0)
export const unreadMessageCount = ref(3)
export const logoutLoading = ref(false)

export const isLoggedIn = computed(() => {
  return customerStore.isLoggedIn
})

export const goOrderList = (status) => {
  router.push(`/customer/order/list?status=${status}`)
}

export const goCoupons = () => {
  router.push('/customer/coupons')
}

export const goFavorites = () => {
  router.push('/customer/favorites')
}

export const goHistory = () => {
  router.push('/customer/history')
}

export const goAddresses = () => {
  router.push('/customer/addresses')
}

export const goMessages = () => {
  router.push('/customer/messages')
}

export const goSettings = () => {
  router.push('/customer/settings')
}

export const goEditProfile = () => {
  router.push('/customer/profile/edit')
}

export const handleLogin = () => {
  router.push('/login')
}

export const handleLogout = async () => {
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

export const fetchUserInfo = async () => {
  if (!isLoggedIn.value) return
  try {
    const res = await getUserInfo()
    userInfo.value = res
  } catch (error) {
    console.error('获取用户信息失败:', error)
  }
}

export const fetchOrderCount = async () => {
  if (!isLoggedIn.value) return
  try {
    const res = await getOrderCount()
    orderCounts.value = res
  } catch (error) {
    console.error('获取订单数量失败:', error)
  }
}

export const fetchCouponCount = async () => {
  if (!isLoggedIn.value) return
  try {
    const res = await getCouponList()
    const list = res.list || res
    couponCount.value = list.filter(c => !c.used && c.status === 'active').length
  } catch (error) {
    console.error('获取优惠券失败:', error)
  }
}

export const fetchFavoriteCount = async () => {
  if (!isLoggedIn.value) return
  try {
    const res = await getFavorites()
    favoriteCount.value = res.total || 0
  } catch (error) {
    console.error('获取收藏失败:', error)
  }
}

export const fetchHistoryCount = async () => {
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