import { createRouter, createWebHistory } from 'vue-router'
import { isAuthenticated, isAdmin } from '@/common/auth'

const routes = [
  {
    path: '/',
    name: 'home',
    component: () => import('@/views/HomeView.vue'),
    meta: { title: 'Buscador — ServiPro' }
  },
  {
    path: '/login',
    name: 'login',
    component: () => import('@/components/LoginForm.vue'),
    meta: { title: 'Iniciar Sesión — ServiPro', guest: true }
  },
  {
    path: '/register',
    name: 'register',
    component: () => import('@/components/RegisterForm.vue'),
    meta: { title: 'Registro — ServiPro', guest: true }
  },
  {
    path: '/forgot-password',
    name: 'forgot-password',
    component: () => import('@/views/ForgotPasswordView.vue'),
    meta: { title: 'Recuperar Contraseña — ServiPro', guest: true }
  },
  {
    path: '/reset-password',
    name: 'reset-password',
    component: () => import('@/views/ResetPasswordView.vue'),
    meta: { title: 'Restablecer Contraseña — ServiPro', guest: true }
  },
  {
    path: '/professionals/:id',
    name: 'professional-profile',
    component: () => import('@/views/ProfessionalProfile.vue'),
    meta: { title: 'Perfil Profesional — ServiPro' }
  },
  {
    path: '/dashboard',
    name: 'dashboard',
    component: () => import('@/views/ServiceDashboardView.vue'),
    meta: { title: 'Panel de Servicios — ServiPro', requiresAuth: true }
  },
  {
    path: '/profile',
    name: 'profile',
    component: () => import('@/views/ProfileView.vue'),
    meta: { title: 'Mi Perfil — ServiPro', requiresAuth: true }
  },
  {
    path: '/admin',
    name: 'admin',
    component: () => import('@/views/AdminPanelView.vue'),
    meta: { title: 'Panel de Administración — ServiPro', requiresAdmin: true }
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

router.beforeEach((to, from, next) => {
  // Update page title
  document.title = to.meta.title || 'ServiPro'

  if (to.meta.requiresAuth && !isAuthenticated()) {
    return next({ name: 'login', query: { redirect: to.fullPath } })
  }
  if (to.meta.requiresAdmin && !isAdmin()) {
    return next({ name: 'home' })
  }
  if (to.meta.guest && isAuthenticated()) {
    return next({ name: 'home' })
  }
  next()
})

export default router
