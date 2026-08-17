<template>
  <div class="refund-manage">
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
        <el-form-item label="退款单号">
          <el-input
            v-model="searchForm.refundNo"
            placeholder="请输入退款单号"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="退款状态">
          <el-select v-model="searchForm.refundStatus" placeholder="请选择退款状态" clearable style="width: 150px">
            <el-option label="待审核" :value="0" />
            <el-option label="审核通过" :value="1" />
            <el-option label="退款中" :value="2" />
            <el-option label="已退款" :value="3" />
            <el-option label="退款失败" :value="4" />
            <el-option label="审核拒绝" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="退款时间">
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
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-container">
      <div class="table-header">
        <div class="header-left">
          <span class="summary-text">
            退款总额：<el-tag type="danger" size="large">{{ formatAmount(totalAmount) }}</el-tag>
            &nbsp;&nbsp;退款单数：<el-tag type="primary" size="large">{{ totalCount }}</el-tag>
          </span>
        </div>
      </div>

      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="refundNo" label="退款单号" width="180" />
        <el-table-column prop="refundAmount" label="退款金额" width="120">
          <template #default="{ row }">
            <span class="amount">{{ formatAmount(row.refundAmount) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="originalAmount" label="原订单金额" width="120">
          <template #default="{ row }">
            <span>{{ formatAmount(row.originalAmount) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="refundReason" label="退款原因" min-width="150" show-overflow-tooltip />
        <el-table-column label="退款状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="refundTime" label="申请时间" width="180" />
        <el-table-column prop="completeTime" label="完成时间" width="180" />
        <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleDetail(row)">详情</el-button>
            <el-button
              v-if="row.status === 0"
              type="success"
              link
              @click="handleApprove(row)"
            >审核通过</el-button>
            <el-button
              v-if="row.status === 0"
              type="danger"
              link
              @click="handleReject(row)"
            >审核拒绝</el-button>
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

    <el-dialog v-model="detailDialogVisible" title="退款详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单号">{{ detailData.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="退款单号">{{ detailData.refundNo }}</el-descriptions-item>
        <el-descriptions-item label="退款金额">{{ formatAmount(detailData.refundAmount) }}</el-descriptions-item>
        <el-descriptions-item label="原订单金额">{{ formatAmount(detailData.originalAmount) }}</el-descriptions-item>
        <el-descriptions-item label="退款原因">{{ detailData.refundReason }}</el-descriptions-item>
        <el-descriptions-item label="退款状态">{{ getStatusText(detailData.status) }}</el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ detailData.refundTime }}</el-descriptions-item>
        <el-descriptions-item label="完成时间">{{ detailData.completeTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="退款方式">{{ detailData.refundMethod || '-' }}</el-descriptions-item>
        <el-descriptions-item label="退款账户">{{ detailData.refundAccount || '-' }}</el-descriptions-item>
        <el-descriptions-item label="审核人">{{ detailData.approver || '-' }}</el-descriptions-item>
        <el-descriptions-item label="审核时间">{{ detailData.approveTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detailData.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="remarkDialogVisible" title="审核拒绝" width="400px">
      <el-form :model="remarkForm" label-width="80px">
        <el-form-item label="拒绝原因">
          <el-input v-model="remarkForm.remark" type="textarea" :rows="4" placeholder="请输入拒绝原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="remarkDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmReject">确认拒绝</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { Search, Refresh } from '@element-plus/icons-vue'
import {
  loading,
  tableData,
  detailDialogVisible,
  remarkDialogVisible,
  dateRange,
  totalAmount,
  totalCount,
  currentRefundId,
  searchForm,
  pagination,
  detailData,
  remarkForm,
  formatAmount,
  getStatusText,
  getStatusType,
  handleSearch,
  handleReset,
  handleSizeChange,
  handleCurrentChange,
  handleDetail,
  handleApprove,
  handleReject,
  confirmReject,
  initData
} from './refund.js'

onMounted(() => {
  initData()
})
</script>

<style scoped lang="scss">
@import './refund.css';
</style>