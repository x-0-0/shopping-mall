import { reactive, ref, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { getFinanceReport, exportFinanceReport } from '@/api/finance'

const loading = ref(false)
const salesChartRef = ref(null)
const orderChartRef = ref(null)

const searchForm = reactive({
  reportType: 'monthly',
  startDate: '',
  endDate: ''
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const reportData = reactive({
  totalSales: 0,
  orderCount: 0,
  refundAmount: 0,
  profit: 0,
  salesChange: 0,
  orderChange: 0,
  refundChange: 0,
  profitChange: 0
})

const detailData = ref([])

const formatAmount = (amount) => {
  if (!amount) return '¥0.00'
  return '¥' + amount.toFixed(2)
}

const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      reportType: searchForm.reportType,
      startDate: searchForm.startDate,
      endDate: searchForm.endDate,
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    }
    const res = await getFinanceReport(params)
    reportData.totalSales = res.totalSales || 0
    reportData.orderCount = res.orderCount || 0
    reportData.refundAmount = res.refundAmount || 0
    reportData.profit = res.profit || 0
    reportData.salesChange = res.salesChange || 0
    reportData.orderChange = res.orderChange || 0
    reportData.refundChange = res.refundChange || 0
    reportData.profitChange = res.profitChange || 0
    detailData.value = res.detailList || []
    pagination.total = res.total || 0
    await nextTick()
    renderCharts(res.chartData || {})
  } catch (error) {
    console.error('获取财务报表失败:', error)
  } finally {
    loading.value = false
  }
}

