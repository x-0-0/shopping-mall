import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: {
      title: '登录',
      requiresAuth: false
    }
  },
  {
    path: '/',
    component: () => import('@/views/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: {
          title: '运营工作台',
          icon: 'Odometer',
          requiresAuth: true,
          permission: 'dashboard'
        }
      },
      {
        path: 'product',
        name: 'Product',
        redirect: '/product/list',
        meta: {
          title: '商品管理',
          icon: 'Goods',
          requiresAuth: true,
          permission: 'product'
        },
        children: [
          {
            path: 'list',
            name: 'ProductList',
            component: () => import('@/views/product/list.vue'),
            meta: {
              title: '商品列表',
              icon: 'List',
              requiresAuth: true,
              permission: 'product:list'
            }
          },
          {
            path: 'category',
            name: 'Category',
            component: () => import('@/views/product/category.vue'),
            meta: {
              title: '分类管理',
              icon: 'Menu',
              requiresAuth: true,
              permission: 'product:category'
            }
          },
          {
            path: 'spec',
            name: 'Spec',
            component: () => import('@/views/product/spec.vue'),
            meta: {
              title: '规格管理',
              icon: 'Setting',
              requiresAuth: true,
              permission: 'product:spec'
            }
          },
          {
            path: 'stock',
            name: 'Stock',
            component: () => import('@/views/product/stock.vue'),
            meta: {
              title: '库存管理',
              icon: 'Package',
              requiresAuth: true,
              permission: 'product:stock'
            }
          },
          {
            path: 'review',
            name: 'Review',
            component: () => import('@/views/product/review.vue'),
            meta: {
              title: '评价管理',
              icon: 'Message',
              requiresAuth: true,
              permission: 'product:review'
            }
          },
          {
            path: 'detail/:id',
            name: 'ProductDetail',
            component: () => import('@/views/product/detail.vue'),
            meta: {
              title: '商品详情',
              requiresAuth: true
            }
          }
        ]
      },
      {
        path: 'order',
        name: 'Order',
        redirect: '/order/list',
        meta: {
          title: '订单管理',
          icon: 'Document',
          requiresAuth: true,
          permission: 'order'
        },
        children: [
          {
            path: 'list',
            name: 'OrderList',
            component: () => import('@/views/order/list.vue'),
            meta: {
              title: '订单列表',
              icon: 'List',
              requiresAuth: true,
              permission: 'order:list'
            }
          },
          {
            path: 'aftersale',
            name: 'Aftersale',
            component: () => import('@/views/order/aftersale.vue'),
            meta: {
              title: '售后管理',
              icon: 'Service',
              requiresAuth: true,
              permission: 'order:aftersale'
            }
          },
          {
            path: 'logistics',
            name: 'Logistics',
            component: () => import('@/views/order/logistics.vue'),
            meta: {
              title: '物流管理',
              icon: 'Truck',
              requiresAuth: true,
              permission: 'order:logistics'
            }
          },
          {
            path: 'detail/:id',
            name: 'OrderDetail',
            component: () => import('@/views/order/detail.vue'),
            meta: {
              title: '订单详情',
              requiresAuth: true
            }
          }
        ]
      },
      {
        path: 'user',
        name: 'User',
        redirect: '/user/list',
        meta: {
          title: '用户运营',
          icon: 'User',
          requiresAuth: true,
          permission: 'user'
        },
        children: [
          {
            path: 'list',
            name: 'UserList',
            component: () => import('@/views/user/list.vue'),
            meta: {
              title: '用户列表',
              icon: 'List',
              requiresAuth: true,
              permission: 'user:list'
            }
          },
          {
            path: 'member',
            name: 'Member',
            component: () => import('@/views/user/member.vue'),
            meta: {
              title: '会员管理',
              icon: 'Crown',
              requiresAuth: true,
              permission: 'user:member'
            }
          },
          {
            path: 'tag',
            name: 'UserTag',
            component: () => import('@/views/user/tag.vue'),
            meta: {
              title: '用户标签',
              icon: 'Tag',
              requiresAuth: true,
              permission: 'user:tag'
            }
          }
        ]
      },
      {
        path: 'marketing',
        name: 'Marketing',
        redirect: '/marketing/coupon',
        meta: {
          title: '营销管理',
          icon: 'Promotion',
          requiresAuth: true,
          permission: 'marketing'
        },
        children: [
          {
            path: 'coupon',
            name: 'Coupon',
            component: () => import('@/views/marketing/coupon.vue'),
            meta: {
              title: '优惠券管理',
              icon: 'Ticket',
              requiresAuth: true,
              permission: 'marketing:coupon'
            }
          },
          {
            path: 'seckill',
            name: 'Seckill',
            component: () => import('@/views/marketing/seckill.vue'),
            meta: {
              title: '秒杀活动',
              icon: 'Clock',
              requiresAuth: true,
              permission: 'marketing:seckill'
            }
          },
          {
            path: 'promotion',
            name: 'Promotion',
            component: () => import('@/views/marketing/promotion.vue'),
            meta: {
              title: '满减活动',
              icon: 'Percent',
              requiresAuth: true,
              permission: 'marketing:promotion'
            }
          },
          {
            path: 'data',
            name: 'MarketingData',
            component: () => import('@/views/marketing/data.vue'),
            meta: {
              title: '活动数据',
              icon: 'BarChart3',
              requiresAuth: true,
              permission: 'marketing:data'
            }
          }
        ]
      },
      {
        path: 'system',
        name: 'System',
        redirect: '/system/admin',
        meta: {
          title: '系统管理',
          icon: 'Setting',
          requiresAuth: true,
          permission: 'system'
        },
        children: [
          {
            path: 'admin',
            name: 'Admin',
            component: () => import('@/views/system/admin.vue'),
            meta: {
              title: '管理员管理',
              icon: 'User',
              requiresAuth: true,
              permission: 'system:admin'
            }
          },
          {
            path: 'role',
            name: 'Role',
            component: () => import('@/views/system/role.vue'),
            meta: {
              title: '角色管理',
              icon: 'UserFilled',
              requiresAuth: true,
              permission: 'system:role'
            }
          },
          {
            path: 'menu',
            name: 'Menu',
            component: () => import('@/views/system/menu.vue'),
            meta: {
              title: '菜单管理',
              icon: 'Menu',
              requiresAuth: true,
              permission: 'system:menu'
            }
          },
          {
            path: 'log',
            name: 'OperationLog',
            component: () => import('@/views/system/log.vue'),
            meta: {
              title: '操作日志',
              icon: 'DocumentCopy',
              requiresAuth: true,
              permission: 'system:log'
            }
          }
        ]
      },
      {
        path: 'finance',
        name: 'Finance',
        redirect: '/finance/payment',
        meta: {
          title: '财务管理',
          icon: 'Wallet',
          requiresAuth: true,
          permission: 'finance'
        },
        children: [
          {
            path: 'payment',
            name: 'Payment',
            component: () => import('@/views/finance/payment.vue'),
            meta: {
              title: '支付流水',
              icon: 'BankCard',
              requiresAuth: true,
              permission: 'finance:payment'
            }
          },
          {
            path: 'refund',
            name: 'Refund',
            component: () => import('@/views/finance/refund.vue'),
            meta: {
              title: '退款记录',
              icon: 'Refresh',
              requiresAuth: true,
              permission: 'finance:refund'
            }
          },
          {
            path: 'report',
            name: 'Report',
            component: () => import('@/views/finance/report.vue'),
            meta: {
              title: '财务报表',
              icon: 'PieChart',
              requiresAuth: true,
              permission: 'finance:report'
            }
          }
        ]
      },
      {
        path: 'content',
        name: 'Content',
        redirect: '/content/banner',
        meta: {
          title: '内容管理',
          icon: 'Picture',
          requiresAuth: true,
          permission: 'content'
        },
        children: [
          {
            path: 'banner',
            name: 'Banner',
            component: () => import('@/views/content/banner.vue'),
            meta: {
              title: '轮播广告',
              icon: 'Image',
              requiresAuth: true,
              permission: 'content:banner'
            }
          },
          {
            path: 'config',
            name: 'SystemConfig',
            component: () => import('@/views/content/config.vue'),
            meta: {
              title: '系统配置',
              icon: 'Settings',
              requiresAuth: true,
              permission: 'content:config'
            }
          },
          {
            path: 'dict',
            name: 'Dict',
            component: () => import('@/views/content/dict.vue'),
            meta: {
              title: '字典管理',
              icon: 'BookOpen',
              requiresAuth: true,
              permission: 'content:dict'
            }
          }
        ]
      }
    ]
  },
  {
    path: '/customer',
    component: () => import('@/views/customer/layout/index.vue'),
    redirect: '/customer/index',
    meta: {
      customerRoute: true
    },
    children: [
      {
        path: 'index',
        name: 'CustomerIndex',
        component: () => import('@/views/customer/index.vue'),
        meta: {
          title: '首页',
          customerRoute: true
        }
      },
      {
        path: 'category',
        name: 'CustomerCategory',
        component: () => import('@/views/customer/category/index.vue'),
        meta: {
          title: '商品分类',
          customerRoute: true
        }
      },
      {
        path: 'product/detail/:id',
        name: 'CustomerProductDetail',
        component: () => import('@/views/customer/product/detail.vue'),
        meta: {
          title: '商品详情',
          customerRoute: true
        }
      },
      {
        path: 'cart',
        name: 'CustomerCart',
        component: () => import('@/views/customer/cart/index.vue'),
        meta: {
          title: '购物车',
          customerRoute: true
        }
      },
      {
        path: 'order/confirm',
        name: 'CustomerOrderConfirm',
        component: () => import('@/views/customer/order/confirm.vue'),
        meta: {
          title: '确认订单',
          customerRoute: true
        }
      },
      {
        path: 'order/pay',
        name: 'CustomerOrderPay',
        component: () => import('@/views/customer/order/pay.vue'),
        meta: {
          title: '支付',
          customerRoute: true
        }
      },
      {
        path: 'order/list',
        name: 'CustomerOrderList',
        component: () => import('@/views/customer/order/list.vue'),
        meta: {
          title: '我的订单',
          customerRoute: true
        }
      },
      {
        path: 'order/detail/:id',
        name: 'CustomerOrderDetail',
        component: () => import('@/views/customer/order/detail.vue'),
        meta: {
          title: '订单详情',
          customerRoute: true
        }
      },
      {
        path: 'profile',
        name: 'CustomerProfile',
        component: () => import('@/views/customer/profile/index.vue'),
        meta: {
          title: '个人中心',
          customerRoute: true
        }
      },
      {
        path: 'profile/edit',
        name: 'CustomerProfileEdit',
        component: () => import('@/views/customer/profile/edit.vue'),
        meta: {
          title: '编辑资料',
          customerRoute: true
        }
      },
      {
        path: 'activity/seckill',
        name: 'CustomerSeckill',
        component: () => import('@/views/customer/activity/seckill.vue'),
        meta: {
          title: '限时秒杀',
          customerRoute: true
        }
      },
      {
        path: 'activity/coupon',
        name: 'CustomerCoupon',
        component: () => import('@/views/customer/activity/coupon.vue'),
        meta: {
          title: '优惠券中心',
          customerRoute: true
        }
      },
      {
        path: 'coupons',
        name: 'CustomerCoupons',
        component: () => import('@/views/customer/activity/coupon.vue'),
        meta: {
          title: '我的优惠券',
          customerRoute: true
        }
      },
      {
        path: 'favorites',
        name: 'CustomerFavorites',
        component: () => import('@/views/customer/profile/favorites.vue'),
        meta: {
          title: '我的收藏',
          customerRoute: true
        }
      },
      {
        path: 'history',
        name: 'CustomerHistory',
        component: () => import('@/views/customer/profile/history.vue'),
        meta: {
          title: '浏览足迹',
          customerRoute: true
        }
      },
      {
        path: 'addresses',
        name: 'CustomerAddresses',
        component: () => import('@/views/customer/profile/addresses.vue'),
        meta: {
          title: '收货地址',
          customerRoute: true
        }
      },
      {
        path: 'messages',
        name: 'CustomerMessages',
        component: () => import('@/views/customer/profile/messages.vue'),
        meta: {
          title: '消息通知',
          customerRoute: true
        }
      },
      {
        path: 'settings',
        name: 'CustomerSettings',
        component: () => import('@/views/customer/profile/settings.vue'),
        meta: {
          title: '设置',
          customerRoute: true
        }
      }
    ]
  },
  {
    path: '/404',
    name: '404',
    component: () => import('@/views/error/404.vue'),
    meta: {
      title: '404',
      requiresAuth: false
    }
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/404'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

import { getToken } from '@/utils/auth'
import { useCustomerStore } from '@/store/modules/customer'
import { checkPermission } from '@/utils/permission'
import { ElMessage } from 'element-plus'

const whiteList = ['/login', '/404']

const publicCustomerRoutes = ['/customer/index', '/customer/category', '/customer/product/detail', '/customer/activity/seckill', '/customer/activity/coupon', '/customer/coupons']

const checkRoutePermission = (to, userPerms) => {
  if (!to.meta || !to.meta.permission) {
    return true
  }

  return checkPermission(to.meta.permission, userPerms)
}

router.beforeEach(async (to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - B2C电商平台` : 'B2C电商平台'

  const token = getToken()

  if (whiteList.includes(to.path)) {
    next()
    return
  }

  if (publicCustomerRoutes.some(path => to.path.startsWith(path))) {
    next()
    return
  }

  if (!token) {
    next('/login')
    return
  }

  const customerStore = useCustomerStore()

  if (!customerStore.userInfo) {
    try {
      await customerStore.getUserInfo()
    } catch (error) {
      next('/login')
      return
    }
  }

  const userInfo = customerStore.userInfo
  const userPerms = customerStore.permissions || []

  if (!userInfo || !userInfo.role) {
    next('/login')
    return
  }

  const adminRoles = ['admin', 'manager', 'goods_admin', 'order_admin', 'finance_admin']
  const isAdmin = adminRoles.includes(userInfo.role)
  const isCustomer = userInfo.role === 'user'

  if (to.path.startsWith('/customer')) {
    if (isAdmin) {
      next('/dashboard')
      return
    }
    next()
    return
  }

  if (!to.meta.customerRoute && !to.path.startsWith('/customer')) {
    if (isCustomer) {
      next('/customer/index')
      return
    }
    if (checkRoutePermission(to, userPerms)) {
      next()
    } else {
      ElMessage.warning('您没有访问该页面的权限，请联系管理员')
      next('/dashboard')
    }
    return
  }

  next()
})

export default router
