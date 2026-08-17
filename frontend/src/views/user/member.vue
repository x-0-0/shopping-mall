<template>
  <div class="member-manage">
    <el-card class="level-card">
      <div class="card-header">
        <h3>会员等级配置</h3>
        <el-button type="primary" @click="handleAddLevel">
          <el-icon><Plus /></el-icon>新增等级
        </el-button>
      </div>

      <el-table :data="levelList" v-loading="levelLoading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="等级名称" width="120" />
        <el-table-column prop="minPoints" label="最低积分" width="120" />
        <el-table-column prop="maxPoints" label="最高积分" width="120" />
        <el-table-column prop="discount" label="折扣率" width="100">
          <template #default="{ row }">
            {{ row.discount * 10 }}折
          </template>
        </el-table-column>
        <el-table-column prop="icon" label="图标" width="100">
          <template #default="{ row }">
            <el-image
              v-if="row.icon"
              :src="row.icon"
              fit="cover"
              style="width: 40px; height: 40px; border-radius: 4px"
            />
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEditLevel(row)">编辑</el-button>
            <el-button
              v-if="row.status === 1"
              type="warning"
              link
              @click="handleToggleLevelStatus(row, 0)"
            >禁用</el-button>
            <el-button
              v-if="row.status === 0"
              type="success"
              link
              @click="handleToggleLevelStatus(row, 1)"
            >启用</el-button>
            <el-button type="danger" link @click="handleDeleteLevel(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card class="points-card">
      <div class="card-header">
        <h3>积分规则设置</h3>
      </div>

      <el-form :model="pointsRule" label-width="180px" class="rule-form">
        <el-form-item label="注册送积分">
          <el-input-number v-model="pointsRule.registerPoints" :min="0" :max="9999" />
        </el-form-item>
        <el-form-item label="首次购物送积分">
          <el-input-number v-model="pointsRule.firstOrderPoints" :min="0" :max="9999" />
        </el-form-item>
        <el-form-item label="消费1元送积分">
          <el-input-number v-model="pointsRule.consumePoints" :min="0" :max="100" />
        </el-form-item>
        <el-form-item label="积分抵现比例">
          <el-input-number v-model="pointsRule.pointsRate" :min="0" :max="100" />
          <span style="margin-left: 10px">积分可抵1元</span>
        </el-form-item>
        <el-form-item label="积分有效期(天)">
          <el-input-number v-model="pointsRule.validDays" :min="0" :max="3650" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSaveRule">保存规则</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="points-history-card">
      <div class="card-header">
        <h3>积分流水查询</h3>
      </div>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="用户ID">
          <el-input v-model="searchForm.userId" placeholder="请输入用户ID" clearable style="width: 150px" />
        </el-form-item>
        <el-form-item label="变动类型">
          <el-select v-model="searchForm.type" placeholder="请选择类型" clearable style="width: 150px">
            <el-option label="获取" :value="1" />
            <el-option label="消费" :value="2" />
            <el-option label="过期" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="变动时间">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 280px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearchHistory">
            <el-icon><Search /></el-icon>查询
          </el-button>
        </el-form-item>
      </el-form>

      <el-table :data="historyList" v-loading="historyLoading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column prop="userName" label="用户名称" width="120" />
        <el-table-column prop="points" label="变动积分" width="120">
          <template #default="{ row }">
            <span :class="row.type === 1 ? 'points-increase' : 'points-decrease'">
              {{ row.type === 1 ? '+' : '' }}{{ row.points }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="变动类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.type)">{{ getTypeText(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="变动原因" width="200" />
        <el-table-column prop="balance" label="变动后余额" width="120" />
        <el-table-column prop="createTime" label="变动时间" width="180" />
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="historyPagination.pageNum"
          v-model:page-size="historyPagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="historyPagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleHistorySizeChange"
          @current-change="handleHistoryCurrentChange"
        />
      </div>
    </el-card>

    <el-card class="points-adjust-card">
      <div class="card-header">
        <h3>用户积分手动调整</h3>
      </div>

      <el-form :model="adjustForm" label-width="100px" class="adjust-form">
        <el-form-item label="用户ID">
          <el-input v-model="adjustForm.userId" placeholder="请输入用户ID" />
        </el-form-item>
        <el-form-item label="调整类型">
          <el-radio-group v-model="adjustForm.type">
            <el-radio :value="1">增加积分</el-radio>
            <el-radio :value="2">减少积分</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="调整数量">
          <el-input-number v-model="adjustForm.points" :min="1" :max="99999" />
        </el-form-item>
        <el-form-item label="调整原因">
          <el-input v-model="adjustForm.reason" placeholder="请输入调整原因" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleAdjustPoints">确认调整</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-dialog v-model="levelDialogVisible" :title="isEditLevel ? '编辑等级' : '新增等级'" width="500px">
      <el-form :model="levelForm" label-width="100px">
        <el-form-item label="等级名称" prop="name">
          <el-input v-model="levelForm.name" placeholder="请输入等级名称" />
        </el-form-item>
        <el-form-item label="最低积分">
          <el-input-number v-model="levelForm.minPoints" :min="0" />
        </el-form-item>
        <el-form-item label="最高积分">
          <el-input-number v-model="levelForm.maxPoints" :min="0" />
        </el-form-item>
        <el-form-item label="折扣率">
          <el-input-number v-model="levelForm.discount" :min="0" :max="1" :step="0.01" />
          <span style="margin-left: 10px">如0.9表示9折</span>
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="levelForm.icon" placeholder="请输入图标地址" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="levelForm.sortOrder" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="levelForm.status" active-value="1" inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="levelDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmLevelSubmit">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { Search, Plus } from '@element-plus/icons-vue'
import {
  levelLoading,
  levelList,
  levelDialogVisible,
  isEditLevel,
  historyLoading,
  historyList,
  dateRange,
  searchForm,
  historyPagination,
  levelForm,
  pointsRule,
  adjustForm,
  getTypeText,
  getTypeTagType,
  fetchLevelList,
  handleAddLevel,
  handleEditLevel,
  handleToggleLevelStatus,
  handleDeleteLevel,
  confirmLevelSubmit,
  handleSaveRule,
  fetchHistory,
  handleSearchHistory,
  handleHistorySizeChange,
  handleHistoryCurrentChange,
  handleAdjustPoints,
  initData
} from './member.js'

onMounted(() => {
  initData()
})
</script>

<style scoped lang="scss">
@import './member.css';
</style>