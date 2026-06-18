<template>
  <div class="auth-page">
    <div class="auth-card glass-card">
      <div class="auth-header">
        <RouterLink to="/" class="auth-logo">Servi<span>Pro</span></RouterLink>
        <h1>Crear Cuenta</h1>
        <p class="text-muted">Únete a la plataforma de servicios profesionales</p>
      </div>

      <div v-if="error" class="alert alert-error">{{ error }}</div>
      <div v-if="success" class="alert alert-success">{{ success }}</div>

      <form @submit.prevent="handleRegister" novalidate>
        <div class="form-group">
          <label class="form-label" for="nombre">Nombre completo</label>
          <input
            id="nombre"
            v-model="form.nombre"
            type="text"
            class="form-input"
            placeholder="Juan García"
            required
            minlength="2"
          />
        </div>

        <div class="form-group">
          <label class="form-label" for="reg-email">Email</label>
          <input
            id="reg-email"
            v-model="form.email"
            type="email"
            class="form-input"
            placeholder="tu@email.com"
            required
            autocomplete="email"
          />
        </div>

        <div class="form-group">
          <label class="form-label">Tipo de cuenta</label>
          <div style="display:flex;gap:1rem;margin-top:0.5rem;">
            <label style="display:flex;align-items:center;gap:0.5rem;cursor:pointer;flex:1;padding:0.75rem;border:1px solid var(--border);border-radius:var(--r-md);" :style="form.tipo === 'CLIENTE' ? 'border-color:var(--accent);background:rgba(230,126,34,0.08)' : ''">
              <input type="radio" v-model="form.tipo" value="CLIENTE" style="accent-color:var(--accent);" />
              <span>Cliente</span>
            </label>
            <label style="display:flex;align-items:center;gap:0.5rem;cursor:pointer;flex:1;padding:0.75rem;border:1px solid var(--border);border-radius:var(--r-md);" :style="form.tipo === 'PROFESIONAL' ? 'border-color:var(--accent);background:rgba(230,126,34,0.08)' : ''">
              <input type="radio" v-model="form.tipo" value="PROFESIONAL" style="accent-color:var(--accent);" />
              <span>Profesional</span>
            </label>
          </div>
        </div>

        <div class="form-group">
          <label class="form-label" for="reg-password">Contraseña</label>
          <input
            id="reg-password"
            v-model="form.password"
            type="password"
            class="form-input"
            placeholder="Mínimo 6 caracteres"
            required
            minlength="6"
            autocomplete="new-password"
          />
        </div>

        <button type="submit" class="btn btn-accent btn-full btn-lg" :disabled="loading">
          <span v-if="loading" class="btn-spinner"></span>
          {{ loading ? 'Registrando...' : 'Crear Cuenta Gratis' }}
        </button>
      </form>

      <p class="auth-footer text-center text-muted mt-2">
        ¿Ya tienes cuenta?
        <RouterLink to="/login">Inicia sesión</RouterLink>
      </p>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import AccountRepository from '@/repositories/AccountRepository'
import { useStore } from '@/common/store'

const store = useStore()
const router = useRouter()

const form = reactive({ nombre: '', email: '', password: '', tipo: 'CLIENTE' })
const error = ref(null)
const success = ref(null)
const loading = ref(false)

async function handleRegister() {
  error.value = null
  if (form.nombre.trim().length < 2) return (error.value = 'El nombre debe tener al menos 2 caracteres')
  if (form.password.length < 6) return (error.value = 'La contraseña debe tener al menos 6 caracteres')

  loading.value = true
  try {
    const res = await AccountRepository.register(form.nombre, form.email, form.password, form.tipo)
    store.login(res.data.usuario, res.data.token)
    success.value = '¡Cuenta creada! Redirigiendo...'
    setTimeout(() => router.push('/'), 1000)
  } catch (e) {
    error.value = e.response?.data?.error || 'Error al crear la cuenta'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page {
  min-height: calc(100vh - 64px);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 2rem 1rem;
  background: radial-gradient(ellipse at 50% 0%, rgba(230,126,34,0.15), transparent 70%);
}

.auth-card { width: 100%; max-width: 440px; }
.auth-header { text-align: center; margin-bottom: 2rem; }
.auth-logo { font-size: 1.75rem; font-weight: 800; color: var(--text) !important; display: block; margin-bottom: 1rem; }
.auth-logo span { color: var(--accent); }
.auth-header h1 { font-size: 1.5rem; margin-bottom: 0.5rem; }
.auth-footer { margin-top: 1.5rem; }

.btn-spinner {
  width: 16px; height: 16px;
  border: 2px solid rgba(255,255,255,0.3);
  border-top-color: white;
  border-radius: 50%;
  animation: spin 0.7s linear infinite;
}
@keyframes spin { to { transform: rotate(360deg); } }
</style>
