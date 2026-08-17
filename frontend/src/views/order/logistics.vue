<template>
  <div class="logistics-list">
    <el-card class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="物流公司">
          <el-input
            v-model="searchForm.name"
            placeholder="请输入物流公司名称"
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
            <el-icon><Plus /></el-icon>新增物流公司
          </el-button>
          <el-button type="danger" @click="handleBatchDelete" :disabled="selectedIds.length === 0">
            <el-icon><Delete /></el-icon>批量删除
          </el-button>
        </div>
      </div>

      <el-table :data="tableData" v-loading="loading" border @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="物流公司" width="150" />
        <el-table-column prop="code" label="物流编码" width="150" />
        <el-table-column prop="logo" label="Logo" width="100">
          <template #default="{ row }">
            <el-image
              v-if="row.logo"
              :src="row.logo"
              fit="cover"
              style="width: 40px; height: 40px; border-radius: 4px"
            />
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="apiUrl" label="接口地址" width="250" show-overflow-tooltip />
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-switch
              :value="row.status === 1"
              @change="handleToggleStatus(row)"
              active-color="#13ce66"
              inactive-color="#ff4949"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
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

    <el-card class="track-card">
      <div class="track-header">
        <h3>物流轨迹查询</h3>
      </div>
      <el-form :inline="true" :model="trackForm">
        <el-form-item label="物流公司">
          <el-select v-model="trackForm.company" placeholder="请选择物流公司" style="width: 180px">
            <el-option v-for="item in logisticsOptions" :key="item.id" :label="item.name" :value="item.code" />
          </el-select>
        </el-form-item>
        <el-form-item label="物流单号">
          <el-input
            v-model="trackForm.trackingNo"
            placeholder="请输入物流单号"
            style="width: 250px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQueryTrack">
            <el-icon><Search /></el-icon>查询轨迹
          </el-button>
        </el-form-item>
      </el-form>

      <div v-if="trackData.length > 0" class="track-result">
        <el-timeline>
          <el-timeline-item
            v-for="(item, index) in trackData"
            :key="index"
            :timestamp="item.time"
            :type="index === 0 ? 'success' : 'primary'"
            :icon="index === 0 ? CircleCheck : CircleClose"
          >
            <div class="track-item">
              <p class="track-status">{{ item.status }}</p>
              <p class="track-location" v-if="item.location">{{ item.location }}</p>
            </div>
          </el-timeline-item>
        </el-timeline>
      </div>
      <div v-else class="track-empty">
        <el-empty description="请输入物流单号查询轨迹" />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑物流公司' : '新增物流公司'" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="物流公司" prop="name">
          <el-input v-model="form.name" placeholder="请输入物流公司名称" />
        </el-form-item>
        <el-form-item label="物流编码" prop="code">
          <el-input v-model="form.code" placeholder="请输入物流编码" />
        </el-form-item>
        <el-form-item label="Logo">
          <el-input v-model="form.logo" placeholder="请输入Logo地址" />
        </el-form-item>
        <el-form-item label="接口地址">
          <el-input v-model="form.apiUrl" placeholder="请输入轨迹查询接口地址" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" :max="999" />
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
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { Search, Refresh, Plus, CircleCheck, CircleClose, Delete } from '@element-plus/icons-vue'
import {
  loading,
  tableData,
  dialogVisible,
  isEdit,
  selectedIds,
  searchForm,
  pagination,
  form,
  trackForm,
  trackData,
  logisticsOptions,
  handleSearch,
  handleReset,
  handleSizeChange,
  handleCurrentChange,
  handleAdd,
  handleEdit,
  handleDelete,
  handleBatchDelete,
  handleSelectionChange,
  handleToggleStatus,
  confirmSubmit,
  handleQueryTrack,
  initData
} from './logistics.js'

onMounted(() => {
  initData()
})
</script>

<style scoped lang="scss">
@import './logistics.css';
</style>