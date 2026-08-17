import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getUserList,
  getUserDetail,
  updateUser,
  updateUserStatus,
  updateUserPoints,
  updateUserGrowth,
  batchEnableUsers,
  batchDisableUsers,
  getUserStats,
  exportUsers
} from '@/api/user'

export const loading = ref(false)
export const tableData = ref([])
export const selectedIds = ref([])
export const detailVisible = ref(false)
export const userDetail = ref({})
export const userStats = ref({})
export const adjustPoints = ref(0)
export const adjustGrowth = ref(0)
export const activeTab = ref('info')
export const editForm = reactive({
  avatar: '',
  nickname: '',
  gender: null,
  birthday: '',
  email: '',
  phone: ''
})

export const searchForm = reactive({
  keyword: '',
  status: null,
  gender: null,
  memberLevelId: null,
  minPoints: null,
  maxPoints: null
})

export const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

export const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      keyword: searchForm.keyword,
      status: searchForm.status,
      gender: searchForm.gender,
      memberLevelId: searchForm.memberLevelId,
      minPoints: searchForm.minPoints,
      maxPoints: searchForm.maxPoints
    }
    const res = await getUserList(params)
    tableData.value = res.list || res.records || []
    pagination.total = res.total || 0
  } catch (error) {
    console.error('获取用户列表失败:', error)
    ElMessage.error('获取用户列表失败')
  } finally {
    loading.value = false
  }
}

export const fetchStats = async () => {
  try {
    const res = await getUserStats()
    userStats.value = res || {}
  } catch (error) {
    console.error('获取用户统计失败:', error)
  }
}

export const handleSearch = () => {
  pagination.pageNum = 1
  fetchData()
}

export const handleReset = () => {
  searchForm.keyword = ''
  searchForm.status = null
  searchForm.gender = null
  searchForm.memberLevelId = null
  searchForm.minPoints = null
  searchForm.maxPoints = null
  pagination.pageNum = 1
  fetchData()
}

export const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
}

export const handleView = async (row) => {
  try {
    const res = await getUserDetail(row.id)
    userDetail.value = res || {}
    adjustPoints.value = res.points || 0
    adjustGrowth.value = res.growth || 0
    activeTab.value = 'info'
    editForm.avatar = res.avatar || ''
    editForm.nickname = res.nickname || ''
    editForm.gender = res.gender || 0
    editForm.birthday = res.birthday || ''
    editForm.email = res.email || ''
    editForm.phone = res.phone || ''
    detailVisible.value = true
  } catch (error) {
    console.error('获取用户详情失败:', error)
    ElMessage.error('获取用户详情失败')
  }
}

export const handleEnable = async (id) => {
  try {
    await ElMessageBox.confirm('确定要启用该用户吗?', '提示', {
      type: 'warning'
    })
    await updateUserStatus(id, 1)
    ElMessage.success('启用成功')
    fetchData()
    fetchStats()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('启用用户失败:', error)
      ElMessage.error('启用用户失败')
    }
  }
}

export const handleDisable = async (id) => {
  try {
    await ElMessageBox.confirm('确定要禁用该用户吗?', '提示', {
      type: 'warning'
    })
    await updateUserStatus(id, 0)
    ElMessage.success('禁用成功')
    fetchData()
    fetchStats()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('禁用用户失败:', error)
      ElMessage.error('禁用用户失败')
    }
  }
}

export const handleBatchEnable = async () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请选择要启用的用户')
    return
  }
  try {
    await ElMessageBox.confirm(`确定要启用选中的 ${selectedIds.value.length} 个用户吗?`, '提示', {
      type: 'warning'
    })
    await batchEnableUsers(selectedIds.value)
    ElMessage.success('批量启用成功')
    selectedIds.value = []
    fetchData()
    fetchStats()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量启用失败:', error)
      ElMessage.error('批量启用失败')
    }
  }
}

export const handleBatchDisable = async () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请选择要禁用的用户')
    return
  }
  try {
    await ElMessageBox.confirm(`确定要禁用选中的 ${selectedIds.value.length} 个用户吗?`, '提示', {
      type: 'warning'
    })
    await batchDisableUsers(selectedIds.value)
    ElMessage.success('批量禁用成功')
    selectedIds.value = []
    fetchData()
    fetchStats()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量禁用失败:', error)
      ElMessage.error('批量禁用失败')
    }
  }
}

export const handleUpdateUser = async () => {
  try {
    await ElMessageBox.confirm('确定要保存修改吗?', '提示', {
      type: 'warning'
    })
    await updateUser({ id: userDetail.value.id, ...editForm })
    ElMessage.success('修改成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('修改用户信息失败:', error)
      ElMessage.error('修改失败')
    }
  }
}

export const handleAdjustPoints = async () => {
  try {
    await updateUserPoints(userDetail.value.id, { points: adjustPoints.value })
    ElMessage.success('积分调整成功')
    userDetail.value.points = adjustPoints.value
  } catch (error) {
    console.error('积分调整失败:', error)
    ElMessage.error('积分调整失败')
  }
}

export const handleAdjustGrowth = async () => {
  try {
    await updateUserGrowth(userDetail.value.id, adjustGrowth.value)
    ElMessage.success('成长值调整成功')
    userDetail.value.growth = adjustGrowth.value
  } catch (error) {
    console.error('成长值调整失败:', error)
    ElMessage.error('成长值调整失败')
  }
}

export const handleExport = async () => {
  try {
    const params = {
      keyword: searchForm.keyword,
      status: searchForm.status,
      gender: searchForm.gender,
      memberLevelId: searchForm.memberLevelId,
      minPoints: searchForm.minPoints,
      maxPoints: searchForm.maxPoints
    }
    const res = await exportUsers(params)
    const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `users_${new Date().toLocaleString('zh-CN').replace(/[/:]/g, '-')}.xlsx`
    document.body.appendChild(a)
    a.click()
    document.body.removeChild(a)
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出用户失败:', error)
    ElMessage.error('导出失败')
  }
}

export const handleViewOrders = (userId) => {
  ElMessage.info('跳转到订单管理页面查看该用户的订单')
}

export const handleSizeChange = () => {
  fetchData()
}

export const handleCurrentChange = () => {
  fetchData()
}

export const formatDate = (dateStr) => {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

export const formatGender = (gender) => {
  if (gender === 1) return '男'
  if (gender === 2) return '女'
  return '未知'
}

export const initData = () => {
  fetchData()
  fetchStats()
}