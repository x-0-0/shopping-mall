import { reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCouponList, addCoupon, updateCoupon, deleteCoupon, getCouponStats } from '@/api/marketing'

export const loading = ref(false)
export const tableData = ref([])
export const dialogVisible = ref(false)
export const statsDialogVisible = ref(false)
export const isEdit = ref(false)
export const couponStats = ref(null)

export const searchForm = reactive({
  name: '',
  type: null,
  status: null
})

export const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

export const form = reactive({
  id: null,
  name: '',
  type: 1,
  amount: 0,
  discount: 0.9,
  minPoint: 0,
  publishCount: 100,
  perLimit: 1,
  useType: 1,
  startTime: '',
  endTime: '',
  status: '1'
})

export const getTypeText = (type) => {
  const typeMap = {
    1: '满减券',
    2: '折扣券',
    3: '无门槛券'
  }
  return typeMap[type] || '未知'
}

export const getTypeTagType = (type) => {
  const typeMap = {
    1: 'danger',
    2: 'warning',
    3: 'success'
  }
  return typeMap[type] || 'info'
}

export const getStatusText = (status) => {
  const statusMap = {
    1: '启用',
    0: '禁用',
    '-1': '已过期'
  }
  return statusMap[status] || '未知'
}

export const getStatusType = (status) => {
  const typeMap = {
    1: 'success',
    0: 'info',
    '-1': 'danger'
  }
  return typeMap[status] || 'info'
}

export const handleTypeChange = () => {
  if (form.type === 2) {
    form.amount = 0
  } else {
    form.discount = 0.9
  }
}

export const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      ...searchForm
    }
    const res = await getCouponList(params)
    tableData.value = res.list || res.records || []
    pagination.total = res.total || 0
  } catch (error) {
    console.error('获取优惠券列表失败:', error)
  } finally {
    loading.value = false
  }
}

export const handleSearch = () => {
  pagination.pageNum = 1
  fetchData()
}

export const handleReset = () => {
  searchForm.name = ''
  searchForm.type = null
  searchForm.status = null
  pagination.pageNum = 1
  fetchData()
}

export const handleSizeChange = (size) => {
  pagination.pageSize = size
  fetchData()
}

export const handleCurrentChange = (page) => {
  pagination.pageNum = page
  fetchData()
}

export const handleAdd = () => {
  isEdit.value = false
  form.id = null
  form.name = ''
  form.type = 1
  form.amount = 0
  form.discount = 0.9
  form.minPoint = 0
  form.publishCount = 100
  form.perLimit = 1
  form.useType = 1
  form.startTime = ''
  form.endTime = ''
  form.status = '1'
  dialogVisible.value = true
}

export const handleEdit = (row) => {
  isEdit.value = true
  form.id = row.id
  form.name = row.name
  form.type = row.type
  form.amount = row.amount || 0
  form.discount = row.discount || 0.9
  form.minPoint = row.minPoint || 0
  form.publishCount = row.publishCount || 100
  form.perLimit = row.perLimit || 1
  form.useType = row.useType || 1
  form.startTime = row.startTime || ''
  form.endTime = row.endTime || ''
  form.status = row.status === 1 ? '1' : '0'
  dialogVisible.value = true
}

export const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除优惠券"${row.name}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteCoupon(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

export const handleToggleStatus = async (row, status) => {
  try {
    await updateCoupon({
      ...row,
      status
    })
    ElMessage.success(status === 1 ? '已启用' : '已禁用')
    fetchData()
  } catch (error) {
    console.error('修改状态失败:', error)
    fetchData()
  }
}

export const confirmSubmit = async () => {
  if (!form.name) {
    ElMessage.warning('请输入优惠券名称')
    return
  }
  if (form.type !== 2 && !form.amount) {
    ElMessage.warning('请输入优惠金额')
    return
  }
  if (form.type === 2 && (!form.discount || form.discount >= 1)) {
    ElMessage.warning('请输入有效的折扣率')
    return
  }
  if (form.type !== 3 && !form.minPoint) {
    ElMessage.warning('请输入最低消费')
    return
  }
  if (!form.publishCount || form.publishCount <= 0) {
    ElMessage.warning('请输入有效的发行数量')
    return
  }
  if (!form.startTime) {
    ElMessage.warning('请选择开始时间')
    return
  }
  if (!form.endTime) {
    ElMessage.warning('请选择结束时间')
    return
  }
  try {
    if (isEdit.value) {
      await updateCoupon(form)
      ElMessage.success('编辑成功')
    } else {
      await addCoupon(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error('提交失败:', error)
  }
}

export const handleViewStats = async (row) => {
  try {
    const res = await getCouponStats(row.id)
    couponStats.value = res
    statsDialogVisible.value = true
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

export const initData = () => {
  fetchData()
}