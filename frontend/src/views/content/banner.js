import { reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getBannerList, addBanner, updateBanner, deleteBanner, updateBannerStatus } from '@/api/content'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const dateRange = ref([])
const imageFileList = ref([])
const uploadUrl = '/api/upload/image'

const searchForm = reactive({
  position: '',
  status: null
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const form = reactive({
  id: null,
  title: '',
  imageUrl: '',
  position: 'home',
  linkUrl: '',
  sortOrder: 0,
  startTime: '',
  endTime: '',
  status: '1'
})

const getPositionText = (position) => {
  const positionMap = {
    home: '首页轮播',
    product: '商品详情',
    category: '分类页面'
  }
  return positionMap[position] || position
}

const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      ...searchForm
    }
    const res = await getBannerList(params)
    tableData.value = res.list || res.records || []
    pagination.total = res.total || 0
  } catch (error) {
    console.error('获取轮播图列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  fetchData()
}

const handleReset = () => {
  searchForm.position = ''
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
  form.title = ''
  form.imageUrl = ''
  form.position = 'home'
  form.linkUrl = ''
  form.sortOrder = 0
  form.startTime = ''
  form.endTime = ''
  form.status = '1'
  dateRange.value = []
  imageFileList.value = []
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  form.id = row.id
  form.title = row.title
  form.imageUrl = row.imageUrl || ''
  form.position = row.position || 'home'
  form.linkUrl = row.linkUrl || ''
  form.sortOrder = row.sortOrder || 0
  form.startTime = row.startTime || ''
  form.endTime = row.endTime || ''
  form.status = row.status === 1 ? '1' : '0'
  if (row.startTime && row.endTime) {
    dateRange.value = [row.startTime, row.endTime]
  } else {
    dateRange.value = []
  }
  imageFileList.value = row.imageUrl ? [{ url: row.imageUrl }] : []
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除轮播图"${row.title}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteBanner(row.id)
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
    await updateBannerStatus(row.id, row.status === 1 ? 0 : 1)
    ElMessage.success(row.status === 1 ? '已禁用' : '已启用')
    fetchData()
  } catch (error) {
    console.error('修改状态失败:', error)
    fetchData()
  }
}

const handleUploadSuccess = (response) => {
  form.imageUrl = response.url
}

const handleUploadError = (error) => {
  console.error('上传失败:', error)
  ElMessage.error('图片上传失败')
}

const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  if (!isImage) {
    ElMessage.error('请上传图片文件')
    return false
  }
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过2MB')
    return false
  }
  return true
}

const confirmSubmit = async () => {
  if (!form.title) {
    ElMessage.warning('请输入标题')
    return
  }
  if (!form.imageUrl) {
    ElMessage.warning('请上传图片')
    return
  }
  if (dateRange.value && dateRange.value.length === 2) {
    form.startTime = dateRange.value[0]
    form.endTime = dateRange.value[1]
  }
  try {
    if (isEdit.value) {
      await updateBanner(form)
      ElMessage.success('编辑成功')
    } else {
      await addBanner(form)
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
  dateRange,
  imageFileList,
  uploadUrl,
  searchForm,
  pagination,
  form,
  getPositionText,
  fetchData,
  handleSearch,
  handleReset,
  handleSizeChange,
  handleCurrentChange,
  handleAdd,
  handleEdit,
  handleDelete,
  handleToggleStatus,
  handleUploadSuccess,
  handleUploadError,
  beforeUpload,
  confirmSubmit
}