<template>
  <div class="customer-cart">
    <div class="cart-container">
      <div class="cart-header">
        <h2>购物车</h2>
        <span class="cart-count">共 {{ cartStore.totalCount }} 件商品</span>
      </div>

      <div class="cart-content" v-if="cartStore.items.length > 0">
        <div class="cart-list">
          <div class="invalid-section" v-if="cartStore.invalidItems.length > 0">
            <div class="invalid-header">
              <span>失效商品</span>
              <span class="clear-invalid" @click="handleClearInvalid">一键清空</span>
            </div>
            <div class="invalid-items">
              <div class="cart-item invalid" v-for="item in cartStore.invalidItems" :key="item.id">
                <el-image :src="item.image" class="item-image" fit="cover" />
                <div class="item-info">
                  <p class="item-name">{{ item.name }}</p>
                  <p class="item-spec">{{ item.skuSpec }}</p>
                  <span class="invalid-tag">已失效</span>
                </div>
                <div class="item-action">
                  <el-button type="text" @click="handleRemove(item.id)">删除</el-button>
                </div>
              </div>
            </div>
          </div>

          <div class="valid-section">
            <div class="cart-item" v-for="item in validItems" :key="item.id">
              <div class="item-checkbox">
                <el-checkbox
                  v-model="itemChecked[item.id]"
                  :checked="cartStore.checkedIds.includes(item.id)"
                  @change="handleToggleCheck(item.id)"
                />
              </div>
              <el-image :src="item.image" class="item-image" fit="cover" @click="goProductDetail(item.spuId)" />
              <div class="item-info">
                <p class="item-name" @click="goProductDetail(item.spuId)">{{ item.name }}</p>
                <p class="item-spec">{{ item.skuSpec }}</p>
                <div class="item-price">¥{{ item.price }}</div>
              </div>
              <div class="item-stock">
                <span v-if="item.stock < 10" class="stock-warning">仅剩{{ item.stock }}件</span>
              </div>
              <div class="item-quantity">
                <el-input-number
                  v-model="item.quantity"
                  :min="1"
                  :max="item.stock || 999"
                  controls-position="right"
                  @change="handleQuantityChange(item.id, item.quantity)"
                />
              </div>
              <div class="item-total">
                <span>¥{{ (item.price * item.quantity).toFixed(2) }}</span>
              </div>
              <div class="item-action">
                <el-button type="text" @click="handleRemove(item.id)">删除</el-button>
              </div>
            </div>
          </div>
        </div>

        <div class="cart-footer">
          <div class="footer-left">
            <el-checkbox
              v-model="allChecked"
              :checked="allItemsChecked"
              @change="handleCheckAll"
            >全选</el-checkbox>
            <span class="selected-info">已选 {{ cartStore.checkedCount }} 件商品</span>
          </div>
          <div class="footer-right">
            <div class="price-section">
              <span class="total-label">合计:</span>
              <span class="total-price">¥{{ cartStore.totalPrice.toFixed(2) }}</span>
              <span v-if="discountAmount > 0" class="discount-price">已优惠 ¥{{ discountAmount.toFixed(2) }}</span>
            </div>
            <el-button type="primary" size="large" :disabled="cartStore.checkedItems.length === 0" @click="handleCheckout">
              结算 ({{ cartStore.checkedCount }})
            </el-button>
          </div>
        </div>
      </div>

      <div class="empty-cart" v-else>
        <el-icon class="empty-icon"><ShoppingCart /></el-icon>
        <p>购物车是空的</p>
        <el-button type="primary" @click="goCategory">去逛逛</el-button>
      </div>

      <div class="recommend-section" v-if="cartStore.items.length > 0">
        <div class="recommend-header">
          <h3>猜你喜欢</h3>
        </div>
        <div class="recommend-list">
          <div class="recommend-item" v-for="product in recommendProducts" :key="product.id" @click="goProductDetail(product.id)">
            <el-image :src="product.mainImage" class="recommend-image" fit="cover" />
            <p class="recommend-name">{{ product.name }}</p>
            <p class="recommend-price">¥{{ product.minPrice }}</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import router from '@/router'
import { ElMessage } from 'element-plus'
import { ShoppingCart } from '@element-plus/icons-vue'
import { useCartStore } from '@/store/modules/cart'
import { useCustomerStore } from '@/store/modules/customer'
import { getProductList, getCartList, clearInvalidItems } from '@/api/customer'

const cartStore = useCartStore()
const customerStore = useCustomerStore()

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

const handleClearInvalid = async () => {
  if (!customerStore.isLoggedIn) {
    cartStore.clearInvalidItems()
    ElMessage.success('已清空失效商品')
    return
  }
  try {
    await clearInvalidItems()
    await fetchCartFromApi()
    ElMessage.success('已清空失效商品')
  } catch (error) {
    if (error.response?.status !== 401) {
      console.error('清空失效商品失败:', error)
      ElMessage.error('清空失效商品失败')
    }
  }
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
  if (!customerStore.isLoggedIn) return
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
    if (error.response?.status !== 401) {
      console.error('从后端加载购物车失败:', error)
    }
  }
}

onMounted(() => {
  cartStore.loadCart()
  fetchCartFromApi()
  fetchRecommendProducts()
})
</script>

<style scoped lang="scss">
@import './index.css';
</style>
