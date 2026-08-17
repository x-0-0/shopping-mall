import { reactive, ref, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMenuTree, addMenu, updateMenu, deleteMenu } from '@/api/system'
import { useCustomerStore } from '@/store/modules/customer'
import {
  Odometer, Goods, Document, User, Setting, List, Menu, Box, Message, Service,
  Van, GoldMedal, PriceTag, Ticket, Clock, Discount, TrendCharts, UserFilled, DocumentCopy,
  Wallet, CreditCard, Refresh, PieChart, Picture, PictureFilled, Reading, Promotion
} from '@element-plus/icons-vue'

export const loading = ref(false)
export const menuTree = ref([])
export const dialogVisible = ref(false)
export const isEdit = ref(false)
export const currentParentId = ref(0)

export const searchForm = reactive({
  name: '',
  type: null,
  status: null
})

export const form = reactive({
  id: null,
  parentId: 0,
  name: '',
  type: 0,
  path: '',
  component: '',
  perms: '',
  icon: '',
  sort: 0,
  visible: '1',
  status: '1'
})

export const iconMap = {
  Odometer, Goods, Document, User, Setting, List, Menu, Box, Message, Service,
  Van, GoldMedal, PriceTag, Ticket, Clock, Discount, TrendCharts, UserFilled, DocumentCopy,
  Wallet, CreditCard, Refresh, PieChart, Picture, PictureFilled, Reading, Promotion,
  Package: Box,
  Truck: Van,
  Crown: GoldMedal,
  Tag: PriceTag,
  Percent: Discount,
  BarChart3: TrendCharts,
  BankCard: CreditCard,
  Image: PictureFilled,
  Settings: Setting,
  BookOpen: Reading
}

export const iconOptions = Object.keys(iconMap)

export const getIcon = (iconName) => {
  return iconMap[iconName] || Setting
}

export const getTypeText = (type) => {
  const typeMap = {
    1: '目录',
    2: '菜单',
    3: '按钮'
  }
  return typeMap[type] || '未知'
}

export const getTypeIcon = (type) => {
  const iconMap = {
    1: '[目录]',
    2: '[菜单]',
    3: '[按钮]'
  }
  return iconMap[type] || '[?]'
}

export const parentMenuList = computed(() => {
  const flatten = (tree, result = [], level = 0) => {
    tree.forEach(item => {
      if (item.type !== 2) {
        result.push({
          id: item.id,
          title: '└── '.repeat(level) + item.title,
          type: item.type
        })
      }
      if (item.children && item.children.length > 0) {
        flatten(item.children, result, level + 1)
      }
    })
    return result
  }
  return flatten(menuTree.value)
})

export const fetchData = async () => {
  loading.value = true
  try {
    const params = {}
    if (searchForm.name) {
      params.name = searchForm.name
    }
    if (searchForm.type !== null && searchForm.type !== undefined) {
      params.type = searchForm.type
    }
    if (searchForm.status !== null && searchForm.status !== undefined) {
      params.status = searchForm.status
    }
    const res = await getMenuTree(params)
    menuTree.value = res || []
  } catch (error) {
    console.error('获取菜单树失败:', error)
  } finally {
    loading.value = false
  }
}

export const handleSearch = () => {
  fetchData()
}

export const handleReset = () => {
  searchForm.name = ''
  searchForm.type = null
  searchForm.status = null
  fetchData()
}

export const handleAdd = () => {
  isEdit.value = false
  form.id = null
  form.parentId = 0
  form.name = ''
  form.type = 0
  form.path = ''
  form.component = ''
  form.perms = ''
  form.icon = ''
  form.sort = 0
  form.visible = '1'
  form.status = '1'
  dialogVisible.value = true
}

export const handleAddChild = (data) => {
  isEdit.value = false
  form.id = null
  form.parentId = data.id
  form.name = ''
  form.type = data.type === 1 ? 2 : 3
  form.path = ''
  form.component = ''
  form.perms = ''
  form.icon = ''
  form.sort = 0
  form.visible = '1'
  form.status = '1'
  dialogVisible.value = true
}

export const handleEdit = (data) => {
  isEdit.value = true
  form.id = data.id
  form.parentId = data.parentId || 0
  form.name = data.name
  form.type = data.type
  form.path = data.path || ''
  form.component = data.component || ''
  form.perms = data.perms || ''
  form.icon = data.icon || ''
  form.sort = data.sort || 0
  form.visible = data.visible === 1 ? '1' : '0'
  form.status = data.status === 1 ? '1' : '0'
  dialogVisible.value = true
}

export const handleDelete = async (data) => {
  if (data.children && data.children.length > 0) {
    ElMessage.warning('存在子菜单，无法删除')
    return
  }
  try {
    await ElMessageBox.confirm(`确定要删除菜单"${data.title}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteMenu(data.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

export const handleToggleStatus = async (data) => {
  try {
    await updateMenu({
      ...data,
      status: data.status === 1 ? 0 : 1
    })
    ElMessage.success(data.status === 1 ? '已禁用' : '已启用')
    fetchData()
    refreshUserMenu()
  } catch (error) {
    console.error('修改状态失败:', error)
    fetchData()
  }
}

export const handleNodeClick = (data) => {
}

export const confirmSubmit = async () => {
  if (!form.title) {
    ElMessage.warning('请输入菜单名称')
    return
  }
  if (form.type === 1 && !form.path) {
    ElMessage.warning('菜单类型为"菜单"时，请输入路径')
    return
  }
  try {
    if (isEdit.value) {
      await updateMenu(form)
      ElMessage.success('编辑成功')
    } else {
      await addMenu(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchData()
    refreshUserMenu()
  } catch (error) {
    console.error('提交失败:', error)
  }
}

const refreshUserMenu = () => {
  const customerStore = useCustomerStore()
  if (customerStore.userInfo?.role === 'admin') {
    customerStore.getUserInfo()
  }
}

export const initData = () => {
  fetchData()
}