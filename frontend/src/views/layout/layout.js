import { ref, computed } from 'vue'
import router from '@/router'
import { useCustomerStore } from '@/store/modules/customer'
import { useAppStore } from '@/store/modules/app'
import { ElMessageBox, ElMessage } from 'element-plus'
import { checkPermission } from '@/utils/permission'
import {
  Odometer, Goods, Document, User, Setting, List, Menu, Box, Message, Service,
  Van, GoldMedal, PriceTag, Ticket, Clock, Discount, TrendCharts, UserFilled, DocumentCopy,
  Wallet, CreditCard, Refresh, PieChart, Picture, PictureFilled, Reading, Promotion
} from '@element-plus/icons-vue'

const customerStore = useCustomerStore()
const appStore = useAppStore()

const sidebarOpened = computed(() => appStore.sidebar.opened)
const username = computed(() => customerStore.userInfo?.username || '')
const nickname = computed(() => customerStore.userInfo?.nickname || '')
const avatar = computed(() => customerStore.userInfo?.avatar || '')

const iconMap = {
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
  BookOpen: Reading,
  Admin: User,
  Role: UserFilled,
  Log: DocumentCopy,
  Order: Document,
  Level: GoldMedal,
  Marketing: Promotion,
  Coupon: Ticket,
  Seckill: Clock,
  Category: Menu
}

const getIcon = (iconName) => {
  return iconMap[iconName] || Setting
}

const activeMenu = computed(() => router.currentRoute.value.path)

const fallbackMenuList = ref([
  {
    path: '/dashboard',
    title: '运营工作台',
    icon: 'Odometer',
    permission: 'dashboard'
  },
  {
    path: '/product',
    title: '商品管理',
    icon: 'Goods',
    permission: 'product',
    children: [
      { path: 'list', title: '商品列表', icon: 'List', permission: 'product:list' },
      { path: 'category', title: '分类管理', icon: 'Menu', permission: 'product:category' },
      { path: 'spec', title: '规格管理', icon: 'Setting', permission: 'product:spec' },
      { path: 'stock', title: '库存管理', icon: 'Package', permission: 'product:stock' },
      { path: 'review', title: '评价管理', icon: 'Message', permission: 'product:review' }
    ]
  },
  {
    path: '/order',
    title: '订单管理',
    icon: 'Document',
    permission: 'order',
    children: [
      { path: 'list', title: '订单列表', icon: 'List', permission: 'order:list' },
      { path: 'aftersale', title: '售后管理', icon: 'Service', permission: 'order:aftersale' },
      { path: 'logistics', title: '物流管理', icon: 'Truck', permission: 'order:logistics' }
    ]
  },
  {
    path: '/user',
    title: '用户运营',
    icon: 'User',
    permission: 'user',
    children: [
      { path: 'list', title: '用户列表', icon: 'List', permission: 'user:list' },
      { path: 'member', title: '会员管理', icon: 'Crown', permission: 'user:member' },
      { path: 'tag', title: '用户标签', icon: 'Tag', permission: 'user:tag' }
    ]
  },
  {
    path: '/marketing',
    title: '营销管理',
    icon: 'Promotion',
    permission: 'marketing',
    children: [
      { path: 'coupon', title: '优惠券管理', icon: 'Ticket', permission: 'marketing:coupon' },
      { path: 'seckill', title: '秒杀活动', icon: 'Clock', permission: 'marketing:seckill' },
      { path: 'promotion', title: '满减活动', icon: 'Percent', permission: 'marketing:promotion' },
      { path: 'data', title: '活动数据', icon: 'BarChart3', permission: 'marketing:data' }
    ]
  },
  {
    path: '/finance',
    title: '财务管理',
    icon: 'Wallet',
    permission: 'finance',
    children: [
      { path: 'payment', title: '支付流水', icon: 'BankCard', permission: 'finance:payment' },
      { path: 'refund', title: '退款记录', icon: 'Refresh', permission: 'finance:refund' },
      { path: 'report', title: '财务报表', icon: 'PieChart', permission: 'finance:report' }
    ]
  },
  {
    path: '/content',
    title: '内容管理',
    icon: 'Picture',
    permission: 'content',
    children: [
      { path: 'banner', title: '轮播广告', icon: 'Image', permission: 'content:banner' },
      { path: 'config', title: '系统配置', icon: 'Settings', permission: 'content:config' },
      { path: 'dict', title: '字典管理', icon: 'BookOpen', permission: 'content:dict' }
    ]
  },
  {
    path: '/system',
    title: '系统管理',
    icon: 'Setting',
    permission: 'system',
    children: [
      { path: 'admin', title: '管理员管理', icon: 'User', permission: 'system:admin' },
      { path: 'role', title: '角色管理', icon: 'UserFilled', permission: 'system:role' },
      { path: 'menu', title: '菜单管理', icon: 'Menu', permission: 'system:menu' },
      { path: 'log', title: '操作日志', icon: 'DocumentCopy', permission: 'system:log' }
    ]
  }
])

