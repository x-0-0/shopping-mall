<template>
  <div class="order-detail">
    <div class="detail-container">
      <div class="order-status-section">
        <div class="status-header">
          <span class="status-text" :class="getStatusClass(order.status)">
            {{ getStatusText(order.status) }}
          </span>
          <span class="order-no">订单编号: {{ order.orderNo }}</span>
        </div>
        <div class="status-timeline" v-if="getStatusKey(order.status) === 'pending_receipt' || getStatusKey(order.status) === 'completed'">
          <div class="timeline-item" :class="{ active: index === 0 }" v-for="(item, index) in timelineItems" :key="index">
            <div class="timeline-dot" :class="{ active: index === 0 }"></div>
            <div class="timeline-content">
              <p class="timeline-title">{{ item.title }}</p>
              <p class="timeline-time">{{ item.time }}</p>
            </div>
          </div>
        </div>
      </div>

      <div class="address-section">
        <div class="section-header">
          <span class="icon"><MapLocation /></span>
          <span>收货地址</span>
        </div>
        <div class="address-info">
          <div class="address-top">
            <span class="name">{{ order.receiverName }}</span>
            <span class="phone">{{ order.receiverPhone }}</span>
          </div>
          <p class="address-detail">{{ order.receiverAddress }}</p>
        </div>
      </div>

      <div class="product-section">
        <div class="section-header">
          <span class="icon"><ShoppingCart /></span>
          <span>商品清单</span>
        </div>
        <div class="product-list">
          <div class="product-item" v-for="item in order.orderItems" :key="item.skuId">
            <el-image :src="item.skuPic" class="product-image" fit="cover" @click="goProductDetail(item.spuId)" />
            <div class="product-info">
              <p class="product-name" @click="goProductDetail(item.spuId)">{{ item.skuName }}</p>
              <p class="product-spec">{{ item.skuSpec }}</p>
              <div class="product-bottom">
                <span class="product-price">¥{{ item.price }}</span>
                <span class="product-quantity">x{{ item.quantity }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="logistics-section" v-if="order.logistics">
        <div class="section-header">
          <span class="icon"><Van /></span>
          <span>物流信息</span>
        </div>
        <div class="logistics-info">
          <div class="logistics-top">
            <span class="logistics-name">{{ order.logistics.company }}</span>
            <span class="logistics-no">{{ order.logistics.trackingNo }}</span>
          </div>
          <div class="logistics-timeline">
            <div class="log-item" v-for="(item, index) in order.logistics.trackingList" :key="index">
              <div class="log-dot" :class="{ active: index === 0 }"></div>
              <div class="log-content">
                <p class="log-text">{{ item.text }}</p>
                <p class="log-time">{{ item.time }}</p>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="payment-section">
        <div class="section-header">
          <span class="icon"><Wallet /></span>
          <span>支付信息</span>
        </div>
        <div class="payment-info">
          <div class="info-row">
            <span class="label">支付方式</span>
            <span class="value">{{ getPaymentText(order.payType) }}</span>
          </div>
          <div class="info-row">
            <span class="label">支付金额</span>
            <span class="value">¥{{ order.payAmount }}</span>
          </div>
          <div class="info-row">
            <span class="label">支付时间</span>
            <span class="value">{{ order.payTime || '未支付' }}</span>
          </div>
          <div class="info-row">
            <span class="label">运费</span>
            <span class="value">{{ order.freightAmount === 0 ? '免运费' : '¥' + order.freightAmount }}</span>
          </div>
          <div class="info-row" v-if="order.discountAmount && order.discountAmount > 0">
            <span class="label">优惠金额</span>
            <span class="value">-¥{{ order.discountAmount }}</span>
          </div>
        </div>
      </div>

      <div class="after-sale-section" v-if="order.afterSale">
        <div class="section-header">
          <span class="icon"><HelpFilled /></span>
          <span>售后进度</span>
        </div>
        <div class="after-sale-info">
          <div class="after-sale-status" :class="getStatusClass(order.afterSale.status)">
            {{ getAfterSaleStatusText(order.afterSale.status) }}
          </div>
          <div class="after-sale-detail">
            <p>售后类型: {{ order.afterSale.type === 'refund' ? '退款' : '退货退款' }}</p>
            <p>退款金额: ¥{{ order.afterSale.amount }}</p>
            <p>申请时间: {{ order.afterSale.applyTime }}</p>
            <p>审核时间: {{ order.afterSale.auditTime || '待审核' }}</p>
            <p>退款到账时间: {{ order.afterSale.refundTime || '待退款' }}</p>
          </div>
        </div>
      </div>

      <div class="remark-section" v-if="order.remark">
        <div class="section-header">
          <span class="icon"><Edit /></span>
          <span>订单备注</span>
        </div>
        <p class="remark-text">{{ order.remark }}</p>
      </div>

      <div class="order-actions" v-if="showActions">
        <el-button v-if="getStatusKey(order.status) === 'pending_payment'" type="primary" @click="goPay(order.id)">去支付</el-button>
        <el-button v-if="getStatusKey(order.status) === 'pending_payment'" @click="handleCancelOrder(order.id)">取消订单</el-button>
        <el-button v-if="getStatusKey(order.status) === 'pending_receipt'" type="primary" @click="handleConfirmReceipt(order.id)">确认收货</el-button>
        <el-button v-if="getStatusKey(order.status) === 'pending_review'" type="primary" @click="goReview(order.id)">去评价</el-button>
        <el-button v-if="getStatusKey(order.status) === 'completed'" @click="handleApplyAfterSale(order.id)">申请售后</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import {
  order,
  timelineItems,
  showActions,
  getStatusText,
  getStatusClass,
  getStatusKey,
  getPaymentText,
  getAfterSaleStatusText,
  goProductDetail,
  goPay,
  goReview,
  handleCancelOrder,
  handleConfirmReceipt,
  handleApplyAfterSale,
  initOrderDetail
} from './detail.js'
import { MapLocation, ShoppingCart, Van, Wallet, HelpFilled, Edit } from '@element-plus/icons-vue'

onMounted(() => {
  initOrderDetail()
})
</script>

<style scoped lang="scss">
@import './detail.css';
</style>