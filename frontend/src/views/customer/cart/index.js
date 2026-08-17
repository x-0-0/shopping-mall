import { ref, computed, onMounted } from 'vue'
import router from '@/router'
import { ElMessage } from 'element-plus'
import { useCartStore } from '@/store/modules/cart'
import { getProductList, getCartList } from '@/api/customer'
const cartStore = useCartStore()

const itemChecked = ref({})
const recommendProducts = ref([])

const validItems = computed(() => {
  return cartStore.items.filter(item => item.stock && item.stock > 0)
})

const allItemsChecked = computed(() => {
  const validIds = validItems.value.map(item => item.id)
  if (validIds.length === 0) return false
  return validIds.every(id => cartStore.checkedIds.includes(id))
})

const allChecked = ref(false)

const discountAmount = computed(() => {
  return Math.min(cartStore.totalPrice * 0.1, 50)
})

const handleToggleCheck = (id) => {
  cartStore.toggleCheck(id)
}

const handleCheckAll = (checked) => {
  if (checked) {
    cartStore.checkAll()
  } else {
    cartStore.uncheckAll()
  }
}

const handleQuantityChange = (id, quantity) => {
  cartStore.updateQuantity(id, quantity)
}

const handleRemove = (id) => {
  cartStore.removeItem(id)
  ElMessage.success('已删除商品')
}

const handleClearInvalid = () => {
  cartStore.clearInvalidItems()
  ElMessage.success('已清空失效商品')
}

const handleCheckout = () => {
  const checkedItems = cartStore.checkedItems
  if (checkedItems.length === 0) {
    ElMessage.warning('请选择商品')
    return
  }
  const orderItems = checkedItems.map(item => ({
    spuId: item.spuId,
    skuId: item.skuId,
    quantity: item.quantity
  }))
  sessionStorage.setItem('orderItems', JSON.stringify(orderItems))
  router.push('/customer/order/confirm')
}

const goProductDetail = (id) => {
  router.push(`/customer/product/detail/${id}`)
}

const goCategory = () => {
  router.push('/customer/category')
}

const fetchRecommendProducts = async () => {
  try {
    const res = await getProductList({ pageSize: 6 })
    recommendProducts.value = res.list || res.records || []
  } catch (error) {
    console.error('获取推荐商品失败:', error)
  }
}

const fetchCartFromApi = async () => {
  try {
    const res = await getCartList()
    const data = res.items || res.list || []
    if (data.length > 0) {
      cartStore.items = data.map(item => ({
        id: item.id,
        spuId: item.spuId,
        skuId: item.skuId,
        name: item.productName || item.name,
        image: item.productImage || item.image,
        skuSpec: item.specValues || item.skuSpec || '',
        price: item.price,
        stock: item.stock || 0,
        quantity: item.quantity,
        checked: item.checked === 1,
        isValid: item.isValid
      }))
      cartStore.checkedIds = cartStore.items.filter(item => item.checked).map(item => item.id)
    }
  } catch (error) {
    console.error('从后端加载购物车失败:', error)
  }
}

onMounted(() => {
  cartStore.loadCart()
  fetchCartFromApi()
  fetchRecommendProducts()
})

export {
  itemChecked,
  recommendProducts,
  validItems,
  allItemsChecked,
  allChecked,
  discountAmount,
  handleToggleCheck,
  handleCheckAll,
  handleQuantityChange,
  handleRemove,
  handleClearInvalid,
  handleCheckout,
  goProductDetail,
  goCategory
}