import { reactive, ref } from 'vue'
import { View, Ticket, ShoppingCart, Wallet, TrendCharts } from '@element-plus/icons-vue'
import { getMarketingData } from '@/api/marketing'

export const loading = ref(false)
export const dateRange = ref([])

export const searchForm = reactive({
  type: null
})

export const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

export const stats = reactive({
  exposure: 125680,
  exposureChange: 12.5,
  receive: 23450,
  receiveChange: 8.3,
  use: 8760,
  useChange: 15.2,
  revenue: 156800,
  revenueChange: 23.8
})

export const trendData = ref([
  { date: '06-26', exposure: 25000, receive: 5000, use: 2000, revenue: 35000 },
  { date: '06-27', exposure: 28000, receive: 5500, use: 2200, revenue: 38500 },
  { date: '06-28', exposure: 32000, receive: 6500, use: 2600, revenue: 45500 },
  { date: '06-29', exposure: 20000, receive: 4000, use: 1600, revenue: 28000 },
  { date: '06-30', exposure: 20680, receive: 2450, use: 360, revenue: 10800 }
])

export const typeDistribution = ref([
  { name: '优惠券', value: 8560, percent: 45.2, color: '#f56c6c' },
  { name: '秒杀', value: 5890, percent: 31.0, color: '#e6a23c' },
  { name: '满减', value: 4580, percent: 23.8, color: '#67c23a' }
])

export const activityList = ref([])

export const getTypeText = (type) => {
  const typeMap = {
    1: '优惠券',
    2: '秒杀',
    3: '满减'
  }
  return typeMap[type] || '未知'
}

export const getTypeTagType = (type) => {
  const typeMap = {
    1: 'danger',
    2: 'warning',
    3: 'success'
  }
  return typeMap[type] || 'info'
}

export const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      ...searchForm
    }
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    activityList.value = [
      { id: 1, name: '618大促优惠券', type: 1, exposure: 52000, receive: 12500, use: 5200, useRate: 41.6, revenue: 89000, profit: 12500, startTime: '2024-06-01 00:00:00', endTime: '2024-06-18 23:59:59' },
      { id: 2, name: '限时秒杀专场', type: 2, exposure: 35000, receive: 8500, use: 3500, useRate: 41.2, revenue: 42000, profit: 8400, startTime: '2024-06-10 10:00:00', endTime: '2024-06-18 22:00:00' },
      { id: 3, name: '满减狂欢节', type: 3, exposure: 38680, receive: 2450, use: 60, useRate: 2.4, revenue: 25800, profit: 5160, startTime: '2024-06-15 00:00:00', endTime: '2024-06-18 23:59:59' }
    ]
    pagination.total = 100
  } catch (error) {
    console.error('获取营销数据失败:', error)
  } finally {
    loading.value = false
  }
}

export const handleSearch = () => {
  pagination.pageNum = 1
  fetchData()
}

export const handleReset = () => {
  searchForm.type = null
  dateRange.value = []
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

export const initData = () => {
  fetchData()
}