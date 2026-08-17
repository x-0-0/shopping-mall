import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getPaymentList, getPaymentDetail, exportPayment } from '@/api/finance'

const loading = ref(false)
const tableData = ref([])
const detailDialogVisible = ref(false)
const dateRange = ref([])
const totalAmount = ref(0)
const totalCount = ref(0)

const searchForm = reactive({
  orderNo: '',
  payType: null,
  payStatus: null
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const detailData = reactive({})

const formatAmount = (amount) => {
  if (!amount) return '¥0.00'
  return '¥' + amount.toFixed(2)
}

const getPaymentChannelText = (payType) => {
  const channelMap = {
    1: '微信支付',
    2: '支付宝'
  }
  return channelMap[payType] || '未知'
}

const getStatusText = (payStatus) => {
  const statusMap = {
    0: '待支付',
    1: '支付中',
    2: '支付成功',
    3: '支付失败',
    4: '已关闭',
    5: '已退款'
  }
  return statusMap[payStatus] || '未知'
}

const getStatusType = (payStatus) => {
  const typeMap = {
    0: 'warning',
    1: 'info',
    2: 'success',
    3: 'danger',
    4: 'info',
    5: 'info'
  }
  return typeMap[payStatus] || 'info'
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
      params.startTime = dateRange.value[0]
      params.endTime = dateRange.value[1]
    }
    const res = await getPaymentList(params)
    tableData.value = res.list || res.records || []
    pagination.total = res.total || 0
    totalAmount.value = res.totalAmount || 0
    totalCount.value = res.totalCount || 0
  } catch (error) {
    console.error('获取支付流水失败:', error)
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
  searchForm.paymentChannel = ''
  searchForm.status = null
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

const handleDetail = async (row) => {
  try {
    const res = await getPaymentDetail(row.id)
    Object.assign(detailData, res)
    detailDialogVisible.value = true
  } catch (error) {
    console.error('获取支付详情失败:', error)
  }
}

const handleExport = async () => {
  try {
    const params = {
      ...searchForm
    }
    if (dateRange.value && dateRange.value.length === 2) {
      params.startTime = dateRange.value[0]
      params.endTime = dateRange.value[1]
    }
    const res = await exportPayment(params)
    const blob = new Blob([res], { type: 'application/vnd.ms-excel' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `支付流水_${new Date().toISOString().slice(0, 10)}.xlsx`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
  }
}

export const initData = () => {
  fetchData()
}

export {
  loading,
  tableData,
  detailDialogVisible,
  dateRange,
  totalAmount,
  totalCount,
  searchForm,
  pagination,
  detailData,
  formatAmount,
  getPaymentChannelText,
  getStatusText,
  getStatusType,
  handleSearch,
  handleReset,
  handleSizeChange,
  handleCurrentChange,
  handleDetail,
  handleExport
}