import request from '@/api/request'

export function getMenuTree(params) {
  return request({
    url: '/admin/menu/tree',
    method: 'get',
    params
  })
}

export function getMenuList() {
  return request({
    url: '/admin/menu/list',
    method: 'get'
  })
}

export function addMenu(data) {
  return request({
    url: '/admin/menu',
    method: 'post',
    data
  })
}

export function updateMenu(data) {
  return request({
    url: '/admin/menu',
    method: 'put',
    data
  })
}

export function deleteMenu(id) {
  return request({
    url: `/admin/menu/${id}`,
    method: 'delete'
  })
}

export function getRoleList(params) {
  return request({
    url: '/admin/role/list',
    method: 'get',
    params
  })
}

export function getAllRoles() {
  return request({
    url: '/admin/role/all',
    method: 'get'
  })
}

export function getAssignableRoles() {
  return request({
    url: '/admin/role/assignable',
    method: 'get'
  })
}

export function addRole(data) {
  return request({
    url: '/admin/role',
    method: 'post',
    data
  })
}

export function updateRole(data) {
  return request({
    url: '/admin/role',
    method: 'put',
    data
  })
}

export function deleteRole(id) {
  return request({
    url: `/admin/role/${id}`,
    method: 'delete'
  })
}

export function assignMenus(data) {
  return request({
    url: '/admin/role/assign-menus',
    method: 'post',
    data
  })
}

export function getRoleMenuIds(id) {
  return request({
    url: `/admin/role/${id}/menus`,
    method: 'get'
  })
}

export function getOperationLogList(params) {
  return request({
    url: '/admin/operation-log/list',
    method: 'get',
    params
  })
}

export function getAdminList(params) {
  return request({
    url: '/admin/list',
    method: 'get',
    params
  })
}

export function addAdmin(data) {
  return request({
    url: '/admin',
    method: 'post',
    data
  })
}

export function updateAdmin(data) {
  return request({
    url: '/admin',
    method: 'put',
    data
  })
}

export function deleteAdmin(id) {
  return request({
    url: `/admin/${id}`,
    method: 'delete'
  })
}

export function assignAdminRoles(data) {
  return request({
    url: '/admin/assign-roles',
    method: 'post',
    data
  })
}

export function getAdminRoleIds(id) {
  return request({
    url: `/admin/${id}/roles`,
    method: 'get'
  })
}

export function resetAdminPassword(id, data) {
  return request({
    url: `/admin/${id}/reset-password`,
    method: 'post',
    data
  })
}