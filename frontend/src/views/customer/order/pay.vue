<template>
  <div class="order-pay">
    <div class="pay-container" v-if="!paymentResult">
      <div class="pay-header">
        <h2>确认支付</h2>
        <span class="countdown" :class="{ warning: remainingSeconds < 300 }">
          支付剩余时间: {{ formatTime(remainingSeconds) }}
        </span>
      </div>

      <div class="order-info">
        <div class="info-row">
          <span class="label">订单编号</span>
          <span class="value">{{ orderId }}</span>
        </div>
        <div class="info-row">
          <span class="label">支付金额</span>
          <span class="value amount">¥{{ orderAmount }}</span>
        </div>
      </div>

      <div class="payment-methods">
        <h3>选择支付方式</h3>
        <div
          class="payment-card"
          :class="{ active: paymentMethod === 'wechat' }"
          @click="paymentMethod = 'wechat'"
        >
          <div class="payment-icon wechat">
            <ChatDotRound />
          </div>
          <div class="payment-info">
            <span class="payment-name">微信支付</span>
            <span class="payment-desc">推荐使用微信支付</span>
          </div>
          <el-radio v-model="paymentMethod" value="wechat" />
        </div>
        <div
          class="payment-card"
          :class="{ active: paymentMethod === 'alipay' }"
          @click="paymentMethod = 'alipay'"
        >
          <div class="payment-icon alipay">
            <CreditCard />
          </div>
          <div class="payment-info">
            <span class="payment-name">支付宝</span>
            <span class="payment-desc">支持花呗、余额宝等</span>
          </div>
          <el-radio v-model="paymentMethod" value="alipay" />
        </div>
      </div>

      <div class="pay-button-container">
        <el-button type="primary" size="large" @click="handlePay">
          立即支付 ¥{{ orderAmount }}
        </el-button>
        <el-button type="text" @click="handleCancel">取消支付</el-button>
      </div>
    </div>

    <div class="result-container" v-else>
      <div class="result-icon" :class="paymentResult ? 'success' : 'failed'">
        <el-icon :size="64">
          <CircleCheck v-if="paymentResult" />
          <CircleClose v-else />
        </el-icon>
      </div>
      <h2 class="result-title">{{ paymentResult ? '支付成功' : '支付失败' }}</h2>
      <p class="result-desc">{{ paymentResult ? '您的订单已成功支付' : '支付失败，请重试' }}</p>
      <div class="result-actions">
        <el-button type="primary" @click="goOrderDetail">查看订单</el-button>
        <el-button @click="goHome">返回首页</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import {
  orderId,
  orderAmount,
  paymentMethod,
  paymentResult,
  remainingSeconds,
  formatTime,
  handlePay,
  handleCancel,
  goOrderDetail,
  goHome
} from './pay.js'
import { ChatDotRound, CreditCard, CircleCheck, CircleClose } from '@element-plus/icons-vue'
</script>

<style scoped lang="scss">
@import './pay.css';
</style>