import { ref } from 'vue'
import router from '@/router'
import { getProductList, getBannerList, getCategoryTree } from '@/api/customer'

export const banners = ref([])

export const categoryList = ref([])

export const newProducts = ref([])
export const hotProducts = ref([])

export const seckillCountdown = ref({
  hours: '02',
  minutes: '35',
  seconds: '48'
})

let countdownTimer = null

export const iconMap = {
  '女装': 'Box',
  '男装': 'User',
  '数码': 'Monitor',
  '家电': 'VideoCamera',
  '食品': 'Coffee',
  '美妆': 'Edit',
  '家居': 'Location',
  '运动': 'Timer'
}

export const getCategoryIcon = (name) => {
  return iconMap[name] || 'ShoppingCart'
}

export const startCountdown = () => {
  countdownTimer = setInterval(() => {
    let hours = parseInt(seckillCountdown.value.hours)
    let minutes = parseInt(seckillCountdown.value.minutes)
    let seconds = parseInt(seckillCountdown.value.seconds)

    if (seconds > 0) {
      seconds--
    } else if (minutes > 0) {
      minutes--
      seconds = 59
    } else if (hours > 0) {
      hours--
      minutes = 59
      seconds = 59
    }

    seckillCountdown.value.hours = hours.toString().padStart(2, '0')
    seckillCountdown.value.minutes = minutes.toString().padStart(2, '0')
    seckillCountdown.value.seconds = seconds.toString().padStart(2, '0')
  }, 1000)
}

export const stopCountdown = () => {
  if (countdownTimer) {
    clearInterval(countdownTimer)
    countdownTimer = null
  }
}

export const fetchBanners = async () => {
  try {
    const res = await getBannerList()
    banners.value = res || []
  } catch (error) {
    console.error('获取轮播图失败:', error)
  }
}

export const fetchCategories = async () => {
  try {
    const res = await getCategoryTree()
    const tree = res || []
    categoryList.value = tree.slice(0, 8).map(cat => ({
      id: cat.id,
      name: cat.name,
      color: cat.color || ['#ff9a9e', '#a18cd1', '#fbc2eb', '#84fab0', '#8fd3f4', '#ffecd2', '#fcb69f', '#e0c3fc'][categoryList.value.length % 8]
    }))
  } catch (error) {
    console.error('获取分类失败:', error)
    categoryList.value = [
      { id: 1, name: '女装', color: '#ff9a9e' },
      { id: 2, name: '男装', color: '#a18cd1' },
      { id: 3, name: '数码', color: '#fbc2eb' },
      { id: 4, name: '家电', color: '#84fab0' },
      { id: 5, name: '食品', color: '#8fd3f4' },
      { id: 6, name: '美妆', color: '#ffecd2' },
      { id: 7, name: '家居', color: '#fcb69f' },
      { id: 8, name: '运动', color: '#e0c3fc' }
    ]
  }
}

export const fetchNewProducts = async () => {
  try {
    const res = await getProductList({ sortField: 'new', pageSize: 6 })
    newProducts.value = res.list || res.records || []
  } catch (error) {
    console.error('获取新品列表失败:', error)
    newProducts.value = [
      {
        id: 17,
        name: 'iPhone 15 Pro Max',
        mainImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iPhone%2015%20Pro%20Max%20smartphone%20product%20photo%20white%20background&image_size=square',
        minPrice: 9999,
        saleCount: 12580,
        viewCount: 89650
      },
      {
        id: 18,
        name: '华为 Mate 60 Pro',
        mainImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Huawei%20Mate%2060%20Pro%20smartphone%20product%20photo%20white%20background&image_size=square',
        minPrice: 6999,
        saleCount: 25680,
        viewCount: 156320
      },
      {
        id: 19,
        name: '小米 14 Ultra',
        mainImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Xiaomi%2014%20Ultra%20smartphone%20product%20photo%20white%20background&image_size=square',
        minPrice: 5999,
        saleCount: 18960,
        viewCount: 112580
      },
      {
        id: 20,
        name: 'MacBook Pro 14英寸',
        mainImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=MacBook%20Pro%2014%20inch%20laptop%20product%20photo%20silver%20white%20background&image_size=square',
        minPrice: 14999,
        saleCount: 8960,
        viewCount: 65320
      },
      {
        id: 21,
        name: '联想 ThinkPad X1 Carbon',
        mainImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Lenovo%20ThinkPad%20X1%20Carbon%20laptop%20business%20black&image_size=square',
        minPrice: 9999,
        saleCount: 6580,
        viewCount: 45230
      },
      {
        id: 22,
        name: 'AirPods Pro 2',
        mainImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Apple%20AirPods%20Pro%202%20wireless%20earbuds%20white%20case&image_size=square',
        minPrice: 1899,
        saleCount: 35680,
        viewCount: 189650
      }
    ]
  }
}

