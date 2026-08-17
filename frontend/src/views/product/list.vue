<template>
  <div class="product-list">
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
        <el-form-item label="分类">
          <el-cascader
            v-model="searchForm.categoryId"
            :options="categoryTree"
            :props="{ value: 'id', label: 'name', children: 'children', checkStrictly: true }"
            placeholder="请选择分类"
            clearable
            style="width: 250px"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 150px">
            <el-option label="上架" :value="1" />
            <el-option label="下架" :value="0" />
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
            <el-icon class="stat-icon stat-icon-success"><Goods /></el-icon>
            <div class="stat-info">
              <p class="stat-value">{{ productStats.total }}</p>
              <p class="stat-label">商品总数</p>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <el-icon class="stat-icon stat-icon-primary"><ShoppingCart /></el-icon>
            <div class="stat-info">
              <p class="stat-value">{{ productStats.onSale }}</p>
              <p class="stat-label">上架商品</p>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <el-icon class="stat-icon stat-icon-warning"><Box /></el-icon>
            <div class="stat-info">
              <p class="stat-value">{{ productStats.offSale }}</p>
              <p class="stat-label">下架商品</p>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <el-icon class="stat-icon stat-icon-info"><View /></el-icon>
            <div class="stat-info">
              <p class="stat-value">{{ productStats.totalViews }}</p>
              <p class="stat-label">总浏览量</p>
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <el-card class="table-container">
      <div class="table-header">
        <div class="header-left">
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>新增商品
          </el-button>
          <el-button
            type="success"
            :disabled="selectedIds.length === 0"
            @click="handleBatchOnSale"
          >
            <el-icon><ShoppingCart /></el-icon>批量上架
          </el-button>
          <el-button
            type="warning"
            :disabled="selectedIds.length === 0"
            @click="handleBatchOffSale"
          >
            <el-icon><Box /></el-icon>批量下架
          </el-button>
        </div>
        <div class="header-right">
          <el-button type="info" @click="handleExport">
            <el-icon><Download /></el-icon>导出
          </el-button>
        </div>
      </div>

      <el-table
        :data="tableData"
        v-loading="loading"
        @selection-change="handleSelectionChange"
        border
        style="width: 100%"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="商品信息" min-width="300">
          <template #default="{ row }">
            <div class="product-info">
              <el-image
                v-if="row.mainImage"
                :src="row.mainImage"
                :preview-src-list="[row.mainImage]"
                fit="cover"
                class="product-img"
              />
              <div class="product-desc">
                <p class="product-name" @click="handleView(row)">{{ row.name }}</p>
                <p class="product-category" v-if="row.categoryName">
                  <el-tag size="small" type="info">{{ row.categoryName }}</el-tag>
                </p>
                <p class="product-desc-text" v-if="row.description">{{ row.description }}</p>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="价格" width="150">
          <template #default="{ row }">
            <div class="price-info">
              <span class="price-text">
                ¥{{ row.minPrice || 0 }}
                <span v-if="row.maxPrice && row.maxPrice !== row.minPrice">~{{ row.maxPrice }}</span>
              </span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="totalStock" label="库存" width="100">
          <template #default="{ row }">
            <span :class="{'stock-warning': row.totalStock < 10, 'stock-danger': row.totalStock === 0}">
              {{ row.totalStock || 0 }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="saleCount" label="销量" width="100">
          <template #default="{ row }">
            <span class="sale-count">{{ row.saleCount || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="浏览" width="100" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" effect="dark">
              {{ row.status === 1 ? '上架' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">详情</el-button>
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button
              v-if="row.status === 1"
              type="warning"
              link
              @click="handleOffSale(row)"
            >下架</el-button>
            <el-button
              v-else
              type="success"
              link
              @click="handleOnSale(row)"
            >上架</el-button>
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
      v-model="detailDialogVisible"
      title="商品详情"
      width="700px"
      top="5vh"
    >
      <div v-if="currentProduct">
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="商品ID">{{ currentProduct.id }}</el-descriptions-item>
          <el-descriptions-item label="商品名称" :span="3">{{ currentProduct.name }}</el-descriptions-item>
          <el-descriptions-item label="分类">{{ currentProduct.categoryName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="currentProduct.status === 1 ? 'success' : 'info'" size="small">
              {{ currentProduct.status === 1 ? '上架' : '下架' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="价格范围">
            ¥{{ currentProduct.minPrice || 0 }}
            <span v-if="currentProduct.maxPrice && currentProduct.maxPrice !== currentProduct.minPrice">
              ~{{ currentProduct.maxPrice }}
            </span>
          </el-descriptions-item>
          <el-descriptions-item label="总库存">{{ currentProduct.totalStock || 0 }}</el-descriptions-item>
          <el-descriptions-item label="销量">{{ currentProduct.saleCount || 0 }}</el-descriptions-item>
          <el-descriptions-item label="浏览量">{{ currentProduct.viewCount || 0 }}</el-descriptions-item>
          <el-descriptions-item label="商品描述" :span="4">{{ currentProduct.description || '-' }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ formatDate(currentProduct.createTime) }}</el-descriptions-item>
          <el-descriptions-item label="更新时间">{{ formatDate(currentProduct.updateTime) }}</el-descriptions-item>
        </el-descriptions>

        <div v-if="currentProduct.mainImage" class="product-images">
          <h4>商品图片</h4>
          <el-image
            :src="currentProduct.mainImage"
            :preview-src-list="getProductImages(currentProduct)"
            fit="cover"
            style="width: 100px; height: 100px; border-radius: 4px; margin-right: 10px"
          />
        </div>
      </div>
    </el-dialog>

    <el-dialog
      v-model="formDialogVisible"
      :title="isEdit ? '编辑商品' : '新增商品'"
      width="800px"
      top="5vh"
    >
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-cascader
            v-model="formData.categoryId"
            :options="categoryTree"
            :props="{ value: 'id', label: 'name', children: 'children', checkStrictly: true }"
            placeholder="请选择分类"
          />
        </el-form-item>
        <el-form-item label="主图">
          <el-input v-model="formData.mainImage" placeholder="请输入主图URL" />
        </el-form-item>
        <el-form-item label="副图">
          <el-input v-model="formData.subImages" placeholder="请输入副图URL，用逗号分隔" />
        </el-form-item>
        <el-form-item label="商品描述">
          <el-input v-model="formData.description" type="textarea" placeholder="请输入商品描述" :rows="3" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="formData.status">
            <el-radio :value="1">上架</el-radio>
            <el-radio :value="0">下架</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-divider content-position="left">SKU规格</el-divider>
        <div v-if="formData.skuList.length > 0">
          <div v-for="(sku, index) in formData.skuList" :key="index" class="sku-item">
            <el-row :gutter="20">
              <el-col :span="6">
                <el-input v-model="sku.name" placeholder="SKU名称" />
              </el-col>
              <el-col :span="6">
                <el-input v-model="sku.specValues" placeholder="规格值(JSON)" />
              </el-col>
              <el-col :span="4">
                <el-input-number v-model="sku.price" :min="0" placeholder="价格" />
              </el-col>
              <el-col :span="4">
                <el-input-number v-model="sku.stock" :min="0" placeholder="库存" />
              </el-col>
              <el-col :span="4">
                <el-button type="danger" @click="removeSkuItem(index)">删除</el-button>
              </el-col>
            </el-row>
          </div>
        </div>
        <el-button type="primary" size="small" @click="addSkuItem">添加SKU</el-button>

        <el-divider content-position="left">商品规格</el-divider>
        <div v-if="formData.specList.length > 0">
          <div v-for="(spec, index) in formData.specList" :key="index" class="spec-item">
            <el-row :gutter="20">
              <el-col :span="10">
                <el-input v-model="spec.specName" placeholder="规格名称" />
              </el-col>
              <el-col :span="10">
                <el-input v-model="spec.specValue" placeholder="规格值" />
              </el-col>
              <el-col :span="4">
                <el-button type="danger" @click="removeSpecItem(index)">删除</el-button>
              </el-col>
            </el-row>
          </div>
        </div>
        <el-button type="primary" size="small" @click="addSpecItem">添加规格</el-button>
      </el-form>
      <template #footer>
        <el-button @click="formDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { Search, Refresh, Plus, Goods, ShoppingCart, Box, View, Download } from '@element-plus/icons-vue'
import {
  loading,
  tableData,
  selectedIds,
  categoryTree,
  searchForm,
  pagination,
  productStats,
  detailDialogVisible,
  currentProduct,
  formDialogVisible,
  isEdit,
  formRef,
  formData,
  formRules,
  formatDate,
  getProductImages,
  fetchCategoryTree,
  fetchData,
  handleSearch,
  handleReset,
  handleSelectionChange,
  handleSizeChange,
  handleCurrentChange,
  handleAdd,
  handleView,
  handleEdit,
  handleSubmit,
  handleOnSale,
  handleOffSale,
  handleBatchOnSale,
  handleBatchOffSale,
  handleDelete,
  handleExport,
  addSkuItem,
  removeSkuItem,
  addSpecItem,
  removeSpecItem
} from './list.js'

onMounted(() => {
  fetchCategoryTree()
  fetchData()
})
</script>

<style scoped lang="scss">
@import './list.css';

.sku-item, .spec-item {
  margin-bottom: 10px;
  padding: 10px;
  background: #fafafa;
  border-radius: 4px;
}
</style>