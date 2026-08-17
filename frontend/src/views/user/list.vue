<template>
  <div class="user-list">
    <el-card class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键词">
          <el-input
            v-model="searchForm.keyword"
            placeholder="用户名/手机号/邮箱"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 150px">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="性别">
          <el-select v-model="searchForm.gender" placeholder="请选择性别" clearable style="width: 150px">
            <el-option label="未知" :value="0" />
            <el-option label="男" :value="1" />
            <el-option label="女" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="会员等级">
          <el-select v-model="searchForm.memberLevelId" placeholder="请选择会员等级" clearable style="width: 150px">
            <el-option label="普通会员" :value="1" />
            <el-option label="青铜会员" :value="2" />
            <el-option label="白银会员" :value="3" />
            <el-option label="黄金会员" :value="4" />
            <el-option label="钻石会员" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="积分范围">
          <el-input-number
            v-model="searchForm.minPoints"
            placeholder="最小积分"
            :min="0"
            controls-position="right"
            style="width: 120px"
          />
          <span style="margin: 0 10px">-</span>
          <el-input-number
            v-model="searchForm.maxPoints"
            placeholder="最大积分"
            :min="0"
            controls-position="right"
            style="width: 120px"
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
            <el-icon class="stat-icon stat-icon-primary"><User /></el-icon>
            <div class="stat-info">
              <p class="stat-value">{{ userStats.totalUsers || 0 }}</p>
              <p class="stat-label">总用户数</p>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <el-icon class="stat-icon stat-icon-success"><UserFilled /></el-icon>
            <div class="stat-info">
              <p class="stat-value">{{ userStats.todayNewUsers || 0 }}</p>
              <p class="stat-label">今日新增</p>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <el-icon class="stat-icon stat-icon-warning"><Avatar /></el-icon>
            <div class="stat-info">
              <p class="stat-value">{{ userStats.activeUsers || 0 }}</p>
              <p class="stat-label">活跃用户</p>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <el-icon class="stat-icon stat-icon-danger"><Delete /></el-icon>
            <div class="stat-info">
              <p class="stat-value">{{ userStats.disabledUsers || 0 }}</p>
              <p class="stat-label">禁用用户</p>
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <el-card class="table-container">
      <div class="table-header">
        <div class="header-left">
          <el-button type="success" :disabled="selectedIds.length === 0" @click="handleBatchEnable">
            <el-icon><Check /></el-icon>批量启用
          </el-button>
          <el-button type="danger" :disabled="selectedIds.length === 0" @click="handleBatchDisable">
            <el-icon><Close /></el-icon>批量禁用
          </el-button>
        </div>
        <div class="header-right">
          <el-button type="primary" @click="handleExport">
            <el-icon><Download /></el-icon>导出用户
          </el-button>
        </div>
      </div>

      <el-table :data="tableData" v-loading="loading" border @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="用户ID" width="100" />
        <el-table-column label="用户信息" min-width="200">
          <template #default="{ row }">
            <div class="user-info">
              <el-avatar :size="50" :src="row.avatar" class="user-avatar">
                <el-icon><UserFilled /></el-icon>
              </el-avatar>
              <div class="user-detail">
                <p class="user-name">{{ row.nickname || row.username }}</p>
                <p class="user-phone">{{ row.phone }}</p>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="email" label="邮箱" width="180" />
        <el-table-column prop="gender" label="性别" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.gender === 1" type="primary" size="small">男</el-tag>
            <el-tag v-else-if="row.gender === 2" type="danger" size="small">女</el-tag>
            <el-tag v-else type="info" size="small">未知</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="memberLevelName" label="会员等级" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.memberLevelName" type="warning" size="small">{{ row.memberLevelName }}</el-tag>
            <span v-else>普通会员</span>
          </template>
        </el-table-column>
        <el-table-column prop="points" label="积分" width="100" />
        <el-table-column prop="growth" label="成长值" width="100" />
        <el-table-column prop="orderCount" label="订单数" width="100">
          <template #default="{ row }">
            <span class="link-text" @click="handleViewOrders(row.id)">{{ row.orderCount || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="消费金额" width="120">
          <template #default="{ row }">
            <span class="amount-text">¥{{ row.totalAmount || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success" size="small">启用</el-tag>
            <el-tag v-else type="danger" size="small">禁用</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleView(row)">
              <el-icon><View /></el-icon>查看
            </el-button>
            <el-button v-if="row.status === 1" type="warning" size="small" @click="handleDisable(row.id)">
              禁用
            </el-button>
            <el-button v-if="row.status === 0" type="success" size="small" @click="handleEnable(row.id)">
              启用
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </el-card>

    <el-dialog v-model="detailVisible" title="用户详情" width="900px">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="基本信息" name="info">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="用户ID">{{ userDetail.id }}</el-descriptions-item>
            <el-descriptions-item label="用户名">{{ userDetail.username }}</el-descriptions-item>
            <el-descriptions-item label="昵称">{{ userDetail.nickname }}</el-descriptions-item>
            <el-descriptions-item label="手机号">{{ userDetail.phone }}</el-descriptions-item>
            <el-descriptions-item label="邮箱">{{ userDetail.email }}</el-descriptions-item>
            <el-descriptions-item label="性别">{{ formatGender(userDetail.gender) }}</el-descriptions-item>
            <el-descriptions-item label="生日">{{ userDetail.birthday }}</el-descriptions-item>
            <el-descriptions-item label="会员等级">{{ userDetail.memberLevelName || '普通会员' }}</el-descriptions-item>
            <el-descriptions-item label="积分">{{ userDetail.points }}</el-descriptions-item>
            <el-descriptions-item label="成长值">{{ userDetail.growth }}</el-descriptions-item>
            <el-descriptions-item label="订单数量">{{ userDetail.orderCount || 0 }}</el-descriptions-item>
            <el-descriptions-item label="消费金额">¥{{ userDetail.totalAmount || 0 }}</el-descriptions-item>
            <el-descriptions-item label="优惠券">{{ userDetail.couponCount || 0 }}张</el-descriptions-item>
            <el-descriptions-item label="收藏数">{{ userDetail.favoriteCount || 0 }}件</el-descriptions-item>
            <el-descriptions-item label="足迹数">{{ userDetail.footprintCount || 0 }}条</el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag v-if="userDetail.status === 1" type="success" size="small">启用</el-tag>
              <el-tag v-else type="danger" size="small">禁用</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="注册时间">{{ formatDate(userDetail.createTime) }}</el-descriptions-item>
          </el-descriptions>
        </el-tab-pane>

        <el-tab-pane label="编辑信息" name="edit">
          <el-form :model="editForm" label-width="100px" style="max-width: 600px; margin-top: 20px;">
            <el-form-item label="头像">
              <el-input v-model="editForm.avatar" placeholder="请输入头像URL" />
            </el-form-item>
            <el-form-item label="昵称">
              <el-input v-model="editForm.nickname" placeholder="请输入昵称" />
            </el-form-item>
            <el-form-item label="性别">
              <el-radio-group v-model="editForm.gender">
                <el-radio :label="0">未知</el-radio>
                <el-radio :label="1">男</el-radio>
                <el-radio :label="2">女</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="生日">
              <el-date-picker
                v-model="editForm.birthday"
                type="date"
                placeholder="选择生日"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="editForm.email" placeholder="请输入邮箱" />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="editForm.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleUpdateUser">保存修改</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="积分管理" name="points">
          <div class="adjust-section">
            <el-form :inline="true" label-width="100px">
              <el-form-item label="当前积分">
                <el-input-number v-model="adjustPoints" :min="0" controls-position="right" style="width: 150px" />
                <el-button type="primary" size="small" @click="handleAdjustPoints" style="margin-left: 10px;">调整积分</el-button>
              </el-form-item>
            </el-form>
            <el-form :inline="true" label-width="100px">
              <el-form-item label="当前成长值">
                <el-input-number v-model="adjustGrowth" :min="0" controls-position="right" style="width: 150px" />
                <el-button type="primary" size="small" @click="handleAdjustGrowth" style="margin-left: 10px;">调整成长值</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-tab-pane>

        <el-tab-pane label="收货地址" name="address">
          <el-table :data="userDetail.addressList || []" border style="margin-top: 10px;">
            <el-table-column prop="receiverName" label="收货人" width="120" />
            <el-table-column prop="receiverPhone" label="电话" width="150" />
            <el-table-column label="地址" min-width="250">
              <template #default="{ row }">
                {{ row.province }} {{ row.city }} {{ row.district }} {{ row.detailAddress }}
              </template>
            </el-table-column>
            <el-table-column prop="isDefault" label="默认地址" width="100" align="center">
              <template #default="{ row }">
                <el-tag v-if="row.isDefault === 1" type="success" size="small">默认</el-tag>
                <span v-else>-</span>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { Search, Refresh, User, UserFilled, Avatar, Delete, Check, Close, Download, View } from '@element-plus/icons-vue'
import {
  loading,
  tableData,
  selectedIds,
  detailVisible,
  userDetail,
  userStats,
  adjustPoints,
  adjustGrowth,
  activeTab,
  editForm,
  searchForm,
  pagination,
  fetchData,
  fetchStats,
  handleSearch,
  handleReset,
  handleSelectionChange,
  handleView,
  handleEnable,
  handleDisable,
  handleBatchEnable,
  handleBatchDisable,
  handleUpdateUser,
  handleAdjustPoints,
  handleAdjustGrowth,
  handleExport,
  handleViewOrders,
  handleSizeChange,
  handleCurrentChange,
  formatDate,
  formatGender,
  initData
} from './list.js'

onMounted(() => {
  initData()
})
</script>

<style scoped lang="scss">
@import './list.css';
</style>