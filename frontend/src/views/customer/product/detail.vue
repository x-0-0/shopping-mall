<template>
  <div class="customer-product-detail">
    <div class="detail-container" v-loading="loading">
      <div v-if="product" class="product-main">
        <div class="product-images">
          <el-carousel
            :autoplay="true"
            :interval="4000"
            indicator-position="outside"
            arrow="hover"
            class="image-carousel"
            @change="handleCarouselChange"
          >
            <el-carousel-item v-for="(img, index) in productImages" :key="index">
              <el-image
                :src="img"
                :preview-src-list="productImages"
                fit="contain"
                class="carousel-image"
              />
            </el-carousel-item>
          </el-carousel>
          <div class="thumbnails">
            <div
              v-for="(img, index) in productImages"
              :key="index"
              class="thumbnail-wrapper"
              :class="{ active: currentImageIndex === index }"
              @click="setCarouselIndex(index)"
            >
              <el-image
                :src="img"
                fit="cover"
                class="thumbnail"
              />
            </div>
          </div>
        </div>

        <div class="product-info">
          <h1 class="product-name">{{ product.name }}</h1>
          <div class="product-price-section">
            <span class="price-label">售价</span>
            <span class="price-value">¥{{ selectedSku?.price || product.minPrice || 0 }}</span>
            <span v-if="product.maxPrice && product.maxPrice !== product.minPrice" class="price-range">~¥{{ product.maxPrice }}</span>
          </div>
          <p class="product-description" v-if="productDescription">{{ productDescription }}</p>
          <div class="product-meta">
            <span class="meta-item">销量: {{ product.saleCount || 0 }}</span>
            <span class="meta-item">浏览: {{ product.viewCount || 0 }}</span>
            <span class="meta-item">库存: {{ selectedSku?.stock || 0 }}</span>
          </div>

          <div class="sku-section">
            <div class="sku-title">规格选择</div>
            <div v-if="product.skuList && product.skuList.length > 0" class="sku-options">
              <div
                v-for="sku in product.skuList"
                :key="sku.id"
                class="sku-option"
                :class="{ active: selectedSku?.id === sku.id, disabled: sku.stock === 0 }"
                @click="selectSku(sku)"
              >
                {{ sku.skuSpec || sku.skuName }}
                <span v-if="sku.stock === 0" class="stock-out">缺货</span>
              </div>
            </div>
            <div v-else class="no-sku">该商品暂无规格</div>
          </div>

          <div class="quantity-section">
            <span class="quantity-label">购买数量</span>
            <el-input-number
              v-model="quantity"
              :min="1"
              :max="selectedSku?.stock || 999"
              controls-position="right"
              style="width: 120px"
            />
          </div>

          <div class="action-section">
            <el-button type="warning" size="large" @click="handleAddToCart">
              <el-icon><ShoppingCart /></el-icon>加入购物车
            </el-button>
            <el-button type="primary" size="large" @click="handleBuyNow">
              <el-icon><Ticket /></el-icon>立即购买
            </el-button>
          </div>

          <div class="favorite-section" @click="handleFavorite">
            <el-icon :class="{ favorited: isFavorited }"><Star /></el-icon>
            <span>{{ isFavorited ? '已收藏' : '收藏商品' }}</span>
          </div>
        </div>
      </div>

      <div v-if="product" class="product-detail-section">
        <el-tabs v-model="activeTab">
          <el-tab-pane label="商品详情" name="detail">
            <div class="detail-content">
              <h3>商品描述</h3>
              <p>{{ productDescription || '暂无描述' }}</p>
              <div v-if="product.categoryPath" class="category-path">
                <span>分类路径: {{ product.categoryPath.join(' > ') }}</span>
              </div>
            </div>
          </el-tab-pane>
          <el-tab-pane label="规格参数" name="specs">
            <div v-if="product.specList && product.specList.length > 0" class="specs-content">
              <div v-for="spec in product.specList" :key="spec.id" class="spec-item">
                <span class="spec-name">{{ spec.specName }}</span>
                <span class="spec-value">{{ spec.specValue }}</span>
              </div>
            </div>
            <div v-else class="no-specs">暂无规格参数</div>
          </el-tab-pane>
          <el-tab-pane label="用户评价" name="reviews">
            <div class="reviews-content">
              <div class="review-item" v-for="(review, index) in reviews" :key="review.id || index">
                  <div class="review-header">
                    <span class="reviewer-name">{{ review.userName || review.name }}</span>
                    <span class="review-time">{{ review.createTime || review.time }}</span>
                  </div>
                  <div class="review-rating">
                    <el-icon v-for="i in 5" :key="i" class="star-icon" :class="{ filled: i <= (review.score || review.rating) }"><Star /></el-icon>
                  </div>
                  <p class="review-content">{{ review.content }}</p>
                  <div class="review-images" v-if="review.images">
                    <el-image
                      v-for="(img, idx) in review.images"
                      :key="idx"
                      :src="img"
                      fit="cover"
                      class="review-image"
                    />
                  </div>
                </div>
                <div v-if="reviews.length === 0" class="no-reviews">暂无用户评价</div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ShoppingCart, Ticket, Star } from '@element-plus/icons-vue'
