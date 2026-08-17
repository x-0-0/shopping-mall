<template>
  <div class="stock-page">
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
        <el-form-item label="库存状态">
          <el-select v-model="searchForm.stockStatus" placeholder="请选择库存状态" clearable style="width: 150px">
            <el-option label="已缺货" :value="0" />
            <el-option label="库存预警" :value="1" />
            <el-option label="正常库存" :value="2" />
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
            <span class="stat-value">{{ stats.totalStock }}</span>
            <span class="stat-label">总库存</span>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <span class="stat-value">{{ stats.normal }}</span>
            <span class="stat-label">正常库存</span>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item warning">
            <span class="stat-value">{{ stats.warning }}</span>
            <span class="stat-label">库存预警</span>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item danger">
            <span class="stat-value">{{ stats.outOfStock }}</span>
            <span class="stat-label">已缺货</span>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <el-card class="table-container">
      <div class="table-header">
        <el-button type="primary" @click="handleUpdateStock">
          <el-icon><Edit /></el-icon>调整库存
        </el-button>
      </div>

      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="spuId" label="商品ID" width="100" />
        <el-table-column prop="skuName" label="SKU名称" min-width="200" />
        <el-table-column prop="specValues" label="规格值" width="200" />
        <el-table-column prop="price" label="价格" width="120" />
        <el-table-column prop="stock" label="库存" width="100">
          <template #default="{ row }">
            <span :class="getStockClass(row)">{{ row.stock }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleUpdateStock(row)">调整</el-button>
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
      v-model="stockDialogVisible"
      title="调整库存"
      width="400px"
    >
      <el-form :model="stockForm" :rules="stockRules" ref="stockFormRef" label-width="100px">
        <el-form-item label="SKU ID" v-if="currentStock">
          <el-tag type="info">{{ currentStock.id }}</el-tag>
        </el-form-item>
        <el-form-item label="SKU名称" v-if="currentStock">
          <el-tag type="info">{{ currentStock.skuName }}</el-tag>
        </el-form-item>
        <el-form-item label="当前库存" v-if="currentStock">
          <el-tag>{{ currentStock.stock }}</el-tag>
        </el-form-item>
        <el-form-item label="调整数量" prop="quantity">
          <el-input-number
            v-model="stockForm.quantity"
            :min="-99999"
            :max="99999"
            placeholder="请输入调整数量（负数减少库存，正数增加库存）"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="stockDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitStock">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { Search, Refresh, Edit } from '@element-plus/icons-vue'
import {
  loading,
  tableData,
  stockDialogVisible,
  isEditStock,
  currentStock,
  stockFormRef,
  searchForm,
  pagination,
  stockForm,
  stockRules,
  stats,
  formatDate,
  getStockClass,
  handleSearch,
  handleReset,
  handleSizeChange,
  handleCurrentChange,
  handleUpdateStock,
  handleSubmitStock,
  initData
} from './stock.js'

onMounted(() => {
  initData()
})
</script>

<style scoped lang="scss">
@import './stock.css';
</style>