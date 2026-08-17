import { ref, reactive } from 'vue'
import router from '@/router'
import {
  ShoppingCart, Money, User, Goods, TrendCharts, Box, Message, WarnTriangleFilled
} from '@element-plus/icons-vue'

const stats = reactive({
  todayOrders: 128,
  todayAmount: '125,800.00',
  todayUsers: 56,
  todaySales: 326,
  orderChange: 12.5,
  amountChange: 8.3,
  userChange: -2.1,
  salesChange: 15.8
})

const chartPeriod = ref('7')

const todoList = ref([
  { type: 'pendingDelivery', title: '待发货订单', count: 23, icon: Box, iconClass: 'icon-orange', path: '/order/list?status=pending' },
  { type: 'pendingAftersale', title: '待审核售后', count: 8, icon: Message, iconClass: 'icon-blue', path: '/order/aftersale' },
  { type: 'pendingComplaint', title: '待处理投诉', count: 3, icon: WarnTriangleFilled, iconClass: 'icon-red', path: '/order/list?type=complaint' },
  { type: 'pendingReview', title: '待审核评价', count: 15, icon: Message, iconClass: 'icon-green', path: '/product/review' }
])

const hotProducts = ref([
  { rank: 1, name: '无线蓝牙耳机 Pro Max', price: '299.00', sales: 1256, revenue: '375,544.00' },
  { rank: 2, name: '智能手表运动版', price: '599.00', sales: 892, revenue: '534,308.00' },
  { rank: 3, name: '轻薄笔记本电脑', price: '3,999.00', sales: 234, revenue: '935,766.00' },
  { rank: 4, name: '机械键盘青轴', price: '199.00', sales: 756, revenue: '150,444.00' },
  { rank: 5, name: '无线充电座', price: '79.00', sales: 2341, revenue: '184,939.00' }
])

const recentOrders = ref([
  { orderNo: 'ORD20240115001', amount: '299.00', status: 1, user: '张三', time: '2024-01-15 14:32:15' },
  { orderNo: 'ORD20240115002', amount: '599.00', status: 2, user: '李四', time: '2024-01-15 14:28:03' },
  { orderNo: 'ORD20240115003', amount: '1299.00', status: 0, user: '王五', time: '2024-01-15 14:25:18' },
  { orderNo: 'ORD20240115004', amount: '89.00', status: 3, user: '赵六', time: '2024-01-15 14:20:45' },
  { orderNo: 'ORD20240115005', amount: '459.00', status: 1, user: '孙七', time: '2024-01-15 14:15:30' }
])

const getStatusType = (status) => {
  const statusMap = { 0: 'info', 1: 'warning', 2: 'success', 3: 'primary' }
  return statusMap[status] || 'info'
}

const getStatusText = (status) => {
  const statusMap = { 0: '待付款', 1: '待发货', 2: '已发货', 3: '已完成' }
  return statusMap[status] || '未知'
}

const goTo = (path) => {
  router.push(path)
}

