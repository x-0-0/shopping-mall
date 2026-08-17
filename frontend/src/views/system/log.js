import { reactive, ref } from 'vue'
import { getOperationLogList } from '@/api/system'

export const loading = ref(false)
export const tableData = ref([])
export const detailDialogVisible = ref(false)
export const dateRange = ref([])

export const searchForm = reactive({
  operator: '',
  module: '',
  operationType: ''
})

export const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

export const detailData = reactive({})

export const getModuleText = (module) => {
  const moduleMap = {
    product: '商品管理',
    order: '订单管理',
    user: '用户运营',
    marketing: '营销管理',
    finance: '财务管理',
    system: '系统管理',
    content: '内容管理'
  }
  return moduleMap[module] || module
}

export const getOperationTypeText = (type) => {
  const typeMap = {
    add: '新增',
    update: '编辑',
    delete: '删除',
    query: '查询',
    export: '导出',
    import: '导入',
    login: '登录',
    logout: '退出'
  }
  return typeMap[type] || type
}

export const getOperationTypeTag = (type) => {
  const typeMap = {
    add: 'success',
    update: 'primary',
    delete: 'danger',
    query: 'info',
    export: 'warning',
    import: 'warning',
    login: 'success',
    logout: 'info'
  }
  return typeMap[type] || 'info'
}

export const fetchData = async () => {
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
    const res = await getOperationLogList(params)
    tableData.value = res.list || res.records || []
    pagination.total = res.total || 0
  } catch (error) {
    console.error('获取操作日志失败:', error)
  } finally {
    loading.value = false
  }
}

export const handleSearch = () => {
  pagination.pageNum = 1
  fetchData()
}

export const handleReset = () => {
  searchForm.operator = ''
  searchForm.module = ''
  searchForm.operationType = ''
  dateRange.value = []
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

export const handleDetail = (row) => {
  Object.assign(detailData, row)
  detailDialogVisible.value = true
}

export const initData = () => {
  fetchData()
}