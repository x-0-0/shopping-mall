import request from '@/api/request'

export function getPaymentList(params) {
  return request({
    url: '/admin/payment/records',
    method: 'get',
    params
  })
}

export function getPaymentDetail(id) {
  return request({
    url: `/admin/payment/${id}`,
    method: 'get'
  })
}

export function exportPayment(params) {
  return request({
    url: '/admin/payment/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

export function getRefundList(params) {
  return request({
    url: '/admin/payment/refunds',
    method: 'get',
    params
  })
}

export function getRefundDetail(id) {
  return request({
    url: `/admin/payment/refund/${id}`,
    method: 'get'
  })
}

export function approveRefund(id) {
  return request({
    url: `/admin/payment/refund/${id}/approve`,
    method: 'post'
  })
}

export function rejectRefund(id, data) {
  return request({
    url: `/admin/payment/refund/${id}/reject`,
    method: 'post',
    data
  })
}

export function getFinanceReport(params) {
  return request({
    url: '/admin/finance/report',
    method: 'get',
    params
  })
}

export function exportFinanceReport(params) {
  return request({
    url: '/admin/finance/report/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

export function getDailyReconciliation(params) {
  return request({
    url: '/admin/payment/reconciliation',
    method: 'get',
    params
  })
}