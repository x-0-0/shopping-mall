<template>
  <div class="category-page">
    <el-card class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="分类名称">
          <el-input
            v-model="searchForm.keyword"
            placeholder="请输入分类名称"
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

    <el-card class="tree-container">
      <div class="tree-header">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>新增分类
        </el-button>
      </div>

      <el-tree
        :data="categoryTree"
        :props="{ label: 'name', children: 'children' }"
        node-key="id"
        :default-expand-all="true"
        highlight-current
        @node-click="handleNodeClick"
        @node-contextmenu="handleContextMenu"
      >
        <template #default="{ node, data }">
          <div class="tree-node">
            <span>{{ node.label }}</span>
            <span class="node-actions">
              <el-tag :type="data.status === 1 ? 'success' : 'info'" size="small">{{ data.status === 1 ? '启用' : '禁用' }}</el-tag>
              <el-button type="text" size="small" @click.stop="handleEdit(data)">编辑</el-button>
              <el-button type="text" size="small" @click.stop="handleAddChild(data)">添加子分类</el-button>
              <el-button type="text" size="small" @click.stop="handleToggleStatus(data)">{{ data.status === 1 ? '禁用' : '启用' }}</el-button>
              <el-button type="text" size="small" @click.stop="handleDelete(data)">删除</el-button>
            </span>
          </div>
        </template>
      </el-tree>

      <div class="tree-stats">
        <el-row :gutter="20">
          <el-col :span="6">
            <div class="stat-item">
              <span class="stat-value">{{ stats.total }}</span>
              <span class="stat-label">分类总数</span>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-item">
              <span class="stat-value">{{ stats.enabled }}</span>
              <span class="stat-label">已启用</span>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-item">
              <span class="stat-value">{{ stats.disabled }}</span>
              <span class="stat-label">已禁用</span>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-item">
              <span class="stat-value">{{ stats.maxLevel }}</span>
              <span class="stat-label">最大层级</span>
            </div>
          </el-col>
        </el-row>
      </div>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑分类' : (isAddChild ? '添加子分类' : '新增分类')"
      width="500px"
    >
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="上级分类" v-if="isAddChild">
          <el-tag type="info">{{ parentCategory?.name }}</el-tag>
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="formData.sortOrder" :min="0" :max="999" placeholder="排序序号" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="formData.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="formData.description" type="textarea" placeholder="请输入分类描述" :rows="3" />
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
  searchForm,
  categoryTree,
  dialogVisible,
  isEdit,
  isAddChild,
  formRef,
  parentCategory,
  formData,
  formRules,
  stats,
  handleSearch,
  handleReset,
  handleNodeClick,
  handleContextMenu,
  handleAdd,
  handleAddChild,
  handleEdit,
  handleToggleStatus,
  handleDelete,
  handleSubmit,
  initData
} from './category.js'

onMounted(() => {
  initData()
})
</script>

<style scoped lang="scss">
@import './category.css';
</style>