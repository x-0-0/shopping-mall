import { ref, onMounted } from 'vue'
import router from '@/router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ShoppingCart } from '@element-plus/icons-vue'
import { getOrderList, cancelOrder, confirmReceive } from '@/api/customer'

export const activeTab = ref('all')
export const orderList = ref([])
export const currentPage = ref(1)
export const pageSize = ref(10)
export const total = ref(0)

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

export const statusCodeMap = {
  pending_payment: 0,
  pending_shipment: 1,
  pending_receipt: 2,
  completed: 3,
  cancelled: 4,
  after_sale: 5
}

export const codeStatusMap = {
  0: 'pending_payment',
  1: 'pending_shipment',
  2: 'pending_receipt',
  3: 'completed',
  4: 'cancelled',
  5: 'after_sale'
}

export const getStatusText = (status) => {
  const statusKey = typeof status === 'number' ? codeStatusMap[status] : status
  return statusMap[statusKey] || status
}

export const getStatusClass = (status) => {
  const statusKey = typeof status === 'number' ? codeStatusMap[status] : status
  return statusClassMap[statusKey] || ''
}

export const getStatusCode = (statusStr) => {
  return statusCodeMap[statusStr]
}

export const getStatusKey = (status) => {
  return typeof status === 'number' ? codeStatusMap[status] : status
}

export const handleTabChange = () => {
  currentPage.value = 1
  fetchOrderList()
}

export const handleSizeChange = () => {
  currentPage.value = 1
  fetchOrderList()
}

export const handleCurrentChange = () => {
  fetchOrderList()
}

export const fetchOrderList = async () => {
  try {
    const params = {
      pageNum: currentPage.value,
      pageSize: pageSize.value
    }
    if (activeTab.value !== 'all') {
      params.status = getStatusCode(activeTab.value)
    }
    const res = await getOrderList(params)
    orderList.value = res.data?.list || res.data?.records || res.list || res.records || []
    total.value = res.data?.total || res.total || 0
  } catch (error) {
    console.error('获取订单列表失败:', error)
  }
}

export const goProductDetail = (id) => {
  router.push(`/customer/product/detail/${id}`)
}

export const goOrderDetail = (id) => {
  router.push(`/customer/order/detail/${id}`)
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
    fetchOrderList()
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
    fetchOrderList()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('确认收货失败')
    }
  }
}

export const handleApplyAfterSale = (orderId) => {
  router.push(`/customer/order/after-sale/${orderId}`)
}

export const goHome = () => {
  router.push('/customer')
}

export const initOrderList = () => {
  const status = router.currentRoute.value.query.status
  if (status) {
    activeTab.value = status
  }
  fetchOrderList()
}