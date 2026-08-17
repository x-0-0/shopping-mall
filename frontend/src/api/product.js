import request from '@/api/request'

export function getProductList(params) {
  return request({
    url: '/admin/product/page',
    method: 'get',
    params
  })
}

export function getProductDetail(id) {
  return request({
    url: `/admin/product/${id}`,
    method: 'get'
  })
}

export function addProduct(data) {
  return request({
    url: '/admin/product',
    method: 'post',
    data
  })
}

export function updateProduct(data) {
  return request({
    url: '/admin/product',
    method: 'put',
    data
  })
}

export function deleteProduct(id) {
  return request({
    url: `/admin/product/${id}`,
    method: 'delete'
  })
}

export function updateProductStatus(id, status) {
  return request({
    url: status === 1 ? `/admin/product/onSale/${id}` : `/admin/product/offSale/${id}`,
    method: 'put'
  })
}

export function batchOnSale(ids) {
  return request({
    url: '/admin/product/batchOnSale',
    method: 'put',
    data: ids
  })
}

export function batchOffSale(ids) {
  return request({
    url: '/admin/product/batchOffSale',
    method: 'put',
    data: ids
  })
}

export function getCategoryList() {
  return request({
    url: '/admin/category/list',
    method: 'get'
  })
}

export function getCategoryTree() {
  return request({
    url: '/admin/category/tree',
    method: 'get'
  })
}

export function addCategory(data) {
  return request({
    url: '/admin/category',
    method: 'post',
    data
  })
}

export function updateCategory(data) {
  return request({
    url: '/admin/category',
    method: 'put',
    data
  })
}

export function deleteCategory(id) {
  return request({
    url: `/admin/category/${id}`,
    method: 'delete'
  })
}

export function updateCategoryStatus(id, status) {
  return request({
    url: `/admin/category/status/${id}`,
    method: 'put',
    params: { status }
  })
}

export function getSpecList(params) {
  return request({
    url: '/admin/spec/list',
    method: 'get',
    params
  })
}

export function getSpecListBySpu(spuId) {
  return request({
    url: `/admin/spec/listBySpu/${spuId}`,
    method: 'get'
  })
}

export function addSpec(data) {
  return request({
    url: '/admin/spec',
    method: 'post',
    data
  })
}

export function updateSpec(data) {
  return request({
    url: '/admin/spec',
    method: 'put',
    data
  })
}

export function deleteSpec(id) {
  return request({
    url: `/admin/spec/${id}`,
    method: 'delete'
  })
}

export function getStockList(params) {
  return request({
    url: '/admin/stock/list',
    method: 'get',
    params
  })
}

export function updateStock(data) {
  return request({
    url: '/admin/stock/adjust',
    method: 'put',
    data
  })
}

export function getStockStats() {
  return request({
    url: '/admin/stock/stats',
    method: 'get'
  })
}

export function getReviewList(params) {
  return request({
    url: '/admin/review/page',
    method: 'get',
    params
  })
}

export function getReviewStats() {
  return request({
    url: '/admin/review/stats',
    method: 'get'
  })
}

export function reviewAudit(id, status) {
  return request({
    url: status === 1 ? `/admin/review/approve/${id}` : `/admin/review/reject/${id}`,
    method: 'put'
  })
}

export function batchReviewAudit(ids, status) {
  return request({
    url: status === 1 ? '/admin/review/batchApprove' : '/admin/review/batchReject',
    method: 'put',
    data: ids
  })
}

export function deleteReview(id) {
  return request({
    url: `/admin/review/${id}`,
    method: 'delete'
  })
}

export function replyReview(id, content) {
  return request({
    url: `/admin/review/reply/${id}`,
    method: 'put',
    data: { content }
  })
}