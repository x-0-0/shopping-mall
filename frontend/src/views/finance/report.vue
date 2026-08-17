<template>
  <div class="finance-report">
    <el-card class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="报表类型">
          <el-select v-model="searchForm.reportType" style="width: 150px">
            <el-option label="日报" value="daily" />
            <el-option label="周报" value="weekly" />
            <el-option label="月报" value="monthly" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始日期">
          <el-date-picker
            v-model="searchForm.startDate"
            type="date"
            placeholder="选择开始日期"
            style="width: 180px"
          />
        </el-form-item>
        <el-form-item label="结束日期">
          <el-date-picker
            v-model="searchForm.endDate"
            type="date"
            placeholder="选择结束日期"
            style="width: 180px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button type="success" @click="handleExport">
            <el-icon><Download /></el-icon>导出报表
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-row :gutter="20" class="mb-20">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon icon-blue">
              <el-icon><Wallet /></el-icon>
            </div>
            <div class="stat-info">
              <p class="stat-value">{{ formatAmount(reportData.totalSales) }}</p>
              <p class="stat-label">销售总额</p>
              <p class="stat-change" :class="reportData.salesChange >= 0 ? 'increase' : 'decrease'">
                <el-icon><TrendCharts /></el-icon>
                {{ reportData.salesChange >= 0 ? '+' : '' }}{{ reportData.salesChange }}%
              </p>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon icon-green">
              <el-icon><ShoppingCart /></el-icon>
            </div>
            <div class="stat-info">
              <p class="stat-value">{{ reportData.orderCount }}</p>
              <p class="stat-label">订单数量</p>
              <p class="stat-change" :class="reportData.orderChange >= 0 ? 'increase' : 'decrease'">
                <el-icon><TrendCharts /></el-icon>
                {{ reportData.orderChange >= 0 ? '+' : '' }}{{ reportData.orderChange }}%
              </p>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon icon-orange">
              <el-icon><Refresh /></el-icon>
            </div>
            <div class="stat-info">
              <p class="stat-value">{{ formatAmount(reportData.refundAmount) }}</p>
              <p class="stat-label">退款金额</p>
              <p class="stat-change" :class="reportData.refundChange >= 0 ? 'increase' : 'decrease'">
                <el-icon><TrendCharts /></el-icon>
                {{ reportData.refundChange >= 0 ? '+' : '' }}{{ reportData.refundChange }}%
              </p>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon icon-red">
              <el-icon><User /></el-icon>
            </div>
            <div class="stat-info">
              <p class="stat-value">{{ formatAmount(reportData.profit) }}</p>
              <p class="stat-label">净利润</p>
              <p class="stat-change" :class="reportData.profitChange >= 0 ? 'increase' : 'decrease'">
                <el-icon><TrendCharts /></el-icon>
                {{ reportData.profitChange >= 0 ? '+' : '' }}{{ reportData.profitChange }}%
              </p>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-card title="销售额趋势">
          <canvas ref="salesChartRef" class="chart-container"></canvas>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card title="订单状态分布">
          <canvas ref="orderChartRef" class="chart-container"></canvas>
        </el-card>
      </el-col>
    </el-row>

    <el-card title="销售明细表" class="mt-20">
      <el-table :data="detailData" v-loading="loading" border>
        <el-table-column prop="date" label="日期" width="120" />
        <el-table-column prop="salesAmount" label="销售额" width="120">
          <template #default="{ row }">{{ formatAmount(row.salesAmount) }}</template>
        </el-table-column>
        <el-table-column prop="orderCount" label="订单数" width="100" />
        <el-table-column prop="refundAmount" label="退款金额" width="120">
          <template #default="{ row }">{{ formatAmount(row.refundAmount) }}</template>
        </el-table-column>
        <el-table-column prop="profit" label="利润" width="120">
          <template #default="{ row }">{{ formatAmount(row.profit) }}</template>
        </el-table-column>
        <el-table-column prop="avgOrderAmount" label="客单价" width="120">
          <template #default="{ row }">{{ formatAmount(row.avgOrderAmount) }}</template>
        </el-table-column>
        <el-table-column prop="conversionRate" label="转化率" width="100">
          <template #default="{ row }">{{ row.conversionRate }}%</template>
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
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { Wallet, ShoppingCart, Refresh, User, TrendCharts, Search, Download } from '@element-plus/icons-vue'
import {
  loading,
  salesChartRef,
  orderChartRef,
  searchForm,
  pagination,
  reportData,
  detailData,
  formatAmount,
  handleSearch,
  handleExport,
  handleSizeChange,
  handleCurrentChange,
  initData
} from './report.js'

onMounted(() => {
  initData()
})
</script>

<style scoped lang="scss">
@import './report.css';
</style>