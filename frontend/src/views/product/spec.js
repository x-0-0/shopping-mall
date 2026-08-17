import { reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getSpecList, addSpec, updateSpec, deleteSpec } from '@/api/product'

export const loading = ref(false)
export const tableData = ref([])
export const dialogVisible = ref(false)
export const isEdit = ref(false)
export const formRef = ref(null)

export const searchForm = reactive({
  keyword: ''
})

export const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

export const formData = reactive({
  id: null,
  spuId: null,
  specName: '',
  specValue: '',
  sort: 0
})

export const formRules = {
  specName: [{ required: true, message: '请输入规格名称', trigger: 'blur' }],
  specValue: [{ required: true, message: '请输入规格值', trigger: 'blur' }]
}

export const formatDate = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleString()
}

export const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      keyword: searchForm.keyword
    }
    const res = await getSpecList(params)
    tableData.value = res.list || res || []
    pagination.total = res.total || 0
  } catch (error) {
    console.error('获取规格列表失败:', error)
    ElMessage.error('获取规格列表失败')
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
  formData.id = null
  formData.spuId = null
  formData.specName = ''
  formData.specValue = ''
  formData.sort = 0
  dialogVisible.value = true
}

export const handleEdit = (row) => {
  isEdit.value = true
  formData.id = row.id
  formData.spuId = row.spuId
  formData.specName = row.specName
  formData.specValue = row.specValue
  formData.sort = row.sort || 0
  dialogVisible.value = true
}

export const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除规格"${row.specName}"吗？删除后不可恢复！`, '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'error'
    })
    await deleteSpec(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

export const handleSubmit = async () => {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
    const data = {
      id: formData.id,
      spuId: formData.spuId,
      specName: formData.specName,
      specValue: formData.specValue,
      sort: formData.sort
    }
    if (isEdit.value) {
      await updateSpec(data)
      ElMessage.success('编辑成功')
    } else {
      await addSpec(data)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('提交失败:', error)
    }
  }
}

export const initData = () => {
  fetchData()
}