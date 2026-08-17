import request from '@/api/request'

export function getOrderList(params) {
  return request({
    url: '/admin/order/list',
    method: 'get',
    params
  })
}

export function getOrderDetail(id) {
  return request({
    url: `/admin/order/${id}`,
    method: 'get'
  })
}

export function closeOrder(id) {
  return request({
    url: `/admin/order/${id}/close`,
    method: 'post'
  })
}

export function adminConfirmReceive(id) {
  return request({
    url: `/admin/order/${id}/confirm`,
    method: 'post'
  })
}

export function deleteOrder(id) {
  return request({
    url: `/order/${id}`,
    method: 'delete'
  })
}

export function batchDelivery(data) {
  return request({
    url: '/admin/order/batchDelivery',
    method: 'post',
    data
  })
}

export function deliveryOrder(data) {
  return request({
    url: '/admin/order/delivery',
    method: 'post',
    data
  })
}

export function updateOrderAddress(id, data) {
  return request({
    url: `/order/${id}/address`,
    method: 'put',
    data
  })
}

export function updateOrderPrice(id, data) {
  return request({
    url: `/order/${id}/price`,
    method: 'put',
    data
  })
}

export function getAftersaleList(params) {
  return request({
    url: '/admin/aftersale/list',
    method: 'get',
    params
  })
}

export function getAftersaleDetail(id) {
  return request({
    url: `/admin/aftersale/${id}`,
    method: 'get'
  })
}

export function auditAftersale(id, status) {
  return request({
    url: `/admin/aftersale/${id}/audit`,
    method: 'put',
    data: { status }
  })
}

export function confirmRefund(id) {
  return request({
    url: `/admin/aftersale/${id}/refund`,
    method: 'put'
  })
}

export function handleAftersale(id, data) {
  return request({
    url: `/admin/aftersale/${id}/handle`,
    method: 'put',
    data
  })
}

export function getLogisticsList(params) {
  return request({
    url: '/admin/logistics/list',
    method: 'get',
    params
  })
}

export function addLogistics(data) {
  return request({
    url: '/admin/logistics',
    method: 'post',
    data
  })
}

export function updateLogistics(data) {
  return request({
    url: '/admin/logistics',
    method: 'put',
    data
  })
}

export function deleteLogistics(id) {
  return request({
    url: `/admin/logistics/${id}`,
    method: 'delete'
  })
}

export function batchDeleteLogistics(ids) {
  return request({
    url: '/admin/logistics/batch',
    method: 'delete',
    data: ids
  })
}

export function getLogisticsTrack(companyCode, trackingNo) {
  return request({
    url: `/admin/logistics/track/${companyCode}/${trackingNo}`,
    method: 'get'
  })
}

export function getOrderStats() {
  return request({
    url: '/admin/order/stats',
    method: 'get'
  })
}

export function exportOrders(params) {
  return request({
    url: '/admin/order/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}