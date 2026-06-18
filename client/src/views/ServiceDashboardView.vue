<template>
  <div class="container" style="padding-top:2rem;padding-bottom:3rem">
    <Transition name="fade">
      <div v-if="globalError" class="alert alert-error mt-1" style="position:fixed;top:76px;left:50%;transform:translateX(-50%);z-index:9999;min-width:320px;max-width:600px;text-align:center;">
        {{ globalError }}
      </div>
    </Transition>
    <div class="dashboard-header">
      <div>
        <h1>Panel de Servicios</h1>
        <p class="text-muted">Gestiona tus solicitudes y trabajos</p>
      </div>
    </div>

    <!-- Tabs -->
    <div class="tabs mt-3">
      <button
        v-for="tab in tabs"
        :key="tab.key"
        class="tab"
        :class="{ active: activeTab === tab.key }"
        @click="activeTab = tab.key"
        :id="`tab-${tab.key}`"
      >{{ tab.label }}</button>
    </div>

    <div v-if="loading" class="spinner"></div>

    <!-- Servicios como cliente -->
    <div v-else-if="activeTab === 'cliente'">
      <div v-if="sortedClienteServices.length === 0" class="empty-state">
        <p class="text-muted">Aún no has solicitado ningún servicio.</p>
        <RouterLink to="/" class="btn btn-accent mt-2">Buscar profesionales</RouterLink>
      </div>
      <div v-else class="services-list">
        <div v-for="s in sortedClienteServices" :key="s.id" class="service-row card">
          <div class="service-info">
            <div class="service-pro">
              <strong>{{ s.profesionalNombre }}</strong>
            </div>
            <p class="text-sm text-muted mt-1">{{ truncate(s.descripcion, 80) }}</p>
            <p class="text-xs text-muted mt-1">{{ formatDate(s.fechaPropuesta) }}</p>
          </div>
          <div class="service-actions">
            <ServiceStatusBadge :estado="s.estado" />
            <button class="btn btn-ghost btn-sm" @click="openContactModal(s, 'profesional')">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" style="margin-right:4px"><path d="M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72 12.84 12.84 0 0 0 .7 2.81 2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45 12.84 12.84 0 0 0 2.81.7A2 2 0 0 1 22 16.92z"></path></svg>
              Contactar
            </button>
            <button
              v-if="s.estado === 'PENDIENTE' || s.estado === 'EN_CURSO'"
              class="btn btn-danger btn-sm"
              @click="cancelService(s.id)"
            >Cancelar</button>
            <button
              v-if="s.estado === 'FINALIZADO' && s.facturaUrl && !s.pagado"
              class="btn btn-accent btn-sm"
              @click="openPaymentModal(s)"
            >Pagar</button>
            <span v-else-if="s.estado === 'FINALIZADO' && s.pagado" class="text-sm font-medium text-success" style="margin-right: 0.5rem">
              Pagado
            </span>
            <ReviewForm
              v-if="s.estado === 'FINALIZADO' && s.pagado && !s.tieneResena"
              :servicioId="s.id"
              @created="s.tieneResena = true"
            />
            <a v-if="s.facturaUrl" :href="facturaDownloadUrl(s.facturaUrl)" target="_blank" rel="noopener" class="btn btn-ghost btn-sm">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" style="margin-right:4px">
                <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/>
              </svg>
              Factura
            </a>
          </div>
        </div>
      </div>
    </div>

    <!-- Servicios como profesional -->
    <div v-else-if="activeTab === 'profesional'">
      <div v-if="!store.isProfessional" class="empty-state">
        <p class="text-muted">No tienes perfil profesional configurado.</p>
        <RouterLink to="/profile" class="btn btn-accent mt-2">Configurar perfil profesional</RouterLink>
      </div>
      <div v-else-if="sortedProfesionalServices.length === 0" class="empty-state">
        <p class="text-muted">No tienes solicitudes recibidas todavía.</p>
      </div>
      <div v-else class="services-list">
        <div class="dashboard-stats mb-3" style="display: flex; gap: 1rem; margin-bottom: 1.5rem; flex-wrap: wrap;">
          <div class="card stat-card" style="flex: 1; min-width: 150px; padding:1rem 1.5rem; background:var(--bg-3)">
            <span class="text-muted text-sm">Total Facturado</span>
            <h3 style="color:var(--success); margin:0;">{{ totalFacturado.toFixed(2) }} €</h3>
          </div>
          <div class="card stat-card" style="flex: 1; min-width: 150px; padding:1rem 1.5rem; background:var(--bg-3)">
            <span class="text-muted text-sm">Trabajos Realizados</span>
            <h3 style="color:var(--info); margin:0;">{{ totalTrabajosRealizados }}</h3>
          </div>
          <div class="card stat-card" style="flex: 1; min-width: 150px; padding:1rem 1.5rem; background:var(--bg-3)">
            <span class="text-muted text-sm">Valoración Media</span>
            <h3 style="color:var(--warning); margin:0; display:flex; align-items:center; gap:0.25rem;">
              {{ valoracionMedia.toFixed(1) }}
              <svg width="18" height="18" viewBox="0 0 24 24" fill="currentColor" stroke="currentColor" stroke-width="2" style="color: #f39c12;"><polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"></polygon></svg>
            </h3>
          </div>
        </div>
        <div v-for="s in sortedProfesionalServices" :key="s.id" class="service-row card">
          <div class="service-info">
            <strong>{{ s.clienteNombre }}</strong>
            <p class="text-sm text-muted mt-1">{{ s.descripcion }}</p>
            <p class="text-xs text-muted mt-1">Solicitado: {{ formatDate(s.fechaPropuesta) }}</p>
          </div>
          <div class="service-actions">
            <ServiceStatusBadge :estado="s.estado" />
            <span v-if="s.estado === 'FINALIZADO'" class="text-sm font-medium" :class="s.pagado ? 'text-success' : 'text-warning'" style="margin-right: 0.5rem">
              {{ s.pagado ? 'Pagado' : 'Pendiente de cobro' }}
            </span>
            <button class="btn btn-ghost btn-sm" @click="openContactModal(s, 'cliente')">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" style="margin-right:4px"><path d="M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72 12.84 12.84 0 0 0 .7 2.81 2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45 12.84 12.84 0 0 0 2.81.7A2 2 0 0 1 22 16.92z"></path></svg>
              Contactar
            </button>
            <template v-if="s.estado === 'PENDIENTE'">
              <button class="btn btn-success btn-sm" @click="acceptService(s.id)">
                <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" style="margin-right:4px"><polyline points="20 6 9 17 4 12"/></svg>
                Aceptar
              </button>
              <button class="btn btn-danger btn-sm" @click="rejectService(s.id)">
                <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" style="margin-right:4px"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>
                Rechazar
              </button>
            </template>
            <button
              v-if="s.estado === 'EN_CURSO'"
              class="btn btn-primary btn-sm"
              @click="openCompleteModal(s)"
            >
              <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" style="margin-right:4px"><polyline points="20 6 9 17 4 12"/></svg>
              Finalizar
            </button>
            <button
              v-if="s.estado === 'PENDIENTE' || s.estado === 'EN_CURSO'"
              class="btn btn-danger btn-sm"
              @click="cancelServiceWorker(s.id)"
            >Cancelar</button>
            <a v-if="s.facturaUrl" :href="facturaDownloadUrl(s.facturaUrl)" target="_blank" rel="noopener" class="btn btn-ghost btn-sm">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" style="margin-right:4px">
                <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/>
              </svg>
              Factura
            </a>
          </div>
        </div>
      </div>
    </div>

    <!-- Modal: Horas trabajadas -->
    <Transition name="fade">
      <div v-if="showCompleteModal" class="modal-overlay" @click.self="showCompleteModal = false">
        <div class="modal" role="dialog" aria-modal="true">
          <div class="modal-header">
            <h2>Finalizar Servicio</h2>
            <button class="btn btn-ghost btn-icon" @click="showCompleteModal = false" aria-label="Cerrar">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/>
              </svg>
            </button>
          </div>
          <p class="text-muted text-sm mt-1">Introduce el número de horas trabajadas para generar la factura con el importe correcto.</p>
          <div class="form-group mt-2">
            <label class="form-label" for="horas-input">Horas trabajadas</label>
            <input
              id="horas-input"
              v-model.number="horasTrabajadas"
              type="number"
              min="0.25"
              step="0.25"
              class="form-input"
              placeholder="Ej: 2.5"
            />
            <p v-if="selectedService" class="text-xs text-muted mt-1">
              Tarifa: {{ selectedService.tarifaHora || '—' }}€/h · 
              Total estimado: <strong>{{ horasTrabajadas > 0 && selectedService.tarifaHora ? (horasTrabajadas * selectedService.tarifaHora).toFixed(2) + '€' : '—' }}</strong>
            </p>
          </div>
          <div v-if="completeError" class="alert alert-error mt-1">{{ completeError }}</div>
          <div class="modal-actions mt-2">
            <button class="btn btn-ghost" @click="showCompleteModal = false">Cancelar</button>
            <button class="btn btn-accent" :disabled="!horasTrabajadas || horasTrabajadas <= 0 || completingService" @click="confirmComplete">
              {{ completingService ? 'Generando factura...' : 'Confirmar y generar factura' }}
            </button>
          </div>
        </div>
      </div>
    </Transition>

    <!-- Modal: Contactar -->
    <Transition name="fade">
      <div v-if="showContactModal" class="modal-overlay" @click.self="showContactModal = false">
        <div class="modal" role="dialog" aria-modal="true">
          <div class="modal-header">
            <h2>Contactar con {{ contactInfo?.nombre }}</h2>
            <button class="btn btn-ghost btn-icon" @click="showContactModal = false" aria-label="Cerrar">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/>
              </svg>
            </button>
          </div>
          <div class="mt-2" style="display:flex;flex-direction:column;gap:1rem;">
            <a :href="'mailto:' + contactInfo.email" class="btn btn-primary" style="display:flex;justify-content:center;gap:0.5rem;" v-if="contactInfo?.email">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z"></path><polyline points="22,6 12,13 2,6"></polyline></svg>
              Enviar Email a {{ contactInfo.email }}
            </a>
            <a :href="'tel:' + contactInfo.telefono" class="btn btn-accent" style="display:flex;justify-content:center;gap:0.5rem;" v-if="contactInfo?.telefono">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72 12.84 12.84 0 0 0 .7 2.81 2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45 12.84 12.84 0 0 0 2.81.7A2 2 0 0 1 22 16.92z"></path></svg>
              Llamar al {{ contactInfo.telefono }}
            </a>
            <p v-if="!contactInfo?.email && !contactInfo?.telefono" class="text-muted text-sm text-center">No hay datos de contacto disponibles para este usuario.</p>
          </div>
        </div>
      </div>
    </Transition>

    <!-- Modal: Pagar Factura -->
    <Transition name="fade">
      <div v-if="showPaymentModal" class="modal-overlay" @click.self="showPaymentModal = false">
        <div class="modal" role="dialog" aria-modal="true">
          <div class="modal-header">
            <h2>Pagar Factura</h2>
            <button class="btn btn-ghost btn-icon" @click="showPaymentModal = false" aria-label="Cerrar">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/>
              </svg>
            </button>
          </div>
          <p class="text-muted text-sm mt-1">Por favor, introduce los datos de tu tarjeta para abonar los <strong>{{ selectedService?.costeTotal?.toFixed(2) }}€</strong> pendientes.</p>
          
          <div class="form-group mt-2">
            <label class="form-label" for="cc-num">Número de Tarjeta</label>
            <div style="position: relative;">
              <input id="cc-num" v-model="paymentForm.cardNumber" @input="formatCardNumber" type="text" maxlength="19" placeholder="1234 5678 1234 5678" class="form-input" />
              <div v-if="cardType" style="position: absolute; right: 10px; top: 50%; transform: translateY(-50%); display: flex; align-items: center; pointer-events: none;">
                <span v-if="cardType === 'Visa'" style="color: #1a1f71; font-weight: 800; font-style: italic; font-size: 1.1rem; letter-spacing: -1px;">VISA</span>
                <span v-else-if="cardType === 'Mastercard'" style="display:flex; align-items:center;">
                  <div style="width: 16px; height: 16px; border-radius: 50%; background: #eb001b; margin-right: -6px; z-index: 1;"></div>
                  <div style="width: 16px; height: 16px; border-radius: 50%; background: #f79e1b; z-index: 0;"></div>
                </span>
                <span v-else style="font-weight: bold; color: var(--accent);">{{ cardType }}</span>
              </div>
            </div>
          </div>
          <div style="display:flex;gap:1rem;">
            <div class="form-group mt-2" style="flex:1;">
              <label class="form-label" for="cc-exp">Caducidad</label>
              <input id="cc-exp" v-model="paymentForm.expiry" @input="formatExpiry" type="text" placeholder="MM/YY" maxlength="5" class="form-input" />
            </div>
            <div class="form-group mt-2" style="flex:1;">
              <label class="form-label" for="cc-cvv">CVV</label>
              <input id="cc-cvv" v-model="paymentForm.cvv" type="text" placeholder="123" maxlength="4" class="form-input" />
            </div>
          </div>
          
          <div v-if="paymentError" class="alert alert-error mt-2">{{ paymentError }}</div>
          
          <div class="modal-actions mt-3">
            <button class="btn btn-ghost" @click="fillTestCard" style="margin-right: auto; color: var(--info);">Rellenar Prueba</button>
            <button class="btn btn-ghost" @click="showPaymentModal = false">Cancelar</button>
            <button class="btn btn-accent" :disabled="processingPayment" @click="confirmPayment">
              {{ processingPayment ? 'Procesando...' : 'Pagar ' + selectedService?.costeTotal?.toFixed(2) + '€' }}
            </button>
          </div>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { RouterLink } from 'vue-router'
