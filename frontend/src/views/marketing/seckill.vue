<template>
  <div class="seckill-manage">
    <el-card class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="活动名称">
          <el-input
            v-model="searchForm.name"
            placeholder="请输入活动名称"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="活动状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 150px">
            <el-option label="待开始" :value="0" />
            <el-option label="进行中" :value="1" />
            <el-option label="已结束" :value="2" />
            <el-option label="已关闭" :value="3" />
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
            <el-icon><Plus /></el-icon>新增秒杀活动
          </el-button>
        </div>
      </div>

      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="活动名称" width="200" show-overflow-tooltip />
        <el-table-column prop="startTime" label="开始时间" width="180" />
        <el-table-column prop="endTime" label="结束时间" width="180" />
        <el-table-column prop="preheatTime" label="预热时间" width="180" />
        <el-table-column prop="totalStock" label="总库存" width="100" />
        <el-table-column prop="soldCount" label="已售" width="100" />
        <el-table-column prop="totalAmount" label="成交额" width="120">
          <template #default="{ row }">
            <span class="amount-text">¥{{ row.totalAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleViewProducts(row)">管理商品</el-button>
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button
              v-if="row.status === 0"
              type="success"
              link
              @click="handleToggleStatus(row, 1)"
            >启动</el-button>
            <el-button
              v-if="row.status === 1"
              type="warning"
              link
              @click="handleToggleStatus(row, 3)"
            >关闭</el-button>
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑秒杀活动' : '新增秒杀活动'" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="活动名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入活动名称" />
        </el-form-item>
        <el-form-item label="预热时间">
          <el-date-picker v-model="form.preheatTime" type="datetime" style="width: 100%" />
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker v-model="form.startTime" type="datetime" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-date-picker v-model="form.endTime" type="datetime" style="width: 100%" />
        </el-form-item>
        <el-form-item label="每人限购">
          <el-input-number v-model="form.perLimit" :min="1" :max="10" style="width: 100%" />
          <span style="margin-left: 10px">件</span>
        </el-form-item>
        <el-form-item label="活动说明">
          <el-input v-model="form.description" type="textarea" placeholder="请输入活动说明" />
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

    <el-dialog v-model="productDialogVisible" title="秒杀商品管理" width="800px">
      <div class="product-dialog-header">
        <el-input
          v-model="productSearch"
          placeholder="搜索商品"
          clearable
          style="width: 300px"
          @keyup.enter="fetchProductList"
        />
        <el-button type="primary" @click="handleAddProduct">
          <el-icon><Plus /></el-icon>添加商品
        </el-button>
      </div>

      <el-table :data="productList" v-loading="productLoading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="skuName" label="商品名称" min-width="200" />
        <el-table-column prop="skuSpec" label="规格" width="150" />
        <el-table-column prop="originalPrice" label="原价" width="100">
          <template #default="{ row }">
            ¥{{ row.originalPrice }}
          </template>
        </el-table-column>
        <el-table-column prop="seckillPrice" label="秒杀价" width="100">
          <template #default="{ row }">
            <span class="seckill-price">¥{{ row.seckillPrice }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="秒杀库存" width="100" />
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEditProduct(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDeleteProduct(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <el-dialog v-model="addProductDialogVisible" title="添加秒杀商品" width="600px">
      <el-form :model="productForm" label-width="100px">
        <el-form-item label="商品名称">
          <el-select v-model="productForm.skuId" placeholder="请选择商品" style="width: 100%">
            <el-option v-for="item in allProducts" :key="item.id" :label="item.skuName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="秒杀价格">
          <el-input-number v-model="productForm.seckillPrice" :min="0" :max="9999" style="width: 100%" />
        </el-form-item>
        <el-form-item label="秒杀库存">
          <el-input-number v-model="productForm.stock" :min="1" :max="9999" style="width: 100%" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="productForm.sortOrder" :min="0" :max="999" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addProductDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmAddProduct">确认添加</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import {
  loading,
  tableData,
  dialogVisible,
  productDialogVisible,
  addProductDialogVisible,
  isEdit,
  productLoading,
  productList,
  productSearch,
  allProducts,
  searchForm,
  pagination,
  form,
  productForm,
  getStatusText,
  getStatusType,
  handleSearch,
  handleReset,
  handleSizeChange,
  handleCurrentChange,
  handleAdd,
  handleEdit,
  handleDelete,
  handleToggleStatus,
  confirmSubmit,
  handleViewProducts,
  fetchProductList,
  handleAddProduct,
  handleEditProduct,
  handleDeleteProduct,
  confirmAddProduct,
  initData
} from './seckill.js'

onMounted(() => {
  initData()
})
</script>

<style scoped lang="scss">
@import './seckill.css';
</style>