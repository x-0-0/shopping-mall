<template>
  <div class="favorites-page">
    <div class="page-header">
      <h2>我的收藏</h2>
      <el-button v-if="favorites.length > 0" type="text" @click="handleClearAll">清空</el-button>
    </div>

    <div class="favorites-content" v-if="favorites.length > 0">
      <div class="favorites-grid">
        <div class="favorite-card" v-for="item in favorites" :key="item.productId">
          <el-image :src="item.image" class="card-image" fit="cover" @click="goProductDetail(item.productId)" />
          <div class="card-info">
            <p class="card-name" @click="goProductDetail(item.productId)">{{ item.name }}</p>
            <p class="card-price">¥{{ item.price }}</p>
            <p class="card-spec">{{ item.skuSpec }}</p>
          </div>
          <div class="card-action">
            <el-button type="text" @click="handleRemove(item.productId)">删除</el-button>
          </div>
        </div>
      </div>
    </div>

    <div class="empty-state" v-else>
      <el-icon class="empty-icon"><Star /></el-icon>
      <p>暂无收藏商品</p>
      <el-button type="primary" @click="goCategory">去逛逛</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import router from '@/router'
import { ElMessage } from 'element-plus'
import { getFavorites, deleteFavorite } from '@/api/customer'
import { Star } from '@element-plus/icons-vue'

const favorites = ref([])

const fetchFavorites = async () => {
  try {
    const res = await getFavorites()
    favorites.value = res.list || res || []
  } catch (error) {
    console.error('获取收藏失败:', error)
  }
}

const handleRemove = async (productId) => {
  try {
    await deleteFavorite(productId)
    favorites.value = favorites.value.filter(item => item.productId !== productId)
    ElMessage.success('已取消收藏')
  } catch (error) {
    console.error('取消收藏失败:', error)
    ElMessage.error('操作失败')
  }
}

const handleClearAll = async () => {
  try {
    for (const item of favorites.value) {
      await deleteFavorite(item.productId)
    }
    favorites.value = []
    ElMessage.success('已清空收藏')
  } catch (error) {
    console.error('清空收藏失败:', error)
    ElMessage.error('操作失败')
  }
}

const goProductDetail = (productId) => {
  router.push(`/customer/product/detail/${productId}`)
}

const goCategory = () => {
  router.push('/customer/category')
}

onMounted(() => {
  fetchFavorites()
})
</script>

<style scoped lang="scss">
.favorites-page {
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

.favorites-content {
  .favorites-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
    gap: 20px;
  }
}

.favorite-card {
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

    .card-spec {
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