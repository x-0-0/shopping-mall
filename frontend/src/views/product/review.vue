<template>
  <div class="review-page">
    <el-card class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="商品名称">
          <el-input
            v-model="searchForm.keyword"
            placeholder="请输入商品名称"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="评价状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 150px">
            <el-option label="待审核" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已拒绝" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="评分">
          <el-select v-model="searchForm.score" placeholder="请选择评分" clearable style="width: 120px">
            <el-option label="5星" :value="5" />
            <el-option label="4星" :value="4" />
            <el-option label="3星" :value="3" />
            <el-option label="2星" :value="2" />
            <el-option label="1星" :value="1" />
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

    <el-card class="stat-card">
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="stat-item">
            <span class="stat-value">{{ stats.total }}</span>
            <span class="stat-label">评价总数</span>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <span class="stat-value">{{ stats.pending }}</span>
            <span class="stat-label">待审核</span>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <span class="stat-value">{{ stats.approved }}</span>
            <span class="stat-label">已通过</span>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <span class="stat-value">{{ stats.averageScore }}</span>
            <span class="stat-label">平均评分</span>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <el-card class="table-container">
      <div class="table-header">
        <el-button
          type="success"
          :disabled="selectedIds.length === 0"
          @click="handleBatchApprove"
        >
          <el-icon><Check /></el-icon>批量审核通过
        </el-button>
        <el-button
          type="warning"
          :disabled="selectedIds.length === 0"
          @click="handleBatchReject"
        >
          <el-icon><Close /></el-icon>批量拒绝
        </el-button>
      </div>

      <el-table
        :data="tableData"
        v-loading="loading"
        @selection-change="handleSelectionChange"
        border
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="商品信息" min-width="200">
          <template #default="{ row }">
            <div class="product-info">
              <el-image
                v-if="row.productImage"
                :src="row.productImage"
                fit="cover"
                class="product-img"
              />
              <div class="product-desc">
                <p class="product-name">{{ row.productName }}</p>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="用户" width="120">
          <template #default="{ row }">
            <div class="user-info">
              <el-avatar :size="32" :src="row.userAvatar">
                {{ row.userName?.charAt(0) || 'U' }}
              </el-avatar>
              <span>{{ row.userName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="评分" width="100">
          <template #default="{ row }">
            <div class="score-stars">
              <el-icon v-for="i in 5" :key="i" :class="{ 'active': i <= row.score }">
                <Star />
              </el-icon>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="评价内容" min-width="300">
          <template #default="{ row }">
            <p class="review-content">{{ row.content }}</p>
            <div class="review-images" v-if="row.images && row.images.length > 0">
              <el-image
                v-for="(img, index) in row.images.slice(0, 3)"
                :key="index"
                :src="img"
                :preview-src-list="row.images"
                fit="cover"
                class="review-img"
              />
              <span v-if="row.images.length > 3" class="more-images">+{{ row.images.length - 3 }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="官方回复" width="200">
          <template #default="{ row }">
            <span v-if="row.reply" class="reply-content">{{ row.reply }}</span>
            <span v-else class="no-reply">暂无回复</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" effect="dark">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="评价时间" width="180">
          <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="250">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 0"
              type="success"
              link
              @click="handleApprove(row)"
            >审核通过</el-button>
            <el-button
              v-if="row.status === 0"
              type="warning"
              link
              @click="handleReject(row)"
            >拒绝</el-button>
            <el-button type="primary" link @click="handleReply(row)">回复</el-button>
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

    <el-dialog
      v-model="replyDialogVisible"
      :title="`回复用户: ${currentReview?.userName}`"
      width="500px"
    >
      <el-form :model="replyForm" :rules="replyRules" ref="replyFormRef" label-width="80px">
        <el-form-item label="回复内容" prop="content">
          <el-input v-model="replyForm.content" type="textarea" placeholder="请输入回复内容" :rows="4" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="replyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitReply">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { Search, Refresh, Check, Close, Star } from '@element-plus/icons-vue'
import {
  loading,
  tableData,
  selectedIds,
  replyDialogVisible,
  currentReview,
  replyFormRef,
  searchForm,
  pagination,
  replyForm,
  replyRules,
  stats,
  formatDate,
  getStatusType,
  getStatusText,
  handleSearch,
  handleReset,
  handleSelectionChange,
  handleSizeChange,
  handleCurrentChange,
  handleApprove,
  handleReject,
  handleBatchApprove,
  handleBatchReject,
  handleReply,
  handleSubmitReply,
  handleDelete,
  initData
} from './review.js'

onMounted(() => {
  initData()
})
</script>

<style scoped lang="scss">
@import './review.css';
</style>