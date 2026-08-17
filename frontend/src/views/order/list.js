import { reactive, ref, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrderList, getOrderDetail, closeOrder, adminConfirmReceive, batchDelivery, deliveryOrder, getOrderStats, exportOrders } from '@/api/order'

const loading = ref(false)
const tableData = ref([])
const detailDialogVisible = ref(false)
const deliveryDialogVisible = ref(false)
const batchDeliveryDialogVisible = ref(false)
const currentOrder = ref(null)
const dateRange = ref([])
const selectedIds = ref([])

const searchForm = reactive({
  orderNo: '',
  status: null,
  payType: null,
  receiverName: ''
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10
})


const deliveryForm = reactive({
  orderId: null,
  deliveryCompany: '',
  deliveryNo: ''
})

const batchDeliveryForm = reactive({
  deliveryCompany: '',
  deliveryNo: ''
})

const orderStats = reactive({
  pendingPayment: 0,
  pendingDelivery: 0,
  shipped: 0,
  completed: 0,
  cancelled: 0,
  total: 0
})

const fetchStats = async () => {
  try {
    const res = await getOrderStats()
    Object.assign(orderStats, res)
  } catch (error) {
    console.error('获取订单统计失败:', error)
    orderStats.pendingPayment = tableData.value.filter(o => o.status === 0).length
    orderStats.pendingDelivery = tableData.value.filter(o => o.status === 1).length
    orderStats.shipped = tableData.value.filter(o => o.status === 2).length
    orderStats.completed = tableData.value.filter(o => o.status === 3).length
    orderStats.cancelled = tableData.value.filter(o => o.status === 4).length
    orderStats.total = tableData.value.length
  }
}

const pendingDeliveryIds = computed(() => {
  return selectedIds.value.filter(id => {
    const order = tableData.value.find(o => o.id === id)
    return order && order.status === 1
  })
})

const getStatusText = (status) => {
  const statusMap = {
    0: '待付款',
    1: '待发货',
    2: '已发货',
    3: '已完成',
    4: '已取消'
  }
  return statusMap[status] || '未知'
}

const getStatusType = (status) => {
  const typeMap = {
    0: 'warning',
    1: 'primary',
    2: 'success',
    3: 'info',
    4: 'danger'
  }
  return typeMap[status] || 'info'
}

const getPayTypeText = (type) => {
  const typeMap = {
    1: '微信支付',
    2: '支付宝',
    3: '余额支付'
  }
  return typeMap[type] || '未支付'
}

const getPayTypeTagType = (type) => {
  const typeMap = {
    1: 'success',
    2: 'info',
    3: 'warning'
  }
  return typeMap[type] || 'info'
}

const formatPhone = (phone) => {
  if (!phone || phone.length < 11) return phone
  return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

const formatDate = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleString()
}

const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      ...searchForm
    }
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    const res = await getOrderList(params)
    tableData.value = res.list || res.records || []
    pagination.total = res.total || 0
    await fetchStats()
  } catch (error) {
    console.error('获取订单列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  fetchData()
}

const handleReset = () => {
  searchForm.orderNo = ''
  searchForm.status = null
  searchForm.payType = null
  searchForm.receiverName = ''
  dateRange.value = []
  pagination.pageNum = 1
  fetchData()
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  fetchData()
}

const handleCurrentChange = (page) => {
  pagination.pageNum = page
  fetchData()
}

const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
}

const handleView = async (row) => {
  try {
    const res = await getOrderDetail(row.id)
    currentOrder.value = res
    detailDialogVisible.value = true
  } catch (error) {
    console.error('获取订单详情失败:', error)
  }
}

const handleDelivery = (row) => {
  currentOrder.value = row
  deliveryForm.orderId = row.id
  deliveryForm.deliveryCompany = ''
  deliveryForm.deliveryNo = ''
  deliveryDialogVisible.value = true
}

const confirmDelivery = async () => {
  if (!deliveryForm.deliveryCompany || !deliveryForm.deliveryNo) {
    ElMessage.warning('请填写物流公司和物流单号')
    return
  }
  try {
    await deliveryOrder(deliveryForm)
    ElMessage.success('发货成功')
    deliveryDialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error('发货失败:', error)
  }
}

const handleBatchDelivery = () => {
  batchDeliveryForm.deliveryCompany = ''
  batchDeliveryForm.deliveryNo = ''
  batchDeliveryDialogVisible.value = true
}

const confirmBatchDelivery = async () => {
  if (!batchDeliveryForm.deliveryCompany || !batchDeliveryForm.deliveryNo) {
    ElMessage.warning('请填写物流公司和物流单号')
    return
  }
  try {
    const deliveryList = pendingDeliveryIds.value.map(orderId => ({
      orderId,
      deliveryCompany: batchDeliveryForm.deliveryCompany,
      deliveryNo: batchDeliveryForm.deliveryNo
    }))
    await batchDelivery(deliveryList)
    ElMessage.success(`成功为${pendingDeliveryIds.value.length}个订单发货`)
    batchDeliveryDialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error('批量发货失败:', error)
  }
}

const handleClose = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要取消订单"${row.orderNo}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await closeOrder(row.id)
    ElMessage.success('订单已取消')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消订单失败:', error)
    }
  }
}

const handleComplete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要确认订单"${row.orderNo}"已完成吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    })
    await adminConfirmReceive(row.id)
    ElMessage.success('订单已确认完成')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('确认订单失败:', error)
    }
  }
}

const handleExport = async () => {
  try {
    const params = { ...searchForm }
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    
    const response = await exportOrders(params)
    
    const blob = new Blob([response], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    
    const timestamp = new Date().toISOString().replace(/[-:.]/g, '')
    link.download = `orders_${timestamp}.xlsx`
    
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('订单导出成功')
  } catch (error) {
    console.error('导出订单失败:', error)
    ElMessage.error('导出订单失败')
  }
}

export const initData = () => {
  fetchData()
}

export {
  loading,
  tableData,
  detailDialogVisible,
  deliveryDialogVisible,
  batchDeliveryDialogVisible,
  currentOrder,
  dateRange,
  selectedIds,
  searchForm,
  pagination,
  deliveryForm,
  batchDeliveryForm,
  orderStats,
  pendingDeliveryIds,
  getStatusText,
  getStatusType,
  getPayTypeText,
  getPayTypeTagType,
  formatPhone,
  formatDate,
  handleSearch,
  handleReset,
  handleSizeChange,
  handleCurrentChange,
  handleSelectionChange,
  handleView,
  handleDelivery,
  confirmDelivery,
  handleBatchDelivery,
  confirmBatchDelivery,
  handleClose,
  handleComplete,
  handleExport
}