<template>
  <div class="order-confirm">
    <div class="order-container">
      <div class="address-section">
        <div class="section-header">
          <span class="icon"><MapLocation /></span>
          <span>收货地址</span>
          <span class="add-address" @click="showAddressModal = true">+ 新增地址</span>
        </div>
        <div class="address-list" v-if="addressList.length > 0">
          <div
            class="address-item"
            :class="{ active: selectedAddressId === item.id }"
            v-for="item in addressList"
            :key="item.id"
            @click="selectAddress(item.id)"
          >
            <div class="address-info">
              <div class="address-top">
                <span class="name">{{ item.name }}</span>
                <span class="phone">{{ item.phone }}</span>
                <span v-if="item.isDefault" class="default-tag">默认</span>
              </div>
              <p class="address-detail">{{ item.province }}{{ item.city }}{{ item.district }}{{ item.detail }}</p>
            </div>
            <el-radio v-model="selectedAddressId" :value="item.id" />
          </div>
        </div>
        <div class="no-address" v-else @click="showAddressModal = true">
          <span>请添加收货地址</span>
        </div>
      </div>

      <div class="product-section">
        <div class="section-header">
          <span class="icon"><ShoppingCart /></span>
          <span>商品清单</span>
        </div>
        <div class="product-list">
          <div class="product-item" v-for="item in orderItems" :key="item.skuId">
            <el-image :src="item.image" class="product-image" fit="cover" />
            <div class="product-info">
              <p class="product-name">{{ item.name }}</p>
              <p class="product-spec">{{ item.skuSpec }}</p>
              <div class="product-bottom">
                <span class="product-price">¥{{ item.price }}</span>
                <span class="product-quantity">x{{ item.quantity }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="coupon-section">
        <div class="section-header">
          <span class="icon"><Ticket /></span>
          <span>优惠券</span>
          <span class="coupon-count">{{ availableCoupons.length }}张可用</span>
        </div>
        <div class="coupon-list" v-if="availableCoupons.length > 0">
          <div
            class="coupon-item"
            :class="{ active: selectedCouponId === item.id }"
            v-for="item in availableCoupons"
            :key="item.id"
            @click="selectCoupon(item)"
          >
            <div class="coupon-left">
              <span class="coupon-value">¥{{ item.value }}</span>
              <span class="coupon-condition">满{{ item.minAmount }}可用</span>
            </div>
            <div class="coupon-right">
              <span class="coupon-name">{{ item.name }}</span>
              <span class="coupon-date">{{ item.startDate }} - {{ item.endDate }}</span>
              <el-radio v-model="selectedCouponId" :value="item.id" />
            </div>
          </div>
        </div>
        <div class="no-coupon" v-else>
          <span>暂无可用优惠券</span>
        </div>
      </div>

      <div class="payment-section">
        <div class="section-header">
          <span class="icon"><Wallet /></span>
          <span>支付方式</span>
        </div>
        <div class="payment-list">
          <div
            class="payment-item"
            :class="{ active: paymentMethod === 'wechat' }"
            @click="paymentMethod = 'wechat'"
          >
            <el-icon class="payment-icon"><ChatDotRound /></el-icon>
            <span>微信支付</span>
            <el-radio v-model="paymentMethod" value="wechat" />
          </div>
          <div
            class="payment-item"
            :class="{ active: paymentMethod === 'alipay' }"
            @click="paymentMethod = 'alipay'"
          >
            <el-icon class="payment-icon"><CreditCard /></el-icon>
            <span>支付宝</span>
            <el-radio v-model="paymentMethod" value="alipay" />
          </div>
        </div>
      </div>

      <div class="remark-section">
        <div class="section-header">
          <span class="icon"><Edit /></span>
          <span>订单备注</span>
        </div>
        <el-input
          v-model="remark"
          placeholder="请输入订单备注（选填）"
          maxlength="200"
          show-word-limit
        />
      </div>

      <div class="price-section">
        <div class="price-row">
          <span class="label">商品金额</span>
          <span class="value">¥{{ subtotal.toFixed(2) }}</span>
        </div>
        <div class="price-row">
          <span class="label">运费</span>
          <span class="value">{{ shipping === 0 ? '免运费' : '¥' + shipping.toFixed(2) }}</span>
        </div>
        <div class="price-row discount" v-if="couponDiscount > 0">
          <span class="label">优惠券抵扣</span>
          <span class="value">-¥{{ couponDiscount.toFixed(2) }}</span>
        </div>
        <div class="price-row total">
          <span class="label">实付金额</span>
          <span class="value">¥{{ total.toFixed(2) }}</span>
        </div>
      </div>
    </div>

    <div class="order-footer">
      <div class="footer-left">
        <span class="total-label">实付:</span>
        <span class="total-price">¥{{ total.toFixed(2) }}</span>
      </div>
      <el-button type="primary" size="large" :disabled="!selectedAddressId" @click="handleSubmitOrder">
        提交订单
      </el-button>
    </div>

    <el-dialog title="新增收货地址" v-model="showAddressModal" width="500px">
      <el-form :model="addressForm" :rules="addressRules" ref="addressFormRef" label-width="80px">
        <el-form-item label="收货人" prop="name">
          <el-input v-model="addressForm.name" placeholder="请输入收货人姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="addressForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="省市区" prop="province">
          <el-select v-model="addressForm.province" placeholder="请选择省份">
            <el-option label="广东省" value="广东省" />
            <el-option label="北京市" value="北京市" />
            <el-option label="上海市" value="上海市" />
          </el-select>
          <el-select v-model="addressForm.city" placeholder="请选择城市" style="margin-left: 10px">
            <el-option label="深圳市" value="深圳市" />
            <el-option label="广州市" value="广州市" />
            <el-option label="朝阳区" value="朝阳区" />
          </el-select>
          <el-select v-model="addressForm.district" placeholder="请选择区县" style="margin-left: 10px">
            <el-option label="南山区" value="南山区" />
            <el-option label="福田区" value="福田区" />
          </el-select>
        </el-form-item>
        <el-form-item label="详细地址" prop="detail">
          <el-input v-model="addressForm.detail" placeholder="请输入详细地址" />
        </el-form-item>
        <el-form-item>
          <el-checkbox v-model="addressForm.isDefault">设为默认地址</el-checkbox>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddressModal = false">取消</el-button>
        <el-button type="primary" @click="handleAddAddress">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import {
  addressList,
  selectedAddressId,
  showAddressModal,
  addressForm,
  addressFormRef,
  addressRules,
  orderItems,
  availableCoupons,
  selectedCouponId,
  paymentMethod,
  remark,
  subtotal,
  shipping,
  couponDiscount,
  total,
  selectAddress,
  selectCoupon,
  handleAddAddress,
  handleSubmitOrder
} from './confirm.js'
import { MapLocation, ShoppingCart, Ticket, Wallet, ChatDotRound, CreditCard, Edit } from '@element-plus/icons-vue'
</script>

<style scoped lang="scss">
@import './confirm.css';
</style>