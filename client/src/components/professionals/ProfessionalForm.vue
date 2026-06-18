<template>
  <div class="form-container">
    <div class="form-header">
      <h2>Configurar Perfil Profesional</h2>
      <p class="text-muted">Define tu oficio, tarifas y zona de actuación</p>
    </div>

    <div v-if="error" class="alert alert-error">{{ error }}</div>
    <div v-if="success" class="alert alert-success">{{ success }}</div>

    <form @submit.prevent="handleSubmit" novalidate>
      <div class="form-group">
        <label class="form-label" for="prof-cat">Categoría / Oficio</label>
        <select id="prof-cat" v-model="form.categoriaId" class="form-select" required>
          <option value="" disabled>Selecciona tu especialidad</option>
          <option v-for="cat in categories" :key="cat.id" :value="cat.id">
            {{ cat.nombre }}
          </option>
        </select>
      </div>

      <div class="form-group">
        <label class="form-label" for="prof-desc">Descripción profesional</label>
        <textarea
          id="prof-desc"
          v-model="form.descripcion"
          class="form-textarea"
          placeholder="Describe tu experiencia, especialidades y lo que te diferencia..."
          rows="4"
        ></textarea>
      </div>

      <div class="form-group">
        <label class="form-label" for="prof-tarifa">Tarifa por hora (€)</label>
        <input
          id="prof-tarifa"
          v-model="form.tarifaHora"
          type="number"
          class="form-input"
          placeholder="Ej: 35"
          min="1"
          step="0.5"
        />
      </div>

      <div class="form-group">
        <label class="form-label" for="prof-addr">Dirección (zona de trabajo)</label>
        <input
          id="prof-addr"
          ref="addrInput"
          v-model="form.direccion"
          type="text"
          class="form-input"
          placeholder="Introduce tu dirección..."
        />
        <p class="text-xs text-muted mt-1">Se usará para mostrar tu ubicación en el mapa</p>
      </div>

      <button type="submit" class="btn btn-accent btn-full btn-lg" :disabled="loading">
        {{ loading ? 'Guardando...' : 'Guardar Perfil Profesional' }}
      </button>
    </form>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import CategoryRepository from '@/repositories/CategoryRepository'
import ProfessionalRepository from '@/repositories/ProfessionalRepository'

const emit = defineEmits(['saved'])

const form = reactive({
  categoriaId: '',
  descripcion: '',
  tarifaHora: '',
  direccion: '',
  latitud: null,
  longitud: null
})

const categories = ref([])
const error = ref(null)
const success = ref(null)
const loading = ref(false)
const addrInput = ref(null)

onMounted(async () => {
  try {
    const res = await CategoryRepository.getAll()
    categories.value = res.data
  } catch {}

  // Initialize Google Places Autocomplete for address
  if (window.google?.maps?.places && addrInput.value) {
    const autocomplete = new window.google.maps.places.Autocomplete(addrInput.value, {
      types: ['geocode']
    })
    autocomplete.addListener('place_changed', () => {
      const place = autocomplete.getPlace()
      if (place.geometry) {
        form.latitud = place.geometry.location.lat()
        form.longitud = place.geometry.location.lng()
        form.direccion = place.formatted_address
      }
    })
  }

  // Load existing profile if any
  try {
    const profileRes = await ProfessionalRepository.getMyProfile()
    const p = profileRes.data
    form.categoriaId = p.categoriaId || ''
    form.descripcion = p.descripcion || ''
    form.tarifaHora = p.tarifaHora || ''
    form.direccion = p.direccion || ''
    form.latitud = p.latitud
    form.longitud = p.longitud
  } catch {}
})

async function handleSubmit() {
  error.value = null
  if (!form.categoriaId) return (error.value = 'Selecciona una categoría')
  loading.value = true
  try {
    const res = await ProfessionalRepository.setupProfile({
      categoriaId: form.categoriaId,
      descripcion: form.descripcion,
      tarifaHora: form.tarifaHora ? parseFloat(form.tarifaHora) : null,
      direccion: form.direccion,
      latitud: form.latitud,
      longitud: form.longitud
    })
    success.value = 'Perfil profesional guardado correctamente'
    emit('saved', res.data)
  } catch (e) {
    error.value = e.response?.data?.error || 'Error al guardar el perfil'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.form-container { max-width: 600px; margin: 0 auto; }
.form-header { margin-bottom: 1.5rem; }
.form-header h2 { margin-bottom: 0.25rem; }
</style>
