export const permissionMap = {
  'product': 'goods',
  'product:list': 'goods:list',
  'product:category': 'goods:category:list',
  'product:spec': 'goods:spec:list',
  'product:stock': 'goods:stock:list',
  'product:review': 'goods:review:list',
  'order': 'order',
  'order:list': 'order:list',
  'order:aftersale': 'order:aftersale:list',
  'order:logistics': 'order:logistics:list',
  'user': 'user',
  'user:list': 'user:list',
  'user:member': 'user:member:list',
  'user:tag': 'user:tag:list',
  'marketing': 'marketing',
  'marketing:coupon': 'marketing:coupon:list',
  'marketing:seckill': 'marketing:seckill:list',
  'marketing:promotion': 'marketing:promotion:list',
  'marketing:data': 'marketing:data:list',
  'finance': 'finance',
  'finance:payment': 'finance:payment:list',
  'finance:refund': 'finance:refund:list',
  'finance:report': 'finance:report:list',
  'content': 'content',
  'content:banner': 'content:banner:list',
  'content:config': 'content:config:list',
  'content:dict': 'content:dict:list',
  'system': 'system',
  'system:admin': 'system:admin:list',
  'system:role': 'system:role:list',
  'system:menu': 'system:menu:list',
  'system:log': 'system:log:list',
  'dashboard': 'dashboard'
}

export const parentPermissionChildren = {
  'product': ['goods:list', 'goods:category:list', 'goods:spec:list', 'goods:stock:list', 'goods:review:list'],
  'order': ['order:list', 'order:aftersale:list', 'order:logistics:list'],
  'user': ['user:list', 'user:member:list', 'user:tag:list'],
  'marketing': ['marketing:coupon:list', 'marketing:seckill:list', 'marketing:promotion:list', 'marketing:data:list'],
  'finance': ['finance:payment:list', 'finance:refund:list', 'finance:report:list'],
  'content': ['content:banner:list', 'content:config:list', 'content:dict:list'],
  'system': ['system:admin:list', 'system:role:list', 'system:menu:list', 'system:log:list']
}

export const checkPermission = (perm, userPerms) => {
  if (!perm) return true
  
  if (perm === 'dashboard') {
    return true
  }
  
  if (!userPerms || userPerms.length === 0) {
    return false
  }
  
  const mappedPerm = permissionMap[perm] || perm
  
  const hasDirectPermission = userPerms.some(p => {
    if (p === '*') return true
    if (p === mappedPerm) return true
    if (p === perm) return true
    if (p.endsWith(':*')) {
      const prefix = p.substring(0, p.length - 2)
      if (mappedPerm.startsWith(prefix + ':')) return true
      if (perm.startsWith(prefix + ':')) return true
    }
    if (mappedPerm.startsWith(p + ':')) {
      return true
    }
    if (perm.startsWith(p + ':')) {
      return true
    }
    return false
  })
  
  if (hasDirectPermission) {
    return true
  }
  
  const childrenPerms = parentPermissionChildren[perm] || parentPermissionChildren[mappedPerm]
  if (childrenPerms && childrenPerms.length > 0) {
    return childrenPerms.some(childPerm => userPerms.includes(childPerm))
  }
  
  return false
}
