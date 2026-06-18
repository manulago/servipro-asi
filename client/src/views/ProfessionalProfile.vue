<template>
  <div class="container" style="padding-top:2rem;padding-bottom:3rem">
    <div v-if="loading" class="spinner"></div>

    <div v-else-if="error" class="alert alert-error">{{ error }}</div>

    <div v-else-if="professional" class="profile-layout">
      <!-- Left: Profile Card -->
      <aside class="profile-sidebar">
        <div class="profile-card glass-card">
          <div class="profile-avatar-wrap">
            <img v-if="professional.avatarUrl" :src="professional.avatarUrl" :alt="professional.nombre" class="profile-avatar-img" />
            <div v-else class="profile-avatar-placeholder">{{ professional.nombre?.charAt(0) }}</div>
          </div>
          <h1 class="profile-name">{{ professional.nombre }}</h1>
          <span class="category-badge">{{ professional.categoriaNombre }}</span>

          <div class="rating-block">
            <div class="stars">
              <span v-for="n in 5" :key="n" class="star" :class="n <= Math.round(professional.valoracionMedia) ? 'star-filled' : 'star-empty'">★</span>
            </div>
            <span class="text-muted text-sm">{{ professional.valoracionMedia.toFixed(1) }} ({{ professional.totalResenas }} reseñas)</span>
          </div>

          <div class="profile-meta">
            <div v-if="professional.tarifaHora" class="meta-item">
              <span class="meta-label">Tarifa</span>
              <span class="meta-value price">{{ professional.tarifaHora }}€/hora</span>
            </div>
            <div v-if="professional.direccion" class="meta-item">
              <span class="meta-label">Zona</span>
              <span class="meta-value">{{ professional.direccion }}</span>
            </div>
            <div v-if="professional.telefono" class="meta-item">
              <span class="meta-label">Teléfono</span>
              <span class="meta-value">{{ professional.telefono }}</span>
              <a :href="'tel:' + professional.telefono" class="btn btn-sm btn-ghost mt-1" style="text-align: center;">Llamar</a>
            </div>
          </div>

          <button
            v-if="canRequest"
            class="btn btn-accent btn-full mt-3"
            id="btn-request-service"
            @click="showModal = true"
          >
            Solicitar Servicio
          </button>
          <RouterLink v-else-if="!store.isAuthenticated" :to="`/login?redirect=/professionals/${route.params.id}`" class="btn btn-ghost btn-full mt-3">
            Inicia sesión para contratar
          </RouterLink>
        </div>
      </aside>

      <!-- Right: Description + Map + Reviews -->
      <main class="profile-main">
        <section class="card" v-if="professional.descripcion">
          <h2>Sobre mí</h2>
          <p class="text-muted mt-1" style="line-height:1.7">{{ professional.descripcion }}</p>
        </section>

        <section v-if="professional.latitud && professional.longitud" class="mt-2">
          <h2 class="mb-1">Ubicación</h2>
          <MapViewer
            :professionals="[professional]"
            :center="{ lat: professional.latitud, lng: professional.longitud }"
          />
        </section>

        <!-- Reviews -->
        <section class="mt-3">
          <h2>Valoraciones ({{ reviews.length }})</h2>
          <div v-if="reviews.length === 0" class="empty-state mt-2">
            <p class="text-muted">Todavía no hay valoraciones para este profesional.</p>
          </div>
          <div v-else class="reviews-list mt-2">
            <div v-for="review in reviews" :key="review.id" class="review-item card">
              <div class="review-header">
                <div class="reviewer-avatar">{{ review.autorNombre?.charAt(0) }}</div>
                <div>
                  <p class="font-bold">{{ review.autorNombre }}</p>
                  <div class="stars">
                    <span v-for="n in 5" :key="n" class="star" :class="n <= review.puntuacion ? 'star-filled' : 'star-empty'">★</span>
                  </div>
                </div>
                <span class="text-xs text-muted" style="margin-left:auto">{{ formatDate(review.fechaCreacion) }}</span>
              </div>
              <p class="review-comment text-muted mt-1">{{ review.comentario }}</p>
              <div v-if="review.respuestaProfesional" class="review-reply mt-1">
                <strong class="text-xs text-accent">Respuesta del profesional:</strong>
                <p class="text-sm text-muted mt-1">{{ review.respuestaProfesional }}</p>
              </div>

              <!-- Reply form (professional) -->
              <div v-if="isOwnProfile && !review.respuestaProfesional" class="mt-1">
                <input v-model="replyText[review.id]" class="form-input" placeholder="Escribe tu respuesta..." style="font-size:0.85rem" />
                <button class="btn btn-ghost btn-sm mt-1" @click="submitReply(review.id)">Responder</button>
              </div>

              <!-- Admin: delete review -->
              <div v-if="store.isAdmin" class="mt-1">
                <button class="btn btn-danger btn-sm" @click="deleteReview(review.id)">Eliminar reseña</button>
              </div>
            </div>
          </div>
        </section>
      </main>
    </div>

    <!-- Service Request Modal -->
    <ServiceRequestModal
      :show="showModal"
      :professional="professional"
      @close="showModal = false"
      @created="showModal = false"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, reactive } from 'vue'
