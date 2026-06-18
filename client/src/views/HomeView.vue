<template>
  <div>
    <!-- Hero Section -->
    <section class="hero">
      <div class="container" style="position:relative;z-index:1">
        <div class="hero-badge">Plataforma de Servicios Profesionales</div>
        <h1 class="hero-title">
          Encuentra el profesional<br>
          <span class="text-accent">perfecto para ti</span>
        </h1>
        <p class="hero-subtitle text-muted">
          Fontaneros, electricistas, informáticos y más — verificados y con valoraciones reales
        </p>
      </div>
    </section>

    <!-- Search & Filter -->
    <section class="search-section">
      <div class="container">
        <div class="search-bar glass-card">
          <div class="search-filters">
            <select v-model="filters.categoria" class="form-select" @change="search" id="filter-category">
              <option value="">Todas las categorías</option>
              <option v-for="cat in categories" :key="cat.id" :value="cat.id">
                {{ cat.nombre }}
              </option>
            </select>
            <input
              v-model.number="filters.precioMin"
              type="number"
              class="form-input price-filter"
              placeholder="Min €/h"
              min="0"
              @change="search"
              id="filter-price-min"
            />
            <input
              v-model.number="filters.precioMax"
              type="number"
              class="form-input price-filter"
              placeholder="Max €/h"
              min="0"
              @change="search"
              id="filter-price-max"
            />
            <button class="btn btn-primary" @click="search" id="btn-search">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/>
              </svg>
              Buscar
            </button>
            <button class="btn btn-ghost" @click="toggleAI" id="btn-ai">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" style="margin-right:4px">
                <circle cx="12" cy="12" r="10"/><path d="M9.09 9a3 3 0 0 1 5.83 1c0 2-3 3-3 3"/><line x1="12" y1="17" x2="12.01" y2="17"/>
              </svg>
              Buscar con IA
            </button>
          </div>
        </div>
      </div>
    </section>

    <!-- AI Chat (collapsible) -->
    <Transition name="slide-up">
      <section v-if="showAI" class="container mt-2">
        <AIChatAssistant @results="handleAIResults" />
      </section>
    </Transition>

    <!-- Main Content: Map + Grid -->
    <section class="main-content container">
      <div class="content-layout">
        <!-- Left: Map -->
        <div class="map-column">
          <div class="section-label text-muted text-sm">Mapa de profesionales</div>
          <MapViewer :professionals="professionals" @markerClick="goToProfile" />
        </div>

        <!-- Right: Professionals Grid -->
        <div class="list-column">
          <div class="list-header">
            <span class="section-label text-muted text-sm">
              {{ professionals.length }} resultado{{ professionals.length !== 1 ? 's' : '' }}
            </span>
          </div>

          <div v-if="loading" class="spinner"></div>

          <div v-else-if="professionals.length === 0" class="empty-state">
            <p class="text-muted">No hay profesionales disponibles con esos filtros.</p>
          </div>

          <div v-else class="professionals-grid">
            <ProfessionalCard
              v-for="p in professionals"
              :key="p.id"
              :professional="p"
              @click="goToProfile(p)"
            />
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { useRouter } from 'vue-router'
import ProfessionalRepository from '@/repositories/ProfessionalRepository'
import CategoryRepository from '@/repositories/CategoryRepository'
import ProfessionalCard from '@/components/professionals/ProfessionalCard.vue'
import MapViewer from '@/components/search/MapViewer.vue'
import AIChatAssistant from '@/components/search/AIChatAssistant.vue'
import { useStore } from '@/common/store'

const store = useStore()
const router = useRouter()

const professionals = ref([])
const categories = ref([])
const filters = reactive({ categoria: '', precioMin: null, precioMax: null })
const loading = ref(false)
const showAI = ref(false)

onMounted(async () => {
  try {
    const res = await CategoryRepository.getAll()
    categories.value = res.data
  } catch {}
  await search()
})

async function search() {
  loading.value = true
  try {
    const params = {}
    if (filters.categoria) params.categoria = filters.categoria
    if (filters.precioMin != null && filters.precioMin > 0) params.precioMin = filters.precioMin
    if (filters.precioMax != null && filters.precioMax > 0) params.precioMax = filters.precioMax
    const res = await ProfessionalRepository.getAll(params)
    professionals.value = res.data
  } catch {
    professionals.value = []
  } finally {
    loading.value = false
  }
}

function toggleAI() {
  if (!store.isAuthenticated) {
    router.push('/login?redirect=/')
    return
  }
  showAI.value = !showAI.value
}

function handleAIResults(results) {
  professionals.value = results
}

function goToProfile(professional) {
  router.push(`/professionals/${professional.id}`)
}
</script>

<style scoped>
.hero {
  padding: 5rem 0 3rem;
  text-align: center;
  background: var(--gradient-hero);
  position: relative;
  overflow: hidden;
}
.hero::before {
  content: '';
  position: absolute;
  inset: 0;
  background: radial-gradient(ellipse at 50% -20%, rgba(30,58,95,0.4), transparent 70%);
}

.hero-badge {
  display: inline-block;
  background: rgba(230,126,34,0.15);
  color: var(--accent);
  border: 1px solid rgba(230,126,34,0.3);
  padding: 0.375rem 1rem;
  border-radius: var(--r-full);
  font-size: 0.875rem;
  font-weight: 500;
  margin-bottom: 1.5rem;
}

.hero-title {
  font-size: clamp(2.5rem, 6vw, 4rem);
  font-weight: 900;
  margin-bottom: 1rem;
  line-height: 1.1;
}

.hero-subtitle {
  font-size: 1.125rem;
  max-width: 600px;
  margin: 0 auto;
}

.search-section { padding: 2rem 0; }
.search-bar { padding: 1.25rem 1.5rem; }
.search-filters {
  display: flex;
  gap: 0.75rem;
  align-items: center;
  flex-wrap: wrap;
}
.search-filters .form-select { flex: 1; min-width: 200px; }
.search-filters .price-filter { width: 100px; flex: 0 0 100px; }

.main-content { padding: 1.5rem 0 3rem; }
.content-layout {
  display: grid;
  grid-template-columns: 1fr 1.5fr;
  gap: 1.5rem;
  align-items: start;
}

.map-column { position: sticky; top: 80px; }
.section-label { display: block; margin-bottom: 0.75rem; font-weight: 500; }

.list-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 1rem; }

.empty-state {
  text-align: center;
  padding: 3rem 1rem;
  border: 1px dashed var(--border);
  border-radius: var(--r-lg);
}

@media (max-width: 900px) {
  .content-layout { grid-template-columns: 1fr; }
  .map-column { position: static; }
}
</style>
