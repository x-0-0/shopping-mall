<template>
  <div class="payment-manage">
    <el-card class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="订单号">
          <el-input
            v-model="searchForm.orderNo"
            placeholder="请输入订单号"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="支付渠道">
          <el-select v-model="searchForm.payType" placeholder="请选择支付渠道" clearable style="width: 150px">
            <el-option label="微信支付" :value="1" />
            <el-option label="支付宝" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="支付状态">
          <el-select v-model="searchForm.payStatus" placeholder="请选择支付状态" clearable style="width: 150px">
            <el-option label="待支付" :value="0" />
            <el-option label="支付中" :value="1" />
            <el-option label="支付成功" :value="2" />
            <el-option label="支付失败" :value="3" />
            <el-option label="已关闭" :value="4" />
            <el-option label="已退款" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="支付时间">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 300px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>重置
          </el-button>
          <el-button type="success" @click="handleExport">
            <el-icon><Download /></el-icon>导出
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-container">
      <div class="table-header">
        <div class="header-left">
          <span class="summary-text">
            支付总额：<el-tag type="success" size="large">{{ formatAmount(totalAmount) }}</el-tag>
            &nbsp;&nbsp;订单数：<el-tag type="primary" size="large">{{ totalCount }}</el-tag>
          </span>
        </div>
      </div>

      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="paymentNo" label="支付单号" width="180" />
        <el-table-column prop="amount" label="支付金额" width="120">
          <template #default="{ row }">
            <span class="amount">{{ formatAmount(row.amount) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="paymentChannel" label="支付渠道" width="120">
          <template #default="{ row }">
            <el-tag size="small">{{ getPaymentChannelText(row.paymentChannel) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="支付状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="payTime" label="支付时间" width="180" />
        <el-table-column prop="transactionId" label="交易号" width="200" show-overflow-tooltip />
        <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleDetail(row)">详情</el-button>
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

    <el-dialog v-model="detailDialogVisible" title="支付详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单号">{{ detailData.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="支付单号">{{ detailData.paymentNo }}</el-descriptions-item>
        <el-descriptions-item label="支付金额">{{ formatAmount(detailData.amount) }}</el-descriptions-item>
        <el-descriptions-item label="支付渠道">{{ getPaymentChannelText(detailData.paymentChannel) }}</el-descriptions-item>
        <el-descriptions-item label="支付状态">{{ getStatusText(detailData.status) }}</el-descriptions-item>
        <el-descriptions-item label="支付时间">{{ detailData.payTime }}</el-descriptions-item>
        <el-descriptions-item label="交易号">{{ detailData.transactionId || '-' }}</el-descriptions-item>
        <el-descriptions-item label="用户ID">{{ detailData.userId || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detailData.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { Search, Refresh, Download } from '@element-plus/icons-vue'
import {
  loading,
  tableData,
  detailDialogVisible,
  dateRange,
  totalAmount,
  totalCount,
  searchForm,
  pagination,
  detailData,
  formatAmount,
  getPaymentChannelText,
  getStatusText,
  getStatusType,
  handleSearch,
  handleReset,
  handleSizeChange,
  handleCurrentChange,
  handleDetail,
  handleExport,
  initData
} from './payment.js'

onMounted(() => {
  initData()
})
</script>

<style scoped lang="scss">
@import './payment.css';
</style>