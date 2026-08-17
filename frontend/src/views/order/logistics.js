import { reactive, ref, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getLogisticsList, addLogistics, updateLogistics, deleteLogistics, batchDeleteLogistics, getLogisticsTrack } from '@/api/order'

export const loading = ref(false)
export const tableData = ref([])
export const dialogVisible = ref(false)
export const isEdit = ref(false)
export const selectedIds = ref([])

export const searchForm = reactive({
  name: '',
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
  code: '',
  logo: '',
  apiUrl: '',
  sortOrder: 0,
  status: '1'
})

export const trackForm = reactive({
  company: '',
  trackingNo: ''
})

export const trackData = ref([])

export const logisticsOptions = computed(() => {
  return tableData.value.map(item => ({
    id: item.id,
    name: item.name,
    code: item.code
  }))
})

export const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      ...searchForm
    }
    const res = await getLogisticsList(params)
    tableData.value = res.list || res.records || []
    pagination.total = res.total || 0
  } catch (error) {
    console.error('获取物流公司列表失败:', error)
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
  form.code = ''
  form.logo = ''
  form.apiUrl = ''
  form.sortOrder = 0
  form.status = '1'
  dialogVisible.value = true
}

export const handleEdit = (row) => {
  isEdit.value = true
  form.id = row.id
  form.name = row.name
  form.code = row.code
  form.logo = row.logo || ''
  form.apiUrl = row.apiUrl || ''
  form.sortOrder = row.sortOrder || 0
  form.status = row.status === 1 ? '1' : '0'
  dialogVisible.value = true
}

export const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除物流公司"${row.name}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteLogistics(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

export const handleBatchDelete = async () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请选择要删除的物流公司')
    return
  }
  try {
    await ElMessageBox.confirm(`确定要删除选中的${selectedIds.value.length}个物流公司吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await batchDeleteLogistics(selectedIds.value)
    ElMessage.success('批量删除成功')
    selectedIds.value = []
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量删除失败:', error)
    }
  }
}

export const handleSelectionChange = (val) => {
  selectedIds.value = val.map(item => item.id)
}

export const handleToggleStatus = async (row) => {
  try {
    await updateLogistics({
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
    ElMessage.warning('请输入物流公司名称')
    return
  }
  if (!form.code) {
    ElMessage.warning('请输入物流编码')
    return
  }
  try {
    if (isEdit.value) {
      await updateLogistics(form)
      ElMessage.success('编辑成功')
    } else {
      await addLogistics(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error('提交失败:', error)
  }
}

export const handleQueryTrack = async () => {
  if (!trackForm.company) {
    ElMessage.warning('请选择物流公司')
    return
  }
  if (!trackForm.trackingNo) {
    ElMessage.warning('请输入物流单号')
    return
  }
  try {
    const res = await getLogisticsTrack(trackForm.company, trackForm.trackingNo)
    trackData.value = res.tracks || []
  } catch (error) {
    console.error('查询轨迹失败:', error)
    trackData.value = []
  }
}

export const initData = () => {
  fetchData()
}