const drawCharts = () => {
  const drawSalesChart = () => {
    const canvas = document.querySelector('.chart-container:first-child canvas')
    if (!canvas) return
    const ctx = canvas.getContext('2d')
    const width = canvas.offsetWidth
    const height = canvas.offsetHeight
    canvas.width = width
    canvas.height = height

    const days = ['1/9', '1/10', '1/11', '1/12', '1/13', '1/14', '1/15']
    const data = [85000, 92000, 78000, 110000, 98000, 125000, 135000]
    const maxValue = Math.max(...data) * 1.2

    ctx.fillStyle = '#fff'
    ctx.fillRect(0, 0, width, height)

    const padding = { top: 40, right: 30, bottom: 50, left: 60 }
    const chartWidth = width - padding.left - padding.right
    const chartHeight = height - padding.top - padding.bottom
    const barWidth = chartWidth / days.length * 0.6
    const gap = chartWidth / days.length * 0.4

    ctx.strokeStyle = '#f0f0f0'
    ctx.lineWidth = 1
    ctx.setLineDash([5, 5])
    for (let i = 0; i <= 5; i++) {
      const y = padding.top + (chartHeight / 5) * i
      ctx.beginPath()
      ctx.moveTo(padding.left, y)
      ctx.lineTo(width - padding.right, y)
      ctx.stroke()
      
      ctx.fillStyle = '#909399'
      ctx.font = '12px Microsoft YaHei'
      ctx.textAlign = 'right'
      ctx.fillText(`${Math.round((maxValue - (maxValue / 5) * i) / 1000)}k`, padding.left - 12, y + 4)
    }
    ctx.setLineDash([])

    ctx.strokeStyle = '#ebeef5'
    ctx.lineWidth = 1
    ctx.beginPath()
    ctx.moveTo(padding.left, padding.top)
    ctx.lineTo(padding.left, height - padding.bottom)
    ctx.stroke()

    ctx.fillStyle = '#909399'
    ctx.font = '12px Microsoft YaHei'
    ctx.textAlign = 'center'
    days.forEach((day, i) => {
      const x = padding.left + gap / 2 + (barWidth + gap) * i + barWidth / 2
      ctx.fillText(day, x, height - 20)
    })

    const gradient = ctx.createLinearGradient(0, padding.top, 0, height - padding.bottom)
    gradient.addColorStop(0, 'rgba(99, 102, 241, 0.3)')
    gradient.addColorStop(0.5, 'rgba(99, 102, 241, 0.1)')
    gradient.addColorStop(1, 'rgba(99, 102, 241, 0)')

    ctx.beginPath()
    ctx.moveTo(padding.left + gap / 2, height - padding.bottom)
    days.forEach((day, i) => {
      const x = padding.left + gap / 2 + (barWidth + gap) * i + barWidth / 2
      const y = padding.top + chartHeight - (data[i] / maxValue) * chartHeight
      if (i === 0) ctx.lineTo(x, y)
      else ctx.lineTo(x, y)
    })
    ctx.lineTo(padding.left + gap / 2 + (barWidth + gap) * (days.length - 1) + barWidth / 2, height - padding.bottom)
    ctx.closePath()
    ctx.fillStyle = gradient
    ctx.fill()

    ctx.shadowColor = 'rgba(99, 102, 241, 0.3)'
    ctx.shadowBlur = 10
    ctx.shadowOffsetY = 5

    ctx.beginPath()
    ctx.moveTo(padding.left + gap / 2, height - padding.bottom)
    days.forEach((day, i) => {
      const x = padding.left + gap / 2 + (barWidth + gap) * i + barWidth / 2
      const y = padding.top + chartHeight - (data[i] / maxValue) * chartHeight
      ctx.lineTo(x, y)
    })
    ctx.strokeStyle = '#6366f1'
    ctx.lineWidth = 3
    ctx.stroke()

    ctx.shadowColor = 'transparent'
    ctx.shadowBlur = 0
    ctx.shadowOffsetY = 0

    days.forEach((day, i) => {
      const x = padding.left + gap / 2 + (barWidth + gap) * i + barWidth / 2
      const y = padding.top + chartHeight - (data[i] / maxValue) * chartHeight
      
      const gradientDot = ctx.createRadialGradient(x, y, 0, x, y, 6)
      gradientDot.addColorStop(0, '#fff')
      gradientDot.addColorStop(0.4, '#818cf8')
      gradientDot.addColorStop(1, '#6366f1')
      
      ctx.beginPath()
      ctx.arc(x, y, 6, 0, Math.PI * 2)
      ctx.fillStyle = gradientDot
      ctx.fill()
      
      ctx.beginPath()
      ctx.arc(x, y, 2, 0, Math.PI * 2)
      ctx.fillStyle = '#fff'
      ctx.fill()
    })
  }

  const drawUserChart = () => {
    const canvas = document.querySelectorAll('.chart-container canvas')[1]
    if (!canvas) return
    const ctx = canvas.getContext('2d')
    const width = canvas.offsetWidth
    const height = canvas.offsetHeight
    canvas.width = width
    canvas.height = height

    const days = ['1/9', '1/10', '1/11', '1/12', '1/13', '1/14', '1/15']
    const newUsers = [32, 45, 38, 52, 48, 56, 62]
    const activeUsers = [156, 189, 172, 210, 198, 225, 248]
    const maxValue = Math.max(...activeUsers) * 1.2

    ctx.fillStyle = '#fff'
    ctx.fillRect(0, 0, width, height)

    const padding = { top: 40, right: 30, bottom: 50, left: 60 }
    const chartWidth = width - padding.left - padding.right
    const chartHeight = height - padding.top - padding.bottom
    const barWidth = chartWidth / days.length * 0.35
    const gap = chartWidth / days.length * 0.3

    ctx.strokeStyle = '#f0f0f0'
    ctx.lineWidth = 1
    ctx.setLineDash([5, 5])
    for (let i = 0; i <= 5; i++) {
      const y = padding.top + (chartHeight / 5) * i
      ctx.beginPath()
      ctx.moveTo(padding.left, y)
      ctx.lineTo(width - padding.right, y)
      ctx.stroke()
      
      ctx.fillStyle = '#909399'
      ctx.font = '12px Microsoft YaHei'
      ctx.textAlign = 'right'
      ctx.fillText(Math.round(maxValue - (maxValue / 5) * i), padding.left - 12, y + 4)
    }
    ctx.setLineDash([])

    ctx.strokeStyle = '#ebeef5'
    ctx.lineWidth = 1
    ctx.beginPath()
    ctx.moveTo(padding.left, padding.top)
    ctx.lineTo(padding.left, height - padding.bottom)
    ctx.stroke()

    ctx.fillStyle = '#909399'
    ctx.font = '12px Microsoft YaHei'
    ctx.textAlign = 'center'
    days.forEach((day, i) => {
      const x = padding.left + gap / 2 + (barWidth * 2 + gap) * i + barWidth
      ctx.fillText(day, x, height - 20)
    })

    const drawRoundedRect = (ctx, x, y, width, height, radius) => {
      ctx.beginPath()
      ctx.moveTo(x + radius, y)
      ctx.lineTo(x + width - radius, y)
      ctx.quadraticCurveTo(x + width, y, x + width, y + radius)
      ctx.lineTo(x + width, y + height)
      ctx.lineTo(x, y + height)
      ctx.lineTo(x, y + radius)
      ctx.quadraticCurveTo(x, y, x + radius, y)
      ctx.closePath()
    }

    days.forEach((day, i) => {
      const x1 = padding.left + gap / 2 + (barWidth * 2 + gap) * i
      const x2 = x1 + barWidth + gap

      const y1 = padding.top + chartHeight - (newUsers[i] / maxValue) * chartHeight
      const y2 = padding.top + chartHeight - (activeUsers[i] / maxValue) * chartHeight

      const barHeight1 = height - padding.bottom - y1
      const barHeight2 = height - padding.bottom - y2

      const gradient1 = ctx.createLinearGradient(x1, y1, x1, y1 + barHeight1)
      gradient1.addColorStop(0, '#10b981')
      gradient1.addColorStop(0.5, '#34d399')
      gradient1.addColorStop(1, '#6ee7b7')
      
      drawRoundedRect(ctx, x1, y1, barWidth, barHeight1, 4)
      ctx.fillStyle = gradient1
      ctx.fill()

      const gradient2 = ctx.createLinearGradient(x2, y2, x2, y2 + barHeight2)
      gradient2.addColorStop(0, '#6366f1')
      gradient2.addColorStop(0.5, '#818cf8')
      gradient2.addColorStop(1, '#a5b4fc')
      
      drawRoundedRect(ctx, x2, y2, barWidth, barHeight2, 4)
      ctx.fillStyle = gradient2
      ctx.fill()
    })

    ctx.fillStyle = '#10b981'
    ctx.beginPath()
    ctx.roundRect(width - padding.right - 100, padding.top + 10, 14, 14, 4)
    ctx.fill()
    ctx.fillStyle = '#606266'
    ctx.font = '12px Microsoft YaHei'
    ctx.textAlign = 'left'
    ctx.fillText('新增用户', width - padding.right - 80, padding.top + 22)

    ctx.fillStyle = '#6366f1'
    ctx.beginPath()
    ctx.roundRect(width - padding.right - 100, padding.top + 38, 14, 14, 4)
    ctx.fill()
    ctx.fillStyle = '#606266'
    ctx.fillText('活跃用户', width - padding.right - 80, padding.top + 50)
  }

  const drawOrderChart = () => {
    const canvas = document.querySelectorAll('.chart-container canvas')[2]
    if (!canvas) return
    const ctx = canvas.getContext('2d')
    const width = canvas.offsetWidth
    const height = canvas.offsetHeight
    canvas.width = width
    canvas.height = height

    const data = [
      { label: '待付款', value: 23, color: '#909399' },
      { label: '待发货', value: 56, color: '#e6a23c' },
      { label: '已发货', value: 89, color: '#67c23a' },
      { label: '已完成', value: 342, color: '#409eff' },
      { label: '已取消', value: 18, color: '#f56c6c' }
    ]

    const pieCenterX = width * 0.35
    const pieCenterY = height * 0.5
    const outerRadius = Math.min(width, height) * 0.28
    const innerRadius = outerRadius * 0.55

    let startAngle = -Math.PI / 2
    const total = data.reduce((sum, item) => sum + item.value, 0)

    data.forEach((item) => {
      const angle = (item.value / total) * Math.PI * 2
      const endAngle = startAngle + angle

      const gradient = ctx.createRadialGradient(
        pieCenterX - Math.cos(startAngle + angle / 2) * outerRadius * 0.3,
        pieCenterY - Math.sin(startAngle + angle / 2) * outerRadius * 0.3,
        0,
        pieCenterX,
        pieCenterY,
        outerRadius
      )
      gradient.addColorStop(0, lightenColor(item.color, 20))
      gradient.addColorStop(1, item.color)

      ctx.beginPath()
      ctx.moveTo(pieCenterX, pieCenterY)
      ctx.arc(pieCenterX, pieCenterY, outerRadius, startAngle, endAngle)
      ctx.closePath()
      ctx.fillStyle = gradient
      ctx.fill()

      ctx.beginPath()
      ctx.moveTo(pieCenterX, pieCenterY)
      ctx.arc(pieCenterX, pieCenterY, innerRadius, startAngle, endAngle)
      ctx.closePath()
      ctx.fillStyle = '#fff'
      ctx.fill()

      startAngle = endAngle
    })

    ctx.beginPath()
    ctx.arc(pieCenterX, pieCenterY, innerRadius, 0, Math.PI * 2)
    ctx.fillStyle = '#fff'
    ctx.fill()

    ctx.fillStyle = '#303133'
    ctx.font = 'bold 22px Microsoft YaHei'
    ctx.textAlign = 'center'
    ctx.fillText(total, pieCenterX, pieCenterY - 8)

    ctx.fillStyle = '#909399'
    ctx.font = '13px Microsoft YaHei'
    ctx.fillText('订单总数', pieCenterX, pieCenterY + 15)

    const legendX = width * 0.55
    const legendStartY = height * 0.25
    const legendItemHeight = 30

    data.forEach((item, i) => {
      const legendY = legendStartY + i * legendItemHeight

      const gradient = ctx.createLinearGradient(legendX, legendY, legendX + 14, legendY + 14)
      gradient.addColorStop(0, lightenColor(item.color, 15))
      gradient.addColorStop(1, item.color)
      
      ctx.beginPath()
      ctx.roundRect(legendX, legendY, 14, 14, 4)
      ctx.fillStyle = gradient
      ctx.fill()

      ctx.fillStyle = '#303133'
      ctx.font = '14px Microsoft YaHei'
      ctx.textAlign = 'left'
      ctx.fillText(item.label, legendX + 22, legendY + 11)

      const percent = ((item.value / total) * 100).toFixed(1)
      const labelWidth = ctx.measureText(item.label).width
      
      ctx.fillStyle = '#909399'
      ctx.font = '13px Microsoft YaHei'
      ctx.fillText(`${item.value}单`, legendX + 22 + labelWidth + 12, legendY + 11)
      
      ctx.fillStyle = item.color
      ctx.font = 'bold 14px Microsoft YaHei'
      ctx.fillText(`${percent}%`, legendX + 22 + labelWidth + 60, legendY + 11)
    })
  }

  const lightenColor = (color, percent) => {
    const num = parseInt(color.replace('#', ''), 16)
    const amt = Math.round(2.55 * percent)
    const R = Math.min(255, (num >> 16) + amt)
    const G = Math.min(255, ((num >> 8) & 0x00FF) + amt)
    const B = Math.min(255, (num & 0x0000FF) + amt)
    return '#' + (0x1000000 + R * 0x10000 + G * 0x100 + B).toString(16).slice(1)
  }

  drawSalesChart()
  drawUserChart()
  drawOrderChart()
}

export {
  stats,
  chartPeriod,
  todoList,
  hotProducts,
  recentOrders,
  getStatusType,
  getStatusText,
  goTo,
  drawCharts
}