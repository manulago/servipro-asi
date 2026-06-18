<template>
  <Transition name="fade">
    <div v-if="show" class="modal-overlay" @click.self="$emit('close')">
      <div class="modal" role="dialog" aria-modal="true" aria-labelledby="modal-title">
        <div class="modal-header">
          <h2 id="modal-title">Solicitar Servicio</h2>
          <button class="btn btn-ghost btn-icon" @click="$emit('close')" aria-label="Cerrar">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/>
            </svg>
          </button>
        </div>

        <div class="professional-summary card mt-2">
          <div class="flex items-center gap-2">
            <div class="avatar-sm">{{ professional?.nombre?.charAt(0) }}</div>
            <div>
              <p class="font-semibold">{{ professional?.nombre }}</p>
              <p class="text-muted text-sm">{{ professional?.categoriaNombre }} · {{ professional?.tarifaHora }}€/h</p>
            </div>
          </div>
        </div>

        <div v-if="error" class="alert alert-error mt-2">{{ error }}</div>
        <div v-if="success" class="alert alert-success mt-2">{{ success }}</div>

        <form @submit.prevent="handleSubmit" class="mt-2" novalidate>
          <div class="form-group">
            <label class="form-label" for="sr-desc">Descripción del trabajo</label>
            <textarea
              id="sr-desc"
              v-model="form.descripcion"
              class="form-textarea"
              placeholder="Describe detalladamente el trabajo que necesitas..."
              rows="4"
              required
            ></textarea>
          </div>

          <div class="form-group">
            <label class="form-label" for="sr-fecha">Fecha y hora propuesta</label>
            <input
              id="sr-fecha"
              v-model="form.fechaPropuesta"
              type="datetime-local"
              class="form-input"
              :min="minDate"
              required
            />
          </div>

          <div class="modal-actions">
            <button type="button" class="btn btn-ghost" @click="$emit('close')">Cancelar</button>
            <button type="submit" class="btn btn-accent" :disabled="loading">
              {{ loading ? 'Enviando...' : 'Enviar Solicitud' }}
            </button>
          </div>
        </form>
      </div>
    </div>
  </Transition>
</template>

<script setup>
import { reactive, ref, computed } from 'vue'
import ServiceRepository from '@/repositories/ServiceRepository'

const props = defineProps({
  show: Boolean,
  professional: Object
})
const emit = defineEmits(['close', 'created'])

const form = reactive({ descripcion: '', fechaPropuesta: '' })
const error = ref(null)
const success = ref(null)
const loading = ref(false)

const minDate = computed(() => {
  const d = new Date()
  d.setMinutes(d.getMinutes() - d.getTimezoneOffset())
  return d.toISOString().slice(0, 16)
})

async function handleSubmit() {
  error.value = null
  if (!form.descripcion.trim()) return (error.value = 'La descripción es obligatoria')
  if (!form.fechaPropuesta) return (error.value = 'La fecha es obligatoria')

  const propDate = new Date(form.fechaPropuesta)
  if (isNaN(propDate.getTime()) || propDate <= new Date()) {
     return (error.value = 'La fecha debe ser válida y estar en el futuro')
  }

  loading.value = true
  try {
    const res = await ServiceRepository.create(
      props.professional.id,
      form.descripcion,
      form.fechaPropuesta + ':00'
    )
    success.value = '¡Solicitud enviada correctamente!'
    emit('created', res.data)
    setTimeout(() => emit('close'), 1500)
  } catch (e) {
    error.value = e.response?.data?.error || 'Error al enviar la solicitud'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.modal-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 0.5rem;
}
.modal-header h2 { font-size: 1.25rem; }

.avatar-sm {
  width: 40px; height: 40px;
  border-radius: 50%;
  background: var(--gradient-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 1rem;
  color: white;
  flex-shrink: 0;
}

.font-semibold { font-weight: 600; }

.modal-actions {
  display: flex;
  gap: 0.75rem;
  justify-content: flex-end;
  margin-top: 1rem;
}
</style>
