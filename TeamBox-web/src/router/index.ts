import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  { path: '/', redirect: '/workbench' },
  {
    path: '/login', name: 'Login',
    component: () => import('@/views/LoginView.vue'),
    meta: { title: '登录', guest: true },
  },
  {
    path: '/workbench', name: 'Workbench',
    component: () => import('@/components/AppLayout.vue'),
    redirect: '/workbench/index', meta: { requiresAuth: true },
    children: [
      { path: 'index', name: 'WorkbenchIndex', component: () => import('@/views/WorkbenchView.vue'), meta: { title: '工作台', requiresAuth: true } },
    ],
  },
  {
    path: '/spaces', name: 'Spaces',
    component: () => import('@/components/AppLayout.vue'),
    redirect: '/spaces/list', meta: { requiresAuth: true },
    children: [
      { path: 'list', name: 'SpacesList', component: () => import('@/views/SpacesView.vue'), meta: { title: '我的空间', requiresAuth: true } },
      { path: ':id', name: 'SpaceDetail', component: () => import('@/views/SpaceDetailView.vue'), meta: { title: '空间详情', requiresAuth: true } },
    ],
  },
  {
    path: '/templates', name: 'Templates',
    component: () => import('@/components/AppLayout.vue'),
    redirect: '/templates/center', meta: { requiresAuth: true },
    children: [
      { path: 'center', name: 'TemplateCenter', component: () => import('@/views/TemplateCenterView.vue'), meta: { title: '模板中心', requiresAuth: true } },
      { path: ':id', name: 'TemplateDetail', component: () => import('@/views/TemplateDetailView.vue'), meta: { title: '模板详情', requiresAuth: true } },
    ],
  },
  {
    path: '/favorites', name: 'Favorites',
    component: () => import('@/components/AppLayout.vue'),
    redirect: '/favorites/list', meta: { requiresAuth: true },
    children: [
      { path: 'list', name: 'FavoritesList', component: () => import('@/views/FavoritesView.vue'), meta: { title: '我的收藏', requiresAuth: true } },
    ],
  },
  { path: '/:pathMatch(.*)*', redirect: '/workbench' },
]

const router = createRouter({ history: createWebHistory(), routes })

router.beforeEach((to, _from, next) => {
  document.title = `${to.meta.title || 'TeamBox'} - TeamBox`
  const token = localStorage.getItem('token')
  if (to.meta.guest && token) { next('/workbench'); return }
  if (to.meta.requiresAuth && !token) { next('/login'); return }
  next()
})

export default router