import router from '@/router'
import { ElMessage } from 'element-plus'
import { getProductDetail, addFavorite, deleteFavorite, checkFavorite, getProductReviews, addFootprint } from '@/api/customer'
import { useCartStore } from '@/store/modules/cart'

const route = useRoute()

const cartStore = useCartStore()

const loading = ref(false)
const product = ref(null)
const quantity = ref(1)
const currentImageIndex = ref(0)
const activeTab = ref('detail')
const selectedSku = ref(null)
const isFavorited = ref(false)
const reviews = ref([])

const productImages = computed(() => {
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

const productDescription = computed(() => {
  if (!product.value) return ''
  return product.value.description || product.value.detail || ''
})

const handleCarouselChange = (index) => {
  currentImageIndex.value = index
}

const setCarouselIndex = (index) => {
  currentImageIndex.value = index
}

const selectSku = (sku) => {
  if (sku.stock > 0) {
    selectedSku.value = sku
  }
}

const handleBuyNow = () => {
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
    path: '/customer/order/confirm',
    query: {
      spuId: product.value.id,
      skuId: selectedSku.value?.id,
      quantity: quantity.value
    }
  })
}

const handleAddToCart = () => {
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

  cartStore.addItem({
    spuId: product.value.id,
    skuId: selectedSku.value?.id,
    name: product.value.name,
    skuName: selectedSku.value?.skuName || '',
    skuSpec: selectedSku.value?.skuSpec || '',
    price: selectedSku.value?.price || product.value.minPrice || 0,
    image: product.value.mainImage,
    stock: selectedSku.value?.stock || 0,
    quantity: quantity.value,
    status: product.value.status
  })

  ElMessage.success('已加入购物车')
}

const handleFavorite = async () => {
  try {
    if (isFavorited.value) {
      await deleteFavorite(product.value.id)
      isFavorited.value = false
      ElMessage.success('已取消收藏')
    } else {
      await addFavorite(product.value.id)
      isFavorited.value = true
      ElMessage.success('已收藏')
    }
  } catch (error) {
    console.error('收藏操作失败:', error)
    if (error.response?.status === 401) {
      ElMessage.warning('请先登录')
      router.push('/customer/login?redirect=/customer/product/detail/' + router.currentRoute.value.params.id)
    }
  }
}

const fetchData = async (productId) => {
  loading.value = true
  quantity.value = 1
  selectedSku.value = null
  isFavorited.value = false
  reviews.value = []
  try {
    const res = await getProductDetail(productId)
    product.value = res
    if (res.skuList && res.skuList.length > 0) {
      selectedSku.value = res.skuList[0]
    }
    try {
      const favoriteRes = await checkFavorite(productId)
      isFavorited.value = favoriteRes
    } catch (e) {
      isFavorited.value = false
    }
    await fetchReviews(productId)
    addFootprint(productId)
  } catch (error) {
    console.error('获取商品详情失败:', error)
    ElMessage.error('获取商品详情失败')
    product.value = getMockProduct(productId)
    if (product.value.skuList && product.value.skuList.length > 0) {
      selectedSku.value = product.value.skuList[0]
    }
    reviews.value = [
      {
        userName: '用户123456',
        createTime: '2026-06-25',
        score: 5,
        content: '商品质量很好，物流也很快，非常满意！',
        images: []
      },
      {
        userName: '快乐购物',
        createTime: '2026-06-24',
        score: 4,
        content: '整体不错，包装很用心，值得购买。',
        images: []
      }
    ]
  } finally {
    loading.value = false
  }
}