import { useRoute, RouterLink } from 'vue-router'
import ProfessionalRepository from '@/repositories/ProfessionalRepository'
import ReviewRepository from '@/repositories/ReviewRepository'
import { useStore } from '@/common/store'
import MapViewer from '@/components/search/MapViewer.vue'
import ServiceRequestModal from '@/components/services/ServiceRequestModal.vue'

const route = useRoute()
const store = useStore()

const professional = ref(null)
const reviews = ref([])
const loading = ref(true)
const error = ref(null)
const showModal = ref(false)
const replyText = reactive({})

// canRequest: authenticated user who is not viewing their own profile
// Professionals can hire other professionals (they are also users/clients)
const canRequest = computed(() => {
  if (!store.isAuthenticated || !professional.value) return false
  // Don't show button if viewing your own professional profile
  if (isOwnProfile.value) return false
  return true
})

const isOwnProfile = computed(() =>
  store.isProfessional && professional.value?.usuarioId === store.user?.id
)

onMounted(async () => {
  try {
    const res = await ProfessionalRepository.getById(route.params.id)
    professional.value = res.data
    const revRes = await ReviewRepository.getByProfessional(professional.value.id)
    reviews.value = revRes.data
  } catch {
    error.value = 'No se pudo cargar el perfil del profesional'
  } finally {
    loading.value = false
  }
})

async function submitReply(reviewId) {
  if (!replyText[reviewId]) return
  try {
    const res = await ReviewRepository.reply(reviewId, replyText[reviewId])
    const idx = reviews.value.findIndex(r => r.id === reviewId)
    if (idx !== -1) reviews.value[idx] = res.data
    replyText[reviewId] = ''
  } catch {}
}

async function deleteReview(reviewId) {
  if (!confirm('¿Eliminar esta reseña?')) return
  try {
    await ReviewRepository.delete(reviewId)
    reviews.value = reviews.value.filter(r => r.id !== reviewId)
  } catch {}
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleDateString('es-ES', { year: 'numeric', month: 'short', day: 'numeric' })
}
</script>

<style scoped>
.profile-layout {
  display: grid;
  grid-template-columns: 320px 1fr;
  gap: 2rem;
  align-items: start;
  padding-top: 1rem;
}

.profile-sidebar { position: sticky; top: 80px; }

.profile-card { text-align: center; }

.profile-avatar-img {
  width: 100px; height: 100px;
  border-radius: 50%;
  object-fit: cover;
  margin: 0 auto 1rem;
  display: block;
  border: 3px solid var(--border-strong);
}

.profile-avatar-placeholder {
  width: 100px; height: 100px;
  border-radius: 50%;
  background: var(--gradient-primary);
  display: flex; align-items: center; justify-content: center;
  font-size: 2.5rem; font-weight: 700; color: white;
  margin: 0 auto 1rem;
}

.profile-name { font-size: 1.5rem; margin-bottom: 0.5rem; }

.category-badge {
  display: inline-block;
  background: rgba(30,58,95,0.3);
  color: var(--primary-light);
  padding: 0.25rem 0.875rem;
  border-radius: var(--r-full);
  font-size: 0.875rem;
  font-weight: 500;
  margin-bottom: 1rem;
}

.rating-block { display: flex; flex-direction: column; align-items: center; gap: 0.25rem; margin-bottom: 1.5rem; }

.profile-meta { text-align: left; border-top: 1px solid var(--border); padding-top: 1rem; }
.meta-item { display: flex; flex-direction: column; gap: 0.15rem; margin-bottom: 0.875rem; }
.meta-label { font-size: 0.75rem; text-transform: uppercase; letter-spacing: 0.5px; color: var(--text-muted); font-weight: 500; }
.meta-value { font-size: 0.9rem; }
.meta-value.price { font-size: 1.25rem; font-weight: 700; color: var(--accent); }

.reviews-list { display: flex; flex-direction: column; gap: 1rem; }
.review-item {}
.review-header { display: flex; align-items: center; gap: 0.75rem; }
.reviewer-avatar {
  width: 36px; height: 36px;
  border-radius: 50%;
  background: var(--gradient-primary);
  display: flex; align-items: center; justify-content: center;
  font-weight: 700; font-size: 0.875rem; color: white;
  flex-shrink: 0;
}
.font-bold { font-weight: 600; }
.review-comment { font-size: 0.9rem; line-height: 1.6; }
.review-reply {
  background: rgba(230,126,34,0.06);
  border-left: 3px solid var(--accent);
  padding: 0.75rem 1rem;
  border-radius: 0 var(--r-md) var(--r-md) 0;
}
.mb-1 { margin-bottom: 0.75rem; }

.empty-state { text-align: center; padding: 2rem; border: 1px dashed var(--border); border-radius: var(--r-lg); }

@media (max-width: 900px) {
  .profile-layout { grid-template-columns: 1fr; }
  .profile-sidebar { position: static; }
}
</style>
