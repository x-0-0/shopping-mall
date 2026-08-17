<template>
  <div class="history-page">
    <div class="page-header">
      <h2>浏览足迹</h2>
      <el-button v-if="historyList.length > 0" type="text" @click="handleClearAll">清空</el-button>
    </div>

    <div class="history-content" v-if="historyList.length > 0">
      <div class="history-grid">
        <div class="history-card" v-for="item in historyList" :key="item.id">
          <el-image :src="item.productPic" class="card-image" fit="cover" @click="goProductDetail(item.productId)" />
          <div class="card-info">
            <p class="card-name" @click="goProductDetail(item.productId)">{{ item.productName }}</p>
            <p class="card-price">¥{{ item.productPrice }}</p>
            <p class="card-time">{{ formatTime(item.createTime) }}</p>
          </div>
          <div class="card-action">
            <el-button type="text" @click="handleRemove(item.id)">删除</el-button>
          </div>
        </div>
      </div>
    </div>

    <div class="empty-state" v-else>
      <el-icon class="empty-icon"><Document /></el-icon>
      <p>暂无浏览记录</p>
      <el-button type="primary" @click="goCategory">去逛逛</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import router from '@/router'
import { ElMessage } from 'element-plus'
import { getFootprints, deleteFootprint, clearFootprints } from '@/api/customer'
import { Document } from '@element-plus/icons-vue'

const historyList = ref([])

const fetchHistory = async () => {
  try {
    const res = await getFootprints()
    historyList.value = res.data?.list || res.list || res || []
  } catch (error) {
    console.error('获取浏览足迹失败:', error)
  }
}

const handleRemove = async (productId) => {
  try {
    await deleteFootprint(productId)
    historyList.value = historyList.value.filter(item => item.productId !== productId)
    ElMessage.success('已删除')
  } catch (error) {
    console.error('删除浏览记录失败:', error)
    ElMessage.error('操作失败')
  }
}

const handleClearAll = async () => {
  try {
    await clearFootprints()
    historyList.value = []
    ElMessage.success('已清空浏览记录')
  } catch (error) {
    console.error('清空浏览记录失败:', error)
    ElMessage.error('操作失败')
  }
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date
  
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
  if (diff < 604800000) return `${Math.floor(diff / 86400000)}天前`
  
  return `${date.getMonth() + 1}/${date.getDate()}`
}

const goProductDetail = (productId) => {
  router.push(`/customer/product/detail/${productId}`)
}

const goCategory = () => {
  router.push('/customer/category')
}

onMounted(() => {
  fetchHistory()
})
</script>

<style scoped lang="scss">
.history-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #f0f0f0;

  h2 {
    font-size: 20px;
    font-weight: 600;
  }
}

.history-content {
  .history-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
    gap: 20px;
  }
}

.history-card {
  display: flex;
  padding: 15px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: box-shadow 0.3s;

  &:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  }

  .card-image {
    width: 100px;
    height: 100px;
    border-radius: 6px;
    flex-shrink: 0;
    cursor: pointer;
  }

  .card-info {
    flex: 1;
    margin-left: 15px;
    display: flex;
    flex-direction: column;
    justify-content: space-between;

    .card-name {
      font-size: 14px;
      color: #333;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
      cursor: pointer;
    }

    .card-price {
      font-size: 16px;
      color: #ff4d4f;
      font-weight: 600;
    }

    .card-time {
      font-size: 12px;
      color: #999;
    }
  }

  .card-action {
    display: flex;
    align-items: center;
    padding-left: 15px;
  }
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 0;

  .empty-icon {
    font-size: 64px;
    color: #d9d9d9;
    margin-bottom: 20px;
  }

  p {
    font-size: 16px;
    color: #999;
    margin-bottom: 20px;
  }
}
</style>