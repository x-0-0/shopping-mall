<template>
  <div class="tag-manage">
    <el-card class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="标签名称">
          <el-input
            v-model="searchForm.name"
            placeholder="请输入标签名称"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="标签类型">
          <el-select v-model="searchForm.type" placeholder="请选择类型" clearable style="width: 150px">
            <el-option label="系统标签" :value="1" />
            <el-option label="自定义标签" :value="2" />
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
            <el-icon><Plus /></el-icon>新增标签
          </el-button>
        </div>
      </div>

      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="标签名称" width="150" />
        <el-table-column prop="type" label="标签类型" width="120">
          <template #default="{ row }">
            <el-tag :type="row.type === 1 ? 'primary' : 'success'">{{ getTypeText(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="color" label="标签颜色" width="120">
          <template #default="{ row }">
            <span
              class="color-dot"
              :style="{ backgroundColor: row.color }"
            ></span>
            <span style="margin-left: 8px">{{ row.color }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="标签描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="userCount" label="关联用户数" width="120" />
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
            <el-button type="warning" link @click="handleViewUsers(row)">查看用户</el-button>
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

    <el-card class="tag-stat-card">
      <div class="card-header">
        <h3>标签数据统计</h3>
      </div>

      <el-row :gutter="20">
        <el-col :span="6" v-for="stat in tagStats" :key="stat.name">
          <div class="stat-item">
            <el-icon class="stat-icon" :style="{ backgroundColor: stat.color }"><component :is="stat.icon" /></el-icon>
            <div class="stat-info">
              <p class="stat-value">{{ stat.value }}</p>
              <p class="stat-label">{{ stat.name }}</p>
            </div>
          </div>
        </el-col>
      </el-row>

      <div class="tag-cloud">
        <h4 style="margin: 20px 0 15px">热门标签</h4>
        <div class="cloud-container">
          <el-tag
            v-for="tag in hotTags"
            :key="tag.id"
            :style="{
              backgroundColor: tag.color,
              fontSize: `${12 + (tag.userCount / maxUserCount) * 8}px`,
              margin: '5px'
            }"
            effect="dark"
          >
            {{ tag.name }} ({{ tag.userCount }})
          </el-tag>
        </div>
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑标签' : '新增标签'" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="标签名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入标签名称" />
        </el-form-item>
        <el-form-item label="标签类型">
          <el-select v-model="form.type" style="width: 100%">
            <el-option label="系统标签" :value="1" />
            <el-option label="自定义标签" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="标签颜色">
          <el-color-picker v-model="form.color" show-alpha />
        </el-form-item>
        <el-form-item label="标签描述">
          <el-input v-model="form.description" type="textarea" placeholder="请输入标签描述" />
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

    <el-dialog v-model="userDialogVisible" title="标签关联用户" width="700px">
      <el-table :data="tagUsers" v-loading="userLoading" border>
        <el-table-column prop="id" label="用户ID" width="100" />
        <el-table-column prop="nickname" label="用户昵称" width="150" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="memberLevel" label="会员等级" width="120" />
        <el-table-column prop="points" label="积分" width="100" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
      </el-table>

      <div class="pagination-container" style="margin-top: 15px">
        <el-pagination
          v-model:current-page="userPagination.pageNum"
          v-model:page-size="userPagination.pageSize"
          :page-sizes="[10, 20, 50]"
          :total="userPagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleUserSizeChange"
          @current-change="handleUserCurrentChange"
        />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import {
  loading, tableData, dialogVisible, isEdit,
  userDialogVisible, userLoading, tagUsers,
  searchForm, pagination, userPagination, form,
  tagStats, hotTags, maxUserCount, getTypeText,
  fetchData, handleSearch, handleReset, handleSizeChange,
  handleCurrentChange, handleAdd, handleEdit, handleDelete,
  handleToggleStatus, confirmSubmit, handleViewUsers,
  handleUserSizeChange, handleUserCurrentChange,
  initData
} from './tag.js'

onMounted(() => {
  initData()
})
</script>

<style scoped lang="scss">
@import './tag.css';
</style>