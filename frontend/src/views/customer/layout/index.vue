<template>
  <div class="customer-layout">
    <header class="header">
      <div class="header-top">
        <div class="container">
          <div class="header-left">
            <span class="logo" @click="goHome">B2C商城</span>
          </div>
          <div class="header-center">
            <div class="search-box">
              <el-input
                v-model="searchKeyword"
                placeholder="搜索商品"
                prefix-icon="Search"
                class="search-input"
                @keyup.enter="handleSearch"
              />
              <el-button type="primary" class="search-btn" @click="handleSearch">搜索</el-button>
            </div>
          </div>
          <div class="header-right">
            <div class="header-item" @click="goCategory">
              <el-icon><Menu /></el-icon>
              <span>分类</span>
            </div>
            <div class="header-item cart-item" @click="goCart">
              <el-icon><ShoppingCart /></el-icon>
              <span>购物车</span>
              <span v-if="cartStore.totalCount > 0" class="cart-badge">{{ cartStore.totalCount }}</span>
            </div>
            <div class="header-item" @click="goProfile">
              <el-icon><User /></el-icon>
              <span>{{ customerStore.isLoggedIn ? customerStore.nickname : '登录' }}</span>
            </div>
          </div>
        </div>
      </div>
    </header>

    <main class="main-content">
      <router-view v-slot="{ Component }">
        <transition name="fade-transform" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>

    <nav class="tabbar" v-if="showTabbar">
      <div class="tabbar-item" :class="{ active: activeTab === 'home' }" @click="goHome">
        <el-icon><House /></el-icon>
        <span>首页</span>
      </div>
      <div class="tabbar-item" :class="{ active: activeTab === 'category' }" @click="goCategory">
        <el-icon><Grid /></el-icon>
        <span>分类</span>
      </div>
      <div class="tabbar-item" :class="{ active: activeTab === 'cart' }" @click="goCart">
        <el-icon><ShoppingCart /></el-icon>
        <span>购物车</span>
        <span v-if="cartStore.totalCount > 0" class="tabbar-badge">{{ cartStore.totalCount }}</span>
      </div>
      <div class="tabbar-item" :class="{ active: activeTab === 'profile' }" @click="goProfile">
        <el-icon><User /></el-icon>
        <span>我的</span>
      </div>
    </nav>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useCustomerStore } from '@/store/modules/customer'
import { useCartStore } from '@/store/modules/cart'
import { House, Grid, ShoppingCart, User, Menu, Search } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const customerStore = useCustomerStore()
const cartStore = useCartStore()

const searchKeyword = ref('')

const showTabbar = computed(() => {
  const hidePaths = ['/customer/login', '/customer/product/detail']
  return !hidePaths.includes(route.path)
})

const activeTab = computed(() => {
  if (route.path.startsWith('/customer/category')) return 'category'
  if (route.path.startsWith('/customer/cart')) return 'cart'
  if (route.path.startsWith('/customer/profile')) return 'profile'
  return 'home'
})

const goHome = () => {
  router.push('/customer')
}

const goCategory = () => {
  router.push('/customer/category')
}

const goCart = () => {
  if (!customerStore.isLoggedIn) {
    router.push('/customer/login?redirect=/customer/cart')
    return
  }
  router.push('/customer/cart')
}

const goProfile = () => {
  if (!customerStore.isLoggedIn) {
    router.push('/customer/login?redirect=/customer/profile')
    return
  }
  router.push('/customer/profile')
}

const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push({ path: '/customer/category', query: { keyword: searchKeyword.value } })
    searchKeyword.value = ''
  }
}

onMounted(() => {
  cartStore.loadCart()
})
</script>

<style scoped lang="scss">
@import './index.css';
</style>