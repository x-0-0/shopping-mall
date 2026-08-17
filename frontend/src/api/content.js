import request from '@/api/request'

export function getBannerList(params) {
  return request({
    url: '/admin/banner/list',
    method: 'get',
    params
  })
}

export function addBanner(data) {
  return request({
    url: '/admin/banner',
    method: 'post',
    data
  })
}

export function updateBanner(data) {
  return request({
    url: '/admin/banner',
    method: 'put',
    data
  })
}

export function deleteBanner(id) {
  return request({
    url: `/admin/banner/${id}`,
    method: 'delete'
  })
}

export function updateBannerStatus(id, status) {
  return request({
    url: `/admin/banner/${id}/status`,
    method: 'put',
    data: { status }
  })
}

export function getSystemConfig() {
  return request({
    url: '/admin/config',
    method: 'get'
  })
}

export function updateSystemConfig(data) {
  return request({
    url: '/admin/config',
    method: 'put',
    data
  })
}

export function getDictList(params) {
  return request({
    url: '/admin/dict/list',
    method: 'get',
    params
  })
}

export function addDict(data) {
  return request({
    url: '/admin/dict',
    method: 'post',
    data
  })
}

export function updateDict(data) {
  return request({
    url: '/admin/dict',
    method: 'put',
    data
  })
}

export function deleteDict(id) {
  return request({
    url: `/admin/dict/${id}`,
    method: 'delete'
  })
}