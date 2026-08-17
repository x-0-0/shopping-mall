<template>
  <div class="spec-page">
    <el-card class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="规格名称">
          <el-input
            v-model="searchForm.keyword"
            placeholder="请输入规格名称"
            clearable
            style="width: 200px"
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
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>新增规格
        </el-button>
      </div>

      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="spuId" label="商品ID" width="100" />
        <el-table-column prop="specName" label="规格名称" width="150" />
        <el-table-column prop="specValue" label="规格值" width="200" />
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="180">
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

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑规格' : '新增规格'"
      width="500px"
    >
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="商品ID">
          <el-input-number v-model="formData.spuId" :min="0" placeholder="商品ID" />
        </el-form-item>
        <el-form-item label="规格名称" prop="specName">
          <el-input v-model="formData.specName" placeholder="请输入规格名称" />
        </el-form-item>
        <el-form-item label="规格值" prop="specValue">
          <el-input v-model="formData.specValue" placeholder="请输入规格值" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="formData.sort" :min="0" :max="999" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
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
  isEdit,
  formRef,
  searchForm,
  pagination,
  formData,
  formRules,
  formatDate,
  handleSearch,
  handleReset,
  handleSizeChange,
  handleCurrentChange,
  handleAdd,
  handleEdit,
  handleDelete,
  handleSubmit,
  initData
} from './spec.js'

onMounted(() => {
  initData()
})
</script>

<style scoped lang="scss">
@import './spec.css';
</style>