<template>
  <div class="notification-dropdown" v-if="store.isAuthenticated" ref="dropdownRef">
    <button class="btn btn-ghost btn-icon" @click="toggleDropdown" title="Notificaciones">
      <!-- Bell SVG -->
      <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
        <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"></path>
        <path d="M13.73 21a2 2 0 0 1-3.46 0"></path>
      </svg>
      <span v-if="unreadCount > 0" class="badge">{{ unreadCount }}</span>
    </button>
    <div v-if="isOpen" class="dropdown-menu">
      <div class="dropdown-header">
        <h4>Notificaciones</h4>
        <button v-if="unreadCount > 0" class="btn btn-link btn-sm" @click="markAllAsRead">Marcar todas como leídas</button>
      </div>
      <div class="dropdown-body">
        <div v-if="notifications.length === 0" class="empty-state">
          No tienes notificaciones
        </div>
        <div v-for="notif in notifications" :key="notif.id" 
             class="notification-item" :class="{ 'unread': !notif.leida }"
             @click="handleNotificationClick(notif)">
          <p>{{ notif.mensaje }}</p>
          <small>{{ new Date(notif.fechaCreacion).toLocaleString() }}</small>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useStore } from '@/common/store'
import NotificationRepository from '@/repositories/NotificationRepository'

const store = useStore()
const router = useRouter()
const isOpen = ref(false)
const notifications = ref([])
const unreadCount = ref(0)
const dropdownRef = ref(null)
let pollInterval = null

async function loadNotifications() {
  if (!store.isAuthenticated) return
  try {
    const res = await NotificationRepository.getAll()
    notifications.value = res.data
    unreadCount.value = notifications.value.filter(n => !n.leida).length
  } catch (e) {
    console.error("Error loading notifications")
  }
}

function toggleDropdown() {
  isOpen.value = !isOpen.value
  if (isOpen.value) {
    loadNotifications()
  }
}

async function markAllAsRead() {
  try {
    await NotificationRepository.markAllAsRead()
    notifications.value.forEach(n => n.leida = true)
    unreadCount.value = 0
  } catch (e) {}
}

async function handleNotificationClick(notif) {
  if (!notif.leida) {
    try {
      await NotificationRepository.markAsRead(notif.id)
      notif.leida = true
      unreadCount.value--
    } catch (e) {}
  }
  isOpen.value = false
  if (notif.enlace) {
    router.push(notif.enlace)
  }
}

function closeOnOutsideClick(event) {
  if (dropdownRef.value && !dropdownRef.value.contains(event.target)) {
    isOpen.value = false
  }
}

onMounted(() => {
  loadNotifications()
  pollInterval = setInterval(loadNotifications, 15000) // Poll every 15s
  document.addEventListener('click', closeOnOutsideClick)
})

onUnmounted(() => {
  if (pollInterval) clearInterval(pollInterval)
  document.removeEventListener('click', closeOnOutsideClick)
})
</script>

<style scoped>
.notification-dropdown {
  position: relative;
  display: inline-flex;
  align-items: center;
}
.btn-icon {
  position: relative;
  padding: 0.5rem;
  background: transparent;
  border: none;
  cursor: pointer;
  color: var(--text);
  display: flex;
  align-items: center;
}
.badge {
  position: absolute;
  top: 0;
  right: 0;
  background-color: #e74c3c;
  color: white;
  border-radius: 50%;
  padding: 0.15rem 0.35rem;
  font-size: 0.65rem;
  font-weight: bold;
  transform: translate(20%, -20%);
}
.dropdown-menu {
  position: absolute;
  top: 100%;
  right: 0;
  width: 320px;
  background-color: var(--bg-2);
  box-shadow: 0 4px 20px rgba(0,0,0,0.5);
  border-radius: var(--r-md);
  z-index: 1000;
  overflow: hidden;
  border: 1px solid var(--border);
  margin-top: 0.5rem;
}
.dropdown-header {
  padding: 0.75rem 1rem;
  border-bottom: 1px solid var(--border);
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: var(--bg-3);
}
.dropdown-header h4 { margin: 0; font-size: 1rem; color: var(--primary); }
.btn-link { background: none; border: none; color: var(--accent); cursor: pointer; font-size: 0.8rem; padding: 0; }
.btn-link:hover { text-decoration: underline; }
.dropdown-body {
  max-height: 350px;
  overflow-y: auto;
}
.notification-item {
  padding: 0.75rem 1rem;
  border-bottom: 1px solid var(--border);
  cursor: pointer;
  transition: background-color 0.2s;
  text-align: left;
}
.notification-item:hover { background-color: var(--bg-3); }
.notification-item.unread { background-color: rgba(204, 102, 0, 0.05); border-left: 3px solid var(--accent); }
.notification-item p { margin: 0 0 0.25rem 0; font-size: 0.9rem; line-height: 1.4; color: var(--text); }
.notification-item small { color: var(--text-muted); font-size: 0.75rem; }
.empty-state { padding: 2rem 1rem; text-align: center; color: var(--text-muted); font-size: 0.9rem; }
</style>