export const fetchHotProducts = async () => {
  try {
    const res = await getProductList({ sortField: 'sale', pageSize: 8 })
    hotProducts.value = res.list || res.records || []
  } catch (error) {
    console.error('获取热门商品失败:', error)
    hotProducts.value = [
      {
        id: 22,
        name: 'AirPods Pro 2',
        mainImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Apple%20AirPods%20Pro%202%20wireless%20earbuds%20white%20case&image_size=square',
        minPrice: 1899,
        saleCount: 35680,
        viewCount: 189650
      },
      {
        id: 18,
        name: '华为 Mate 60 Pro',
        mainImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Huawei%20Mate%2060%20Pro%20smartphone%20product%20photo%20white%20background&image_size=square',
        minPrice: 6999,
        saleCount: 25680,
        viewCount: 156320
      },
      {
        id: 19,
        name: '小米 14 Ultra',
        mainImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Xiaomi%2014%20Ultra%20smartphone%20product%20photo%20white%20background&image_size=square',
        minPrice: 5999,
        saleCount: 18960,
        viewCount: 112580
      },
      {
        id: 23,
        name: '索尼 WH-1000XM5',
        mainImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Sony%20WH-1000XM5%20headphones%20black%20product%20photo%20white%20background&image_size=square',
        minPrice: 2499,
        saleCount: 12580,
        viewCount: 89650
      },
      {
        id: 17,
        name: 'iPhone 15 Pro Max',
        mainImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iPhone%2015%20Pro%20Max%20smartphone%20product%20photo%20white%20background&image_size=square',
        minPrice: 9999,
        saleCount: 12580,
        viewCount: 89650
      },
      {
        id: 24,
        name: 'iPad Pro 12.9英寸',
        mainImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iPad%20Pro%2012.9%20inch%20tablet%20product%20photo%20white%20background&image_size=square',
        minPrice: 9299,
        saleCount: 8960,
        viewCount: 65320
      },
      {
        id: 20,
        name: 'MacBook Pro 14英寸',
        mainImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=MacBook%20Pro%2014%20inch%20laptop%20product%20photo%20silver%20white%20background&image_size=square',
        minPrice: 14999,
        saleCount: 8960,
        viewCount: 65320
      },
      {
        id: 21,
        name: '联想 ThinkPad X1 Carbon',
        mainImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Lenovo%20ThinkPad%20X1%20Carbon%20laptop%20business%20black&image_size=square',
        minPrice: 9999,
        saleCount: 6580,
        viewCount: 45230
      }
    ]
  }
}

export const goProductList = () => {
  router.push('/customer/category')
}

export const goCategory = () => {
  router.push('/customer/category')
}

export const goCategoryByType = (id) => {
  router.push({ path: '/customer/category', query: { categoryId: id } })
}

export const goProductDetail = (id) => {
  router.push(`/customer/product/detail/${id}`)
}

export const goSeckill = () => {
  router.push('/customer/seckill')
}

export const goCoupon = () => {
  router.push('/customer/coupon')
}

export const goNewProduct = () => {
  router.push({ path: '/customer/category', query: { sort: 'new' } })
}

export const goHotProduct = () => {
  router.push({ path: '/customer/category', query: { sort: 'sale' } })
}

export const goPromotion = () => {
  router.push('/customer/category')
}