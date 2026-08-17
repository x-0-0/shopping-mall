<template>
  <div class="order-detail" v-loading="loading">
    <div class="detail-header">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item>订单列表</el-breadcrumb-item>
        <el-breadcrumb-item>订单详情</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <div v-if="order" class="detail-content">
      <el-card class="order-header-card">
        <div class="order-header">
          <div class="order-info">
            <span class="order-no">订单编号: {{ order.orderNo }}</span>
            <span class="order-status">
              <el-tag :type="getStatusType(order.status)" size="medium">
                {{ getStatusText(order.status) }}
              </el-tag>
            </span>
          </div>
          <div class="order-time">创建时间: {{ formatDate(order.createTime) }}</div>
        </div>
      </el-card>

      <el-card class="address-card">
        <div class="card-header">
          <el-icon><MapLocation /></el-icon>
          <span>收货信息</span>
        </div>
        <div class="address-info">
          <div class="address-header">
            <span class="receiver-name">{{ order.receiverName }}</span>
            <span class="receiver-phone">{{ order.receiverPhone }}</span>
          </div>
          <div class="address-detail">
            {{ order.receiverProvince }} {{ order.receiverCity }} {{ order.receiverRegion }} {{ order.receiverDetailAddress }}
          </div>
        </div>
      </el-card>

      <el-card class="product-card">
        <div class="card-header">
          <el-icon><Goods /></el-icon>
          <span>商品信息</span>
        </div>
        <div class="product-list">
          <div v-for="item in order.orderItems" :key="item.id" class="product-item">
            <el-image :src="item.skuPic" fit="cover" class="product-image" />
            <div class="product-info">
              <div class="product-name">{{ item.skuName }}</div>
              <div class="product-spec">{{ item.skuSpec }}</div>
              <div class="product-price">¥{{ item.price }}</div>
            </div>
            <div class="product-quantity">x{{ item.quantity }}</div>
            <div class="product-total">¥{{ item.totalAmount }}</div>
          </div>
        </div>
      </el-card>

      <el-card class="payment-card">
        <div class="card-header">
          <el-icon><Wallet /></el-icon>
          <span>支付信息</span>
        </div>
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="支付方式">{{ order.paymentMethod || '-' }}</el-descriptions-item>
          <el-descriptions-item label="支付金额">¥{{ order.payAmount || 0 }}</el-descriptions-item>
          <el-descriptions-item label="支付时间">{{ order.payTime ? formatDate(order.payTime) : '-' }}</el-descriptions-item>
          <el-descriptions-item label="支付状态">
            <el-tag :type="order.payStatus === 1 ? 'success' : 'info'" size="small">
              {{ order.payStatus === 1 ? '已支付' : '未支付' }}
            </el-tag>
          </el-descriptions-item>
        </el-descriptions>
      </el-card>

      <el-card class="delivery-card" v-if="order.status >= 3">
        <div class="card-header">
          <el-icon><Van /></el-icon>
          <span>物流信息</span>
        </div>
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="物流公司">{{ order.deliveryCompany || '-' }}</el-descriptions-item>
          <el-descriptions-item label="物流单号">{{ order.deliveryNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="发货时间">{{ order.deliveryTime ? formatDate(order.deliveryTime) : '-' }}</el-descriptions-item>
          <el-descriptions-item label="收货时间">{{ order.receiveTime ? formatDate(order.receiveTime) : '-' }}</el-descriptions-item>
        </el-descriptions>
      </el-card>

      <el-card class="action-card">
        <div class="action-buttons">
          <el-button v-if="order.status === 1" type="primary" @click="handlePay">
            <el-icon><Wallet /></el-icon>立即支付
          </el-button>
          <el-button v-if="order.status === 1 || order.status === 2" type="warning" @click="handleCancel">
            <el-icon><Close /></el-icon>取消订单
          </el-button>
          <el-button v-if="order.status === 3" type="success" @click="handleConfirmReceive">
            <el-icon><Check /></el-icon>确认收货
          </el-button>
          <el-button v-if="order.status === 4" type="primary" @click="handleBuyAgain">
            <el-icon><Refresh /></el-icon>再次购买
          </el-button>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { MapLocation, Goods, Wallet, Van, Close, Check, Refresh } from '@element-plus/icons-vue'
import {
  loading,
  order,
  getStatusText,
  getStatusType,
  formatDate,
  handlePay,
  handleCancel,
  handleConfirmReceive,
  handleBuyAgain,
  initData
} from './detail.js'

const route = useRoute()

onMounted(() => {
  initData(route.params.id)
})
</script>

<style scoped lang="scss">
@import './detail.css';
</style>