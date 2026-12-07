import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/login/index.vue'),
      meta: { title: '登录' }
    },
    {
      path: '/',
      component: () => import('@/layout/index.vue'),
      redirect: '/dashboard',
      children: [
        {
          path: 'dashboard',
          name: 'Dashboard',
          component: () => import('@/views/dashboard/index.vue'),
          meta: {
            title: '工作台',
            kicker: 'OVERVIEW',
            desc: '客户、商机与回款的关键指标一览',
            perm: 'crm:dashboard:view'
          }
        },
        {
          path: 'customers',
          name: 'Customers',
          component: () => import('@/views/customers/index.vue'),
          meta: {
            title: '客户管理',
            kicker: 'CUSTOMERS',
            desc: '维护客户档案、分级与归属',
            perm: 'crm:customer:list'
          }
        },
        {
          path: 'customers/:id',
          name: 'CustomerDetail',
          component: () => import('@/views/customers/detail.vue'),
          meta: { title: '客户详情', kicker: 'CUSTOMER 360', perm: 'crm:customer:list', hidden: true }
        },
        {
          path: 'contacts',
          name: 'Contacts',
          component: () => import('@/views/contacts/index.vue'),
          meta: {
            title: '联系人',
            kicker: 'CONTACTS',
            desc: '关键决策人与对接人通讯录',
            perm: 'crm:contact:list'
          }
        },
        {
          path: 'leads',
          name: 'Leads',
          component: () => import('@/views/leads/index.vue'),
          meta: {
            title: '线索池',
            kicker: 'LEADS',
            desc: '收集、跟进并转化为客户',
            perm: 'crm:lead:list'
          }
        },
        {
          path: 'opportunities',
          name: 'Opportunities',
          component: () => import('@/views/opportunities/index.vue'),
          meta: {
            title: '商机管道',
            kicker: 'PIPELINE',
            desc: '拖拽卡片推进销售阶段',
            perm: 'crm:opportunity:list'
          }
        },
        {
          path: 'followups',
          name: 'Followups',
          component: () => import('@/views/followups/index.vue'),
          meta: {
            title: '跟进记录',
            kicker: 'ACTIVITIES',
            desc: '记录每一次触达与下一步计划',
            perm: 'crm:followup:list'
          }
        },
        {
          path: 'contracts',
          name: 'Contracts',
          component: () => import('@/views/contracts/index.vue'),
          meta: {
            title: '合同管理',
            kicker: 'CONTRACTS',
            desc: '签约与履约全流程跟踪',
            perm: 'crm:contract:list'
          }
        },
        {
          path: 'payments',
          name: 'Payments',
          component: () => import('@/views/payments/index.vue'),
          meta: {
            title: '回款管理',
            kicker: 'PAYMENTS',
            desc: '回款计划、逾期预警与实收统计',
            perm: 'crm:payment:list'
          }
        },
        {
          path: 'system/users',
          name: 'SystemUsers',
          component: () => import('@/views/system/users/index.vue'),
          meta: {
            title: '用户管理',
            kicker: 'TEAM',
            desc: '系统账号与角色分配',
            perm: 'system:user:list'
          }
        },
        {
          path: 'system/roles',
          name: 'SystemRoles',
          component: () => import('@/views/system/roles/index.vue'),
          meta: {
            title: '角色权限',
            kicker: 'ACCESS',
            desc: '权限点与数据可见范围',
            perm: 'system:role:list'
          }
        }
      ]
    },
    {
      path: '/:pathMatch(.*)*',
      name: 'NotFound',
      component: () => import('@/views/error/404.vue'),
      meta: { title: '页面不存在' }
    }
  ]
})

router.beforeEach(async (to) => {
  const store = useUserStore()
  document.title = `${to.meta.title || 'NovaCRM'} · NovaCRM`
  if (to.path === '/login') {
    return store.accessToken ? '/' : true
  }
  if (!store.accessToken) {
    return '/login'
  }
  if (!store.loaded) {
    try {
      await store.loadProfile()
    } catch {
      store.reset()
      return '/login'
    }
  }
  const perm = to.meta.perm as string | undefined
  if (perm && !store.hasPerm(perm)) {
    ElMessage.warning('没有权限访问该页面')
    return '/dashboard'
  }
  return true
})

export default router