import ServiceRepository from '@/repositories/ServiceRepository'
import ProfessionalRepository from '@/repositories/ProfessionalRepository'
import { useStore } from '@/common/store'
import ServiceStatusBadge from '@/components/services/ServiceStatusBadge.vue'
import ReviewForm from '@/components/services/ReviewForm.vue'

const store = useStore()
const loading = ref(true)
const globalError = ref(null)
const clienteServices = ref([])
const profesionalServices = ref([])
const activeTab = ref(store.isProfessional && !store.isAdmin ? 'profesional' : 'cliente')
const myProfessionalProfile = ref(null)

// Computed sorted services
function sortServices(services) {
  const activeStatuses = ['PENDIENTE', 'EN_CURSO']
  return [...services].sort((a, b) => {
    const aActive = activeStatuses.includes(a.estado)
    const bActive = activeStatuses.includes(b.estado)
    if (aActive && !bActive) return -1
    if (!aActive && bActive) return 1
    return new Date(b.fechaPropuesta) - new Date(a.fechaPropuesta)
  })
}

const sortedClienteServices = computed(() => sortServices(clienteServices.value))
const sortedProfesionalServices = computed(() => sortServices(profesionalServices.value))

const totalFacturado = computed(() => {
  return profesionalServices.value
    .filter(s => s.estado === 'FINALIZADO' && s.pagado && s.costeTotal)
    .reduce((sum, s) => sum + s.costeTotal, 0)
})

