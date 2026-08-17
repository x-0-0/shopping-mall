import { reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAdminList, addAdmin, updateAdmin, deleteAdmin, assignAdminRoles, getAdminRoleIds, getAllRoles, getAssignableRoles, resetAdminPassword } from '@/api/system'

export const loading = ref(false)
export const tableData = ref([])
export const dialogVisible = ref(false)
export const roleDialogVisible = ref(false)
export const isEdit = ref(false)
export const currentAdminId = ref(null)
export const selectedRoleIds = ref([])

export const searchForm = reactive({
  username: '',
  status: null
})

export const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

export const form = reactive({
  id: null,
  username: '',
  nickname: '',
  password: '',
  email: '',
  phone: '',
  status: '1'
})

export const roleTree = ref([])

export const resetPasswordDialogVisible = ref(false)
export const resetPasswordAdmin = ref(null)
export const resetPasswordForm = reactive({
  password: '',
  confirmPassword: ''
})

export const formatPhone = (phone) => {
  if (!phone || phone.length < 11) return phone
  return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

export const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      ...searchForm
    }
    const res = await getAdminList(params)
    tableData.value = res.list || res.records || []
    pagination.total = res.total || 0
  } catch (error) {
    console.error('获取管理员列表失败:', error)
  } finally {
    loading.value = false
  }
}

export const handleSearch = () => {
  pagination.pageNum = 1
  fetchData()
}

export const handleReset = () => {
  searchForm.username = ''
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
  form.username = ''
  form.nickname = ''
  form.password = ''
  form.email = ''
  form.phone = ''
  form.status = '1'
  dialogVisible.value = true
}

export const handleEdit = (row) => {
  isEdit.value = true
  form.id = row.id
  form.username = row.username
  form.nickname = row.nickname || ''
  form.password = ''
  form.email = row.email || ''
  form.phone = row.phone || ''
  form.status = row.status === 1 ? '1' : '0'
  dialogVisible.value = true
}

export const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除管理员"${row.username}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteAdmin(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

export const handleToggleStatus = async (row) => {
  try {
    await updateAdmin({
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

export const handleResetPassword = (row) => {
  resetPasswordAdmin.value = row
  resetPasswordForm.password = ''
  resetPasswordForm.confirmPassword = ''
  resetPasswordDialogVisible.value = true
}

export const confirmResetPassword = async () => {
  if (!resetPasswordForm.password) {
    ElMessage.warning('请输入新密码')
    return
  }
  if (!resetPasswordForm.confirmPassword) {
    ElMessage.warning('请确认新密码')
    return
  }
  if (resetPasswordForm.password !== resetPasswordForm.confirmPassword) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }
  if (resetPasswordForm.password.length < 6) {
    ElMessage.warning('密码长度不能少于6位')
    return
  }
  
  try {
    await resetAdminPassword(resetPasswordAdmin.value.id, {
      password: resetPasswordForm.password
    })
    ElMessage.success('密码重置成功')
    resetPasswordDialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error('重置密码失败:', error)
  }
}

export const confirmSubmit = async () => {
  if (!form.username) {
    ElMessage.warning('请输入管理员账号')
    return
  }
  if (!isEdit.value && !form.password) {
    ElMessage.warning('请输入密码')
    return
  }
  try {
    if (isEdit.value) {
      await updateAdmin(form)
      ElMessage.success('编辑成功')
    } else {
      await addAdmin(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error('提交失败:', error)
  }
}

export const handleAssignRoles = async (row) => {
  currentAdminId.value = row.id
  try {
    const res = await getAssignableRoles()
    const roleList = res || []
    roleTree.value = convertToTree(roleList)
    const roleIds = await getAdminRoleIds(row.id)
    selectedRoleIds.value = roleIds || []
    roleDialogVisible.value = true
  } catch (error) {
    console.error('获取角色列表失败:', error)
  }
}

const convertToTree = (list) => {
  if (!list || list.length === 0) return []
  return list.map(item => ({
    id: item.id,
    name: item.name,
    code: item.code,
    children: []
  }))
}

export const handleCheckChange = (data, checked, indeterminate) => {
  if (checked) {
    if (!selectedRoleIds.value.includes(data.id)) {
      selectedRoleIds.value.push(data.id)
    }
  } else {
    const index = selectedRoleIds.value.indexOf(data.id)
    if (index > -1) {
      selectedRoleIds.value.splice(index, 1)
    }
  }
}

export const confirmAssignRoles = async () => {
  try {
    await assignAdminRoles({
      adminId: currentAdminId.value,
      roleIds: selectedRoleIds.value
    })
    ElMessage.success('角色分配成功')
    roleDialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error('分配角色失败:', error)
  }
}

export const initData = () => {
  fetchData()
}