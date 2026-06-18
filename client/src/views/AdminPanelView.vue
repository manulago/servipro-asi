<template>
  <div class="container" style="padding-top:2rem;padding-bottom:3rem">
    <div class="admin-header">
      <h1>Panel de Administración</h1>
      <p class="text-muted">Modera usuarios y gestiona la plataforma</p>
    </div>

    <!-- Stats -->
    <div class="stats-grid mt-3">
      <div class="stat-card card">
        <div class="stat-value">{{ users.length }}</div>
        <div class="stat-label text-muted">Usuarios totales</div>
      </div>
      <div class="stat-card card">
        <div class="stat-value">{{ users.filter(u => u.rol === 'PROFESIONAL').length }}</div>
        <div class="stat-label text-muted">Profesionales</div>
      </div>
      <div class="stat-card card">
        <div class="stat-value">{{ users.filter(u => !u.activo).length }}</div>
        <div class="stat-label text-muted">Cuentas suspendidas</div>
      </div>
    </div>

    <!-- Tabs -->
    <div class="tabs mt-3">
      <button class="tab" :class="{ active: activeTab === 'users' }" @click="activeTab = 'users'" id="admin-tab-users">
        Usuarios
      </button>
      <button class="tab" :class="{ active: activeTab === 'services' }" @click="loadServicesTab" id="admin-tab-services">
        Servicios
      </button>
      <button class="tab" :class="{ active: activeTab === 'reviews' }" @click="loadReviewsTab" id="admin-tab-reviews">
        Reseñas
      </button>
    </div>

    <!-- Users Table -->
    <div v-if="activeTab === 'users'">
      <div v-if="loading" class="spinner"></div>
      <div v-else class="card mt-1" style="overflow-x:auto">
        <table class="admin-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>Nombre</th>
              <th>Email</th>
              <th>Rol</th>
              <th>Estado</th>
              <th>Acciones</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="u in users" :key="u.id" :class="{ inactive: !u.activo }">
              <td class="text-muted text-sm">{{ u.id }}</td>
              <td><strong>{{ u.nombre }}</strong></td>
              <td class="text-muted text-sm">{{ u.email }}</td>
              <td>
                <span class="role-badge" :class="u.rol.toLowerCase()">{{ u.rol }}</span>
              </td>
              <td>
                <span :class="u.estadoCuenta === 'ACTIVO' ? 'text-success' : 'text-danger'">
                  {{ u.estadoCuenta }}
                </span>
              </td>
              <td>
                <div class="action-btns">
                  <button
                    v-if="u.estadoCuenta === 'ACTIVO' && u.rol !== 'ADMIN'"
                    class="btn btn-danger btn-sm"
                    @click="toggleActive(u, false)"
                  >Suspender</button>
                  <button
                    v-if="u.estadoCuenta !== 'ACTIVO'"
                    class="btn btn-success btn-sm"
                    @click="toggleActive(u, true)"
                  >Activar</button>
                  <RouterLink :to="`/professionals/${u.perfilProfesionalId}`" class="btn btn-ghost btn-sm" v-if="u.rol === 'PROFESIONAL' && u.perfilProfesionalId">
                    Ver perfil
                  </RouterLink>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Services Table -->
    <div v-if="activeTab === 'services'">
      <div v-if="loadingServices" class="spinner"></div>
      <div v-else class="card mt-1" style="overflow-x:auto">
        <table class="admin-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>Cliente</th>
              <th>Profesional</th>
              <th>Descripción</th>
              <th>Estado</th>
              <th>Fecha</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="s in services" :key="s.id">
              <td class="text-muted text-sm">{{ s.id }}</td>
              <td>{{ s.clienteNombre }}</td>
              <td>{{ s.profesionalNombre }}</td>
              <td class="text-muted text-sm" style="max-width:200px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;">{{ s.descripcion }}</td>
              <td><span :class="'estado-' + s.estado.toLowerCase()">{{ s.estado }}</span></td>
              <td class="text-muted text-sm">{{ formatDate(s.fechaPropuesta) }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
    <!-- Reviews Table -->
    <div v-if="activeTab === 'reviews'">
      <div v-if="loadingReviews" class="spinner"></div>
      <div v-else class="card mt-1" style="overflow-x:auto">
        <table class="admin-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>Autor</th>
              <th>Profesional</th>
              <th>Puntos</th>
              <th>Comentario</th>
              <th>Estado</th>
              <th>Acciones</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="r in reviews" :key="r.id">
              <td class="text-muted text-sm">{{ r.id }}</td>
              <td>{{ r.autorNombre }}</td>
              <td>Perfil #{{ r.perfilId }}</td>
              <td>{{ r.puntuacion }}/5</td>
              <td class="text-muted text-sm" style="max-width:200px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;">{{ r.comentario }}</td>
              <td><span :class="r.estadoModeracion === 'APROBADA' ? 'text-success' : 'text-danger'">{{ r.estadoModeracion || 'APROBADA' }}</span></td>
              <td>
                <button class="btn btn-danger btn-sm" @click="deleteReview(r.id)">Eliminar</button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { RouterLink } from 'vue-router'
import AccountRepository from '@/repositories/AccountRepository'
import ServiceRepository from '@/repositories/ServiceRepository'
import ReviewRepository from '@/repositories/ReviewRepository'

const users = ref([])
const services = ref([])
const reviews = ref([])
const loading = ref(true)
const loadingServices = ref(false)
const loadingReviews = ref(false)
const activeTab = ref('users')

onMounted(async () => {
  try {
    const res = await AccountRepository.getAllUsers()
    users.value = res.data
  } catch {}
  loading.value = false
})

async function loadServicesTab() {
  activeTab.value = 'services'
  if (services.value.length) return
  loadingServices.value = true
  try {
    const res = await ServiceRepository.getAllServices()
    services.value = res.data
  } catch {}
  loadingServices.value = false
}

async function loadReviewsTab() {
  activeTab.value = 'reviews'
  if (reviews.value.length) return
  loadingReviews.value = true
  try {
    const res = await ReviewRepository.getAll()
    reviews.value = res.data
  } catch {}
  loadingReviews.value = false
}

async function deleteReview(id) {
  if (!confirm('¿Eliminar esta reseña permanentemente?')) return
  try {
    await ReviewRepository.delete(id)
    reviews.value = reviews.value.filter(r => r.id !== id)
  } catch (e) {
    alert('Error al eliminar la reseña')
  }
}

async function toggleActive(user, activo) {
  const action = activo ? 'activar' : 'suspender'
  if (!confirm(`¿${action.charAt(0).toUpperCase() + action.slice(1)} la cuenta de ${user.nombre}?`)) return
  try {
    await AccountRepository.toggleActive(user.id, activo)
    user.estadoCuenta = activo ? 'ACTIVO' : 'SUSPENDIDO'
  } catch {}
}

function formatDate(d) { return d ? new Date(d).toLocaleDateString('es-ES') : '' }
</script>

<style scoped>
.admin-header { }
.stats-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(160px, 1fr)); gap: 1rem; }
.stat-card { text-align: center; padding: 1.5rem; }
.stat-value { font-size: 2.5rem; font-weight: 800; color: var(--accent); }
.stat-label { font-size: 0.875rem; }

.admin-table { width: 100%; border-collapse: collapse; font-size: 0.9rem; }
.admin-table th {
  text-align: left;
  padding: 0.75rem 1rem;
  font-size: 0.75rem;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  color: var(--text-muted);
  border-bottom: 1px solid var(--border);
}
.admin-table td { padding: 0.875rem 1rem; border-bottom: 1px solid var(--border); }
.admin-table tr.inactive td { opacity: 0.5; }
.admin-table tr:last-child td { border-bottom: none; }

.role-badge {
  display: inline-block;
  padding: 0.2rem 0.6rem;
  border-radius: var(--r-full);
  font-size: 0.75rem;
  font-weight: 600;
  text-transform: uppercase;
}
.role-badge.admin { background: rgba(230,126,34,0.15); color: var(--accent); }
.role-badge.profesional { background: rgba(30,58,95,0.3); color: var(--primary-light); }
.role-badge.cliente { background: rgba(139,148,158,0.15); color: var(--text-muted); }

.action-btns { display: flex; gap: 0.5rem; flex-wrap: wrap; }
</style>
