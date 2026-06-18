<template>
  <div class="container" style="padding-top:2rem;padding-bottom:3rem;max-width:800px">
    <h1>Mi Perfil</h1>
    <p class="text-muted">Gestiona tu información personal y perfil profesional</p>

    <div v-if="success" class="alert alert-success mt-2">{{ success }}</div>
    <div v-if="error" class="alert alert-error mt-2">{{ error }}</div>

    <!-- Personal Info -->
    <section class="card mt-3">
      <h2>Información Personal</h2>
      <form @submit.prevent="updateProfile" class="mt-2">
        <div class="form-group">
          <label class="form-label" for="p-nombre">Nombre</label>
          <input id="p-nombre" v-model="form.nombre" type="text" class="form-input" />
        </div>
        <div class="form-group">
          <label class="form-label" for="p-tel">Teléfono</label>
          <input id="p-tel" v-model="form.telefono" type="tel" class="form-input" placeholder="+34 600 000 000" />
        </div>
        <div class="form-group">
          <label class="form-label" for="p-avatar">Foto de perfil (URL)</label>
          <div style="display:flex;align-items:center;gap:1rem;margin-top:0.5rem;">
            <img v-if="form.avatarUrl" :src="form.avatarUrl" style="width:60px;height:60px;border-radius:50%;object-fit:cover;" />
            <div v-else style="width:60px;height:60px;border-radius:50%;background:var(--bg-3);display:flex;align-items:center;justify-content:center;font-size:0.8rem;text-align:center;padding:0.5rem;">Sin foto</div>
            <div style="display:flex;flex-direction:column;gap:0.5rem;flex:1;">
              <input id="p-avatar" v-model="form.avatarUrl" type="url" class="form-input" placeholder="https://ejemplo.com/mifoto.jpg" />
            </div>
          </div>
        </div>
        <button type="submit" class="btn btn-primary" :disabled="loadingProfile">
          {{ loadingProfile ? 'Guardando...' : 'Guardar Cambios' }}
        </button>
      </form>
    </section>

    <!-- Professional Profile -->
    <section class="card mt-3">
      <h2>Perfil Profesional</h2>
      <p class="text-muted text-sm mt-1">
        Activa tu perfil profesional para ofrecer servicios en la plataforma
      </p>
      <div class="mt-2">
        <ProfessionalForm @saved="onProfileSaved" />
      </div>
    </section>

    <!-- Change Password -->
    <section class="card mt-3">
      <h2>Cambiar Contraseña</h2>
      <form @submit.prevent="changePassword" class="mt-2">
        <div class="form-group">
          <label class="form-label" for="p-old-pw">Contraseña actual</label>
          <input id="p-old-pw" v-model="pwForm.oldPassword" type="password" class="form-input" />
        </div>
        <div class="form-group">
          <label class="form-label" for="p-new-pw">Nueva contraseña</label>
          <input id="p-new-pw" v-model="pwForm.newPassword" type="password" class="form-input" minlength="6" />
        </div>
        <button type="submit" class="btn btn-ghost" :disabled="loadingPw">
          {{ loadingPw ? 'Cambiando...' : 'Cambiar Contraseña' }}
        </button>
      </form>
    </section>

    <!-- Danger Zone -->
    <section class="card danger-zone mt-3">
      <h2 class="text-danger">Zona Peligrosa</h2>
      <p class="text-muted text-sm mt-1">Estas acciones son irreversibles</p>
      <button class="btn btn-danger mt-2" @click="deleteAccount">Eliminar mi cuenta</button>
    </section>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import AccountRepository from '@/repositories/AccountRepository'
import { useStore } from '@/common/store'
import { useRouter } from 'vue-router'
import ProfessionalForm from '@/components/professionals/ProfessionalForm.vue'

const store = useStore()
const router = useRouter()

const form = reactive({ nombre: '', telefono: '', avatarUrl: '' })
const pwForm = reactive({ oldPassword: '', newPassword: '' })
const success = ref(null)
const error = ref(null)
const loadingProfile = ref(false)
const loadingPw = ref(false)

onMounted(async () => {
  try {
    const res = await AccountRepository.getMe()
    const u = res.data
    form.nombre = u.nombre || ''
    form.telefono = u.telefono || ''
    form.avatarUrl = u.avatarUrl || ''
  } catch {}
})



async function updateProfile() {
  success.value = null; error.value = null
  loadingProfile.value = true
  try {
    const res = await AccountRepository.updateMe({ nombre: form.nombre, telefono: form.telefono, avatarUrl: form.avatarUrl })
    store.updateUser(res.data)
    form.avatarUrl = res.data.avatarUrl || form.avatarUrl
    success.value = 'Perfil actualizado correctamente'
  } catch (e) {
    error.value = e.response?.data?.error || 'Error al actualizar el perfil'
  } finally {
    loadingProfile.value = false
  }
}

async function changePassword() {
  success.value = null; error.value = null
  if (pwForm.newPassword.length < 6) return (error.value = 'La nueva contraseña debe tener al menos 6 caracteres')
  loadingPw.value = true
  try {
    await AccountRepository.changePassword(pwForm.oldPassword, pwForm.newPassword)
    success.value = 'Contraseña cambiada correctamente'
    pwForm.oldPassword = ''; pwForm.newPassword = ''
  } catch (e) {
    error.value = e.response?.data?.error || 'Error al cambiar la contraseña'
  } finally {
    loadingPw.value = false
  }
}

async function deleteAccount() {
  if (!confirm('¿Estás seguro? Esta acción eliminará tu cuenta y anonimizará tus datos.')) return
  try {
    await AccountRepository.deleteAccount()
    store.logout()
    router.push('/')
  } catch {}
}

function onProfileSaved(profile) {
  store.updateUser({ rol: 'PROFESIONAL' })
  success.value = 'Perfil profesional guardado'
}
</script>

<style scoped>
.danger-zone { border-color: rgba(231,76,60,0.3); }
.danger-zone h2 { color: var(--danger); }
</style>
