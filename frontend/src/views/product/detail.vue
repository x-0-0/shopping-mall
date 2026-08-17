<template>
  <div class="product-detail" v-loading="loading">
    <div v-if="product" class="product-container">
      <div class="product-images">
        <el-image
          :src="product.mainImage"
          :preview-src-list="productImages"
          fit="cover"
          class="main-image"
        />
        <div class="thumbnails">
          <el-image
            v-for="(img, index) in productImages"
            :key="index"
            :src="img"
            fit="cover"
            class="thumbnail"
            :class="{ active: currentImageIndex === index }"
            @click="currentImageIndex = index"
          />
        </div>
      </div>

      <div class="product-info">
        <h1 class="product-name">{{ product.name }}</h1>
        <div class="product-price">
          <span class="price-label">价格</span>
          <span class="price-value">¥{{ selectedSku?.price || product.minPrice || 0 }}</span>
          <span v-if="product.maxPrice && product.maxPrice !== product.minPrice" class="price-range">~¥{{ product.maxPrice }}</span>
        </div>
        <p class="product-description" v-if="product.description">{{ product.description }}</p>
        <div class="product-meta">
          <span class="meta-item">销量: {{ product.saleCount || 0 }}</span>
          <span class="meta-item">浏览: {{ product.viewCount || 0 }}</span>
          <span class="meta-item">库存: {{ selectedSku?.stock || 0 }}</span>
        </div>

        <div class="sku-section">
          <div class="sku-title">规格选择</div>
          <div v-if="product.skuList && product.skuList.length > 0" class="sku-options">
            <div
              v-for="sku in product.skuList"
              :key="sku.id"
              class="sku-option"
              :class="{ active: selectedSku?.id === sku.id, disabled: sku.stock === 0 }"
              @click="selectSku(sku)"
            >
              {{ sku.skuSpec || sku.skuName }}
              <span v-if="sku.stock === 0" class="stock-out">缺货</span>
            </div>
          </div>
          <div v-else class="no-sku">该商品暂无规格</div>
        </div>

        <div class="quantity-section">
          <span class="quantity-label">购买数量</span>
          <el-input-number
            v-model="quantity"
            :min="1"
            :max="selectedSku?.stock || 999"
            controls-position="right"
            style="width: 120px"
          />
        </div>

        <div class="action-section">
          <el-button type="warning" size="large" @click="handleAddToCart">
            <el-icon><ShoppingCart /></el-icon>加入购物车
          </el-button>
          <el-button type="primary" size="large" @click="handleBuyNow">
            <el-icon><Ticket /></el-icon>立即购买
          </el-button>
        </div>
      </div>
    </div>

    <div v-if="product" class="product-detail-section">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="商品详情" name="detail">
          <div class="detail-content">
            <h3>商品描述</h3>
            <p>{{ product.description || '暂无描述' }}</p>
            <div v-if="product.categoryPath" class="category-path">
              <span>分类路径: {{ product.categoryPath.join(' > ') }}</span>
            </div>
          </div>
        </el-tab-pane>
        <el-tab-pane label="规格参数" name="specs">
          <div v-if="product.specList && product.specList.length > 0" class="specs-content">
            <div v-for="spec in product.specList" :key="spec.id" class="spec-item">
              <span class="spec-name">{{ spec.specName }}</span>
              <span class="spec-value">{{ spec.specValue }}</span>
            </div>
          </div>
          <div v-else class="no-specs">暂无规格参数</div>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useRoute } from 'vue-router'
import {
  loading,
  product,
  quantity,
  currentImageIndex,
  activeTab,
  selectedSku,
  productImages,
  selectSku,
  handleBuyNow,
  handleAddToCart,
  initData
} from './detail.js'

const route = useRoute()

onMounted(() => {
  initData(route.params.id)
})
</script>

<style scoped lang="scss">
@import './detail.css';
</style>