import { reactive, ref, computed } from 'vue'
import router from '@/router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getProductList, deleteProduct, updateProductStatus, addProduct, updateProduct, getProductDetail, batchOnSale, batchOffSale } from '@/api/product'
import { getCategoryTree } from '@/api/category'

export const loading = ref(false)
export const tableData = ref([])
export const selectedIds = ref([])
export const categoryTree = ref([])
export const detailDialogVisible = ref(false)
export const currentProduct = ref(null)
export const formDialogVisible = ref(false)
export const isEdit = ref(false)
export const formRef = ref(null)

export const searchForm = reactive({
  keyword: '',
  status: null,
  categoryId: null
})

export const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

export const formData = reactive({
  id: null,
  name: '',
  categoryId: null,
  description: '',
  mainImage: '',
  subImages: '',
  status: 1,
  skuList: [],
  specList: []
})

export const formRules = {
  name: [{ required: true, message: '商品名称不能为空', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }]
}

export const productStats = computed(() => {
  const stats = {
    total: pagination.total,
    onSale: 0,
    offSale: 0,
    totalViews: 0
  }
  tableData.value.forEach(product => {
    if (product.status === 1) stats.onSale++
    else stats.offSale++
    stats.totalViews += product.viewCount || 0
  })
  return stats
})

export const formatDate = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleString()
}

export const getProductImages = (product) => {
  if (product.images) {
    try {
      const images = JSON.parse(product.images)
      return images.length > 0 ? images : [product.mainImage]
    } catch {
      return [product.mainImage]
    }
  }
  return [product.mainImage]
}

export const fetchCategoryTree = async () => {
  try {
    const res = await getCategoryTree()
    categoryTree.value = res || []
  } catch (error) {
    console.error('获取分类树失败:', error)
  }
}

export const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      keyword: searchForm.keyword,
      status: searchForm.status,
      categoryId: searchForm.categoryId ? searchForm.categoryId[searchForm.categoryId.length - 1] : null
    }
    const res = await getProductList(params)
    tableData.value = res.list || res.records || []
    pagination.total = res.total || 0
  } catch (error) {
    console.error('获取商品列表失败:', error)
    ElMessage.error('获取商品列表失败')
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
  searchForm.categoryId = null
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

export const handleAdd = () => {
  isEdit.value = false
  formData.id = null
  formData.name = ''
  formData.categoryId = null
  formData.description = ''
  formData.mainImage = ''
  formData.subImages = ''
  formData.status = 1
  formData.skuList = []
  formData.specList = []
  formDialogVisible.value = true
}

export const handleView = (row) => {
  currentProduct.value = row
  detailDialogVisible.value = true
}

export const handleEdit = async (row) => {
  isEdit.value = true
  try {
    const res = await getProductDetail(row.id)
    formData.id = res.id
    formData.name = res.name
    formData.categoryId = res.categoryId
    formData.description = res.detail || ''
    formData.mainImage = res.mainImage || ''
    formData.subImages = res.subImages || ''
    formData.status = res.status
    formData.skuList = res.skuList ? res.skuList.map(sku => ({
      id: sku.id,
      name: sku.name || '',
      specValues: sku.specValues || '',
      price: sku.price || 0,
      originalPrice: sku.originalPrice || 0,
      stock: sku.stock || 0,
      image: sku.image || '',
      status: sku.status || 1
    })) : []
    formData.specList = res.specList ? res.specList.map(spec => ({
      id: spec.id,
      specName: spec.specName || '',
      specValues: spec.specValues || '',
      sort: spec.sort || 0
    })) : []
    formDialogVisible.value = true
  } catch (error) {
    console.error('获取商品详情失败:', error)
    ElMessage.error('获取商品详情失败')
  }
}

export const handleSubmit = async () => {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
    const categoryId = Array.isArray(formData.categoryId) 
      ? formData.categoryId[formData.categoryId.length - 1] 
      : formData.categoryId
    const data = {
      id: formData.id,
      name: formData.name,
      categoryId: categoryId,
      detail: formData.description,
      mainImage: formData.mainImage,
      subImages: formData.subImages,
      status: formData.status,
      skuList: formData.skuList.map(sku => ({
        id: sku.id,
        name: sku.name || '',
        specValues: sku.specValues || '',
        price: sku.price || 0,
        originalPrice: sku.originalPrice || 0,
        stock: sku.stock || 0,
        image: sku.image || '',
        status: sku.status || 1
      })),
      specList: formData.specList.map(spec => ({
        id: spec.id,
        specName: spec.specName || '',
        specValues: spec.specValues || '',
        sort: spec.sort || 0
      }))
    }
    if (isEdit.value) {
      await updateProduct(data)
      ElMessage.success('修改商品成功')
    } else {
      await addProduct(data)
      ElMessage.success('新增商品成功')
    }
    formDialogVisible.value = false
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('提交失败:', error)
    }
  }
}

