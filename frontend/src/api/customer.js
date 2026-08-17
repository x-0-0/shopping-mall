import request from '@/api/request'

export function userRegister(data) {
  return request({
    url: '/user/register',
    method: 'post',
    data: {
      username: data.username,
      phone: data.phone,
      password: data.password
    }
  })
}

export function userLoginByPassword(data) {
  return request({
    url: '/user/login/password',
    method: 'post',
    data: {
      account: data.account,
      password: data.password
    }
  })
}

export function userLoginBySms(data) {
  return request({
    url: '/user/login/sms',
    method: 'post',
    data
  })
}

export function userLogout() {
  return request({
    url: '/user/logout',
    method: 'post'
  }).catch(() => {})
}

export function getUserInfo() {
  return request({
    url: '/user/info',
    method: 'get'
  })
}

export function updateUserInfo(data) {
  return request({
    url: '/user/info',
    method: 'put',
    data
  })
}

export function getUserPoints() {
  return request({
    url: '/user/points',
    method: 'get'
  })
}

export function sendSmsCode(phone) {
  return request({
    url: '/user/sms-code',
    method: 'post',
    params: { phone }
  })
}

export function getCategoryTree() {
  return request({
    url: '/product/category/tree',
    method: 'get'
  })
}

export function getProductList(params) {
  return request({
    url: '/product/list',
    method: 'get',
    params
  })
}

export function getProductDetail(id) {
  return request({
    url: `/product/${id}`,
    method: 'get'
  })
}

export function getProductReviews(id) {
  return request({
    url: `/product/${id}/reviews`,
    method: 'get'
  })
}

export function getSkuInfo(skuId) {
  return request({
    url: `/product/sku/${skuId}`,
    method: 'get'
  })
}

export function getOrderList(params) {
  return request({
    url: '/order/list',
    method: 'get',
    params
  })
}

export function getOrderDetail(id) {
  return request({
    url: `/order/${id}`,
    method: 'get'
  })
}

export function confirmOrder(data) {
  return request({
    url: '/order/confirm',
    method: 'post',
    data
  })
}

export function createOrder(data) {
  return request({
    url: '/order',
    method: 'post',
    data
  })
}

export function cancelOrder(orderId, reason) {
  return request({
    url: '/order/cancel',
    method: 'post',
    data: { orderId, reason }
  })
}

export function confirmReceive(id) {
  return request({
    url: `/order/${id}/receive`,
    method: 'post'
  })
}

export function getCouponList() {
  return request({
    url: '/coupon/list',
    method: 'get'
  })
}

export function getCouponDetail(id) {
  return request({
    url: `/coupon/${id}`,
    method: 'get'
  })
}

export function receiveCoupon(couponId) {
  return request({
    url: `/coupon/receive/${couponId}`,
    method: 'post'
  })
}

export function getMyCoupons() {
  return request({
    url: '/coupon/my',
    method: 'get'
  })
}

export function getAvailableCoupons() {
  return request({
    url: '/coupon/available',
    method: 'get'
  })
}

export function getAddresses() {
  return request({
    url: '/address/list',
    method: 'get'
  })
}

export function getAddress(id) {
  return request({
    url: `/address/${id}`,
    method: 'get'
  })
}

export function addAddress(data) {
  return request({
    url: '/address',
    method: 'post',
    data
  })
}

export function updateAddress(data) {
  return request({
    url: '/address',
    method: 'put',
    data
  })
}

export function deleteAddress(id) {
  return request({
    url: `/address/${id}`,
    method: 'delete'
  })
}

export function setDefaultAddress(id) {
  return request({
    url: `/address/${id}/default`,
    method: 'put'
  })
}

export function getFavorites() {
  return request({
    url: '/favorite/list',
    method: 'get'
  })
}

export function addFavorite(productId) {
  return request({
    url: `/favorite/${productId}`,
    method: 'post'
  })
}

