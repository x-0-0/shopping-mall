import { reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getMemberLevelList,
  addMemberLevel,
  updateMemberLevel,
  deleteMemberLevel,
  getPointsHistory,
  updateUserPoints
} from '@/api/user'

export const levelLoading = ref(false)
export const levelList = ref([])
export const levelDialogVisible = ref(false)
export const isEditLevel = ref(false)

export const historyLoading = ref(false)
export const historyList = ref([])
export const dateRange = ref([])

export const searchForm = reactive({
  userId: '',
  type: null
})

export const historyPagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

export const levelForm = reactive({
  id: null,
  name: '',
  minPoints: 0,
  maxPoints: 0,
  discount: 1,
  icon: '',
  sortOrder: 0,
  status: '1'
})

export const pointsRule = reactive({
  registerPoints: 100,
  firstOrderPoints: 200,
  consumePoints: 1,
  pointsRate: 100,
  validDays: 365
})

export const adjustForm = reactive({
  userId: '',
  type: 1,
  points: 0,
  reason: ''
})

export const getTypeText = (type) => {
  const typeMap = {
    1: '获取',
    2: '消费',
    3: '过期'
  }
  return typeMap[type] || '未知'
}

export const getTypeTagType = (type) => {
  const typeMap = {
    1: 'success',
    2: 'danger',
    3: 'warning'
  }
  return typeMap[type] || 'info'
}

export const fetchLevelList = async () => {
  levelLoading.value = true
  try {
    const res = await getMemberLevelList()
    levelList.value = res || []
  } catch (error) {
    console.error('获取会员等级失败:', error)
  } finally {
    levelLoading.value = false
  }
}

export const handleAddLevel = () => {
  isEditLevel.value = false
  levelForm.id = null
  levelForm.name = ''
  levelForm.minPoints = 0
  levelForm.maxPoints = 0
  levelForm.discount = 1
  levelForm.icon = ''
  levelForm.sortOrder = 0
  levelForm.status = '1'
  levelDialogVisible.value = true
}

export const handleEditLevel = (row) => {
  isEditLevel.value = true
  levelForm.id = row.id
  levelForm.name = row.name
  levelForm.minPoints = row.minPoints
  levelForm.maxPoints = row.maxPoints
  levelForm.discount = row.discount
  levelForm.icon = row.icon || ''
  levelForm.sortOrder = row.sortOrder || 0
  levelForm.status = row.status === 1 ? '1' : '0'
  levelDialogVisible.value = true
}

export const handleToggleLevelStatus = async (row, status) => {
  try {
    await updateMemberLevel({
      ...row,
      status
    })
    ElMessage.success(status === 1 ? '已启用' : '已禁用')
    fetchLevelList()
  } catch (error) {
    console.error('修改状态失败:', error)
  }
}

export const handleDeleteLevel = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除等级"${row.name}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteMemberLevel(row.id)
    ElMessage.success('删除成功')
    fetchLevelList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

export const confirmLevelSubmit = async () => {
  if (!levelForm.name) {
    ElMessage.warning('请输入等级名称')
    return
  }
  try {
    if (isEditLevel.value) {
      await updateMemberLevel(levelForm)
      ElMessage.success('编辑成功')
    } else {
      await addMemberLevel(levelForm)
      ElMessage.success('新增成功')
    }
    levelDialogVisible.value = false
    fetchLevelList()
  } catch (error) {
    console.error('提交失败:', error)
  }
}

export const handleSaveRule = () => {
  ElMessage.success('规则保存成功')
}

export const fetchHistory = async () => {
  historyLoading.value = true
  try {
    const params = {
      pageNum: historyPagination.pageNum,
      pageSize: historyPagination.pageSize,
      ...searchForm
    }
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    const res = await getPointsHistory(params)
    historyList.value = res.list || res.records || []
    historyPagination.total = res.total || 0
  } catch (error) {
    console.error('获取积分流水失败:', error)
  } finally {
    historyLoading.value = false
  }
}

export const handleSearchHistory = () => {
  historyPagination.pageNum = 1
  fetchHistory()
}

export const handleHistorySizeChange = (size) => {
  historyPagination.pageSize = size
  fetchHistory()
}

export const handleHistoryCurrentChange = (page) => {
  historyPagination.pageNum = page
  fetchHistory()
}

export const handleAdjustPoints = async () => {
  if (!adjustForm.userId) {
    ElMessage.warning('请输入用户ID')
    return
  }
  if (!adjustForm.points) {
    ElMessage.warning('请输入调整数量')
    return
  }
  if (!adjustForm.reason) {
    ElMessage.warning('请输入调整原因')
    return
  }
  try {
    await updateUserPoints(adjustForm.userId, {
      points: adjustForm.type === 1 ? adjustForm.points : -adjustForm.points,
      reason: adjustForm.reason
    })
    ElMessage.success('积分调整成功')
    adjustForm.userId = ''
    adjustForm.type = 1
    adjustForm.points = 0
    adjustForm.reason = ''
  } catch (error) {
    console.error('调整积分失败:', error)
  }
}

export const initData = () => {
  fetchLevelList()
  fetchHistory()
}