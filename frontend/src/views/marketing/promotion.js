import { reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPromotionList, addPromotion, updatePromotion, deletePromotion } from '@/api/marketing'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)

const searchForm = reactive({
  name: '',
  status: null
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const form = reactive({
  id: null,
  name: '',
  type: 1,
  rules: [{ min: 0, reduce: 0 }],
  startTime: '',
  endTime: '',
  sort: 0,
  status: '1'
})

const getStatusText = (status) => {
  const statusMap = {
    1: '启用',
    0: '禁用'
  }
  return statusMap[status] || '未知'
}

const getStatusType = (status) => {
  const typeMap = {
    1: 'success',
    0: 'info'
  }
  return typeMap[status] || 'info'
}

const getTypeText = (type) => {
  const typeMap = {
    1: '满减',
    2: '满折'
  }
  return typeMap[type] || '未知'
}

const handleTypeChange = () => {
  if (form.type === 1) {
    form.rules = form.rules.map(r => ({ min: r.min || 0, reduce: r.reduce || r.discount || 0 }))
  } else {
    form.rules = form.rules.map(r => ({ min: r.min || 0, discount: r.discount || r.reduce || 0 }))
  }
}

const addRule = () => {
  if (form.type === 1) {
    form.rules.push({ min: 0, reduce: 0 })
  } else {
    form.rules.push({ min: 0, discount: 0 })
  }
}

const removeRule = (index) => {
  if (form.rules.length > 1) {
    form.rules.splice(index, 1)
  } else {
    ElMessage.warning('至少保留一条规则')
  }
}

const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      ...searchForm
    }
    const res = await getPromotionList(params)
    tableData.value = res.list || res.records || []
    pagination.total = res.total || 0
  } catch (error) {
    console.error('获取满减活动列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  fetchData()
}

const handleReset = () => {
  searchForm.name = ''
  searchForm.status = null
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

const handleAdd = () => {
  isEdit.value = false
  form.id = null
  form.name = ''
  form.type = 1
  form.rules = [{ min: 0, reduce: 0 }]
  form.startTime = ''
  form.endTime = ''
  form.sort = 0
  form.status = '1'
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  form.id = row.id
  form.name = row.name
  form.type = row.type || 1
  form.rules = row.ruleJson ? JSON.parse(row.ruleJson) : [{ min: 0, reduce: 0 }]
  form.startTime = row.startTime || ''
  form.endTime = row.endTime || ''
  form.sort = row.sort || 0
  form.status = row.status === 1 ? '1' : '0'
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除满减活动"${row.name}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deletePromotion(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

const handleToggleStatus = async (row, status) => {
  try {
    await updatePromotion({
      ...row,
      status
    })
    ElMessage.success(status === 1 ? '活动已启动' : '活动已关闭')
    fetchData()
  } catch (error) {
    console.error('修改状态失败:', error)
    fetchData()
  }
}

const confirmSubmit = async () => {
  if (!form.name) {
    ElMessage.warning('请输入活动名称')
    return
  }
  const validRule = form.rules.some(r => {
    if (form.type === 1) {
      return r.min > 0 && r.reduce > 0
    } else {
      return r.min > 0 && r.discount > 0
    }
  })
  if (!validRule) {
    ElMessage.warning('请填写有效的活动规则')
    return
  }
  if (!form.startTime) {
    ElMessage.warning('请输入开始时间')
    return
  }
  if (!form.endTime) {
    ElMessage.warning('请输入结束时间')
    return
  }
  try {
    const submitData = {
      id: form.id,
      name: form.name,
      type: form.type,
      ruleJson: JSON.stringify(form.rules),
      startTime: form.startTime,
      endTime: form.endTime,
      sort: form.sort,
      status: parseInt(form.status)
    }
    if (isEdit.value) {
      await updatePromotion(submitData)
      ElMessage.success('编辑成功')
    } else {
      await addPromotion(submitData)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error('提交失败:', error)
  }
}

export const initData = () => {
  fetchData()
}

export {
  loading,
  tableData,
  dialogVisible,
  isEdit,
  searchForm,
  pagination,
  form,
  getStatusText,
  getStatusType,
  getTypeText,
  addRule,
  removeRule,
  handleTypeChange,
  handleSearch,
  handleReset,
  handleSizeChange,
  handleCurrentChange,
  handleAdd,
  handleEdit,
  handleDelete,
  handleToggleStatus,
  confirmSubmit
}