const convertMenuFromBackend = (menu) => {
  if (menu.type === 3) {
    return null
  }
  const iconName = menu.icon ? menu.icon.charAt(0).toUpperCase() + menu.icon.slice(1) : ''
  
  const converted = {
    path: menu.path || '',
    title: menu.name || '',
    icon: iconName,
    permission: menu.perms || ''
  }
  if (menu.children && menu.children.length > 0) {
    const filteredChildren = menu.children.map(convertMenuFromBackend).filter(Boolean)
    if (filteredChildren.length > 0) {
      converted.children = filteredChildren
    }
  }
  return converted
}

const backendMenuList = computed(() => {
  if (!customerStore.userInfo) {
    return []
  }
  const menus = customerStore.menus || []
  if (menus.length === 0) {
    return []
  }
  return menus.map(menu => convertMenuFromBackend(menu))
})

const filterMenuByPermission = (menu) => {
  if (!menu) return null
  
  const userPerms = customerStore.permissions || []
  
  if (menu.children && menu.children.length > 0) {
    const filteredChildren = menu.children
      .map(child => filterMenuByPermission(child))
      .filter(Boolean)
    
    if (filteredChildren.length > 0) {
      return {
        ...menu,
        children: filteredChildren
      }
    }
    
    if (menu.permission && checkPermission(menu.permission, userPerms)) {
      return { ...menu, children: undefined }
    }
    
    return null
  }
  
  if (!menu.permission || checkPermission(menu.permission, userPerms)) {
    return menu
  }
  
  return null
}

const filteredMenuList = computed(() => {
  if (!customerStore.userInfo) {
    return []
  }
  
  const userPerms = customerStore.permissions || []
  
  let menuList = []
  
  if (backendMenuList.value.length > 0) {
    const dashboard = {
      path: '/dashboard',
      title: '运营工作台',
      icon: 'Odometer',
      permission: 'dashboard'
    }
    menuList = [dashboard, ...backendMenuList.value]
  } else {
    menuList = fallbackMenuList.value
  }
  
  return menuList
    .map(menu => filterMenuByPermission(menu))
    .filter(Boolean)
})

const breadcrumbList = computed(() => {
  const matched = router.currentRoute.value.matched.filter(item => item.meta && item.meta.title)
  return matched.map(item => item.meta.title)
})

const toggleSidebar = () => {
  appStore.toggleSidebar()
}

const handleCommand = async (command) => {
  if (command === 'logout') {
    try {
      await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
      await customerStore.logout()
      ElMessage.success('退出登录成功')
      router.replace('/login')
    } catch (error) {
      if (error !== 'cancel') {
        console.error('退出失败:', error)
      }
    }
  } else if (command === 'profile') {
    ElMessage.info('个人中心功能开发中')
  }
}

export {
  sidebarOpened,
  username,
  nickname,
  avatar,
  getIcon,
  activeMenu,
  filteredMenuList,
  breadcrumbList,
  toggleSidebar,
  handleCommand
}