const totalTrabajosRealizados = computed(() => {
  return profesionalServices.value.filter(s => s.estado === 'FINALIZADO').length
})

const valoracionMedia = computed(() => {
  return myProfessionalProfile.value?.valoracionMedia || 0
})

// Complete modal state
const showCompleteModal = ref(false)
const selectedService = ref(null)
const horasTrabajadas = ref(1)
const completingService = ref(false)
const completeError = ref(null)

const showContactModal = ref(false)
const contactInfo = ref(null)

function openContactModal(service, roleToContact) {
  if (roleToContact === 'profesional') {
    contactInfo.value = {
      nombre: service.profesionalNombre,
      email: service.profesionalEmail,
      telefono: service.profesionalTelefono
    }
  } else {
    contactInfo.value = {
      nombre: service.clienteNombre,
      email: service.clienteEmail,
      telefono: service.clienteTelefono
    }
  }
  showContactModal.value = true
}

const showPaymentModal = ref(false)
const processingPayment = ref(false)
const paymentError = ref(null)
const paymentForm = ref({ cardNumber: '', expiry: '', cvv: '' })

function formatCardNumber(event) {
  let val = event.target.value.replace(/\D/g, '');
  let formatted = '';
  for (let i = 0; i < val.length; i++) {
    if (i > 0 && i % 4 === 0) formatted += ' ';
    formatted += val[i];
  }
  paymentForm.value.cardNumber = formatted;
}

