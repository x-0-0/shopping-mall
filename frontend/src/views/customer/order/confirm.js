import { ref, computed, onMounted, reactive } from 'vue'
import router from '@/router'
import { ElMessage } from 'element-plus'
import { MapLocation, ShoppingCart, Ticket, Wallet, ChatDotRound, CreditCard, Edit } from '@element-plus/icons-vue'
import { getAddresses, addAddress, getCouponList, createOrder, getProductDetail, getSkuInfo, generateOrderToken } from '@/api/customer'

export const addressList = ref([])
export const selectedAddressId = ref('')
export const showAddressModal = ref(false)
export const addressForm = reactive({
  name: '',
  phone: '',
  province: '',
  city: '',
  district: '',
  detail: '',
  isDefault: false
})
export const addressFormRef = ref(null)

export const addressRules = {
  name: [{ required: true, message: '请输入收货人姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  province: [{ required: true, message: '请选择省份', trigger: 'change' }],
  detail: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
}

export const orderItems = ref([])
export const availableCoupons = ref([])
export const selectedCouponId = ref('')
export const selectedCoupon = ref(null)
export const paymentMethod = ref('wechat')
export const remark = ref('')
export const orderToken = ref('')

export const subtotal = computed(() => {
  return orderItems.value.reduce((sum, item) => sum + item.price * item.quantity, 0)
})

export const shipping = computed(() => {
  return subtotal.value >= 99 ? 0 : 10
})

export const couponDiscount = computed(() => {
  if (selectedCoupon.value && subtotal.value >= selectedCoupon.value.minAmount) {
    return selectedCoupon.value.value
  }
  return 0
})

export const total = computed(() => {
  return subtotal.value + shipping.value - couponDiscount.value
})

export const selectAddress = (id) => {
  selectedAddressId.value = id
}

export const selectCoupon = (coupon) => {
  if (subtotal.value >= coupon.minAmount) {
    selectedCouponId.value = coupon.id
    selectedCoupon.value = coupon
  } else {
    ElMessage.warning(`还差 ¥${(coupon.minAmount - subtotal.value).toFixed(2)} 才能使用此优惠券`)
  }
}

export const handleAddAddress = async () => {
  const valid = await addressFormRef.value.validate()
  if (!valid) return
  try {
    await addAddress(addressForm)
    ElMessage.success('地址添加成功')
    showAddressModal.value = false
    await fetchAddressList()
  } catch (error) {
    ElMessage.error('添加地址失败')
  }
}

export const handleSubmitOrder = async () => {
  if (!selectedAddressId.value) {
    ElMessage.warning('请选择收货地址')
    return
  }
  if (!orderToken.value) {
    try {
      const tokenRes = await generateOrderToken()
      orderToken.value = tokenRes.data || tokenRes
    } catch (e) {
      ElMessage.error('获取订单令牌失败')
      return
    }
  }
  const orderData = {
    addressId: selectedAddressId.value,
    skuList: orderItems.value.map(item => ({
      spuId: item.spuId,
      skuId: item.skuId,
      quantity: item.quantity
    })),
    couponId: selectedCouponId.value || null,
    remark: remark.value,
    token: orderToken.value
  }
  try {
    const res = await createOrder(orderData)
    const orderId = res.data?.id || res.data?.orderId || res.id || res.orderId
    sessionStorage.setItem('orderId', orderId)
    sessionStorage.setItem('orderAmount', total.value.toString())
    router.push('/customer/order/pay')
  } catch (error) {
    orderToken.value = ''
    ElMessage.error('提交订单失败')
  }
}

export const fetchAddressList = async () => {
  try {
    const res = await getAddresses()
    addressList.value = res.list || res
    if (addressList.value.length > 0) {
      const defaultAddress = addressList.value.find(a => a.isDefault)
      selectedAddressId.value = defaultAddress ? defaultAddress.id : addressList.value[0].id
    }
  } catch (error) {
    console.error('获取地址列表失败:', error)
  }
}

export const fetchCouponList = async () => {
  try {
    const res = await getCouponList()
    availableCoupons.value = (res.list || res).filter(c => !c.used && c.status === 'active')
  } catch (error) {
    console.error('获取优惠券列表失败:', error)
  }
}

export const loadOrderItems = async () => {
  const items = sessionStorage.getItem('orderItems')
  if (items) {
    const cartItems = JSON.parse(items)
    if (cartItems.length === 0) {
      router.push('/customer/cart')
      return
    }
    orderItems.value = await Promise.all(cartItems.map(async item => {
      let name = '', image = '', price = 0, skuSpec = ''
      try {
        const skuRes = await getSkuInfo(item.skuId)
        if (skuRes) {
          name = skuRes.skuName || ''
          image = skuRes.image || ''
          price = skuRes.price || 0
          skuSpec = skuRes.specValues || ''
        }
      } catch (e) {
        try {
          const spuRes = await getProductDetail(item.spuId)
          if (spuRes) {
            name = spuRes.name || ''
            image = spuRes.mainImage || ''
            price = spuRes.minPrice || 0
          }
        } catch (se) {
          console.error('获取商品信息失败:', se)
        }
      }
      return {
        ...item,
        name,
        image,
        price,
        skuSpec
      }
    }))
  } else {
    router.push('/customer/cart')
  }
}

onMounted(() => {
  loadOrderItems()
  fetchAddressList()
  fetchCouponList()
})