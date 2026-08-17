import request from '@/api/request'

export function getUserList(params) {
  return request({
    url: '/admin/user/page',
    method: 'get',
    params
  })
}

export function getUserDetail(id) {
  return request({
    url: `/admin/user/${id}`,
    method: 'get'
  })
}

export function updateUserStatus(id, status) {
  return request({
    url: status === 1 ? `/admin/user/enable/${id}` : `/admin/user/disable/${id}`,
    method: 'put'
  })
}

export function batchEnableUsers(ids) {
  return request({
    url: '/admin/user/batchEnable',
    method: 'put',
    data: ids
  })
}

export function batchDisableUsers(ids) {
  return request({
    url: '/admin/user/batchDisable',
    method: 'put',
    data: ids
  })
}

export function updateUserGrowth(id, growth) {
  return request({
    url: `/admin/user/growth/${id}`,
    method: 'put',
    params: { growth }
  })
}

export function updateUser(id, data) {
  return request({
    url: `/admin/user/${id}`,
    method: 'put',
    data
  })
}

export function deleteUser(id) {
  return request({
    url: `/admin/user/${id}`,
    method: 'delete'
  })
}

export function batchSetTags(data) {
  return request({
    url: '/admin/user/batch-tags',
    method: 'put',
    data
  })
}

export function getMemberLevelList() {
  return request({
    url: '/admin/member-level/list',
    method: 'get'
  })
}

export function addMemberLevel(data) {
  return request({
    url: '/admin/member-level',
    method: 'post',
    data
  })
}

export function updateMemberLevel(data) {
  return request({
    url: '/admin/member-level',
    method: 'put',
    data
  })
}

export function deleteMemberLevel(id) {
  return request({
    url: `/admin/member-level/${id}`,
    method: 'delete'
  })
}

export function getUserPoints(id) {
  return request({
    url: `/admin/user/${id}`,
    method: 'get'
  })
}

export function updateUserPoints(id, data) {
  return request({
    url: `/admin/user/points/${id}`,
    method: 'put',
    params: { points: data.points }
  })
}

export function getPointsHistory(params) {
  return request({
    url: '/admin/points/history',
    method: 'get',
    params
  })
}

export function getTagList(params) {
  return request({
    url: '/admin/tag/list',
    method: 'get',
    params
  })
}

export function addTag(data) {
  return request({
    url: '/admin/tag',
    method: 'post',
    data
  })
}

export function updateTag(data) {
  return request({
    url: '/admin/tag',
    method: 'put',
    data
  })
}

export function deleteTag(id) {
  return request({
    url: `/admin/tag/${id}`,
    method: 'delete'
  })
}

export function getUserStats() {
  return request({
    url: '/admin/user/stats',
    method: 'get'
  })
}

export function exportUsers(params) {
  return request({
    url: '/admin/user/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}