const renderCharts = (chartData) => {
  const salesData = chartData.salesData || []
  const orderData = chartData.orderData || []

  if (salesChartRef.value) {
    const canvas = salesChartRef.value
    const container = canvas.parentElement
    const width = container.clientWidth
    const height = container.clientHeight
    
    canvas.width = width
    canvas.height = height
    
    const ctx = canvas.getContext('2d')
    ctx.clearRect(0, 0, width, height)
    
    if (salesData.length > 0) {
      const padding = { top: 30, right: 30, bottom: 40, left: 50 }
      const chartWidth = width - padding.left - padding.right
      const chartHeight = height - padding.top - padding.bottom
      
      ctx.beginPath()
      ctx.strokeStyle = '#409eff'
      ctx.lineWidth = 2
      
      const maxValue = Math.max(...salesData.map(d => d.value))
      const stepX = chartWidth / (salesData.length - 1)
      
      ctx.moveTo(padding.left, padding.top + chartHeight - (salesData[0].value / maxValue) * chartHeight)
      for (let i = 1; i < salesData.length; i++) {
        ctx.lineTo(padding.left + i * stepX, padding.top + chartHeight - (salesData[i].value / maxValue) * chartHeight)
      }
      ctx.stroke()
      
      ctx.fillStyle = '#409eff'
      ctx.globalAlpha = 0.1
      ctx.lineTo(padding.left + (salesData.length - 1) * stepX, padding.top + chartHeight)
      ctx.lineTo(padding.left, padding.top + chartHeight)
      ctx.closePath()
      ctx.fill()
      ctx.globalAlpha = 1
      
      ctx.fillStyle = '#409eff'
      salesData.forEach((d, i) => {
        const x = padding.left + i * stepX
        const y = padding.top + chartHeight - (d.value / maxValue) * chartHeight
        ctx.beginPath()
        ctx.arc(x, y, 4, 0, Math.PI * 2)
        ctx.fill()
      })
      
      salesData.forEach((d, i) => {
        ctx.fillStyle = '#606266'
        ctx.font = '12px Arial'
        ctx.textAlign = 'center'
        ctx.fillText(d.label, padding.left + i * stepX, height - 15)
      })
      
      ctx.strokeStyle = '#ebeef5'
      ctx.lineWidth = 1
      for (let i = 0; i <= 5; i++) {
        const y = padding.top + (chartHeight / 5) * i
        ctx.beginPath()
        ctx.moveTo(padding.left, y)
        ctx.lineTo(width - padding.right, y)
        ctx.stroke()
        
        const value = ((5 - i) / 5) * maxValue
        ctx.fillStyle = '#909399'
        ctx.font = '11px Arial'
        ctx.textAlign = 'right'
        ctx.fillText(Math.round(value), padding.left - 10, y + 4)
      }
    }
  }

  if (orderChartRef.value) {
    const canvas = orderChartRef.value
    const container = canvas.parentElement
    const width = container.clientWidth
    const height = container.clientHeight
    
    canvas.width = width
    canvas.height = height
    
    const ctx = canvas.getContext('2d')
    ctx.clearRect(0, 0, width, height)
    
    if (orderData.length > 0) {
      const total = orderData.reduce((sum, d) => sum + d.value, 0)
      const colors = ['#67c23a', '#409eff', '#e6a23c', '#f56c6c', '#909399', '#8e7cc3', '#3d8b40']
      
      const pieCenterX = width * 0.35
      const pieCenterY = height * 0.5
      const pieRadius = Math.min(width * 0.3, height * 0.35)
      
      let startAngle = -Math.PI / 2
      
      orderData.forEach((d, i) => {
        const sliceAngle = (d.value / total) * Math.PI * 2
        ctx.beginPath()
        ctx.moveTo(pieCenterX, pieCenterY)
        ctx.arc(pieCenterX, pieCenterY, pieRadius, startAngle, startAngle + sliceAngle)
        ctx.closePath()
        ctx.fillStyle = colors[i % colors.length]
        ctx.fill()
        ctx.strokeStyle = '#fff'
        ctx.lineWidth = 2
        ctx.stroke()
        
        const midAngle = startAngle + sliceAngle / 2
        const labelX = pieCenterX + Math.cos(midAngle) * pieRadius * 0.65
        const labelY = pieCenterY + Math.sin(midAngle) * pieRadius * 0.65
        
        if (d.value / total > 0.08) {
          const percent = ((d.value / total) * 100).toFixed(0) + '%'
          ctx.fillStyle = '#fff'
          ctx.font = 'bold 14px Arial'
          ctx.textAlign = 'center'
          ctx.textBaseline = 'middle'
          ctx.fillText(percent, labelX, labelY)
        }
        
        startAngle += sliceAngle
      })
      
      const legendX = width * 0.55
      const legendStartY = height * 0.25
      const legendItemHeight = 32
      
      orderData.forEach((d, i) => {
        const legendY = legendStartY + i * legendItemHeight
        
        ctx.fillStyle = colors[i % colors.length]
        ctx.fillRect(legendX, legendY, 16, 16)
        
        ctx.fillStyle = '#303133'
        ctx.font = '14px Arial'
        ctx.textAlign = 'left'
        ctx.fillText(d.label, legendX + 24, legendY + 12)
        
        const percent = ((d.value / total) * 100).toFixed(1) + '%'
        const labelWidth = ctx.measureText(d.label).width
        ctx.fillStyle = '#909399'
        ctx.font = '13px Arial'
        ctx.fillText(`${d.value}单 (${percent})`, legendX + 24 + labelWidth + 16, legendY + 12)
      })
      
      ctx.fillStyle = '#303133'
      ctx.font = 'bold 16px Arial'
      ctx.textAlign = 'center'
      ctx.fillText('订单总数', pieCenterX, pieCenterY - pieRadius - 20)
      
      ctx.fillStyle = '#409eff'
      ctx.font = 'bold 24px Arial'
      ctx.textAlign = 'center'
      ctx.fillText(total + ' 单', pieCenterX, pieCenterY + pieRadius + 35)
    }
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  fetchData()
}

const handleExport = async () => {
  try {
    const params = {
      reportType: searchForm.reportType,
      startDate: searchForm.startDate,
      endDate: searchForm.endDate
    }
    const res = await exportFinanceReport(params)
    const blob = new Blob([res], { type: 'application/vnd.ms-excel' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `财务报表_${searchForm.reportType}_${new Date().toISOString().slice(0, 10)}.xlsx`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
  }
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  fetchData()
}

const handleCurrentChange = (page) => {
  pagination.pageNum = page
  fetchData()
}

export const initData = () => {
  fetchData()
}

export {
  loading,
  salesChartRef,
  orderChartRef,
  searchForm,
  pagination,
  reportData,
  detailData,
  formatAmount,
  handleSearch,
  handleExport,
  handleSizeChange,
  handleCurrentChange
}