import request from '@/api/request'

export function getCouponList(params) {
  return request({
    url: '/admin/coupon/list',
    method: 'get',
    params
  })
}

export function getCoupon(id) {
  return request({
    url: `/admin/coupon/${id}`,
    method: 'get'
  })
}

export function addCoupon(data) {
  return request({
    url: '/admin/coupon',
    method: 'post',
    data
  })
}

export function updateCoupon(data) {
  return request({
    url: '/admin/coupon',
    method: 'put',
    data
  })
}

export function deleteCoupon(id) {
  return request({
    url: `/admin/coupon/${id}`,
    method: 'delete'
  })
}

export function getCouponStats(id) {
  return request({
    url: `/admin/coupon/${id}/stats`,
    method: 'get'
  })
}

export function getSeckillList(params) {
  return request({
    url: '/admin/seckill/activities',
    method: 'get',
    params
  })
}

export function getSeckill(id) {
  return request({
    url: `/admin/seckill/activity/${id}`,
    method: 'get'
  })
}

export function addSeckill(data) {
  return request({
    url: '/admin/seckill/activity',
    method: 'post',
    data
  })
}

export function updateSeckill(data) {
  return request({
    url: '/admin/seckill/activity',
    method: 'put',
    data
  })
}

export function deleteSeckill(id) {
  return request({
    url: `/admin/seckill/activity/${id}`,
    method: 'delete'
  })
}

export function updateSeckillStatus(id, status) {
  return request({
    url: `/admin/seckill/activity/${id}/status`,
    method: 'put',
    data: { status }
  })
}

export function getSeckillSkus(activityId) {
  return request({
    url: `/admin/seckill/activity/${activityId}/skus`,
    method: 'get'
  })
}

export function addSeckillSku(data) {
  return request({
    url: '/admin/seckill/sku',
    method: 'post',
    data
  })
}

export function deleteSeckillSku(id) {
  return request({
    url: `/admin/seckill/sku/${id}`,
    method: 'delete'
  })
}

export function getPromotionList(params) {
  return request({
    url: '/admin/promotion/list',
    method: 'get',
    params
  })
}

export function getPromotion(id) {
  return request({
    url: `/admin/promotion/${id}`,
    method: 'get'
  })
}

export function addPromotion(data) {
  return request({
    url: '/admin/promotion',
    method: 'post',
    data
  })
}

export function updatePromotion(data) {
  return request({
    url: '/admin/promotion',
    method: 'put',
    data
  })
}

export function deletePromotion(id) {
  return request({
    url: `/admin/promotion/${id}`,
    method: 'delete'
  })
}

export function getMarketingData(params) {
  return request({
    url: '/admin/marketing/data',
    method: 'get',
    params
  })
}