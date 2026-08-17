import { reactive, ref, computed, markRaw } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { PriceTag, User, Setting, TrendCharts } from '@element-plus/icons-vue'
import { getTagList, addTag, updateTag, deleteTag, getUserList } from '@/api/user'

export const loading = ref(false)
export const tableData = ref([])
export const dialogVisible = ref(false)
export const isEdit = ref(false)

export const userDialogVisible = ref(false)
export const userLoading = ref(false)
export const tagUsers = ref([])
export const currentTagId = ref(null)

export const searchForm = reactive({
  name: '',
  type: null
})

export const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

export const userPagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

export const form = reactive({
  id: null,
  name: '',
  type: 2,
  color: '#409eff',
  description: '',
  status: '1'
})

export const tagStats = computed(() => [
  {
    name: '标签总数',
    value: tableData.value.length,
    color: '#667eea',
    icon: markRaw(PriceTag)
  },
  {
    name: '系统标签',
    value: tableData.value.filter(t => t.type === 1).length,
    color: '#f093fb',
    icon: markRaw(Setting)
  },
  {
    name: '自定义标签',
    value: tableData.value.filter(t => t.type === 2).length,
    color: '#11998e',
    icon: markRaw(PriceTag)
  },
  {
    name: '活跃标签',
    value: tableData.value.filter(t => t.status === 1).length,
    color: '#4facfe',
    icon: markRaw(TrendCharts)
  }
])

export const hotTags = computed(() => {
  return [...tableData.value]
    .filter(t => t.userCount > 0)
    .sort((a, b) => b.userCount - a.userCount)
    .slice(0, 20)
})

export const maxUserCount = computed(() => {
  const counts = tableData.value.map(t => t.userCount)
  return counts.length > 0 ? Math.max(...counts) : 1
})

export const getTypeText = (type) => {
  const typeMap = {
    1: '系统标签',
    2: '自定义标签'
  }
  return typeMap[type] || '未知'
}

export const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      ...searchForm
    }
    const res = await getTagList(params)
    tableData.value = res.list || res.records || []
    pagination.total = res.total || 0
  } catch (error) {
    console.error('获取标签列表失败:', error)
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
  form.type = 2
  form.color = '#409eff'
  form.description = ''
  form.status = '1'
  dialogVisible.value = true
}

export const handleEdit = (row) => {
  isEdit.value = true
  form.id = row.id
  form.name = row.name
  form.type = row.type
  form.color = row.color || '#409eff'
  form.description = row.description || ''
  form.status = row.status === 1 ? '1' : '0'
  dialogVisible.value = true
}

export const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除标签"${row.name}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteTag(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

export const handleToggleStatus = async (row) => {
  try {
    await updateTag({
      ...row,
      status: row.status === 1 ? 0 : 1
    })
    ElMessage.success(row.status === 1 ? '已禁用' : '已启用')
    fetchData()
  } catch (error) {
    console.error('修改状态失败:', error)
    fetchData()
  }
}

export const confirmSubmit = async () => {
  if (!form.name) {
    ElMessage.warning('请输入标签名称')
    return
  }
  try {
    if (isEdit.value) {
      await updateTag(form)
      ElMessage.success('编辑成功')
    } else {
      await addTag(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error('提交失败:', error)
  }
}

export const handleViewUsers = (row) => {
  currentTagId.value = row.id
  userPagination.pageNum = 1
  fetchTagUsers()
  userDialogVisible.value = true
}

export const fetchTagUsers = async () => {
  userLoading.value = true
  try {
    const res = await getUserList({
      pageNum: userPagination.pageNum,
      pageSize: userPagination.pageSize,
      tagId: currentTagId.value
    })
    tagUsers.value = res.list || res.records || []
    userPagination.total = res.total || 0
  } catch (error) {
    console.error('获取标签用户失败:', error)
  } finally {
    userLoading.value = false
  }
}

export const handleUserSizeChange = (size) => {
  userPagination.pageSize = size
  fetchTagUsers()
}

export const handleUserCurrentChange = (page) => {
  userPagination.pageNum = page
  fetchTagUsers()
}

export const initData = () => {
  fetchData()
}