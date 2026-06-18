import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from './stores/auth'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      component: () => import('./views/public/PublicHome.vue')
    },
    {
      path: '/matches/:id',
      component: () => import('./views/public/PublicMatchDetail.vue')
    },
    {
      path: '/auth',
      component: () => import('./views/public/UserAuthView.vue'),
      meta: { guest: true }
    },
    {
      path: '/me',
      component: () => import('./views/public/UserCenterView.vue')
    },
    {
      path: '/admin/login',
      component: () => import('./views/admin/LoginView.vue'),
      meta: { guest: true }
    },
    {
      path: '/admin',
      component: () => import('./layouts/AdminLayout.vue'),
      meta: { requiresAuth: true },
      children: [
        { path: '', redirect: '/admin/overview' },
        { path: 'overview', component: () => import('./views/admin/OverviewView.vue') },
        { path: 'ai-providers', component: () => import('./views/admin/AiProvidersView.vue') },
        { path: 'search-providers', component: () => import('./views/admin/SearchProvidersView.vue') },
        { path: 'data-sources', component: () => import('./views/admin/DataSourcesView.vue') },
        { path: 'analysis-templates', component: () => import('./views/admin/AnalysisTemplatesView.vue') },
        { path: 'operation-logs', component: () => import('./views/admin/OperationLogsView.vue') },
        { path: 'ai-call-logs', component: () => import('./views/admin/AiCallLogsView.vue') },
        { path: 'rbac', component: () => import('./views/admin/RbacView.vue') },
        { path: 'agents', component: () => import('./views/admin/AgentsView.vue') },
        { path: 'match-data', component: () => import('./views/admin/MatchDataView.vue') },
        { path: 'crawler-jobs', component: () => import('./views/admin/CrawlerJobsView.vue') },
        { path: 'matches', component: () => import('./views/admin/MatchesView.vue') },
        { path: 'reports', component: () => import('./views/admin/ReportsView.vue') },
        { path: 'hit-rate', component: () => import('./views/admin/HitRateView.vue') }
      ]
    }
  ]
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (to.meta.requiresAuth && !auth.isAuthenticated) {
    return '/admin/login'
  }
  if (to.meta.guest && auth.isAuthenticated) {
    return '/admin'
  }
  return true
})

export default router
