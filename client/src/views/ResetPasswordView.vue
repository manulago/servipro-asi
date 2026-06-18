<template>
  <div class="auth-page">
    <div class="auth-card glass-card">
      <div class="auth-header">
        <RouterLink to="/" class="auth-logo">Servi<span>Pro</span></RouterLink>
        <h1>Restablecer Contraseña</h1>
        <p class="text-muted">Introduce tu nueva contraseña</p>
      </div>

      <div v-if="error" class="alert alert-error">{{ error }}</div>
      <div v-if="success" class="alert alert-success">{{ success }}</div>

      <form @submit.prevent="handleSubmit" novalidate v-if="!success">
        <div class="form-group">
          <label class="form-label" for="password">Nueva contraseña</label>
          <input
            id="password"
            v-model="password"
            type="password"
            class="form-input"
            placeholder="••••••••"
            required
            autocomplete="new-password"
          />
        </div>

        <button type="submit" class="btn btn-primary btn-full btn-lg" :disabled="loading">
          <span v-if="loading" class="btn-spinner"></span>
          {{ loading ? 'Guardando...' : 'Cambiar Contraseña' }}
        </button>
      </form>

      <div class="text-center mt-3" v-if="success">
        <RouterLink to="/login" class="btn btn-primary">Ir a iniciar sesión</RouterLink>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import AccountRepository from '@/repositories/AccountRepository'

const route = useRoute()
const token = ref('')
const password = ref('')
const loading = ref(false)
const error = ref(null)
const success = ref(null)

onMounted(() => {
  if (route.query.token) {
    token.value = route.query.token
  } else {
    error.value = 'El enlace no es válido o falta el token.'
  }
})

async function handleSubmit() {
  error.value = null
  success.value = null
  if (!password.value || password.value.length < 6) {
    error.value = 'La contraseña debe tener al menos 6 caracteres'
    return
  }
  if (!token.value) {
    error.value = 'Token inválido'
    return
  }

  loading.value = true
  try {
    const res = await AccountRepository.resetPassword(token.value, password.value)
    success.value = res.data.message || 'Contraseña cambiada correctamente.'
  } catch (e) {
    error.value = e.response?.data?.error || 'Error al restablecer la contraseña. Puede que el enlace haya expirado.'
  } finally {
    loading.value = false
  }
}
</script>
