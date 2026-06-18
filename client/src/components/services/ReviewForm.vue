<template>
  <div class="review-form card mt-3">
    <h3>Valorar este servicio</h3>

    <div v-if="error" class="alert alert-error mt-2">{{ error }}</div>
    <div v-if="success" class="alert alert-success mt-2">{{ success }}</div>

    <form @submit.prevent="handleSubmit" class="mt-2">
      <div class="form-group">
        <label class="form-label">Puntuación</label>
        <div class="star-picker">
          <button
            v-for="n in 5"
            :key="n"
            type="button"
            class="star-btn"
            :class="{ filled: n <= form.puntuacion }"
            @click="form.puntuacion = n"
          >★</button>
        </div>
      </div>

      <div class="form-group">
        <label class="form-label" for="review-comment">Comentario</label>
        <textarea
          id="review-comment"
          v-model="form.comentario"
          class="form-textarea"
          placeholder="¿Cómo fue la experiencia con este profesional?"
          rows="3"
        ></textarea>
      </div>

      <button type="submit" class="btn btn-accent" :disabled="loading || form.puntuacion === 0">
        {{ loading ? 'Enviando...' : 'Publicar Reseña' }}
      </button>
    </form>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import ReviewRepository from '@/repositories/ReviewRepository'

const props = defineProps({ servicioId: { type: Number, required: true } })
const emit = defineEmits(['created'])

const form = reactive({ puntuacion: 0, comentario: '' })
const error = ref(null)
const success = ref(null)
const loading = ref(false)

async function handleSubmit() {
  error.value = null
  if (form.puntuacion === 0) return (error.value = 'Selecciona una puntuación')
  loading.value = true
  try {
    const res = await ReviewRepository.create(props.servicioId, form.puntuacion, form.comentario)
    success.value = '¡Reseña publicada!'
    emit('created', res.data)
  } catch (e) {
    error.value = e.response?.data?.error || 'Error al publicar la reseña'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.star-picker { display: flex; gap: 0.25rem; margin-top: 0.25rem; }
.star-btn {
  background: none;
  border: none;
  font-size: 2rem;
  color: var(--text-faint);
  cursor: pointer;
  transition: color var(--t-fast), transform var(--t-fast);
  padding: 0;
}
.star-btn:hover, .star-btn.filled { color: #f39c12; }
.star-btn:hover { transform: scale(1.15); }
</style>
