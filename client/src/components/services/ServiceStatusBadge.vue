<template>
  <span class="badge" :class="`badge-${estado.toLowerCase()}`">
    <span class="status-dot"></span>
    {{ label }}
  </span>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  estado: { type: String, required: true }
})

const LABELS = {
  PENDIENTE: 'Pendiente',
  EN_CURSO: 'En Curso',
  FINALIZADO: 'Finalizado',
  RECHAZADO: 'Rechazado',
  CANCELADO: 'Cancelado'
}

const label = computed(() => LABELS[props.estado] || props.estado)
</script>

<style scoped>
.badge { display: inline-flex; align-items: center; gap: 0.35rem; }
.status-dot {
  width: 6px; height: 6px;
  border-radius: 50%;
  background: currentColor;
}
</style>
