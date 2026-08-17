import { ref, onMounted, onUnmounted } from 'vue'
import router from '@/router'
import { ElMessage } from 'element-plus'
import { ChatDotRound, CreditCard, CircleCheck, CircleClose } from '@element-plus/icons-vue'
import { payOrder } from '@/api/customer'

export const orderId = ref('')
export const orderAmount = ref('')
export const paymentMethod = ref('wechat')
export const paymentResult = ref(null)
export const remainingSeconds = ref(1800)

let timer = null

export const formatTime = (seconds) => {
  const hours = Math.floor(seconds / 3600)
  const minutes = Math.floor((seconds % 3600) / 60)
  const secs = seconds % 60
  return `${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

export const handlePay = async () => {
  try {
    const res = await payOrder({
      orderId: orderId.value,
      paymentMethod: paymentMethod.value
    })
    if (res.data || res.success) {
      paymentResult.value = true
      sessionStorage.removeItem('orderId')
      sessionStorage.removeItem('orderAmount')
      sessionStorage.removeItem('orderItems')
    } else {
      paymentResult.value = false
    }
  } catch (error) {
    paymentResult.value = false
    ElMessage.error('支付失败')
  }
}

export const handleCancel = () => {
  if (timer) {
    clearInterval(timer)
  }
  router.push('/customer/order/list')
}

export const goOrderDetail = () => {
  router.push(`/customer/order/detail/${orderId.value}`)
}

export const goHome = () => {
  router.push('/customer')
}

onMounted(() => {
  orderId.value = sessionStorage.getItem('orderId') || ''
  orderAmount.value = sessionStorage.getItem('orderAmount') || ''

  if (!orderId.value) {
    router.push('/customer')
    return
  }

  timer = setInterval(() => {
    if (remainingSeconds.value > 0) {
      remainingSeconds.value--
    } else {
      clearInterval(timer)
      ElMessage.warning('支付超时')
      router.push('/customer/order/list')
    }
  }, 1000)
})

onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
  }
})