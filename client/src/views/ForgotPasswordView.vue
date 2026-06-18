<template>
  <div class="auth-page">
    <div class="auth-card glass-card">
      <div class="auth-header">
        <RouterLink to="/" class="auth-logo">Servi<span>Pro</span></RouterLink>
        <h1>Recuperar Contraseña</h1>
        <p class="text-muted">Introduce tu email y te enviaremos un enlace</p>
      </div>

      <div v-if="error" class="alert alert-error">{{ error }}</div>
      <div v-if="success" class="alert alert-success">{{ success }}</div>

      <form @submit.prevent="handleSubmit" novalidate v-if="!success">
        <div class="form-group">
          <label class="form-label" for="email">Email</label>
          <input
            id="email"
            v-model="email"
            type="email"
            class="form-input"
            placeholder="tu@email.com"
            required
            autocomplete="email"
          />
        </div>

        <button type="submit" class="btn btn-primary btn-full btn-lg" :disabled="loading">
          <span v-if="loading" class="btn-spinner"></span>
          {{ loading ? 'Enviando...' : 'Enviar enlace' }}
        </button>
      </form>

      <div class="text-center mt-3" v-if="!success">
        <RouterLink to="/login" class="text-sm text-muted hover-underline">Volver a iniciar sesión</RouterLink>
      </div>
      <div class="text-center mt-3" v-else>
        <RouterLink to="/login" class="btn btn-ghost">Volver a iniciar sesión</RouterLink>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import AccountRepository from '@/repositories/AccountRepository'

const email = ref('')
const loading = ref(false)
const error = ref(null)
const success = ref(null)

async function handleSubmit() {
  error.value = null
  success.value = null
  if (!email.value) {
    error.value = 'El email es obligatorio'
    return
  }

  loading.value = true
  try {
    const res = await AccountRepository.forgotPassword(email.value)
    success.value = res.data.message || 'Se ha enviado un correo con instrucciones.'
  } catch (e) {
    error.value = e.response?.data?.error || 'Error al solicitar el restablecimiento.'
  } finally {
    loading.value = false
  }
}
</script>
