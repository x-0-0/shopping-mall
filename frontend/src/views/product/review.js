import { reactive, ref, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getReviewList, reviewAudit, deleteReview, replyReview, getReviewStats } from '@/api/product'

export const loading = ref(false)
export const tableData = ref([])
export const selectedIds = ref([])
export const replyDialogVisible = ref(false)
export const currentReview = ref(null)
export const replyFormRef = ref(null)

export const searchForm = reactive({
  keyword: '',
  status: null,
  score: null
})

export const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

export const replyForm = reactive({
  content: ''
})

export const replyRules = {
  content: [{ required: true, message: '请输入回复内容', trigger: 'blur' }]
}

export const stats = computed(() => {
  const result = { total: 0, pending: 0, approved: 0, averageScore: 0 }
  let totalScore = 0
  tableData.value.forEach(review => {
    result.total++
    if (review.status === 0) result.pending++
    else if (review.status === 1) result.approved++
    totalScore += review.score || 0
  })
  result.averageScore = result.total > 0 ? (totalScore / result.total).toFixed(1) : '0.0'
  return result
})

export const formatDate = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleString()
}

export const getStatusType = (status) => {
  const map = { 0: 'warning', 1: 'success', 2: 'danger' }
  return map[status] || 'info'
}

export const getStatusText = (status) => {
  const map = { 0: '待审核', 1: '已通过', 2: '已拒绝' }
  return map[status] || '未知'
}

export const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      keyword: searchForm.keyword,
      status: searchForm.status,
      score: searchForm.score
    }
    const res = await getReviewList(params)
    tableData.value = res.list || res.records || []
    pagination.total = res.total || 0
  } catch (error) {
    console.error('获取评价列表失败:', error)
    ElMessage.error('获取评价列表失败')
  } finally {
    loading.value = false
  }
}

export const handleSearch = () => {
  pagination.pageNum = 1
  fetchData()
}

export const handleReset = () => {
  searchForm.keyword = ''
  searchForm.status = null
  searchForm.score = null
  pagination.pageNum = 1
  fetchData()
}

export const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
}

export const handleSizeChange = (size) => {
  pagination.pageSize = size
  fetchData()
}

export const handleCurrentChange = (page) => {
  pagination.pageNum = page
  fetchData()
}

export const handleApprove = async (row) => {
  try {
    await ElMessageBox.confirm('确定要审核通过这条评价吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    })
    await reviewAudit(row.id, 1)
    ElMessage.success('审核通过')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('审核失败:', error)
    }
  }
}

export const handleReject = async (row) => {
  try {
    await ElMessageBox.confirm('确定要拒绝这条评价吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await reviewAudit(row.id, 2)
    ElMessage.success('已拒绝')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('拒绝失败:', error)
    }
  }
}

export const handleBatchApprove = async () => {
  try {
    await ElMessageBox.confirm(`确定要审核通过选中的${selectedIds.value.length}条评价吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    })
    for (const id of selectedIds.value) {
      await reviewAudit(id, 1)
    }
    ElMessage.success('批量审核通过成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量审核失败:', error)
    }
  }
}

export const handleBatchReject = async () => {
  try {
    await ElMessageBox.confirm(`确定要拒绝选中的${selectedIds.value.length}条评价吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    for (const id of selectedIds.value) {
      await reviewAudit(id, 2)
    }
    ElMessage.success('批量拒绝成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量拒绝失败:', error)
    }
  }
}

export const handleReply = (row) => {
  currentReview.value = row
  replyForm.content = row.reply || ''
  replyDialogVisible.value = true
}

export const handleSubmitReply = async () => {
  if (!replyFormRef.value) return
  try {
    await replyFormRef.value.validate()
    await replyReview(currentReview.value.id, replyForm.content)
    ElMessage.success('回复成功')
    replyDialogVisible.value = false
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('回复失败:', error)
      ElMessage.error('回复失败')
    }
  }
}

export const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这条评价吗？删除后不可恢复！', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'error'
    })
    await deleteReview(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

export const initData = () => {
  fetchData()
}