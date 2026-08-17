import { reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRefundList, getRefundDetail, approveRefund, rejectRefund } from '@/api/finance'

const loading = ref(false)
const tableData = ref([])
const detailDialogVisible = ref(false)
const remarkDialogVisible = ref(false)
const dateRange = ref([])
const totalAmount = ref(0)
const totalCount = ref(0)
const currentRefundId = ref(null)

const searchForm = reactive({
  orderNo: '',
  refundNo: '',
  refundStatus: null
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const detailData = reactive({})

const remarkForm = reactive({
  remark: ''
})

const formatAmount = (amount) => {
  if (!amount) return '¥0.00'
  return '¥' + amount.toFixed(2)
}

const getStatusText = (refundStatus) => {
  const statusMap = {
    0: '待审核',
    1: '审核通过',
    2: '退款中',
    3: '已退款',
    4: '退款失败',
    5: '审核拒绝'
  }
  return statusMap[refundStatus] || '未知'
}

const getStatusType = (refundStatus) => {
  const typeMap = {
    0: 'warning',
    1: 'primary',
    2: 'info',
    3: 'success',
    4: 'danger',
    5: 'danger'
  }
  return typeMap[refundStatus] || 'info'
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
    const res = await getRefundList(params)
    tableData.value = res.list || res.records || []
    pagination.total = res.total || 0
    totalAmount.value = res.totalAmount || 0
    totalCount.value = res.totalCount || 0
  } catch (error) {
    console.error('获取退款记录失败:', error)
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
  searchForm.refundNo = ''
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
    const res = await getRefundDetail(row.id)
    Object.assign(detailData, res)
    detailDialogVisible.value = true
  } catch (error) {
    console.error('获取退款详情失败:', error)
  }
}

const handleApprove = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要审核通过退款申请吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await approveRefund(row.id)
    ElMessage.success('审核通过')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('审核失败')
      console.error('审核失败:', error)
    }
  }
}

const handleReject = (row) => {
  currentRefundId.value = row.id
  remarkForm.remark = ''
  remarkDialogVisible.value = true
}

const confirmReject = async () => {
  if (!remarkForm.remark) {
    ElMessage.warning('请输入拒绝原因')
    return
  }
  try {
    await ElMessageBox.confirm(`确定要拒绝退款申请吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await rejectRefund(currentRefundId.value, { remark: remarkForm.remark })
    ElMessage.success('已拒绝')
    remarkDialogVisible.value = false
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('拒绝失败')
      console.error('拒绝失败:', error)
    }
  }
}

export const initData = () => {
  fetchData()
}

export {
  loading,
  tableData,
  detailDialogVisible,
  remarkDialogVisible,
  dateRange,
  totalAmount,
  totalCount,
  currentRefundId,
  searchForm,
  pagination,
  detailData,
  remarkForm,
  formatAmount,
  getStatusText,
  getStatusType,
  handleSearch,
  handleReset,
  handleSizeChange,
  handleCurrentChange,
  handleDetail,
  handleApprove,
  handleReject,
  confirmReject
}