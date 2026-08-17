import request from '@/api/request'

export function getCategoryTree(params) {
  return request({
    url: '/admin/category/tree',
    method: 'get',
    params
  })
}

export function getCategoryList() {
  return request({
    url: '/admin/category/list',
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

export function getCategoryPath(id) {
  return request({
    url: `/admin/category/path/${id}`,
    method: 'get'
  })
}

export function getCategoryFullPath(id) {
  return request({
    url: `/admin/category/full-path/${id}`,
    method: 'get'
  })
}

export function updateCategoryStatus(id, status) {
  return request({
    url: `/admin/category/status/${id}`,
    method: 'put',
    params: { status }
  })
}
