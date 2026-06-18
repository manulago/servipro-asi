<template>
  <div id="app">
    <!-- Navbar -->
    <nav class="navbar">
      <div class="container">
        <RouterLink to="/" class="navbar-brand">Servi<span>Pro</span></RouterLink>
        <ul class="navbar-nav">
          <li v-if="store.isAuthenticated">
            <RouterLink to="/dashboard" class="btn btn-ghost btn-sm">Panel</RouterLink>
          </li>
          <li v-if="store.isAdmin">
            <RouterLink to="/admin" class="btn btn-ghost btn-sm">Admin</RouterLink>
          </li>
          <li v-if="store.isAuthenticated">
            <RouterLink to="/profile" class="btn btn-ghost btn-sm">Mi Perfil</RouterLink>
          </li>
          <li v-if="!store.isAuthenticated">
            <RouterLink to="/login" class="btn btn-ghost btn-sm">Iniciar Sesión</RouterLink>
          </li>
          <li v-if="!store.isAuthenticated">
            <RouterLink to="/register" class="btn btn-accent btn-sm">Registrarse</RouterLink>
          </li>
          <li>
            <button class="btn btn-icon" @click="toggleTheme" :title="isLightMode ? 'Modo Oscuro' : 'Modo Claro'" style="padding:0.4rem;">
              <svg v-if="isLightMode" xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"></path></svg>
              <svg v-else xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="5"></circle><line x1="12" y1="1" x2="12" y2="3"></line><line x1="12" y1="21" x2="12" y2="23"></line><line x1="4.22" y1="4.22" x2="5.64" y2="5.64"></line><line x1="18.36" y1="18.36" x2="19.78" y2="19.78"></line><line x1="1" y1="12" x2="3" y2="12"></line><line x1="21" y1="12" x2="23" y2="12"></line><line x1="4.22" y1="19.78" x2="5.64" y2="18.36"></line><line x1="18.36" y1="5.64" x2="19.78" y2="4.22"></line></svg>
            </button>
          </li>
          <li v-if="store.isAuthenticated">
            <NotificationDropdown />
          </li>
          <li v-if="store.isAuthenticated">
            <button class="btn btn-ghost btn-sm" @click="logout">Salir</button>
          </li>
        </ul>
      </div>
    </nav>

    <!-- Main content -->
    <main class="page-wrapper">
      <RouterView v-slot="{ Component }">
        <Transition name="fade" mode="out-in">
          <component :is="Component" />
        </Transition>
      </RouterView>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { RouterLink, RouterView, useRouter } from 'vue-router'
import { useStore } from '@/common/store'
import NotificationDropdown from '@/components/NotificationDropdown.vue'

const store = useStore()
const router = useRouter()

const isLightMode = ref(false)

onMounted(() => {
  const savedTheme = localStorage.getItem('theme') || 'dark'
  if (savedTheme === 'light') {
    isLightMode.value = true
    document.documentElement.setAttribute('data-theme', 'light')
  }
})

function toggleTheme() {
  isLightMode.value = !isLightMode.value
  const newTheme = isLightMode.value ? 'light' : 'dark'
  if (newTheme === 'light') {
    document.documentElement.setAttribute('data-theme', 'light')
  } else {
    document.documentElement.removeAttribute('data-theme')
  }
  localStorage.setItem('theme', newTheme)
}

function logout() {
  store.logout()
  router.push('/')
}
</script>

<style scoped>
</style>
