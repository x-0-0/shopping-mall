import { reactive, ref, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getStockList, updateStock, getStockStats } from '@/api/product'

export const loading = ref(false)
export const tableData = ref([])
export const stockDialogVisible = ref(false)
export const historyDialogVisible = ref(false)
export const historyLoading = ref(false)
export const isEditStock = ref(false)
export const currentStock = ref(null)
export const stockFormRef = ref(null)
export const historyData = ref([])

export const searchForm = reactive({
  keyword: '',
  stockStatus: null
})

export const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

export const historyPagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  skuId: null
})

export const stockForm = reactive({
  skuId: null,
  quantity: 1
})

export const stockRules = {
  quantity: [{ required: true, message: '请输入调整数量', trigger: 'blur' }]
}

export const stats = computed(() => {
  const result = { totalStock: 0, normal: 0, warning: 0, outOfStock: 0 }
  tableData.value.forEach(item => {
    result.totalStock += item.stock || 0
    if (item.stock === 0) result.outOfStock++
    else if (item.stock < 10) result.warning++
    else result.normal++
  })
  return result
})

export const formatDate = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleString()
}

export const getStockClass = (row) => {
  if (row.stock === 0) return 'stock-danger'
  if (row.stock < 10) return 'stock-warning'
  return ''
}

export const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      keyword: searchForm.keyword,
      stockStatus: searchForm.stockStatus
    }
    const res = await getStockList(params)
    tableData.value = res.list || res || []
    pagination.total = res.total || 0
  } catch (error) {
    console.error('获取库存列表失败:', error)
    ElMessage.error('获取库存列表失败')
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
  searchForm.stockStatus = null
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

export const handleUpdateStock = (row = null) => {
  isEditStock.value = !!row
  currentStock.value = row
  stockForm.skuId = row?.id || null
  stockForm.quantity = 1
  stockDialogVisible.value = true
}

export const handleSubmitStock = async () => {
  if (!stockFormRef.value) return
  try {
    await stockFormRef.value.validate()
    await updateStock(stockForm)
    ElMessage.success('库存调整成功')
    stockDialogVisible.value = false
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('库存调整失败:', error)
      ElMessage.error('库存调整失败')
    }
  }
}

export const handleViewHistory = (row = null) => {
  ElMessage.info('库存流水功能开发中')
}

export const initData = () => {
  fetchData()
}