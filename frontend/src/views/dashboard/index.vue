<template>
  <div class="dashboard-container">
    <el-row :gutter="20" class="mb-20">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon icon-blue">
              <el-icon><ShoppingCart /></el-icon>
            </div>
            <div class="stat-info">
              <p class="stat-value">{{ stats.todayOrders }}</p>
              <p class="stat-label">今日订单量</p>
              <p class="stat-change" :class="stats.orderChange >= 0 ? 'increase' : 'decrease'">
                <el-icon><TrendCharts /></el-icon>
                {{ stats.orderChange >= 0 ? '+' : '' }}{{ stats.orderChange }}%
              </p>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon icon-green">
              <el-icon><Money /></el-icon>
            </div>
            <div class="stat-info">
              <p class="stat-value">¥{{ stats.todayAmount }}</p>
              <p class="stat-label">今日交易额</p>
              <p class="stat-change" :class="stats.amountChange >= 0 ? 'increase' : 'decrease'">
                <el-icon><TrendCharts /></el-icon>
                {{ stats.amountChange >= 0 ? '+' : '' }}{{ stats.amountChange }}%
              </p>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon icon-orange">
              <el-icon><User /></el-icon>
            </div>
            <div class="stat-info">
              <p class="stat-value">{{ stats.todayUsers }}</p>
              <p class="stat-label">新增用户数</p>
              <p class="stat-change" :class="stats.userChange >= 0 ? 'increase' : 'decrease'">
                <el-icon><TrendCharts /></el-icon>
                {{ stats.userChange >= 0 ? '+' : '' }}{{ stats.userChange }}%
              </p>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon icon-purple">
              <el-icon><Goods /></el-icon>
            </div>
            <div class="stat-info">
              <p class="stat-value">{{ stats.todaySales }}</p>
              <p class="stat-label">商品销量</p>
              <p class="stat-change" :class="stats.salesChange >= 0 ? 'increase' : 'decrease'">
                <el-icon><TrendCharts /></el-icon>
                {{ stats.salesChange >= 0 ? '+' : '' }}{{ stats.salesChange }}%
              </p>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="8">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>待办事项</span>
            </div>
          </template>
          <div class="todo-list">
            <div class="todo-item" v-for="todo in todoList" :key="todo.type">
              <div class="todo-icon" :class="todo.iconClass">
                <el-icon><component :is="todo.icon" /></el-icon>
              </div>
              <div class="todo-info">
                <span class="todo-title">{{ todo.title }}</span>
                <span class="todo-count">{{ todo.count }}</span>
              </div>
              <el-button type="primary" text size="small" @click="goTo(todo.path)">处理</el-button>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>商品销量 Top 榜</span>
              <el-button type="primary" text @click="goTo('/product/list')">查看更多</el-button>
            </div>
          </template>
          <el-table :data="hotProducts" style="width: 100%">
            <el-table-column prop="rank" label="排名" width="80">
              <template #default="{ row }">
                <span :class="['rank-badge', `rank-${row.rank}`]">{{ row.rank }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="name" label="商品名称" />
            <el-table-column prop="price" label="价格" width="100">
              <template #default="{ row }">¥{{ row.price }}</template>
            </el-table-column>
            <el-table-column prop="sales" label="销量" width="100" />
            <el-table-column prop="revenue" label="销售额" width="120">
              <template #default="{ row }">¥{{ row.revenue }}</template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>销售额趋势</span>
              <el-select v-model="chartPeriod" size="small" style="width: 120px">
                <el-option label="近7天" value="7" />
                <el-option label="近30天" value="30" />
                <el-option label="近90天" value="90" />
              </el-select>
            </div>
          </template>
          <div class="chart-container">
            <canvas ref="salesChartRef"></canvas>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>用户增长趋势</span>
            </div>
          </template>
          <div class="chart-container">
            <canvas ref="userChartRef"></canvas>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>订单状态分布</span>
            </div>
          </template>
          <div class="chart-container">
            <canvas ref="orderChartRef"></canvas>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>最近订单</span>
              <el-button type="primary" text @click="goTo('/order/list')">查看更多</el-button>
            </div>
          </template>
          <el-table :data="recentOrders" style="width: 100%">
            <el-table-column prop="orderNo" label="订单编号" width="180" />
            <el-table-column prop="amount" label="金额" width="100">
              <template #default="{ row }">¥{{ row.amount }}</template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="user" label="用户" width="120" />
            <el-table-column prop="time" label="时间" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { onMounted, watch } from 'vue'
import { ShoppingCart, Money, User, Goods, TrendCharts } from '@element-plus/icons-vue'
import {
  stats,
  chartPeriod,
  todoList,
  hotProducts,
  recentOrders,
  getStatusType,
  getStatusText,
  goTo,
  drawCharts
} from './dashboard.js'

onMounted(() => {
  drawCharts()
})

watch(chartPeriod, () => {
  drawCharts()
})
</script>

<style scoped>
@import './dashboard.css';
</style>