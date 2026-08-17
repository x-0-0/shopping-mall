import { reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getDictList, addDict, updateDict, deleteDict } from '@/api/content'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)

const searchForm = reactive({
  type: '',
  name: ''
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const form = reactive({
  id: null,
  type: '',
  name: '',
  code: '',
  value: '',
  sortOrder: 0,
  status: '1',
  description: ''
})

const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      ...searchForm
    }
    const res = await getDictList(params)
    tableData.value = res.list || res.records || []
    pagination.total = res.total || 0
  } catch (error) {
    console.error('获取字典列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  fetchData()
}

const handleReset = () => {
  searchForm.type = ''
  searchForm.name = ''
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
  form.type = ''
  form.name = ''
  form.code = ''
  form.value = ''
  form.sortOrder = 0
  form.status = '1'
  form.description = ''
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  form.id = row.id
  form.type = row.type
  form.name = row.name
  form.code = row.code
  form.value = row.value
  form.sortOrder = row.sortOrder || 0
  form.status = row.status === 1 ? '1' : '0'
  form.description = row.description || ''
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除字典"${row.name}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteDict(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

const handleToggleStatus = async (row) => {
  try {
    await updateDict({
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

const confirmSubmit = async () => {
  if (!form.type) {
    ElMessage.warning('请输入字典类型')
    return
  }
  if (!form.name) {
    ElMessage.warning('请输入字典名称')
    return
  }
  if (!form.code) {
    ElMessage.warning('请输入字典编码')
    return
  }
  try {
    if (isEdit.value) {
      await updateDict(form)
      ElMessage.success('编辑成功')
    } else {
      await addDict(form)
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