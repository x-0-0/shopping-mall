<template>
  <div class="coupon-manage">
    <el-card class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="优惠券名称">
          <el-input
            v-model="searchForm.name"
            placeholder="请输入优惠券名称"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="优惠券类型">
          <el-select v-model="searchForm.type" placeholder="请选择类型" clearable style="width: 150px">
            <el-option label="满减券" :value="1" />
            <el-option label="折扣券" :value="2" />
            <el-option label="无门槛券" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 150px">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
            <el-option label="已过期" :value="-1" />
          </el-select>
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

    <el-card class="table-container">
      <div class="table-header">
        <div class="header-left">
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>新增优惠券
          </el-button>
        </div>
      </div>

      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="优惠券" width="200">
          <template #default="{ row }">
            <div class="coupon-item">
              <div class="coupon-left">
                <span class="coupon-value">¥{{ row.type === 2 ? (row.discount * 10) : row.amount }}</span>
                <span class="coupon-unit">{{ row.type === 2 ? '折' : '' }}</span>
              </div>
              <div class="coupon-right">
                <p class="coupon-name">{{ row.name }}</p>
                <p class="coupon-condition">
                  <span v-if="row.type === 1">满{{ row.minPoint }}可用</span>
                  <span v-else-if="row.type === 2">满{{ row.minPoint }}可用</span>
                  <span v-else>无门槛</span>
                </p>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.type)">{{ getTypeText(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="publishCount" label="发放总量" width="100" />
        <el-table-column prop="receiveCount" label="已领取" width="100" />
        <el-table-column prop="useCount" label="已核销" width="100" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="180" />
        <el-table-column prop="endTime" label="结束时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleViewStats(row)">数据统计</el-button>
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button
              v-if="row.status === 1"
              type="warning"
              link
              @click="handleToggleStatus(row, 0)"
            >禁用</el-button>
            <el-button
              v-if="row.status === 0"
              type="success"
              link
              @click="handleToggleStatus(row, 1)"
            >启用</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑优惠券' : '新增优惠券'" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="优惠券名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入优惠券名称" />
        </el-form-item>
        <el-form-item label="优惠券类型">
          <el-select v-model="form.type" style="width: 100%" @change="handleTypeChange">
            <el-option label="满减券" :value="1" />
            <el-option label="折扣券" :value="2" />
            <el-option label="无门槛券" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="优惠金额" v-if="form.type !== 2">
          <el-input-number v-model="form.amount" :min="0" :max="9999" style="width: 100%" />
          <span style="margin-left: 10px">元</span>
        </el-form-item>
        <el-form-item label="折扣率" v-if="form.type === 2">
          <el-input-number v-model="form.discount" :min="0.1" :max="0.99" :step="0.01" style="width: 100%" />
          <span style="margin-left: 10px">如0.9表示9折</span>
        </el-form-item>
        <el-form-item label="最低消费" v-if="form.type !== 3">
          <el-input-number v-model="form.minPoint" :min="0" :max="9999" style="width: 100%" />
          <span style="margin-left: 10px">元</span>
        </el-form-item>
        <el-form-item label="发放总量">
          <el-input-number v-model="form.publishCount" :min="0" :max="99999" style="width: 100%" />
        </el-form-item>
        <el-form-item label="每人限领">
          <el-input-number v-model="form.perLimit" :min="1" :max="10" style="width: 100%" />
        </el-form-item>
        <el-form-item label="使用范围">
          <el-select v-model="form.useType" style="width: 100%">
            <el-option label="全部商品" :value="1" />
            <el-option label="指定分类" :value="2" />
            <el-option label="指定商品" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker v-model="form.startTime" type="datetime" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-date-picker v-model="form.endTime" type="datetime" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" active-value="1" inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmSubmit">确认</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="statsDialogVisible" title="优惠券数据统计" width="600px">
      <div v-if="couponStats">
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="优惠券名称">{{ couponStats.name }}</el-descriptions-item>
          <el-descriptions-item label="发放总量">{{ couponStats.publishCount }}</el-descriptions-item>
          <el-descriptions-item label="已领取">
            <span class="stat-value">{{ couponStats.receiveCount }}</span>
            <span class="stat-percent">({{ ((couponStats.receiveCount / couponStats.publishCount) * 100).toFixed(1) }}%)</span>
          </el-descriptions-item>
          <el-descriptions-item label="已核销">
            <span class="stat-value">{{ couponStats.useCount }}</span>
            <span class="stat-percent">({{ ((couponStats.useCount / couponStats.receiveCount) * 100).toFixed(1) }}%)</span>
          </el-descriptions-item>
          <el-descriptions-item label="领取用户数">{{ couponStats.receiveUsers }}</el-descriptions-item>
          <el-descriptions-item label="核销用户数">{{ couponStats.useUsers }}</el-descriptions-item>
          <el-descriptions-item label="核销金额" :span="2">
            <span class="amount-text">¥{{ couponStats.useAmount }}</span>
          </el-descriptions-item>
        </el-descriptions>

        <h4 style="margin: 20px 0 10px">领取趋势</h4>
        <div class="chart-container">
          <el-table :data="couponStats.receiveTrend" border size="small">
            <el-table-column prop="date" label="日期" />
            <el-table-column prop="count" label="领取数量" />
          </el-table>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import {
  loading, tableData, dialogVisible, statsDialogVisible, isEdit, couponStats,
  searchForm, pagination, form,
  getTypeText, getTypeTagType, getStatusText, getStatusType,
  handleTypeChange, fetchData, handleSearch, handleReset, handleSizeChange,
  handleCurrentChange, handleAdd, handleEdit, handleDelete,
  handleToggleStatus, confirmSubmit, handleViewStats,
  initData
} from './coupon.js'

onMounted(() => {
  initData()
})
</script>

<style scoped lang="scss">
@import './coupon.css';
</style>