export function deleteFavorite(productId) {
  return request({
    url: `/favorite/${productId}`,
    method: 'delete'
  })
}

export function checkFavorite(productId) {
  return request({
    url: `/favorite/check/${productId}`,
    method: 'get'
  })
}

export function getFootprints() {
  return request({
    url: '/footprint/list',
    method: 'get'
  })
}

export function deleteFootprint(id) {
  return request({
    url: `/footprint/${id}`,
    method: 'delete'
  })
}

export function clearFootprints() {
  return request({
    url: '/footprint/clear',
    method: 'delete'
  })
}

export function addFootprint(productId) {
  return request({
    url: `/footprint/${productId}`,
    method: 'post'
  }).catch(() => {})
}

export function getSeckillActivities() {
  return request({
    url: '/seckill/activities',
    method: 'get'
  })
}

export function getSeckillSkus(activityId) {
  return request({
    url: `/seckill/activity/${activityId}/skus`,
    method: 'get'
  })
}

export function getSeckillSku(seckillSkuId) {
  return request({
    url: `/seckill/sku/${seckillSkuId}`,
    method: 'get'
  })
}

export function createSeckillOrder(seckillSkuId, quantity) {
  return request({
    url: `/seckill/order/${seckillSkuId}`,
    method: 'post',
    data: { quantity }
  })
}

export function getSeckillResult(seckillSkuId) {
  return request({
    url: `/seckill/result/${seckillSkuId}`,
    method: 'get'
  })
}

export function createPayment(data) {
  return request({
    url: '/pay/create',
    method: 'post',
    data
  })
}

export function getPaymentStatus(orderId) {
  return request({
    url: `/pay/status/${orderId}`,
    method: 'get'
  })
}

export function applyReturn(data) {
  return request({
    url: '/order/return/apply',
    method: 'post',
    data
  })
}

export function getReturnList() {
  return request({
    url: '/order/return/list',
    method: 'get'
  })
}

export function getReturnDetail(id) {
  return request({
    url: `/order/return/${id}`,
    method: 'get'
  })
}

export function cancelReturn(id) {
  return request({
    url: `/order/return/${id}/cancel`,
    method: 'post'
  })
}

export function getOrderCount() {
  return request({
    url: '/order/stats',
    method: 'get'
  })
}

export function getCartList() {
  return request({
    url: '/cart/list',
    method: 'get'
  })
}

export function getCartDetail(id) {
  return request({
    url: `/cart/${id}`,
    method: 'get'
  })
}

export function addToCart(data) {
  return request({
    url: '/cart',
    method: 'post',
    data
  })
}

export function updateCart(data) {
  return request({
    url: '/cart',
    method: 'put',
    data
  })
}

export function deleteCart(id) {
  return request({
    url: `/cart/${id}`,
    method: 'delete'
  })
}

export function deleteCartBatch(ids) {
  return request({
    url: '/cart/batch',
    method: 'delete',
    data: ids
  })
}

export function clearCart() {
  return request({
    url: '/cart/clear',
    method: 'delete'
  })
}

export function clearInvalidItems() {
  return request({
    url: '/cart/clear/invalid',
    method: 'delete'
  })
}

export function checkCartItem(id, checked) {
  return request({
    url: `/cart/${id}/check`,
    method: 'put',
    params: { checked }
  })
}

export function checkAllCart(checked) {
  return request({
    url: '/cart/checkAll',
    method: 'put',
    params: { checked }
  })
}

export function getSeckillList() {
  return request({
    url: '/seckill/skus',
    method: 'get'
  })
}

export function getBannerList() {
  return request({
    url: '/content/banner/list',
    method: 'get'
  })
}

export function payOrder(data) {
  return request({
    url: '/pay/create',
    method: 'post',
    data
  })
}

export function generateOrderToken() {
  return request({
    url: '/order/token',
    method: 'get'
  })
}
