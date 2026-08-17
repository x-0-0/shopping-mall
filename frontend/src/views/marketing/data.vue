<template>
  <div class="marketing-data">
    <el-card class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="活动类型">
          <el-select v-model="searchForm.type" placeholder="请选择类型" clearable style="width: 150px">
            <el-option label="优惠券" :value="1" />
            <el-option label="秒杀" :value="2" />
            <el-option label="满减" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="时间范围">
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
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon stat-icon-blue">
              <el-icon><View /></el-icon>
            </div>
            <div class="stat-info">
              <p class="stat-value">{{ stats.exposure }}</p>
              <p class="stat-label">活动曝光</p>
              <p class="stat-change" :class="stats.exposureChange >= 0 ? 'increase' : 'decrease'">
                <el-icon><TrendCharts /></el-icon>
                {{ stats.exposureChange >= 0 ? '+' : '' }}{{ stats.exposureChange }}%
              </p>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon stat-icon-purple">
              <el-icon><Ticket /></el-icon>
            </div>
            <div class="stat-info">
              <p class="stat-value">{{ stats.receive }}</p>
              <p class="stat-label">领取/参与</p>
              <p class="stat-change" :class="stats.receiveChange >= 0 ? 'increase' : 'decrease'">
                <el-icon><TrendCharts /></el-icon>
                {{ stats.receiveChange >= 0 ? '+' : '' }}{{ stats.receiveChange }}%
              </p>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon stat-icon-green">
              <el-icon><ShoppingCart /></el-icon>
            </div>
            <div class="stat-info">
              <p class="stat-value">{{ stats.use }}</p>
              <p class="stat-label">核销/下单</p>
              <p class="stat-change" :class="stats.useChange >= 0 ? 'increase' : 'decrease'">
                <el-icon><TrendCharts /></el-icon>
                {{ stats.useChange >= 0 ? '+' : '' }}{{ stats.useChange }}%
              </p>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon stat-icon-orange">
              <el-icon><Wallet /></el-icon>
            </div>
            <div class="stat-info">
              <p class="stat-value">¥{{ stats.revenue }}</p>
              <p class="stat-label">活动营收</p>
              <p class="stat-change" :class="stats.revenueChange >= 0 ? 'increase' : 'decrease'">
                <el-icon><TrendCharts /></el-icon>
                {{ stats.revenueChange >= 0 ? '+' : '' }}{{ stats.revenueChange }}%
              </p>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <el-card class="chart-card">
          <h3 class="chart-title">活动效果趋势</h3>
          <div class="chart-container">
            <el-table :data="trendData" border size="small">
              <el-table-column prop="date" label="日期" />
              <el-table-column prop="exposure" label="曝光" />
              <el-table-column prop="receive" label="领取" />
              <el-table-column prop="use" label="核销" />
              <el-table-column prop="revenue" label="营收" />
            </el-table>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="chart-card">
          <h3 class="chart-title">活动类型分布</h3>
          <div class="chart-container">
            <div class="pie-chart">
              <div v-for="item in typeDistribution" :key="item.name" class="pie-item">
                <span
                  class="pie-color"
                  :style="{ backgroundColor: item.color }"
                ></span>
                <span class="pie-name">{{ item.name }}</span>
                <span class="pie-value">{{ item.value }}</span>
                <span class="pie-percent">({{ item.percent }}%)</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="table-card">
      <h3 class="chart-title">活动数据详情</h3>
      <el-table :data="activityList" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="活动名称" width="200" show-overflow-tooltip />
        <el-table-column prop="type" label="活动类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.type)">{{ getTypeText(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="exposure" label="曝光量" width="100" />
        <el-table-column prop="receive" label="领取量" width="100" />
        <el-table-column prop="use" label="核销量" width="100" />
        <el-table-column prop="useRate" label="核销率" width="100">
          <template #default="{ row }">
            {{ row.useRate }}%
          </template>
        </el-table-column>
        <el-table-column prop="revenue" label="营收" width="120">
          <template #default="{ row }">
            <span class="amount-text">¥{{ row.revenue }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="profit" label="利润" width="120">
          <template #default="{ row }">
            <span :class="row.profit >= 0 ? 'profit-positive' : 'profit-negative'">
              {{ row.profit >= 0 ? '+' : '' }}¥{{ row.profit }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="180" />
        <el-table-column prop="endTime" label="结束时间" width="180" />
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
import { Search, Refresh, View, Ticket, ShoppingCart, Wallet, TrendCharts } from '@element-plus/icons-vue'
import {
  loading, dateRange, searchForm, pagination, stats,
  trendData, typeDistribution, activityList,
  getTypeText, getTypeTagType,
  fetchData, handleSearch, handleReset, handleSizeChange, handleCurrentChange
} from './data.js'
</script>

<style scoped lang="scss">
@import './data.css';
</style>