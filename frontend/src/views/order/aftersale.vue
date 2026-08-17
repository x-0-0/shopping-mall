<template>
  <div class="aftersale-list">
    <el-card class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="售后编号">
          <el-input
            v-model="searchForm.aftersaleNo"
            placeholder="请输入售后编号"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="订单编号">
          <el-input
            v-model="searchForm.orderNo"
            placeholder="请输入订单编号"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="售后类型">
          <el-select v-model="searchForm.type" placeholder="请选择售后类型" clearable style="width: 150px">
            <el-option label="退货" :value="1" />
            <el-option label="换货" :value="2" />
            <el-option label="退款" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="售后状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 150px">
            <el-option label="待审核" :value="0" />
            <el-option label="审核通过" :value="1" />
            <el-option label="审核拒绝" :value="2" />
            <el-option label="待退货" :value="3" />
            <el-option label="待退款" :value="4" />
            <el-option label="已完成" :value="5" />
            <el-option label="已取消" :value="6" />
          </el-select>
        </el-form-item>
        <el-form-item label="申请时间">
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
            <el-icon class="stat-icon stat-icon-warning"><Clock /></el-icon>
            <div class="stat-info">
              <p class="stat-value">{{ aftersaleStats.pendingAudit }}</p>
              <p class="stat-label">待审核</p>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <el-icon class="stat-icon stat-icon-primary"><Box /></el-icon>
            <div class="stat-info">
              <p class="stat-value">{{ aftersaleStats.pendingReturn }}</p>
              <p class="stat-label">待退货</p>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <el-icon class="stat-icon stat-icon-success"><Wallet /></el-icon>
            <div class="stat-info">
              <p class="stat-value">{{ aftersaleStats.pendingRefund }}</p>
              <p class="stat-label">待退款</p>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <el-icon class="stat-icon stat-icon-info"><CircleCheck /></el-icon>
            <div class="stat-info">
              <p class="stat-value">{{ aftersaleStats.completed }}</p>
              <p class="stat-label">已完成</p>
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <el-card class="table-container">
      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="aftersaleNo" label="售后编号" width="180">
          <template #default="{ row }">
            <span class="aftersale-no" @click="handleView(row)">{{ row.aftersaleNo }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="orderNo" label="订单编号" width="180">
          <template #default="{ row }">
            <span class="order-no">{{ row.orderNo }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="skuName" label="商品名称" min-width="200" />
        <el-table-column prop="type" label="售后类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.type)">{{ getTypeText(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="售后金额" width="120">
          <template #default="{ row }">
            <span class="amount-text">¥{{ row.amount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="售后原因" width="150" show-overflow-tooltip />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="applyTime" label="申请时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">详情</el-button>
            <el-button
              v-if="row.status === 0"
              type="success"
              link
              @click="handleAudit(row, 1)"
            >审核通过</el-button>
            <el-button
              v-if="row.status === 0"
              type="danger"
              link
              @click="handleAudit(row, 2)"
            >审核拒绝</el-button>
            <el-button
              v-if="row.status === 4"
              type="success"
              link
              @click="handleRefund(row)"
            >确认退款</el-button>
            <el-button
              v-if="row.status !== 5 && row.status !== 6"
              type="warning"
              link
              @click="handleHandle(row)"
            >人工干预</el-button>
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
      title="售后详情"
      width="800px"
      top="5vh"
    >
      <div v-if="currentAftersale">
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="售后编号">
            <span class="aftersale-no-large">{{ currentAftersale.aftersaleNo }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="订单编号">
            <span class="order-no-large">{{ currentAftersale.orderNo }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="售后类型">
            <el-tag :type="getTypeTagType(currentAftersale.type)" size="small">{{ getTypeText(currentAftersale.type) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="售后状态">
            <el-tag :type="getStatusType(currentAftersale.status)" size="small">{{ getStatusText(currentAftersale.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="售后金额">
            <span class="amount-text-large">¥{{ currentAftersale.amount }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="申请时间">{{ formatDate(currentAftersale.applyTime) }}</el-descriptions-item>
          <el-descriptions-item label="售后原因" :span="2">{{ currentAftersale.reason }}</el-descriptions-item>
          <el-descriptions-item label="用户备注" :span="2">{{ currentAftersale.remark || '-' }}</el-descriptions-item>
          <el-descriptions-item label="审核时间">{{ formatDate(currentAftersale.auditTime) || '-' }}</el-descriptions-item>
          <el-descriptions-item label="审核备注">{{ currentAftersale.auditRemark || '-' }}</el-descriptions-item>
          <el-descriptions-item label="退款时间">{{ formatDate(currentAftersale.refundTime) || '-' }}</el-descriptions-item>
          <el-descriptions-item label="退款方式">{{ getRefundTypeText(currentAftersale.refundType) || '-' }}</el-descriptions-item>
        </el-descriptions>

        <h4 style="margin: 20px 0 10px">商品信息</h4>
        <el-table :data="currentAftersale?.items || []" border size="small">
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

        <h4 style="margin: 20px 0 10px">售后进度</h4>
        <el-timeline>
          <el-timeline-item
            v-for="(item, index) in currentAftersale.timeline"
            :key="index"
            :timestamp="formatDate(item.time)"
            :type="item.type"
          >
            {{ item.description }}
          </el-timeline-item>
        </el-timeline>
      </div>
    </el-dialog>

    <el-dialog v-model="auditDialogVisible" title="审核售后" width="500px">
      <el-form :model="auditForm" label-width="100px">
        <el-form-item label="审核结果">
          <el-radio-group v-model="auditForm.status">
            <el-radio :value="1">审核通过</el-radio>
            <el-radio :value="2">审核拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审核备注">
          <el-input v-model="auditForm.remark" type="textarea" placeholder="请输入审核备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="auditDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmAudit">确认审核</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="handleDialogVisible" title="人工干预" width="500px">
      <el-form :model="handleForm" label-width="100px">
        <el-form-item label="处理方式">
          <el-select v-model="handleForm.action" placeholder="请选择处理方式" style="width: 100%">
            <el-option label="强制完成" :value="1" />
            <el-option label="强制取消" :value="2" />
            <el-option label="修改状态" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="处理备注">
          <el-input v-model="handleForm.remark" type="textarea" placeholder="请输入处理备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmHandle">确认处理</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { Search, Refresh, Clock, Box, Wallet, CircleCheck } from '@element-plus/icons-vue'
import {
  loading,
  tableData,
  detailDialogVisible,
  auditDialogVisible,
  handleDialogVisible,
  currentAftersale,
  dateRange,
  searchForm,
  pagination,
  auditForm,
  handleForm,
  aftersaleStats,
  getTypeText,
  getTypeTagType,
  getStatusText,
  getStatusType,
  getRefundTypeText,
  formatDate,
  handleSearch,
  handleReset,
  handleSizeChange,
  handleCurrentChange,
  handleView,
  handleAudit,
  confirmAudit,
  handleRefund,
  handleHandle,
  confirmHandle,
  initData
} from './aftersale.js'

onMounted(() => {
  initData()
})
</script>

<style scoped lang="scss">
@import './aftersale.css';
</style>