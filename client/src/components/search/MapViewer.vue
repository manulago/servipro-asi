<template>
  <div>
    <div id="map-container" ref="mapEl"></div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch } from 'vue'

const props = defineProps({
  professionals: { type: Array, default: () => [] },
  center: { type: Object, default: () => ({ lat: 43.35, lng: -8.41 }) } // A Coruña default
})

const emit = defineEmits(['markerClick'])

const mapEl = ref(null)
let mapInstance = null
let markers = []
let themeObserver = null

const darkMapStyles = [
  { elementType: 'geometry', stylers: [{ color: '#0d1117' }] },
  { elementType: 'labels.text.stroke', stylers: [{ color: '#0d1117' }] },
  { elementType: 'labels.text.fill', stylers: [{ color: '#8b949e' }] },
  { featureType: 'road', elementType: 'geometry', stylers: [{ color: '#21262d' }] },
  { featureType: 'water', elementType: 'geometry', stylers: [{ color: '#161b22' }] }
]
const lightMapStyles = [] // Google Maps default is light

onMounted(() => {
  loadGoogleMaps()
  
  themeObserver = new MutationObserver((mutations) => {
    mutations.forEach((mutation) => {
      if (mutation.attributeName === 'data-theme') {
        const isLight = document.documentElement.getAttribute('data-theme') === 'light'
        if (mapInstance) {
          mapInstance.setOptions({ styles: isLight ? lightMapStyles : darkMapStyles })
        }
      }
    })
  })
  themeObserver.observe(document.documentElement, { attributes: true })
})

onUnmounted(() => {
  if (themeObserver) themeObserver.disconnect()
})

watch(() => props.professionals, (newVal) => {
  if (mapInstance) updateMarkers(newVal)
})

function loadGoogleMaps() {
  if (window.google?.maps) {
    initMap()
    return
  }
  const apiKey = import.meta.env.VITE_MAPS_API_KEY || ''
  if (!apiKey) {
    showPlaceholder()
    return
  }
  const script = document.createElement('script')
  script.src = `https://maps.googleapis.com/maps/api/js?key=${apiKey}&libraries=places&callback=initServiProMap`
  script.async = true
  script.defer = true
  window.initServiProMap = initMap
  document.head.appendChild(script)
}

function initMap() {
  if (!mapEl.value) return
  const isLight = document.documentElement.getAttribute('data-theme') === 'light'
  mapInstance = new window.google.maps.Map(mapEl.value, {
    center: props.center,
    zoom: 12,
    styles: isLight ? lightMapStyles : darkMapStyles
  })
  updateMarkers(props.professionals)
}

function updateMarkers(professionals) {
  markers.forEach(m => m.setMap(null))
  markers = []

  professionals.forEach(p => {
    if (!p.latitud || !p.longitud) return
    const marker = new window.google.maps.Marker({
      position: { lat: p.latitud, lng: p.longitud },
      map: mapInstance,
      title: p.nombre,
      icon: {
        path: window.google.maps.SymbolPath.CIRCLE,
        scale: 10,
        fillColor: '#e67e22',
        fillOpacity: 1,
        strokeColor: '#fff',
        strokeWeight: 2
      }
    })
    const infoWindow = new window.google.maps.InfoWindow({
      content: `<div style="color:#1a1a2e;font-family:Inter,sans-serif;padding:4px;">
        <strong>${p.nombre}</strong><br>
        ${p.categoriaNombre}<br>
        ${p.tarifaHora ? p.tarifaHora + '€/h' : ''}
      </div>`
    })
    marker.addListener('click', () => {
      infoWindow.open(mapInstance, marker)
      emit('markerClick', p)
    })
    markers.push(marker)
  })
}

function showPlaceholder() {
  if (mapEl.value) {
    mapEl.value.innerHTML = `
      <div style="display:flex;align-items:center;justify-content:center;height:100%;background:var(--bg-3);border-radius:var(--r-lg);flex-direction:column;gap:1rem;color:var(--text-muted);">
        <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
          <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/>
          <circle cx="12" cy="10" r="3"/>
        </svg>
        <p style="font-size:0.9rem;">Mapa no disponible (configura VITE_MAPS_API_KEY)</p>
      </div>
    `
  }
}
</script>

<style scoped>
#map-container {
  width: 100%;
  height: 400px;
  border-radius: var(--r-lg);
  overflow: hidden;
  border: 1px solid var(--border);
}
</style>
