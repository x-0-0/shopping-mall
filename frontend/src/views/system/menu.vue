<template>
  <div class="menu-manage">
    <el-card class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="菜单名称">
          <el-input
            v-model="searchForm.name"
            placeholder="请输入菜单名称"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="菜单类型">
          <el-select v-model="searchForm.type" placeholder="请选择菜单类型" clearable style="width: 150px">
            <el-option label="目录" :value="1" />
            <el-option label="菜单" :value="2" />
            <el-option label="按钮" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 120px">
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
            <el-icon><Plus /></el-icon>新增菜单
          </el-button>
        </div>
      </div>

      <div class="tree-container">
        <el-tree
          :data="menuTree"
          :props="{ label: 'name', children: 'children' }"
          node-key="id"
          :default-expand-all="true"
          highlight-current
          @node-click="handleNodeClick"
        >
          <template #default="{ node, data }">
            <div class="tree-node">
              <span class="node-icon">
                <el-icon v-if="data.icon"><component :is="getIcon(data.icon)" /></el-icon>
                <span v-else>{{ getTypeIcon(data.type) }}</span>
              </span>
              <span>{{ data.name }}</span>
              <span class="node-actions">
                <el-tag :type="data.status === 1 ? 'success' : 'info'" size="small">{{ data.status === 1 ? '启用' : '禁用' }}</el-tag>
                <el-tag size="small">{{ getTypeText(data.type) }}</el-tag>
                <el-button type="text" size="small" @click.stop="handleAddChild(data)">添加子菜单</el-button>
                <el-button type="text" size="small" @click.stop="handleEdit(data)">编辑</el-button>
                <el-button type="text" size="small" @click.stop="handleToggleStatus(data)">{{ data.status === 1 ? '禁用' : '启用' }}</el-button>
                <el-button type="text" size="small" @click.stop="handleDelete(data)">删除</el-button>
              </span>
            </div>
          </template>
        </el-tree>
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑菜单' : '新增菜单'" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="上级菜单">
          <el-select v-model="form.parentId" placeholder="请选择上级菜单">
            <el-option label="无（顶级菜单）" :value="0" />
            <el-option
              v-for="item in parentMenuList"
              :key="item.id"
              :label="item.title"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="菜单名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入菜单名称" />
        </el-form-item>
        <el-form-item label="菜单类型">
          <el-select v-model="form.type" style="width: 100%">
            <el-option label="目录" :value="1" />
            <el-option label="菜单" :value="2" />
            <el-option label="按钮" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="路径">
          <el-input v-model="form.path" placeholder="请输入菜单路径" />
        </el-form-item>
        <el-form-item label="组件路径">
          <el-input v-model="form.component" placeholder="请输入组件路径" />
        </el-form-item>
        <el-form-item label="权限标识">
          <el-input v-model="form.perms" placeholder="请输入权限标识（如：system:menu）" />
        </el-form-item>
        <el-form-item label="图标">
          <el-select v-model="form.icon" placeholder="请选择图标">
            <el-option
              v-for="(icon, name) in iconOptions"
              :key="name"
              :label="name"
              :value="name"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" :max="999" style="width: 100%" />
        </el-form-item>
        <el-form-item label="是否显示">
          <el-switch v-model="form.visible" active-value="1" inactive-value="0" />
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
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import {
  loading,
  menuTree,
  dialogVisible,
  isEdit,
  currentParentId,
  searchForm,
  form,
  iconOptions,
  getIcon,
  getTypeText,
  getTypeIcon,
  parentMenuList,
  fetchData,
  handleSearch,
  handleReset,
  handleAdd,
  handleAddChild,
  handleEdit,
  handleDelete,
  handleToggleStatus,
  handleNodeClick,
  confirmSubmit,
  initData
} from './menu.js'

onMounted(() => {
  initData()
})
</script>

<style scoped lang="scss">
@import './menu.css';
</style>