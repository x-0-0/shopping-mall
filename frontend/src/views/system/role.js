import { reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRoleList, addRole, updateRole, deleteRole, assignMenus, getRoleMenuIds, getMenuTree } from '@/api/system'

export const loading = ref(false)
export const tableData = ref([])
export const dialogVisible = ref(false)
export const menuDialogVisible = ref(false)
export const isEdit = ref(false)
export const currentRoleId = ref(null)
export const selectedMenuIds = ref([])

export const searchForm = reactive({
  name: ''
})

export const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

export const form = reactive({
  id: null,
  name: '',
  code: '',
  description: '',
  dataScope: 1,
  status: '1'
})

export const menuTree = ref([])

export const getDataScopeText = (scope) => {
  const scopeMap = {
    1: '全部数据',
    2: '本部门数据',
    3: '本部门及下级',
    4: '仅本人数据',
    5: '自定义数据'
  }
  return scopeMap[scope] || '未知'
}

export const getDataScopeType = (scope) => {
  const typeMap = {
    1: 'success',
    2: 'primary',
    3: 'warning',
    4: 'info',
    5: 'danger'
  }
  return typeMap[scope] || 'info'
}

export const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      keyword: searchForm.name
    }
    const res = await getRoleList(params)
    tableData.value = res.list || res.records || []
    pagination.total = res.total || 0
  } catch (error) {
    console.error('获取角色列表失败:', error)
  } finally {
    loading.value = false
  }
}

export const handleSearch = () => {
  pagination.pageNum = 1
  fetchData()
}

export const handleReset = () => {
  searchForm.name = ''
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
  form.name = ''
  form.code = ''
  form.description = ''
  form.dataScope = 1
  form.status = '1'
  dialogVisible.value = true
}

export const handleEdit = (row) => {
  isEdit.value = true
  form.id = row.id
  form.name = row.name
  form.code = row.code
  form.description = row.description || ''
  form.dataScope = row.dataScope || 1
  form.status = row.status === 1 ? '1' : '0'
  dialogVisible.value = true
}

export const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除角色"${row.name}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteRole(row.id)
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
    await updateRole({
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

export const confirmSubmit = async () => {
  if (!form.name) {
    ElMessage.warning('请输入角色名称')
    return
  }
  if (!form.code) {
    ElMessage.warning('请输入角色编码')
    return
  }
  try {
    if (isEdit.value) {
      await updateRole(form)
      ElMessage.success('编辑成功')
    } else {
      await addRole(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error('提交失败:', error)
  }
}

export const handleAssignMenus = async (row) => {
  currentRoleId.value = row.id
  try {
    const res = await getMenuTree()
    menuTree.value = res || []
    const menuIds = await getRoleMenuIds(row.id)
    selectedMenuIds.value = menuIds || []
    menuDialogVisible.value = true
  } catch (error) {
    console.error('获取菜单树失败:', error)
  }
}

export const handleCheckChange = (data, checked, indeterminate) => {
}

export const confirmAssignMenus = async () => {
  try {
    await assignMenus({
      roleId: currentRoleId.value,
      menuIds: selectedMenuIds.value
    })
    ElMessage.success('权限分配成功')
    menuDialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error('分配权限失败:', error)
  }
}

export const initData = () => {
  fetchData()
}