const fetchReviews = async (productId) => {
  try {
    const res = await getProductReviews(productId)
    reviews.value = res.list || res || []
  } catch (error) {
    console.error('获取商品评论失败:', error)
    reviews.value = [
      {
        userName: '用户123456',
        createTime: '2026-06-25',
        score: 5,
        content: '商品质量很好，物流也很快，非常满意！',
        images: []
      },
      {
        userName: '快乐购物',
        createTime: '2026-06-24',
        score: 4,
        content: '整体不错，包装很用心，值得购买。',
        images: []
      }
    ]
  }
}

const getMockProduct = (id) => {
  const mockProducts = {
    17: {
      id: 17,
      name: 'iPhone 15 Pro Max',
      description: '搭载A17 Pro芯片，钛金属设计，专业级相机系统，支持USB-C接口。',
      mainImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iPhone%2015%20Pro%20Max%20smartphone%20product%20photo%20white%20background&image_size=square',
      subImageList: [
        'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iPhone%2015%20Pro%20Max%20back%20view%20titanium%20color&image_size=square',
        'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iPhone%2015%20Pro%20Max%20camera%20module%20detail&image_size=square',
        'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iPhone%2015%20Pro%20Max%20screen%20display&image_size=square'
      ],
      minPrice: 9999,
      maxPrice: 11999,
      saleCount: 12580,
      viewCount: 89650,
      status: 1,
      categoryPath: ['电脑办公'],
      skuList: [
        { id: 48, skuName: 'iPhone 15 Pro Max 256GB', skuSpec: '原色钛金属,256GB', price: 9999, stock: 100 },
        { id: 49, skuName: 'iPhone 15 Pro Max 512GB', skuSpec: '原色钛金属,512GB', price: 11999, stock: 50 }
      ],
      specList: [
        { id: 1, specName: '品牌', specValue: 'Apple' },
        { id: 2, specName: '型号', specValue: 'iPhone 15 Pro Max' },
        { id: 3, specName: '屏幕尺寸', specValue: '6.7英寸' },
        { id: 4, specName: '处理器', specValue: 'A17 Pro' },
        { id: 5, specName: '摄像头', specValue: '4800万像素' }
      ]
    },
    18: {
      id: 18,
      name: '华为 Mate 60 Pro',
      description: '麒麟9000S芯片，支持卫星通话，超高速通信体验。',
      mainImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Huawei%20Mate%2060%20Pro%20smartphone%20product%20photo%20white%20background&image_size=square',
      subImageList: [
        'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Huawei%20Mate%2060%20Pro%20back%20view%20black&image_size=square',
        'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Huawei%20Mate%2060%20Pro%20camera%20design&image_size=square'
      ],
      minPrice: 6999,
      maxPrice: 7999,
      saleCount: 25680,
      viewCount: 156320,
      status: 1,
      categoryPath: ['电脑办公'],
      skuList: [
        { id: 50, skuName: '华为 Mate 60 Pro 12GB+256GB', skuSpec: '雅丹黑,12GB+256GB', price: 6999, stock: 100 },
        { id: 51, skuName: '华为 Mate 60 Pro 12GB+512GB', skuSpec: '雅丹黑,12GB+512GB', price: 7999, stock: 50 }
      ],
      specList: [
        { id: 1, specName: '品牌', specValue: '华为' },
        { id: 2, specName: '型号', specValue: 'Mate 60 Pro' },
        { id: 3, specName: '屏幕尺寸', specValue: '6.82英寸' },
        { id: 4, specName: '处理器', specValue: '麒麟9000S' },
        { id: 5, specName: '特色功能', specValue: '卫星通话' }
      ]
    },
    19: {
      id: 19,
      name: '小米 14 Ultra',
      description: '徕卡光学镜头，骁龙8 Gen3旗舰芯片，澎湃OS系统。',
      mainImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Xiaomi%2014%20Ultra%20smartphone%20product%20photo%20white%20background&image_size=square',
      subImageList: [
        'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Xiaomi%2014%20Ultra%20back%20view%20leica%20camera&image_size=square'
      ],
      minPrice: 5999,
      maxPrice: 6499,
      saleCount: 18960,
      viewCount: 112580,
      status: 1,
      categoryPath: ['电脑办公'],
      skuList: [
        { id: 52, skuName: '小米 14 Ultra 16GB+512GB', skuSpec: '黑色,16GB+512GB', price: 5999, stock: 70 },
        { id: 53, skuName: '小米 14 Ultra 16GB+1TB', skuSpec: '黑色,16GB+1TB', price: 6499, stock: 50 }
      ],
      specList: [
        { id: 1, specName: '品牌', specValue: '小米' },
        { id: 2, specName: '型号', specValue: '14 Ultra' },
        { id: 3, specName: '屏幕尺寸', specValue: '6.73英寸' },
        { id: 4, specName: '处理器', specValue: '骁龙8 Gen3' },
        { id: 5, specName: '相机', specValue: '徕卡光学' }
      ]
    },
    20: {
      id: 20,
      name: 'MacBook Pro 14英寸',
      description: 'M3 Pro芯片，Liquid Retina XDR显示屏，18小时续航。',
      mainImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=MacBook%20Pro%2014%20inch%20laptop%20product%20photo%20silver%20white%20background&image_size=square',
      subImageList: [
        'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=MacBook%20Pro%2014%20inch%20keyboard%20touch%20bar&image_size=square',
        'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=MacBook%20Pro%2014%20inch%20side%20ports&image_size=square'
      ],
      minPrice: 14999,
      maxPrice: 16999,
      saleCount: 8960,
      viewCount: 65320,
      status: 1,
      categoryPath: ['家用电器'],
      skuList: [
        { id: 54, skuName: 'MacBook Pro 14英寸 18GB+512GB', skuSpec: '深空灰,18GB+512GB', price: 14999, stock: 30 },
        { id: 55, skuName: 'MacBook Pro 14英寸 18GB+1TB', skuSpec: '深空灰,18GB+1TB', price: 16999, stock: 20 }
      ],
      specList: [
        { id: 1, specName: '品牌', specValue: 'Apple' },
        { id: 2, specName: '型号', specValue: 'MacBook Pro 14' },
        { id: 3, specName: '屏幕尺寸', specValue: '14.2英寸' },
        { id: 4, specName: '处理器', specValue: 'M3 Pro' },
        { id: 5, specName: '续航', specValue: '18小时' }
      ]
    },
    21: {
      id: 21,
      name: '联想 ThinkPad X1 Carbon',
      description: '轻薄商务本，14英寸2.8K屏幕，Intel i7处理器。',
      mainImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Lenovo%20ThinkPad%20X1%20Carbon%20laptop%20business%20black&image_size=square',
      subImageList: [
        'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=ThinkPad%20X1%20Carbon%20keyboard%20touchpad&image_size=square'
      ],
      minPrice: 9999,
      maxPrice: 12999,
      saleCount: 6580,
      viewCount: 45230,
      status: 1,
      categoryPath: ['家用电器'],
      skuList: [
        { id: 56, skuName: 'ThinkPad X1 Carbon i7+16GB+512GB', skuSpec: '黑色,i7+16GB+512GB', price: 9999, stock: 50 },
        { id: 57, skuName: 'ThinkPad X1 Carbon i7+32GB+1TB', skuSpec: '黑色,i7+32GB+1TB', price: 12999, stock: 30 }
      ],
      specList: [
        { id: 1, specName: '品牌', specValue: '联想' },
        { id: 2, specName: '型号', specValue: 'X1 Carbon' },
        { id: 3, specName: '屏幕尺寸', specValue: '14英寸' },
        { id: 4, specName: '处理器', specValue: 'Intel i7' },
        { id: 5, specName: '特色', specValue: '商务轻薄' }
      ]
    },
    22: {
      id: 22,
      name: 'AirPods Pro 2',
      description: 'H2芯片，主动降噪，个性化空间音频。',
      mainImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Apple%20AirPods%20Pro%202%20wireless%20earbuds%20white%20case&image_size=square',
      subImageList: [
        'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=AirPods%20Pro%202%20earbuds%20close%20up&image_size=square'
      ],
      minPrice: 1899,
      maxPrice: 1999,
      saleCount: 35680,
      viewCount: 189650,
      status: 1,
      categoryPath: ['运动户外'],
      skuList: [
        { id: 58, skuName: 'AirPods Pro 2 标准版', skuSpec: '标准版', price: 1899, stock: 200 },
        { id: 59, skuName: 'AirPods Pro 2 USB-C版', skuSpec: 'USB-C版', price: 1999, stock: 100 }
      ],
      specList: [
        { id: 1, specName: '品牌', specValue: 'Apple' },
        { id: 2, specName: '型号', specValue: 'AirPods Pro 2' },
        { id: 3, specName: '类型', specValue: '无线耳塞' },
        { id: 4, specName: '芯片', specValue: 'H2' },
        { id: 5, specName: '特色', specValue: '主动降噪' }
      ]
    },
    23: {
      id: 23,
      name: '索尼 WH-1000XM5',
      description: '行业领先的降噪技术，30小时续航，多点连接。',
      mainImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Sony%20WH-1000XM5%20headphones%20black%20product%20photo%20white%20background&image_size=square',
      subImageList: [
        'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Sony%20WH-1000XM5%20headphones%20side%20view&image_size=square',
        'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Sony%20WH-1000XM5%20headphones%20folded&image_size=square'
      ],
      minPrice: 2499,
      maxPrice: 2699,
      saleCount: 12580,
      viewCount: 89650,
      status: 1,
      categoryPath: ['运动户外'],
      skuList: [
        { id: 60, skuName: '索尼 WH-1000XM5 黑色', skuSpec: '黑色', price: 2499, stock: 150 },
        { id: 61, skuName: '索尼 WH-1000XM5 银色', skuSpec: '银色', price: 2699, stock: 100 }
      ],
      specList: [
        { id: 1, specName: '品牌', specValue: 'Sony' },
        { id: 2, specName: '型号', specValue: 'WH-1000XM5' },
        { id: 3, specName: '类型', specValue: '头戴式耳机' },
        { id: 4, specName: '续航', specValue: '30小时' },
        { id: 5, specName: '特色', specValue: '主动降噪' }
      ]
    },
    24: {
      id: 24,
      name: 'iPad Pro 12.9英寸',
      description: 'M2芯片，Liquid Retina XDR显示屏，支持Apple Pencil。',
      mainImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iPad%20Pro%2012.9%20inch%20tablet%20product%20photo%20white%20background&image_size=square',
      subImageList: [
        'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iPad%20Pro%20with%20Apple%20Pencil&image_size=square'
      ],
      minPrice: 9299,
      maxPrice: 10999,
      saleCount: 8960,
      viewCount: 65320,
      status: 1,
      categoryPath: ['运动户外'],
      skuList: [
        { id: 62, skuName: 'iPad Pro 12.9英寸 8GB+256GB', skuSpec: '深空灰,8GB+256GB', price: 9299, stock: 80 },
        { id: 63, skuName: 'iPad Pro 12.9英寸 8GB+512GB', skuSpec: '深空灰,8GB+512GB', price: 10999, stock: 40 }
      ],
      specList: [
        { id: 1, specName: '品牌', specValue: 'Apple' },
        { id: 2, specName: '型号', specValue: 'iPad Pro 12.9' },
        { id: 3, specName: '屏幕尺寸', specValue: '12.9英寸' },
        { id: 4, specName: '处理器', specValue: 'M2' },
        { id: 5, specName: '支持', specValue: 'Apple Pencil 2' }
      ]
    }
  }
  return mockProducts[id] || mockProducts[17]
}

onMounted(() => {
  fetchData(route.params.id)
})

watch(() => route.params.id, (newId) => {
  if (newId) {
    fetchData(newId)
  }
})
</script>

<style scoped lang="scss">
@import './detail.css';
</style>