function formatExpiry(event) {
  let val = event.target.value.replace(/\D/g, '');
  if (val.length > 2) {
    val = val.substring(0, 2) + '/' + val.substring(2, 4);
  }
  paymentForm.value.expiry = val;
}

function fillTestCard() {
  // A valid Visa test card number (Luhn valid)
  paymentForm.value.cardNumber = '4242 4242 4242 4242';
  
  // Future date
  const now = new Date();
  let month = String(now.getMonth() + 1).padStart(2, '0');
  let year = String(now.getFullYear() + 2).slice(-2);
  paymentForm.value.expiry = `${month}/${year}`;
  
  paymentForm.value.cvv = '123';
  paymentError.value = null;
}

const cardType = computed(() => {
  const num = paymentForm.value.cardNumber.replace(/\D/g, '');
  if (/^4/.test(num)) return 'Visa';
  if (/^5[1-5]/.test(num)) return 'Mastercard';
  if (/^3[47]/.test(num)) return 'Amex';
  if (/^6(?:011|5)/.test(num)) return 'Discover';
  return null;
})

function luhnCheck(num) {
  let arr = (num + '').split('').reverse().map(x => parseInt(x, 10));
  if (arr.length === 0) return false;
  let lastDigit = arr.shift();
  let sum = arr.reduce((acc, val, i) => (i % 2 !== 0 ? acc + val : acc + ((val * 2) % 9 || 9)), 0);
  sum += lastDigit;
  return sum % 10 === 0;
}

