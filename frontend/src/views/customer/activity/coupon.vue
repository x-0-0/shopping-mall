<template>
  <div class="coupon-page">
    <div class="page-header">
      <h2>优惠券中心</h2>
    </div>

    <div class="tabs-container">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="可领取" name="available" />
        <el-tab-pane label="已领取" name="owned" />
      </el-tabs>
    </div>

    <div class="coupon-content" v-if="activeTab === 'available'">
      <div class="coupon-grid" v-if="availableCoupons.length > 0">
        <div class="coupon-card" v-for="coupon in availableCoupons" :key="coupon.id">
          <div class="coupon-left">
            <span class="coupon-value">¥{{ coupon.amount }}</span>
            <span class="coupon-condition">满{{ coupon.minPoint }}可用</span>
          </div>
          <div class="coupon-right">
            <span class="coupon-name">{{ coupon.name }}</span>
            <span class="coupon-date">{{ formatDate(coupon.startTime) }} - {{ formatDate(coupon.endTime) }}</span>
            <span class="coupon-desc">{{ coupon.note || '全场通用' }}</span>
            <el-button type="primary" size="small" @click="handleReceive(coupon)">领取</el-button>
          </div>
        </div>
      </div>
      <div class="empty-state" v-else>
        <el-icon class="empty-icon"><Ticket /></el-icon>
        <p>暂无可领取的优惠券</p>
      </div>
    </div>

    <div class="coupon-content" v-else>
      <div class="coupon-grid" v-if="ownedCoupons.length > 0">
        <div
          class="coupon-card"
          :class="{ used: coupon.status === 1, expired: isExpired(coupon) }"
          v-for="coupon in ownedCoupons"
          :key="coupon.id"
        >
          <div class="coupon-left">
            <span class="coupon-value">¥{{ coupon.amount }}</span>
            <span class="coupon-condition">满{{ coupon.minPoint }}可用</span>
          </div>
          <div class="coupon-right">
            <span class="coupon-name">{{ coupon.couponName }}</span>
            <span class="coupon-date">{{ formatDate(coupon.startTime) }} - {{ formatDate(coupon.endTime) }}</span>
            <span class="coupon-desc">{{ coupon.note || '全场通用' }}</span>
            <div class="coupon-status">
              <span v-if="coupon.status === 1" class="status-tag used">已使用</span>
              <span v-else-if="isExpired(coupon)" class="status-tag expired">已过期</span>
              <span v-else class="status-tag available">可使用</span>
            </div>
          </div>
        </div>
      </div>
      <div class="empty-state" v-else>
        <el-icon class="empty-icon"><Ticket /></el-icon>
        <p>暂无已领取的优惠券</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import {
  activeTab,
  availableCoupons,
  ownedCoupons,
  isExpired,
  formatDate,
  handleReceive
} from './coupon.js'
import { Ticket } from '@element-plus/icons-vue'
</script>

<style scoped lang="scss">
@import './coupon.css';
</style>