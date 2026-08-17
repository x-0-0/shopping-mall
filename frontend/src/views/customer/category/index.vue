<template>
  <div class="customer-category">
    <div class="category-container">
      <aside class="category-sidebar">
        <div class="sidebar-title">商品分类</div>
        <el-tree
          :data="categoryTree"
          :props="{ label: 'name', children: 'children' }"
          :highlight-current="true"
          :expand-on-click-node="true"
          :expanded-keys="expandedKeys"
          :current-node-key="currentNodeKey"
          node-key="id"
          @node-click="handleCategoryClick"
        />
      </aside>

      <main class="category-main">
        <div class="filter-bar">
          <div class="filter-left">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索商品"
              prefix-icon="Search"
              class="search-input"
              @keyup.enter="handleSearch"
            />
          </div>
          <div class="filter-right">
            <span class="filter-label">排序:</span>
            <el-select v-model="sortType" class="sort-select" @change="handleSort">
              <el-option label="综合排序" value="default" />
              <el-option label="销量优先" value="sale" />
              <el-option label="价格从低到高" value="price_asc" />
              <el-option label="价格从高到低" value="price_desc" />
              <el-option label="最新上架" value="new" />
            </el-select>
          </div>
        </div>

        <div class="filter-section">
          <div class="filter-row">
            <span class="filter-title">价格区间</span>
            <div class="price-filter">
              <el-input v-model="priceMin" placeholder="最低价" class="price-input" />
              <span class="price-sep">-</span>
              <el-input v-model="priceMax" placeholder="最高价" class="price-input" />
              <el-button type="primary" size="small" @click="handlePriceFilter">筛选</el-button>
            </div>
          </div>
          <div class="filter-row">
            <span class="filter-title">状态</span>
            <el-select v-model="statusFilter" class="status-select">
              <el-option label="全部" value="" />
              <el-option label="上架" :value="1" />
              <el-option label="下架" :value="0" />
            </el-select>
          </div>
        </div>

        <div class="product-list" v-if="products.length > 0">
          <div class="product-card" v-for="product in products" :key="product.id" @click="goProductDetail(product.id)">
            <el-image :src="product.mainImage" class="product-image" fit="cover" />
            <div class="product-info">
              <p class="product-name">{{ product.name }}</p>
              <p class="product-desc">{{ product.description }}</p>
              <div class="product-price-row">
                <span class="product-price">¥{{ product.minPrice }}</span>
                <span v-if="product.maxPrice && product.maxPrice !== product.minPrice" class="product-price-range">~¥{{ product.maxPrice }}</span>
              </div>
              <div class="product-meta">
                <span class="sale-count">销量 {{ product.saleCount }}</span>
                <span class="view-count">浏览 {{ product.viewCount }}</span>
              </div>
            </div>
          </div>
        </div>

        <div class="empty-state" v-else>
          <el-icon class="empty-icon"><ShoppingCart /></el-icon>
          <p>暂无商品</p>
        </div>

        <div class="pagination-container">
          <el-pagination
            v-model:current-page="pagination.pageNum"
            v-model:page-size="pagination.pageSize"
            :page-sizes="[12, 24, 48]"
            :total="pagination.total"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import router from '@/router'
import { getCategoryTree, getProductList } from '@/api/customer'
import { ShoppingCart } from '@element-plus/icons-vue'

const categoryTree = ref([])
const expandedKeys = ref([])
const currentNodeKey = ref(null)
const products = ref([])
const searchKeyword = ref('')
const sortType = ref('default')
const priceMin = ref('')
const priceMax = ref('')
const statusFilter = ref('')

const pagination = reactive({
  pageNum: 1,
  pageSize: 12,
  total: 0
})

const fetchCategoryTree = async () => {
  try {
    const res = await getCategoryTree()
    categoryTree.value = res || []
    if (categoryTree.value.length > 0) {
      expandedKeys.value = categoryTree.value.map(item => item.id)
    }
  } catch (error) {
    console.error('获取分类树失败:', error)
  }
}

const fetchProducts = async () => {
  const currentQuery = router.currentRoute.value.query
  const params = {
    pageNum: pagination.pageNum,
    pageSize: pagination.pageSize,
    keyword: searchKeyword.value,
    sort: sortType.value,
    categoryId: currentQuery.categoryId,
    minPrice: priceMin.value,
    maxPrice: priceMax.value,
    status: statusFilter.value || undefined
  }

  try {
    const res = await getProductList(params)
    products.value = res.list || res.records || []
    pagination.total = res.total || 0
  } catch (error) {
    console.error('获取商品列表失败:', error)
  }
}

const handleCategoryClick = (data) => {
  router.push({ path: '/customer/category', query: { categoryId: data.id } })
}

const handleSearch = () => {
  pagination.pageNum = 1
  fetchProducts()
}

const handleSort = () => {
  pagination.pageNum = 1
  fetchProducts()
}

const handlePriceFilter = () => {
  pagination.pageNum = 1
  fetchProducts()
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  fetchProducts()
}

const handleCurrentChange = (page) => {
  pagination.pageNum = page
  fetchProducts()
}

const goProductDetail = (id) => {
  router.push(`/customer/product/detail/${id}`)
}

watch(() => router.currentRoute.value.query.categoryId, (newVal) => {
  pagination.pageNum = 1
  currentNodeKey.value = newVal ? Number(newVal) : null
  fetchProducts()
})

onMounted(() => {
  fetchCategoryTree()
  const currentQuery = router.currentRoute.value.query
  if (currentQuery.keyword) {
    searchKeyword.value = currentQuery.keyword
  }
  if (currentQuery.sort) {
    sortType.value = currentQuery.sort
  }
  if (currentQuery.categoryId) {
    currentNodeKey.value = Number(currentQuery.categoryId)
  }
  fetchProducts()
})
</script>

<style scoped lang="scss">
@import './index.css';
</style>
