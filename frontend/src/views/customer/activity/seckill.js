import { ref, onMounted, onUnmounted, computed } from 'vue'
import router from '@/router'
import { ElMessage } from 'element-plus'
import { Clock } from '@element-plus/icons-vue'
import { getSeckillList } from '@/api/customer'
import { useCartStore } from '@/store/modules/cart'
const cartStore = useCartStore()

export const seckillProducts = ref([])
export const endTime = ref(Date.now() + 3600 * 1000)
let timer = null

export const hours = computed(() => {
  const diff = Math.max(0, endTime.value - Date.now())
  return Math.floor(diff / (1000 * 60 * 60)).toString().padStart(2, '0')
})

export const minutes = computed(() => {
  const diff = Math.max(0, endTime.value - Date.now())
  return Math.floor((diff % (1000 * 60 * 60)) / (1000 * 60)).toString().padStart(2, '0')
})

export const seconds = computed(() => {
  const diff = Math.max(0, endTime.value - Date.now())
  return Math.floor((diff % (1000 * 60)) / 1000).toString().padStart(2, '0')
})

export const goProductDetail = (id) => {
  router.push(`/customer/product/detail/${id}`)
}

export const handleBuy = (item) => {
  if (!item.stock || item.stock === 0) {
    ElMessage.warning('该商品已抢光')
    return
  }
  cartStore.addItem({
    id: item.id,
    spuId: item.spuId,
    skuId: item.skuId,
    name: item.name,
    image: item.image,
    skuSpec: item.skuSpec,
    price: item.seckillPrice,
    stock: item.stock,
    quantity: 1,
    checked: false
  })
  ElMessage.success('已加入购物车')
  router.push('/customer/cart')
}

export const fetchSeckillList = async () => {
  try {
    const res = await getSeckillList()
    seckillProducts.value = res.list || res
    if (seckillProducts.value.length > 0) {
      endTime.value = Date.now() + 2 * 3600 * 1000
    }
  } catch (error) {
    console.error('获取秒杀商品失败:', error)
  }
}

onMounted(() => {
  fetchSeckillList()
  timer = setInterval(() => {
    if (endTime.value - Date.now() <= 0) {
      fetchSeckillList()
    }
  }, 1000)
})

onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
  }
})