import { ref, computed, onMounted } from 'vue'
import router from '@/router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { MapLocation, ShoppingCart, Van, Wallet, HelpFilled, Edit } from '@element-plus/icons-vue'
import { getOrderDetail, cancelOrder, confirmReceive } from '@/api/customer'

export const order = ref({})

export const statusMap = {
  pending_payment: '待付款',
  pending_shipment: '待发货',
  pending_receipt: '待收货',
  pending_review: '待评价',
  completed: '已完成',
  cancelled: '已取消',
  after_sale: '售后中'
}

export const statusClassMap = {
  pending_payment: 'pending',
  pending_shipment: 'processing',
  pending_receipt: 'shipping',
  pending_review: 'pending-review',
  completed: 'completed',
  cancelled: 'cancelled',
  after_sale: 'after-sale'
}

export const codeStatusMap = {
  0: 'pending_payment',
  1: 'pending_shipment',
  2: 'pending_receipt',
  3: 'completed',
  4: 'cancelled',
  5: 'after_sale'
}

export const getStatusKey = (status) => {
  return typeof status === 'number' ? codeStatusMap[status] : status
}

export const paymentMap = {
  0: '未支付',
  1: '微信支付',
  2: '支付宝'
}

export const afterSaleStatusMap = {
  pending: '待审核',
  approved: '审核通过',
  rejected: '审核拒绝',
  refunded: '已退款'
}

export const timelineItems = computed(() => {
  return [
    { title: '已下单', time: order.value.createTime || '' },
    { title: '已付款', time: order.value.payTime || '' },
    { title: '已发货', time: order.value.shipTime || '' },
    { title: '已收货', time: order.value.receiptTime || '' }
  ]
})

export const showActions = computed(() => {
  return ['pending_payment', 'pending_receipt', 'pending_review', 'completed'].includes(getStatusKey(order.value.status))
})

export const getStatusText = (status) => {
  const statusKey = getStatusKey(status)
  return statusMap[statusKey] || status
}

export const getStatusClass = (status) => {
  const statusKey = getStatusKey(status)
  return statusClassMap[statusKey] || ''
}

export const getPaymentText = (method) => {
  return paymentMap[method] || method
}

export const getAfterSaleStatusText = (status) => {
  return afterSaleStatusMap[status] || status
}

export const goProductDetail = (id) => {
  router.push(`/customer/product/detail/${id}`)
}

export const goPay = (orderId) => {
  sessionStorage.setItem('orderId', orderId)
  router.push('/customer/order/pay')
}

export const goReview = (orderId) => {
  router.push(`/customer/order/review/${orderId}`)
}

export const handleCancelOrder = async (orderId) => {
  try {
    await ElMessageBox.confirm('确定要取消订单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cancelOrder(orderId)
    ElMessage.success('订单已取消')
    router.push('/customer/order/list')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('取消订单失败')
    }
  }
}

export const handleConfirmReceipt = async (orderId) => {
  try {
    await ElMessageBox.confirm('确定已收到商品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await confirmReceive(orderId)
    ElMessage.success('已确认收货')
    router.push('/customer/order/list')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('确认收货失败')
    }
  }
}

export const handleApplyAfterSale = (orderId) => {
  router.push(`/customer/order/after-sale/${orderId}`)
}

export const fetchOrderDetail = async () => {
  try {
    const res = await getOrderDetail(router.currentRoute.value.params.id)
    order.value = res.data || res
  } catch (error) {
    console.error('获取订单详情失败:', error)
  }
}

export const initOrderDetail = () => {
  fetchOrderDetail()
}