<template>
  <div class="promotion-manage">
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
        <el-form-item label="活动类型">
          <el-select v-model="searchForm.type" placeholder="请选择类型" clearable style="width: 120px">
            <el-option label="满减" :value="1" />
            <el-option label="满折" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="活动状态">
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
            <el-icon><Plus /></el-icon>新增营销活动
          </el-button>
        </div>
      </div>

      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="活动名称" width="200" show-overflow-tooltip />
        <el-table-column prop="type" label="活动类型" width="100">
          <template #default="{ row }">
            <el-tag>{{ getTypeText(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="活动规则" width="250">
          <template #default="{ row }">
            <div class="rule-item">
              <span v-for="(rule, index) in (row.ruleJson ? JSON.parse(row.ruleJson) : [])" :key="index" class="rule-tag">
                <template v-if="row.type === 1">满{{ rule.min }}减{{ rule.reduce }}</template>
                <template v-else>满{{ rule.min }}打{{ rule.discount }}折</template>
              </span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="180" />
        <el-table-column prop="endTime" label="结束时间" width="180" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button
              v-if="row.status === 0"
              type="success"
              link
              @click="handleToggleStatus(row, 1)"
            >启用</el-button>
            <el-button
              v-if="row.status === 1"
              type="warning"
              link
              @click="handleToggleStatus(row, 0)"
            >禁用</el-button>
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑营销活动' : '新增营销活动'" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="活动名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入活动名称" />
        </el-form-item>
        <el-form-item label="活动类型">
          <el-select v-model="form.type" style="width: 100%" @change="handleTypeChange">
            <el-option label="满减" :value="1" />
            <el-option label="满折" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item :label="form.type === 1 ? '满减规则' : '满折规则'">
          <div class="rules-container">
            <div v-for="(rule, index) in form.rules" :key="index" class="rule-row">
              <span style="margin-right: 10px">满</span>
              <el-input-number
                v-model="rule.min"
                :min="0"
                :max="9999"
                style="width: 100px"
              />
              <span style="margin: 0 10px">{{ form.type === 1 ? '减' : '打' }}</span>
              <el-input-number
                v-if="form.type === 1"
                v-model="rule.reduce"
                :min="0"
                :max="9999"
                style="width: 100px"
              />
              <el-input-number
                v-else
                v-model="rule.discount"
                :min="0"
                :max="999"
                :step="1"
                style="width: 100px"
              />
              <span style="margin-left: 5px" v-if="form.type === 2">折</span>
              <el-button type="danger" link @click="removeRule(index)" style="margin-left: 10px">删除</el-button>
            </div>
            <el-button type="primary" link @click="addRule">添加规则</el-button>
          </div>
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker v-model="form.startTime" type="datetime" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-date-picker v-model="form.endTime" type="datetime" style="width: 100%" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" :max="999" style="width: 100%" />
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
  tableData,
  dialogVisible,
  isEdit,
  searchForm,
  pagination,
  form,
  getStatusText,
  getStatusType,
  getTypeText,
  addRule,
  removeRule,
  handleTypeChange,
  handleSearch,
  handleReset,
  handleSizeChange,
  handleCurrentChange,
  handleAdd,
  handleEdit,
  handleDelete,
  handleToggleStatus,
  confirmSubmit,
  initData
} from './promotion.js'

onMounted(() => {
  initData()
})
</script>

<style scoped lang="scss">
@import './promotion.css';
</style>