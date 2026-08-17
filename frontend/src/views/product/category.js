import { reactive, ref, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCategoryTree, addCategory, updateCategory, deleteCategory, updateCategoryStatus } from '@/api/category'

export const searchForm = reactive({
  keyword: '',
  status: null
})

export const categoryTree = ref([])
export const dialogVisible = ref(false)
export const isEdit = ref(false)
export const isAddChild = ref(false)
export const formRef = ref(null)
export const parentCategory = ref(null)

export const formData = reactive({
  id: null,
  name: '',
  parentId: null,
  sortOrder: 0,
  status: 1,
  description: ''
})

export const formRules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }],
  sortOrder: [{ required: true, message: '请输入排序', trigger: 'blur' }]
}

export const stats = computed(() => {
  const result = { total: 0, enabled: 0, disabled: 0, maxLevel: 0 }
  
  const count = (nodes, level = 1) => {
    nodes.forEach(node => {
      result.total++
      if (node.status === 1) result.enabled++
      else result.disabled++
      result.maxLevel = Math.max(result.maxLevel, level)
      if (node.children && node.children.length > 0) {
        count(node.children, level + 1)
      }
    })
  }
  
  count(categoryTree.value)
  return result
})

export const fetchData = async () => {
  try {
    const params = {}
    if (searchForm.keyword) {
      params.keyword = searchForm.keyword
    }
    if (searchForm.status !== null && searchForm.status !== undefined) {
      params.status = searchForm.status
    }
    const res = await getCategoryTree(params)
    categoryTree.value = res || []
  } catch (error) {
    console.error('获取分类树失败:', error)
    ElMessage.error('获取分类树失败')
  }
}

export const handleSearch = () => {
  fetchData()
}

export const handleReset = () => {
  searchForm.keyword = ''
  searchForm.status = null
  fetchData()
}

export const handleNodeClick = (data) => {
}

export const handleContextMenu = (event, data) => {
  event.preventDefault()
}

export const handleAdd = () => {
  isEdit.value = false
  isAddChild.value = false
  parentCategory.value = null
  formData.id = null
  formData.name = ''
  formData.parentId = null
  formData.sortOrder = 0
  formData.status = 1
  formData.description = ''
  dialogVisible.value = true
}

export const handleAddChild = (data) => {
  isEdit.value = false
  isAddChild.value = true
  parentCategory.value = data
  formData.id = null
  formData.name = ''
  formData.parentId = data.id
  formData.sortOrder = 0
  formData.status = 1
  formData.description = ''
  dialogVisible.value = true
}

export const handleEdit = (data) => {
  isEdit.value = true
  isAddChild.value = false
  parentCategory.value = null
  formData.id = data.id
  formData.name = data.name
  formData.parentId = data.parentId
  formData.sortOrder = data.sortOrder || 0
  formData.status = data.status
  formData.description = data.description || ''
  dialogVisible.value = true
}

export const handleToggleStatus = async (data) => {
  try {
    const action = data.status === 1 ? '禁用' : '启用'
    await ElMessageBox.confirm(`确定要${action}分类"${data.name}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await updateCategoryStatus(data.id, data.status === 1 ? 0 : 1)
    ElMessage.success(`${action}成功`)
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(`${action}失败:`, error)
    }
  }
}

export const handleDelete = async (data) => {
  try {
    const hasChildren = data.children && data.children.length > 0
    if (hasChildren) {
      ElMessage.warning('请先删除子分类')
      return
    }
    await ElMessageBox.confirm(`确定要删除分类"${data.name}"吗？删除后不可恢复！`, '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'error'
    })
    await deleteCategory(data.id)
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
    if (isEdit.value) {
      await updateCategory(formData)
      ElMessage.success('编辑成功')
    } else {
      await addCategory(formData)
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