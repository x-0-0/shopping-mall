import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Ticket } from '@element-plus/icons-vue'
import { getCouponList, getMyCoupons, receiveCoupon } from '@/api/customer'

export const activeTab = ref('available')
export const availableCoupons = ref([])
export const ownedCoupons = ref([])

export const isExpired = (coupon) => {
  return new Date(coupon.endTime) < new Date()
}

export const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

export const handleReceive = async (coupon) => {
  try {
    await receiveCoupon(coupon.id)
    ElMessage.success('领取成功')
    fetchAvailableCoupons()
    fetchOwnedCoupons()
  } catch (error) {
    ElMessage.error('领取失败')
  }
}

export const fetchAvailableCoupons = async () => {
  try {
    const res = await getCouponList()
    availableCoupons.value = res.data?.list || res.data || res
  } catch (error) {
    console.error('获取可领取优惠券失败:', error)
  }
}

export const fetchOwnedCoupons = async () => {
  try {
    const res = await getMyCoupons()
    ownedCoupons.value = res.data || res
  } catch (error) {
    console.error('获取已领取优惠券失败:', error)
  }
}

onMounted(() => {
  fetchAvailableCoupons()
  fetchOwnedCoupons()
})