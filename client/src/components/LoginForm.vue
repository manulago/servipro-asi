<template>
  <div class="auth-page">
    <div class="auth-card glass-card">
      <div class="auth-header">
        <RouterLink to="/" class="auth-logo">Servi<span>Pro</span></RouterLink>
        <h1>Iniciar Sesión</h1>
        <p class="text-muted">Accede a tu cuenta para gestionar tus servicios</p>
      </div>

      <div v-if="error" class="alert alert-error">{{ error }}</div>

      <form @submit.prevent="handleLogin" novalidate>
        <div class="form-group">
          <label class="form-label" for="email">Email</label>
          <input
            id="email"
            v-model="form.email"
            type="email"
            class="form-input"
            placeholder="tu@email.com"
            required
            autocomplete="email"
          />
        </div>

        <div class="form-group">
          <label class="form-label" for="password">Contraseña</label>
          <input
            id="password"
            v-model="form.password"
            type="password"
            class="form-input"
            placeholder="••••••••"
            required
            autocomplete="current-password"
          />
          <div class="text-right mt-1">
            <RouterLink to="/forgot-password" class="text-xs text-accent hover-underline">¿Olvidaste tu contraseña?</RouterLink>
          </div>
        </div>

        <button type="submit" class="btn btn-primary btn-full btn-lg" :disabled="loading">
          <span v-if="loading" class="btn-spinner"></span>
          {{ loading ? 'Iniciando...' : 'Iniciar Sesión' }}
        </button>
      </form>

      <div class="quick-login mt-3">
        <p class="text-xs text-muted text-center mb-1">Acceso Rápido (Demostración)</p>
        <div class="quick-login-grid">
          <button @click="quickLogin('cliente')" class="btn btn-ghost btn-sm" title="cliente@servipro.es / password123">
            <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>
            Cliente Test
          </button>
          <button @click="quickLogin('profesional')" class="btn btn-ghost btn-sm" title="juan@servipro.es / password123">
            <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="13" cy="6" r="3"/><path d="M20 21v-2a4 4 0 0 0-3-3.87"/><path d="M2 21v-2a4 4 0 0 1 4-4h4"/><polyline points="16 3 19 6 14 11"/></svg>
            Juan
          </button>
          <button @click="quickLogin('profesional2')" class="btn btn-ghost btn-sm" title="carlos@servipro.es / password123">
            <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M14.7 6.3a1 1 0 0 0 0 1.4l1.6 1.6a1 1 0 0 0 1.4 0l3.77-3.77a6 6 0 0 1-7.94 7.94l-6.91 6.91a2.12 2.12 0 0 1-3-3l6.91-6.91a6 6 0 0 1 7.94-7.94l-3.76 3.76z"/></svg>
            Carlos
          </button>
          <button @click="quickLogin('admin')" class="btn btn-ghost btn-sm" title="admin@servipro.es / Admin1234!">
            <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="11" width="18" height="11" rx="2" ry="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/></svg>
            Admin
          </button>
        </div>
        <p class="text-xs text-muted text-center mt-1" style="opacity:0.6">
          Flujo: Cliente solicita → Profesional acepta/finaliza → Cliente valóra
        </p>
      </div>

      <p class="auth-footer text-center text-muted mt-2">
        ¿Sin cuenta?
        <RouterLink to="/register">Regístrate gratis</RouterLink>
      </p>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { RouterLink, useRouter, useRoute } from 'vue-router'
import AccountRepository from '@/repositories/AccountRepository'
import { useStore } from '@/common/store'

const store = useStore()
const router = useRouter()
const route = useRoute()

const form = reactive({ email: '', password: '' })
const error = ref(null)
const loading = ref(false)

async function handleLogin() {
  error.value = null
  loading.value = true
  try {
    const res = await AccountRepository.login(form.email, form.password)
    store.login(res.data.usuario, res.data.token)
    const redirect = route.query.redirect || '/'
    router.push(redirect)
  } catch (e) {
    error.value = e.response?.data?.error || 'Credenciales incorrectas'
  } finally {
    loading.value = false
  }
}

function quickLogin(role) {
  if (role === 'cliente') {
    form.email = 'cliente@servipro.es'
    form.password = 'password123'
  } else if (role === 'profesional') {
    form.email = 'juan@servipro.es'
    form.password = 'password123'
  } else if (role === 'profesional2') {
    form.email = 'carlos@servipro.es'
    form.password = 'password123'
  } else if (role === 'admin') {
    form.email = 'admin@servipro.es'
    form.password = 'Admin1234!'
  }
  handleLogin()
}
</script>

<style scoped>
.auth-page {
  min-height: calc(100vh - 64px);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 2rem 1rem;
  background: radial-gradient(ellipse at 50% 0%, rgba(30,58,95,0.3), transparent 70%);
}

.auth-card {
  width: 100%;
  max-width: 440px;
}

.auth-header {
  text-align: center;
  margin-bottom: 2rem;
}

.auth-logo {
  font-size: 1.75rem;
  font-weight: 800;
  color: var(--text) !important;
  display: block;
  margin-bottom: 1rem;
}
.auth-logo span { color: var(--accent); }

.auth-header h1 { font-size: 1.5rem; margin-bottom: 0.5rem; }

.auth-footer { margin-top: 1.5rem; }

.quick-login {
  border-top: 1px solid var(--border);
  padding-top: 1.25rem;
}
.quick-login-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 0.5rem;
}
.quick-login-grid .btn {
  font-size: 0.8rem;
  padding: 0.5rem;
  border-color: var(--border);
}
.quick-login-grid .btn:hover {
  background: var(--bg-3);
  border-color: var(--primary-light);
}

.btn-spinner {
  width: 16px;
  height: 16px;
  border: 2px solid rgba(255,255,255,0.3);
  border-top-color: white;
  border-radius: 50%;
  animation: spin 0.7s linear infinite;
}
@keyframes spin { to { transform: rotate(360deg); } }
</style>
