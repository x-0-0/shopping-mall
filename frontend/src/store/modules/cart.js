import { defineStore } from 'pinia'

export const useCartStore = defineStore('cart', {
  state: () => ({
    items: [],
    checkedIds: []
  }),

  getters: {
    totalCount: (state) => {
      return state.items.reduce((sum, item) => sum + item.quantity, 0)
    },

    totalPrice: (state) => {
      return state.items.reduce((sum, item) => {
        if (state.checkedIds.includes(item.id)) {
          return sum + (item.price * item.quantity)
        }
        return sum
      }, 0)
    },

    checkedItems: (state) => {
      return state.items.filter(item => state.checkedIds.includes(item.id))
    },

    checkedCount: (state) => {
      return state.checkedItems.reduce((sum, item) => sum + item.quantity, 0)
    },

    invalidItems: (state) => {
      return state.items.filter(item => !item.stock || item.stock === 0 || !item.status)
    }
  },

  actions: {
    addItem(item) {
      const existingItem = this.items.find(i => i.skuId === item.skuId)
      if (existingItem) {
        existingItem.quantity += item.quantity || 1
      } else {
        this.items.push({
          id: Date.now() + Math.random(),
          ...item,
          quantity: item.quantity || 1
        })
      }
      this.saveCart()
    },

    updateQuantity(id, quantity) {
      const item = this.items.find(i => i.id === id)
      if (item) {
        item.quantity = Math.max(1, quantity)
        this.saveCart()
      }
    },

    removeItem(id) {
      this.items = this.items.filter(i => i.id !== id)
      this.checkedIds = this.checkedIds.filter(i => i !== id)
      this.saveCart()
    },

    removeSelected() {
      this.items = this.items.filter(i => !this.checkedIds.includes(i.id))
      this.checkedIds = []
      this.saveCart()
    },

    clearCart() {
      this.items = []
      this.checkedIds = []
      this.saveCart()
    },

    toggleCheck(id) {
      const index = this.checkedIds.indexOf(id)
      if (index > -1) {
        this.checkedIds.splice(index, 1)
      } else {
        this.checkedIds.push(id)
      }
    },

    checkAll() {
      const validIds = this.items.filter(i => i.stock && i.stock > 0).map(i => i.id)
      this.checkedIds = [...validIds]
    },

    uncheckAll() {
      this.checkedIds = []
    },

    saveCart() {
      try {
        localStorage.setItem('cart', JSON.stringify({
          items: this.items,
          checkedIds: this.checkedIds
        }))
      } catch (e) {
        console.error('保存购物车失败:', e)
      }
    },

    loadCart() {
      try {
        const saved = localStorage.getItem('cart')
        if (saved) {
          const data = JSON.parse(saved)
          this.items = data.items || []
          this.checkedIds = data.checkedIds || []
        }
      } catch (e) {
        console.error('加载购物车失败:', e)
      }
    },

    clearInvalidItems() {
      this.items = this.items.filter(i => i.stock && i.stock > 0)
      this.saveCart()
    },

    async clearInvalidItemsFromApi() {
      try {
        const { clearInvalidItems: clearInvalidApi } = await import('@/api/customer')
        await clearInvalidApi()
        this.clearInvalidItems()
        return true
      } catch (error) {
        console.error('清空失效商品失败:', error)
        return false
      }
    }
  }
})