function openPaymentModal(service) {
  selectedService.value = service
  paymentForm.value = { cardNumber: '', expiry: '', cvv: '' }
  paymentError.value = null
  showPaymentModal.value = true
}

async function confirmPayment() {
  const num = paymentForm.value.cardNumber.replace(/\D/g, '');
  if (!num || !luhnCheck(num) || num.length < 13 || num.length > 19) {
    paymentError.value = 'El número de tarjeta no es válido (Fallo en Luhn Check)';
    return;
  }
  if (!/^\d{2}\/\d{2}$/.test(paymentForm.value.expiry)) {
    paymentError.value = 'La caducidad debe tener formato MM/YY';
    return;
  }
  const [month, year] = paymentForm.value.expiry.split('/');
  const expDate = new Date(2000 + parseInt(year, 10), parseInt(month, 10));
  if (expDate < new Date()) {
    paymentError.value = 'La tarjeta está caducada';
    return;
  }
  if (!/^\d{3,4}$/.test(paymentForm.value.cvv)) {
    paymentError.value = 'El CVV debe tener 3 o 4 dígitos';
    return;
  }
  
  processingPayment.value = true
  paymentError.value = null
  try {
    await new Promise(r => setTimeout(r, 800)) // Simulation delay
    const res = await ServiceRepository.pay(selectedService.value.id)
    updateList(clienteServices, selectedService.value.id, res.data)
    showPaymentModal.value = false
  } catch (e) {
    paymentError.value = e.response?.data?.error || 'Error al procesar el pago'
  } finally {
    processingPayment.value = false
  }
}

const tabs = [
  { key: 'cliente', label: 'Mis Solicitudes (como cliente)' },
  { key: 'profesional', label: 'Solicitudes Recibidas (como profesional)' }
]