export const handleOnSale = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要上架商品"${row.name}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    })
    await updateProductStatus(row.id, 1)
    ElMessage.success('上架成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('上架失败:', error)
    }
  }
}

export const handleOffSale = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要下架商品"${row.name}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await updateProductStatus(row.id, 0)
    ElMessage.success('下架成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('下架失败:', error)
    }
  }
}

export const handleBatchOnSale = async () => {
  try {
    await ElMessageBox.confirm(`确定要批量上架选中的${selectedIds.value.length}个商品吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    })
    await batchOnSale(selectedIds.value)
    ElMessage.success('批量上架成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量上架失败:', error)
    }
  }
}

export const handleBatchOffSale = async () => {
  try {
    await ElMessageBox.confirm(`确定要批量下架选中的${selectedIds.value.length}个商品吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await batchOffSale(selectedIds.value)
    ElMessage.success('批量下架成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量下架失败:', error)
    }
  }
}

export const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除商品"${row.name}"吗？删除后不可恢复！`, '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'error'
    })
    await deleteProduct(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

export const handleExport = async () => {
  try {
    const params = new URLSearchParams()
    if (searchForm.keyword) {
      params.append('keyword', searchForm.keyword)
    }
    if (searchForm.status !== null && searchForm.status !== undefined) {
      params.append('status', searchForm.status)
    }
    if (searchForm.categoryId && searchForm.categoryId.length > 0) {
      params.append('categoryId', searchForm.categoryId[searchForm.categoryId.length - 1])
    }
    
    const token = localStorage.getItem('Admin-Token')
    const response = await fetch(`${import.meta.env.VITE_APP_BASE_API}/admin/product/export?${params.toString()}`, {
      method: 'GET',
      headers: {
        'Authorization': token ? 'Bearer ' + token : ''
      }
    })
    
    if (!response.ok) {
      throw new Error('导出失败')
    }
    
    const blob = await response.blob()
    const contentDisposition = response.headers.get('Content-Disposition')
    let fileName = '商品列表.xlsx'
    if (contentDisposition) {
      const match = contentDisposition.match(/filename="([^"]+)"/)
      if (match && match[1]) {
        fileName = decodeURIComponent(match[1])
      }
    }
    
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = fileName
    document.body.appendChild(a)
    a.click()
    window.URL.revokeObjectURL(url)
    document.body.removeChild(a)
    
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败，请稍后重试')
  }
}

export const addSkuItem = () => {
  formData.skuList.push({
    name: '',
    specValues: '',
    price: 0,
    originalPrice: 0,
    stock: 0,
    image: '',
    status: 1
  })
}

export const removeSkuItem = (index) => {
  formData.skuList.splice(index, 1)
}

export const addSpecItem = () => {
  formData.specList.push({
    specName: '',
    specValues: '',
    sort: 0
  })
}

export const removeSpecItem = (index) => {
  formData.specList.splice(index, 1)
}