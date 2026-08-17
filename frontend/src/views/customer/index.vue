<template>
  <div class="customer-home">
    <div class="banner-section">
      <el-carousel :interval="4000" height="350px">
        <el-carousel-item v-for="(banner, index) in banners" :key="banner.id || index">
          <div class="banner-item" :style="{ background: banner.bgColor || 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' }">
            <div class="banner-content">
              <h2>{{ banner.title }}</h2>
              <p>{{ banner.subtitle || '限时特惠' }}</p>
              <el-button type="primary" @click="goProductList">{{ banner.buttonText || '立即抢购' }}</el-button>
            </div>
            <img :src="banner.imageUrl || banner.image" alt="" class="banner-image" />
          </div>
        </el-carousel-item>
      </el-carousel>
    </div>

    <div class="activity-section">
      <div class="activity-grid">
        <div class="activity-card seckill-card" @click="goSeckill">
          <el-icon><Clock /></el-icon>
          <span>限时秒杀</span>
          <div class="countdown">
            <span class="countdown-item">{{ seckillCountdown.hours }}</span>
            <span class="countdown-sep">:</span>
            <span class="countdown-item">{{ seckillCountdown.minutes }}</span>
            <span class="countdown-sep">:</span>
            <span class="countdown-item">{{ seckillCountdown.seconds }}</span>
          </div>
        </div>
        <div class="activity-card coupon-card" @click="goCoupon">
          <el-icon><Ticket /></el-icon>
          <span>优惠券中心</span>
        </div>
        <div class="activity-card new-card" @click="goNewProduct">
          <el-icon><Star /></el-icon>
          <span>新品首发</span>
        </div>
        <div class="activity-card hot-card" @click="goHotProduct">
          <el-icon><HotWater /></el-icon>
          <span>热门推荐</span>
        </div>
      </div>
    </div>

    <div class="category-section">
      <div class="section-header">
        <h2>商品分类</h2>
        <span class="more" @click="goCategory">更多</span>
      </div>
      <div class="category-grid">
        <div
          v-for="category in categoryList"
          :key="category.id"
          class="category-item"
          @click="goCategoryByType(category.id)"
        >
          <div class="category-icon" :style="{ background: category.color }">
            <el-icon><component :is="getCategoryIcon(category.name)" /></el-icon>
          </div>
          <span>{{ category.name }}</span>
        </div>
      </div>
    </div>

    <div class="new-product-section">
      <div class="section-header">
        <h2>新品首发</h2>
        <span class="more" @click="goNewProduct">查看更多</span>
      </div>
      <div class="product-scroll">
        <div class="product-card" v-for="product in newProducts" :key="product.id" @click="goProductDetail(product.id)">
          <el-image :src="product.mainImage" class="product-image" fit="cover" />
          <div class="product-info">
            <p class="product-name">{{ product.name }}</p>
            <p class="product-price">¥{{ product.minPrice }}</p>
            <p class="product-tag">新品</p>
          </div>
        </div>
      </div>
    </div>

    <div class="hot-product-section">
      <div class="section-header">
        <h2>热门推荐</h2>
        <span class="more" @click="goHotProduct">查看更多</span>
      </div>
      <div class="product-grid">
        <div class="product-card" v-for="product in hotProducts" :key="product.id" @click="goProductDetail(product.id)">
          <el-image :src="product.mainImage" class="product-image" fit="cover" />
          <div class="product-info">
            <p class="product-name">{{ product.name }}</p>
            <p class="product-price">¥{{ product.minPrice }}</p>
            <div class="product-footer">
              <span class="sale-count">销量 {{ product.saleCount }}</span>
              <span class="view-count">浏览 {{ product.viewCount }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="promotion-section">
      <div class="promotion-card">
        <div class="promotion-left">
          <h3>限时满减活动</h3>
          <p>满299减50，满499减100</p>
          <el-button type="primary" @click="goPromotion">立即抢购</el-button>
        </div>
        <div class="promotion-right">
          <img src="https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=shopping%20promotion%20banner%20with%20discount%20tags%20colorful&image_size=landscape_4_3" alt="促销活动" />
        </div>
      </div>
    </div>

    <div class="footer">
      <p>© 2026 B2C电商平台 版权所有</p>
    </div>
  </div>
</template>

<script setup>
import { onMounted, onUnmounted } from 'vue'
import { Clock, Ticket, Star, HotWater, Box, User, Monitor, VideoCamera, Coffee, Edit, Timer, ShoppingCart, Location } from '@element-plus/icons-vue'
import {
  banners,
  categoryList,
  newProducts,
  hotProducts,
  seckillCountdown,
  iconMap,
  goProductList,
  goCategory,
  goCategoryByType,
  goProductDetail,
  goSeckill,
  goCoupon,
  goNewProduct,
  goHotProduct,
  goPromotion,
  startCountdown,
  stopCountdown,
  fetchBanners,
  fetchCategories,
  fetchNewProducts,
  fetchHotProducts
} from './index.js'

const iconComponentMap = {
  Box,
  User,
  Monitor,
  VideoCamera,
  Coffee,
  Edit,
  Location,
  Timer,
  ShoppingCart
}

const getCategoryIcon = (name) => {
  return iconComponentMap[iconMap[name]] || ShoppingCart
}

onMounted(() => {
  startCountdown()
  fetchBanners()
  fetchCategories()
  fetchNewProducts()
  fetchHotProducts()
})

onUnmounted(() => {
  stopCountdown()
})
</script>

<style scoped lang="scss">
@import './index.css';
</style>