onMounted(async () => {
  try {
    const [myRes] = await Promise.all([
      ServiceRepository.getMy()
    ])
    clienteServices.value = myRes.data

    if (store.isProfessional) {
      const [profRes, profileRes] = await Promise.all([
        ServiceRepository.getForProfessional(),
        ProfessionalRepository.getMyProfile().catch(() => ({ data: null }))
      ])
      profesionalServices.value = profRes.data
      myProfessionalProfile.value = profileRes.data
    }
  } catch {}
  loading.value = false
})

async function cancelService(id) {
  if (!confirm('¿Cancelar este servicio?')) return
  try {
    const res = await ServiceRepository.cancel(id)
    updateList(clienteServices, id, res.data)
  } catch (e) {
    globalError.value = e.response?.data?.error || 'Error al cancelar'
    setTimeout(() => globalError.value = null, 4000)
  }
}

async function cancelServiceWorker(id) {
  if (!confirm('¿Cancelar este servicio?')) return
  try {
    const res = await ServiceRepository.cancel(id)
    updateList(profesionalServices, id, res.data)
  } catch (e) {
    globalError.value = e.response?.data?.error || 'Error al cancelar'
    setTimeout(() => globalError.value = null, 4000)
  }
}

async function acceptService(id) {
  try {
    const res = await ServiceRepository.accept(id)
    updateList(profesionalServices, id, res.data)
  } catch (e) {
    globalError.value = e.response?.data?.error || 'Error al aceptar el servicio'
    setTimeout(() => globalError.value = null, 4000)
  }
}

async function rejectService(id) {
  if (!confirm('¿Rechazar esta solicitud?')) return
  try {
    const res = await ServiceRepository.reject(id)
    updateList(profesionalServices, id, res.data)
  } catch (e) {
    globalError.value = e.response?.data?.error || 'Error al rechazar el servicio'
    setTimeout(() => globalError.value = null, 4000)
  }
}

function openCompleteModal(service) {
  selectedService.value = service
  horasTrabajadas.value = 1
  completeError.value = null
  showCompleteModal.value = true
}

async function confirmComplete() {
  if (!horasTrabajadas.value || horasTrabajadas.value <= 0) return
  completingService.value = true
  completeError.value = null
  try {
    const res = await ServiceRepository.complete(selectedService.value.id, horasTrabajadas.value)
    updateList(profesionalServices, selectedService.value.id, res.data)
    showCompleteModal.value = false
  } catch (e) {
    completeError.value = e.response?.data?.error || 'Error al completar el servicio'
  } finally {
    completingService.value = false
  }
}

function updateList(list, id, updated) {
  const idx = list.value.findIndex(s => s.id === id)
  if (idx !== -1) list.value[idx] = updated
}

// Build the full URL for a factura - handles relative paths from pdf-service
function facturaDownloadUrl(rutaPdf) {
  if (!rutaPdf) return '#'
  if (rutaPdf.startsWith('http')) return rutaPdf
  // Route through backend /api/pdf-proxy which forwards to pdf-service
  // Fallback: use relative path via nginx proxy
  return `/api/pdf${rutaPdf}`
}

function truncate(str, n) { return str && str.length > n ? str.substring(0, n) + '...' : str }
function formatDate(d) { return d ? new Date(d).toLocaleDateString('es-ES', { year: 'numeric', month: 'short', day: 'numeric' }) : '' }
</script>

<style scoped>
.dashboard-header { display: flex; align-items: center; justify-content: space-between; }
.services-list { display: flex; flex-direction: column; gap: 1rem; }
.service-row { display: flex; align-items: flex-start; justify-content: space-between; gap: 1rem; flex-wrap: wrap; }
.service-info { flex: 1; min-width: 200px; }
.service-pro { font-size: 1rem; }
.service-actions { display: flex; flex-direction: column; align-items: flex-end; gap: 0.5rem; flex-shrink: 0; }
.empty-state { text-align: center; padding: 3rem 1rem; border: 1px dashed var(--border); border-radius: var(--r-lg); }

/* Modal */
.modal-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 0.5rem; }
.modal-header h2 { font-size: 1.25rem; }
.modal-actions { display: flex; gap: 0.75rem; justify-content: flex-end; }
</style>
