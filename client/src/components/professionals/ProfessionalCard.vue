<template>
  <div class="professional-card card" @click="$emit('click', professional)">
    <div class="card-header">
      <div class="avatar-area">
        <img
          v-if="professional.avatarUrl"
          :src="professional.avatarUrl"
          :alt="professional.nombre"
          class="avatar-img"
        />
        <div v-else class="avatar-placeholder">
          {{ professional.nombre?.charAt(0)?.toUpperCase() }}
        </div>
      </div>
      <div class="card-info">
        <h3 class="card-name">{{ professional.nombre }}</h3>
        <span class="category-tag">{{ professional.categoriaNombre }}</span>
      </div>
      <div class="rating-area">
        <div class="stars">
          <span
            v-for="n in 5"
            :key="n"
            class="star"
            :class="n <= Math.round(professional.valoracionMedia) ? 'star-filled' : 'star-empty'"
          >★</span>
        </div>
        <span class="rating-count text-xs text-muted">({{ professional.totalResenas }})</span>
      </div>
    </div>

    <p v-if="professional.descripcion" class="card-description text-muted">
      {{ truncate(professional.descripcion, 100) }}
    </p>

    <div class="card-footer">
      <div class="card-location text-xs text-muted" v-if="professional.direccion">
        <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/>
          <circle cx="12" cy="10" r="3"/>
        </svg>
        {{ professional.direccion }}
      </div>
      <div class="card-price" v-if="professional.tarifaHora">
        <span class="price-amount">{{ professional.tarifaHora }}€</span>
        <span class="price-unit text-muted text-xs">/hora</span>
      </div>
    </div>

    <button class="btn btn-primary btn-full btn-sm mt-1" @click.stop="$emit('click', professional)">
      Ver perfil
    </button>
  </div>
</template>

<script setup>
defineProps({
  professional: { type: Object, required: true }
})
defineEmits(['click'])

function truncate(str, n) {
  return str && str.length > n ? str.substring(0, n) + '...' : str
}
</script>

<style scoped>
.professional-card {
  cursor: pointer;
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.card-header {
  display: flex;
  align-items: flex-start;
  gap: 0.875rem;
}

.avatar-img {
  width: 52px;
  height: 52px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
}

.avatar-placeholder {
  width: 52px;
  height: 52px;
  border-radius: 50%;
  background: var(--gradient-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 1.25rem;
  color: white;
  flex-shrink: 0;
}

.card-info { flex: 1; min-width: 0; }
.card-name { font-size: 1rem; font-weight: 600; margin-bottom: 0.25rem; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.category-tag {
  display: inline-block;
  background: rgba(30,58,95,0.3);
  color: var(--primary-light);
  padding: 0.15rem 0.6rem;
  border-radius: var(--r-full);
  font-size: 0.75rem;
  font-weight: 500;
}

.rating-area { text-align: right; flex-shrink: 0; }
.stars { font-size: 0.875rem; }

.card-description { font-size: 0.875rem; line-height: 1.5; }

.card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.5rem;
}

.card-location {
  display: flex;
  align-items: center;
  gap: 0.25rem;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  flex: 1;
}

.price-amount { font-size: 1.125rem; font-weight: 700; color: var(--accent); }
</style>
