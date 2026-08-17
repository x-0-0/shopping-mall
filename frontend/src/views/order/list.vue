<template>
  <div class="order-list">
    <el-card class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="订单编号">
          <el-input
            v-model="searchForm.orderNo"
            placeholder="请输入订单编号"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="订单状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 150px">
            <el-option label="待付款" :value="0" />
            <el-option label="待发货" :value="1" />
            <el-option label="已发货" :value="2" />
            <el-option label="已完成" :value="3" />
            <el-option label="已取消" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="支付方式">
          <el-select v-model="searchForm.payType" placeholder="请选择支付方式" clearable style="width: 150px">
            <el-option label="微信支付" :value="1" />
            <el-option label="支付宝" :value="2" />
            <el-option label="余额支付" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="收货人">
          <el-input
            v-model="searchForm.receiverName"
            placeholder="请输入收货人"
            clearable
            style="width: 150px"
          />
        </el-form-item>
        <el-form-item label="下单时间">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 280px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="stat-card">
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="stat-item">
            <el-icon class="stat-icon stat-icon-primary"><Clock /></el-icon>
            <div class="stat-info">
              <p class="stat-value">{{ orderStats.pendingPayment }}</p>
              <p class="stat-label">待付款</p>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <el-icon class="stat-icon stat-icon-warning"><Box /></el-icon>
            <div class="stat-info">
              <p class="stat-value">{{ orderStats.pendingDelivery }}</p>
              <p class="stat-label">待发货</p>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <el-icon class="stat-icon stat-icon-success"><Truck /></el-icon>
            <div class="stat-info">
              <p class="stat-value">{{ orderStats.shipped }}</p>
              <p class="stat-label">已发货</p>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <el-icon class="stat-icon stat-icon-info"><CircleCheck /></el-icon>
            <div class="stat-info">
              <p class="stat-value">{{ orderStats.completed }}</p>
              <p class="stat-label">已完成</p>
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <el-card class="table-container">
      <div class="table-header">
        <div class="header-left">
          <el-button type="success" :disabled="pendingDeliveryIds.length === 0" @click="handleBatchDelivery">
            <el-icon><Van /></el-icon>批量发货
          </el-button>
        </div>
        <div class="header-right">
          <el-button type="warning" @click="handleExport">
            <el-icon><Download /></el-icon>导出订单
          </el-button>
        </div>
      </div>

      <el-table :data="tableData" v-loading="loading" border @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="订单ID" width="100" />
        <el-table-column prop="orderNo" label="订单编号" width="180">
          <template #default="{ row }">
            <span class="order-no" @click="handleView(row)">{{ row.orderNo }}</span>
          </template>
        </el-table-column>
        <el-table-column label="商品信息" min-width="250">
          <template #default="{ row }">
            <div class="product-info">
              <div v-for="(item, index) in row.orderItems || []" :key="index" class="product-item">
                <el-image
                  v-if="item.skuPic"
                  :src="item.skuPic"
                  fit="cover"
                  class="product-img"
                />
                <div class="product-desc">
                  <p class="product-name">{{ item.skuName }}</p>
                  <p class="product-spec" v-if="item.skuSpec">{{ item.skuSpec }}</p>
                  <p class="product-price">¥{{ item.price }} × {{ item.quantity }}</p>
                </div>
              </div>
              <div v-if="(row.orderItems?.length || 0) > 1" class="product-count">
                共{{ row.orderItems.length }}件商品
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="订单金额" width="120">
          <template #default="{ row }">
            <span class="amount-text">¥{{ row.totalAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="payType" label="支付方式" width="100">
          <template #default="{ row }">
            <el-tag :type="getPayTypeTagType(row.payType)">{{ getPayTypeText(row.payType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="receiverName" label="收货人" width="100" />
        <el-table-column prop="receiverPhone" label="联系电话" width="130">
          <template #default="{ row }">
            {{ formatPhone(row.receiverPhone) }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" width="180" />
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">详情</el-button>
            <el-button
              v-if="row.status === 1"
              type="success"
              link
              @click="handleDelivery(row)"
            >发货</el-button>
            <el-button
              v-if="row.status === 0"
              type="warning"
              link
              @click="handleClose(row)"
            >取消订单</el-button>
            <el-button
              v-if="row.status === 2"
              type="success"
              link
              @click="handleComplete(row)"
            >确认收货</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <el-dialog
      v-model="detailDialogVisible"
      title="订单详情"
      width="900px"
      top="5vh"
    >
      <div v-if="currentOrder">
        <el-descriptions :column="3" border size="small">
          <el-descriptions-item label="订单编号" :span="3">
            <span class="order-no-large">{{ currentOrder.orderNo }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="订单状态">
            <el-tag :type="getStatusType(currentOrder.status)" size="small">{{ getStatusText(currentOrder.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="支付方式">
            <el-tag :type="getPayTypeTagType(currentOrder.payType)" size="small">{{ getPayTypeText(currentOrder.payType) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="订单金额">
            <span class="amount-text-large">¥{{ currentOrder.totalAmount }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="收货人">{{ currentOrder.receiverName }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ currentOrder.receiverPhone }}</el-descriptions-item>
          <el-descriptions-item label="收货地址" :span="3">
            {{ currentOrder.receiverProvince }}{{ currentOrder.receiverCity }}{{ currentOrder.receiverRegion }}{{ currentOrder.receiverDetailAddress }}
          </el-descriptions-item>
          <el-descriptions-item label="下单时间">{{ formatDate(currentOrder.createTime) }}</el-descriptions-item>
          <el-descriptions-item label="支付时间">{{ formatDate(currentOrder.payTime) }}</el-descriptions-item>
          <el-descriptions-item label="发货时间">{{ formatDate(currentOrder.deliveryTime) }}</el-descriptions-item>
          <el-descriptions-item label="物流公司">{{ currentOrder.deliveryCompany || '-' }}</el-descriptions-item>
          <el-descriptions-item label="物流单号">{{ currentOrder.deliveryNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="收货时间">{{ formatDate(currentOrder.receiveTime) }}</el-descriptions-item>
        </el-descriptions>

        <h4 style="margin: 20px 0 10px">商品信息</h4>
        <el-table :data="currentOrder?.orderItems || []" border size="small">
          <el-table-column label="商品图片" width="100">
            <template #default="{ row }">
              <el-image
                v-if="row.skuPic"
                :src="row.skuPic"
                fit="cover"
                style="width: 60px; height: 60px; border-radius: 4px"
              />
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column prop="skuName" label="商品名称" />
          <el-table-column prop="skuSpec" label="规格" width="150" />
          <el-table-column prop="price" label="单价" width="100" />
          <el-table-column prop="quantity" label="数量" width="100" />
          <el-table-column label="小计" width="120">
            <template #default="{ row }">
              <span class="amount-text">¥{{ (row.price * row.quantity).toFixed(2) }}</span>
            </template>
          </el-table-column>
        </el-table>

        <div class="order-summary">
          <div class="summary-item">
            <span>商品总价：</span>
            <span>¥{{ currentOrder.totalAmount }}</span>
          </div>
          <div class="summary-item">
            <span>运费：</span>
            <span>¥0.00</span>
          </div>
          <div class="summary-item total">
            <span>实付金额：</span>
            <span>¥{{ currentOrder.totalAmount }}</span>
          </div>
        </div>
      </div>
    </el-dialog>

    <el-dialog v-model="deliveryDialogVisible" title="订单发货" width="500px">
      <el-form :model="deliveryForm" label-width="100px">
        <el-form-item label="订单编号">
          <span>{{ currentOrder?.orderNo }}</span>
        </el-form-item>
        <el-form-item label="物流公司" prop="deliveryCompany">
          <el-select v-model="deliveryForm.deliveryCompany" placeholder="请选择物流公司" style="width: 100%">
            <el-option label="顺丰速运" value="顺丰速运" />
            <el-option label="圆通速递" value="圆通速递" />
            <el-option label="中通快递" value="中通快递" />
            <el-option label="韵达快递" value="韵达快递" />
            <el-option label="京东物流" value="京东物流" />
            <el-option label="申通快递" value="申通快递" />
            <el-option label="EMS" value="EMS" />
          </el-select>
        </el-form-item>
        <el-form-item label="物流单号" prop="deliveryNo">
          <el-input v-model="deliveryForm.deliveryNo" placeholder="请输入物流单号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="deliveryDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmDelivery">确认发货</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="batchDeliveryDialogVisible" title="批量发货" width="600px">
      <div class="batch-delivery-info">
        <p>将为选中的 <span class="count">{{ pendingDeliveryIds.length }}</span> 个订单进行批量发货</p>
      </div>
      <el-form :model="batchDeliveryForm" label-width="100px">
        <el-form-item label="物流公司" prop="deliveryCompany">
          <el-select v-model="batchDeliveryForm.deliveryCompany" placeholder="请选择物流公司" style="width: 100%">
            <el-option label="顺丰速运" value="顺丰速运" />
            <el-option label="圆通速递" value="圆通速递" />
            <el-option label="中通快递" value="中通快递" />
            <el-option label="韵达快递" value="韵达快递" />
            <el-option label="京东物流" value="京东物流" />
            <el-option label="申通快递" value="申通快递" />
            <el-option label="EMS" value="EMS" />
          </el-select>
        </el-form-item>
        <el-form-item label="物流单号">
          <el-input v-model="batchDeliveryForm.deliveryNo" placeholder="请输入物流单号（批量发货使用同一单号）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="batchDeliveryDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmBatchDelivery">确认批量发货</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { Clock, Box, Van, CircleCheck, Download, Search, Refresh } from '@element-plus/icons-vue'
import {
  loading,
  tableData,
  detailDialogVisible,
  deliveryDialogVisible,
  batchDeliveryDialogVisible,
  currentOrder,
  dateRange,
  searchForm,
  pagination,
  deliveryForm,
  batchDeliveryForm,
  orderStats,
  pendingDeliveryIds,
  getStatusText,
  getStatusType,
  getPayTypeText,
  getPayTypeTagType,
  formatPhone,
  formatDate,
  handleSearch,
  handleReset,
  handleSizeChange,
  handleCurrentChange,
  handleSelectionChange,
  handleView,
  handleDelivery,
  confirmDelivery,
  handleBatchDelivery,
  confirmBatchDelivery,
  handleClose,
  handleComplete,
  handleExport,
  initData
} from './list.js'

onMounted(() => {
  initData()
})
</script>

<style scoped>
@import './list.css';
</style>