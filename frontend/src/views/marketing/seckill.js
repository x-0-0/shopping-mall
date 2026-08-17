import { reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getSeckillList, addSeckill, updateSeckill, deleteSeckill, updateSeckillStatus, getSeckillSkus, addSeckillSku, deleteSeckillSku } from '@/api/marketing'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const productDialogVisible = ref(false)
const addProductDialogVisible = ref(false)
const isEdit = ref(false)
const currentSeckillId = ref(null)

const productLoading = ref(false)
const productList = ref([])
const productSearch = ref('')
const allProducts = ref([])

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
  preheatTime: '',
  startTime: '',
  endTime: '',
  perLimit: 1,
  description: '',
  status: '0'
})

const productForm = reactive({
  skuId: null,
  seckillPrice: 0,
  stock: 1,
  sortOrder: 0
})

const getStatusText = (status) => {
  const statusMap = {
    0: '待开始',
    1: '进行中',
    2: '已结束',
    3: '已关闭'
  }
  return statusMap[status] || '未知'
}

const getStatusType = (status) => {
  const typeMap = {
    0: 'info',
    1: 'success',
    2: 'warning',
    3: 'danger'
  }
  return typeMap[status] || 'info'
}

const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      ...searchForm
    }
    const res = await getSeckillList(params)
    tableData.value = res.list || res.records || []
    pagination.total = res.total || 0
  } catch (error) {
    console.error('获取秒杀活动列表失败:', error)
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
  form.preheatTime = ''
  form.startTime = ''
  form.endTime = ''
  form.perLimit = 1
  form.description = ''
  form.status = '0'
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  form.id = row.id
  form.name = row.name
  form.preheatTime = row.preheatTime || ''
  form.startTime = row.startTime || ''
  form.endTime = row.endTime || ''
  form.perLimit = row.perLimit || 1
  form.description = row.description || ''
  form.status = row.status === 1 ? '1' : '0'
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除秒杀活动"${row.name}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteSeckill(row.id)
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
    await updateSeckillStatus(row.id, status)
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
  if (!form.startTime) {
    ElMessage.warning('请输入开始时间')
    return
  }
  if (!form.endTime) {
    ElMessage.warning('请输入结束时间')
    return
  }
  try {
    if (isEdit.value) {
      await updateSeckill(form)
      ElMessage.success('编辑成功')
    } else {
      await addSeckill(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error('提交失败:', error)
  }
}

const handleViewProducts = (row) => {
  currentSeckillId.value = row.id
  fetchProductList()
  productDialogVisible.value = true
}

const fetchProductList = async () => {
  productLoading.value = true
  try {
    const res = await getSeckillSkus(currentSeckillId.value)
    productList.value = res || []
    allProducts.value = [
      { id: 1, spuId: 1, skuName: 'iPhone 15 Pro Max', skuSpec: '256GB 原色钛金属', originalPrice: 11999 },
      { id: 2, spuId: 2, skuName: 'MacBook Pro', skuSpec: '14寸 M3 Pro', originalPrice: 14999 },
      { id: 3, spuId: 3, skuName: 'AirPods Pro', skuSpec: '第二代', originalPrice: 1899 }
    ]
  } catch (error) {
    console.error('获取商品列表失败:', error)
    productList.value = []
  } finally {
    productLoading.value = false
  }
}

const handleAddProduct = () => {
  productForm.skuId = null
  productForm.seckillPrice = 0
  productForm.stock = 1
  productForm.sortOrder = 0
  addProductDialogVisible.value = true
}

const handleEditProduct = (row) => {
  productForm.skuId = row.id
  productForm.seckillPrice = row.seckillPrice
  productForm.stock = row.stock
  productForm.sortOrder = row.sortOrder
  addProductDialogVisible.value = true
}

const handleDeleteProduct = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除商品"${row.skuName}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteSeckillSku(row.id)
    ElMessage.success('删除成功')
    fetchProductList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

const confirmAddProduct = async () => {
  if (!productForm.skuId) {
    ElMessage.warning('请选择商品')
    return
  }
  if (!productForm.seckillPrice) {
    ElMessage.warning('请输入秒杀价格')
    return
  }
  try {
    await addSeckillSku({
      activityId: currentSeckillId.value,
      skuId: productForm.skuId,
      seckillPrice: productForm.seckillPrice,
      stock: productForm.stock,
      sort: productForm.sortOrder
    })
    ElMessage.success('添加成功')
    addProductDialogVisible.value = false
    fetchProductList()
  } catch (error) {
    console.error('添加商品失败:', error)
  }
}

export const initData = () => {
  fetchData()
}

export {
  loading,
  tableData,
  dialogVisible,
  productDialogVisible,
  addProductDialogVisible,
  isEdit,
  currentSeckillId,
  productLoading,
  productList,
  productSearch,
  allProducts,
  searchForm,
  pagination,
  form,
  productForm,
  getStatusText,
  getStatusType,
  handleSearch,
  handleReset,
  handleSizeChange,
  handleCurrentChange,
  handleAdd,
  handleEdit,
  handleDelete,
  handleToggleStatus,
  confirmSubmit,
  handleViewProducts,
  fetchProductList,
  handleAddProduct,
  handleEditProduct,
  handleDeleteProduct,
  confirmAddProduct
}