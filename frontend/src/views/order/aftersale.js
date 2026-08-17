import { reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAftersaleList, getAftersaleDetail, auditAftersale, confirmRefund, handleAftersale } from '@/api/order'

const loading = ref(false)
const tableData = ref([])
const detailDialogVisible = ref(false)
const auditDialogVisible = ref(false)
const handleDialogVisible = ref(false)
const currentAftersale = ref(null)
const dateRange = ref([])

const searchForm = reactive({
  aftersaleNo: '',
  orderNo: '',
  type: null,
  status: null
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const auditForm = reactive({
  id: null,
  status: 1,
  remark: ''
})

const handleForm = reactive({
  id: null,
  action: null,
  remark: ''
})

const aftersaleStats = reactive({
  pendingAudit: 0,
  pendingReturn: 0,
  pendingRefund: 0,
  completed: 0,
  cancelled: 0,
  total: 0
})

const getTypeText = (type) => {
  const typeMap = {
    1: '退货',
    2: '换货',
    3: '退款'
  }
  return typeMap[type] || '未知'
}

const getTypeTagType = (type) => {
  const typeMap = {
    1: 'danger',
    2: 'warning',
    3: 'info'
  }
  return typeMap[type] || 'info'
}

const getStatusText = (status) => {
  const statusMap = {
    0: '待审核',
    1: '审核通过',
    2: '审核拒绝',
    3: '待退货',
    4: '待退款',
    5: '已完成',
    6: '已取消'
  }
  return statusMap[status] || '未知'
}

const getStatusType = (status) => {
  const typeMap = {
    0: 'warning',
    1: 'success',
    2: 'danger',
    3: 'primary',
    4: 'info',
    5: 'info',
    6: 'danger'
  }
  return typeMap[status] || 'info'
}

const getRefundTypeText = (type) => {
  const typeMap = {
    1: '原路返回',
    2: '余额退款',
    3: '线下退款'
  }
  return typeMap[type] || '未知'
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
    const res = await getAftersaleList(params)
    tableData.value = res.list || res.records || []
    pagination.total = res.total || 0
  } catch (error) {
    console.error('获取售后列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  fetchData()
}

const handleReset = () => {
  searchForm.aftersaleNo = ''
  searchForm.orderNo = ''
  searchForm.type = null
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

const handleView = async (row) => {
  try {
    const res = await getAftersaleDetail(row.id)
    currentAftersale.value = res
    detailDialogVisible.value = true
  } catch (error) {
    console.error('获取售后详情失败:', error)
  }
}

const handleAudit = (row, status) => {
  currentAftersale.value = row
  auditForm.id = row.id
  auditForm.status = status
  auditForm.remark = ''
  auditDialogVisible.value = true
}

const confirmAudit = async () => {
  try {
    await auditAftersale(auditForm.id, auditForm.status)
    ElMessage.success(auditForm.status === 1 ? '审核通过' : '审核拒绝')
    auditDialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error('审核失败:', error)
  }
}

const handleRefund = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要为售后"${row.aftersaleNo}"确认退款吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    })
    await confirmRefund(row.id)
    ElMessage.success('退款成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('退款失败:', error)
    }
  }
}

const handleHandle = (row) => {
  currentAftersale.value = row
  handleForm.id = row.id
  handleForm.action = null
  handleForm.remark = ''
  handleDialogVisible.value = true
}

const confirmHandle = async () => {
  if (!handleForm.action) {
    ElMessage.warning('请选择处理方式')
    return
  }
  try {
    await handleAftersale(handleForm.id, handleForm)
    ElMessage.success('处理成功')
    handleDialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error('处理失败:', error)
  }
}

export const initData = () => {
  fetchData()
}

export {
  loading,
  tableData,
  detailDialogVisible,
  auditDialogVisible,
  handleDialogVisible,
  currentAftersale,
  dateRange,
  searchForm,
  pagination,
  auditForm,
  handleForm,
  aftersaleStats,
  getTypeText,
  getTypeTagType,
  getStatusText,
  getStatusType,
  getRefundTypeText,
  formatDate,
  handleSearch,
  handleReset,
  handleSizeChange,
  handleCurrentChange,
  handleView,
  handleAudit,
  confirmAudit,
  handleRefund,
  handleHandle,
  confirmHandle
}