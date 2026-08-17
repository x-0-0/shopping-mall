import { ref, computed } from 'vue'
import router from '@/router'
import { ElMessage } from 'element-plus'
import { getProductDetail } from '@/api/product'
export const loading = ref(false)
export const product = ref(null)
export const quantity = ref(1)
export const currentImageIndex = ref(0)
export const activeTab = ref('detail')
export const selectedSku = ref(null)

export const productImages = computed(() => {
  if (!product.value) return []
  const images = []
  if (product.value.mainImage) {
    images.push(product.value.mainImage)
  }
  if (product.value.subImageList) {
    images.push(...product.value.subImageList)
  }
  return images.length > 0 ? images : ['https://via.placeholder.com/400x400']
})

export const selectSku = (sku) => {
  if (sku.stock > 0) {
    selectedSku.value = sku
  }
}

export const handleBuyNow = () => {
  if (!selectedSku.value && product.value.skuList && product.value.skuList.length > 0) {
    ElMessage.warning('请先选择商品规格')
    return
  }
  if (!selectedSku.value) {
    const sku = product.value.skuList?.[0] || null
    selectedSku.value = sku
  }
  if (selectedSku.value && selectedSku.value.stock < quantity.value) {
    ElMessage.warning('库存不足')
    return
  }
  router.push({
    path: '/order/confirm',
    query: {
      spuId: product.value.id,
      skuId: selectedSku.value?.id,
      quantity: quantity.value
    }
  })
}

export const handleAddToCart = () => {
  ElMessage.success('已加入购物车（购物车功能开发中）')
}

export const fetchData = async (productId) => {
  loading.value = true
  try {
    const res = await getProductDetail(productId)
    product.value = res
    if (res.skuList && res.skuList.length > 0) {
      selectedSku.value = res.skuList[0]
    }
  } catch (error) {
    console.error('获取商品详情失败:', error)
    ElMessage.error('获取商品详情失败')
  } finally {
    loading.value = false
  }
}

export const initData = (productId) => {
  fetchData(productId)
}