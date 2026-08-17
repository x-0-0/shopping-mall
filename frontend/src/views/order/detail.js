import { ref } from 'vue'
import router from '@/router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrderDetail, closeOrder, adminConfirmReceive } from '@/api/order'

export const loading = ref(false)
export const order = ref(null)

export const getStatusText = (status) => {
  const map = {
    0: '待付款',
    1: '待发货',
    2: '已发货',
    3: '已完成',
    4: '已取消',
    5: '退款中',
    6: '已退款'
  }
  return map[status] || '未知'
}

export const getStatusType = (status) => {
  const map = {
    0: 'warning',
    1: 'primary',
    2: 'info',
    3: 'success',
    4: 'danger',
    5: 'warning',
    6: 'info'
  }
  return map[status] || 'info'
}

export const formatDate = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleString()
}

export const fetchData = async (orderId) => {
  loading.value = true
  try {
    const res = await getOrderDetail(orderId)
    order.value = res
  } catch (error) {
    console.error('获取订单详情失败:', error)
    ElMessage.error('获取订单详情失败')
  } finally {
    loading.value = false
  }
}

export const handlePay = () => {
  ElMessage.success('支付功能开发中')
}

export const handleCancel = async () => {
  try {
    await ElMessageBox.confirm('确定要取消订单吗？', '提示', {
      type: 'warning'
    })
    await closeOrder(order.value.id)
    ElMessage.success('订单已取消')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消订单失败:', error)
      ElMessage.error('取消订单失败')
    }
  }
}

export const handleConfirmReceive = async () => {
  try {
    await ElMessageBox.confirm('确定已收到商品吗？', '提示', {
      type: 'warning'
    })
    await adminConfirmReceive(order.value.id)
    ElMessage.success('确认收货成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('确认收货失败:', error)
      ElMessage.error('确认收货失败')
    }
  }
}

export const handleBuyAgain = () => {
  router.push('/product/list')
}

export const initData = (orderId) => {
  fetchData(orderId)
}