<template>
  <div class="order-list">
    <div class="order-container">
      <div class="tabs-container">
        <el-tabs v-model="activeTab" @tab-change="handleTabChange">
          <el-tab-pane label="全部" name="all" />
          <el-tab-pane label="待付款" name="pending_payment" />
          <el-tab-pane label="待发货" name="pending_shipment" />
          <el-tab-pane label="待收货" name="pending_receipt" />
          <el-tab-pane label="待评价" name="pending_review" />
          <el-tab-pane label="售后" name="after_sale" />
        </el-tabs>
      </div>

      <div class="orders-content" v-if="orderList.length > 0">
        <div class="order-card" v-for="order in orderList" :key="order.id">
          <div class="order-header">
            <span class="order-no">订单编号: {{ order.orderNo }}</span>
            <span class="order-status" :class="getStatusClass(order.status)">
              {{ getStatusText(order.status) }}
            </span>
          </div>

          <div class="order-items">
            <div class="order-item" v-for="item in order.items" :key="item.skuId">
              <el-image :src="item.skuPic" class="item-image" fit="cover" @click="goProductDetail(item.spuId)" />
              <div class="item-info">
                <p class="item-name" @click="goProductDetail(item.spuId)">{{ item.skuName }}</p>
                <p class="item-spec">{{ item.skuSpec }}</p>
                <div class="item-bottom">
                  <span class="item-price">¥{{ item.price }}</span>
                  <span class="item-quantity">x{{ item.quantity }}</span>
                </div>
              </div>
            </div>
          </div>

          <div class="order-footer">
            <div class="footer-left">
              <span class="total-label">合计:</span>
              <span class="total-price">¥{{ order.totalAmount }}</span>
              <span class="item-count">共{{ (order.items || []).length }}件</span>
            </div>
            <div class="footer-right">
              <el-button v-if="getStatusKey(order.status) === 'pending_payment'" type="primary" @click="goPay(order.id)">去支付</el-button>
              <el-button v-if="getStatusKey(order.status) === 'pending_payment'" type="text" @click="handleCancelOrder(order.id)">取消订单</el-button>
              <el-button v-if="getStatusKey(order.status) === 'pending_receipt'" type="primary" @click="handleConfirmReceipt(order.id)">确认收货</el-button>
              <el-button v-if="getStatusKey(order.status) === 'pending_review'" type="primary" @click="goReview(order.id)">去评价</el-button>
              <el-button v-if="getStatusKey(order.status) === 'completed'" type="text" @click="handleApplyAfterSale(order.id)">申请售后</el-button>
              <el-button @click="goOrderDetail(order.id)">查看详情</el-button>
            </div>
          </div>
        </div>

        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>

      <div class="empty-orders" v-else>
        <el-icon class="empty-icon"><ShoppingCart /></el-icon>
        <p>暂无订单</p>
        <el-button type="primary" @click="goHome">去逛逛</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import {
  activeTab,
  orderList,
  currentPage,
  pageSize,
  total,
  getStatusText,
  getStatusClass,
  getStatusKey,
  handleTabChange,
  handleSizeChange,
  handleCurrentChange,
  goProductDetail,
  goOrderDetail,
  goPay,
  goReview,
  handleCancelOrder,
  handleConfirmReceipt,
  handleApplyAfterSale,
  goHome,
  initOrderList
} from './list.js'
import { ShoppingCart } from '@element-plus/icons-vue'

onMounted(() => {
  initOrderList()
})
</script>

<style scoped lang="scss">
@import './list.css';
</style>