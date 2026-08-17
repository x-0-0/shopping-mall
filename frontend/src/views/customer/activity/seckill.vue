<template>
  <div class="seckill-page">
    <div class="seckill-header">
      <div class="header-bg"></div>
      <div class="header-content">
        <h1>限时秒杀</h1>
        <div class="countdown">
          <span class="countdown-label">距结束</span>
          <div class="countdown-box">
            <span class="time-item">{{ hours }}</span>
            <span class="time-separator">:</span>
            <span class="time-item">{{ minutes }}</span>
            <span class="time-separator">:</span>
            <span class="time-item">{{ seconds }}</span>
          </div>
        </div>
      </div>
    </div>

    <div class="seckill-content">
      <div class="seckill-list">
        <div class="seckill-item" v-for="item in seckillProducts" :key="item.id">
          <div class="item-image-wrapper">
            <el-image :src="item.image" class="item-image" fit="cover" @click="goProductDetail(item.spuId)" />
            <span class="seckill-tag">秒杀</span>
          </div>
          <div class="item-info">
            <p class="item-name" @click="goProductDetail(item.spuId)">{{ item.name }}</p>
            <p class="item-spec">{{ item.skuSpec }}</p>
            <div class="price-row">
              <span class="seckill-price">¥{{ item.seckillPrice }}</span>
              <span class="original-price">¥{{ item.originalPrice }}</span>
              <span class="discount">省¥{{ (item.originalPrice - item.seckillPrice).toFixed(0) }}</span>
            </div>
            <div class="stock-row">
              <span class="stock-label">剩余库存</span>
              <span class="stock-count">{{ item.stock }}</span>
              <span class="stock-progress">
                <span class="progress-bar" :style="{ width: (item.stock / item.totalStock * 100) + '%' }"></span>
              </span>
            </div>
            <el-button type="primary" :disabled="item.stock === 0" @click="handleBuy(item)">
              {{ item.stock === 0 ? '已抢光' : '立即抢购' }}
            </el-button>
          </div>
        </div>
      </div>

      <div class="empty-state" v-if="seckillProducts.length === 0">
        <el-icon class="empty-icon"><Clock /></el-icon>
        <p>暂无秒杀商品</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import {
  seckillProducts,
  hours,
  minutes,
  seconds,
  goProductDetail,
  handleBuy
} from './seckill.js'
import { Clock } from '@element-plus/icons-vue'
</script>

<style scoped lang="scss">
@import './seckill.css';
</style>