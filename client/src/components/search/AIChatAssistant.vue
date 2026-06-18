<template>
  <div class="chat-assistant glass-card">
    <div class="chat-header">
      <div class="ai-icon">
        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <circle cx="12" cy="12" r="10"/>
          <path d="M9.09 9a3 3 0 0 1 5.83 1c0 2-3 3-3 3"/>
          <line x1="12" y1="17" x2="12.01" y2="17"/>
        </svg>
      </div>
      <div>
        <h3>Asistente IA</h3>
        <p class="text-muted text-xs">Describe tu problema en lenguaje natural</p>
      </div>
    </div>

    <div class="chat-messages" ref="messagesEl">
      <div
        v-for="msg in messages"
        :key="msg.id"
        class="chat-message"
        :class="msg.role"
      >
        <p>{{ msg.content }}</p>
      </div>
      <div v-if="loading" class="chat-message assistant">
        <div class="typing-dots">
          <span></span><span></span><span></span>
        </div>
      </div>
    </div>

    <form @submit.prevent="sendMessage" class="chat-input-row">
      <input
        v-model="userInput"
        type="text"
        class="form-input"
        placeholder="Ej: necesito arreglar una gotera en el baño..."
        :disabled="loading"
        id="ai-chat-input"
      />
      <button
        type="submit"
        class="btn btn-primary btn-icon"
        :disabled="loading || !userInput.trim()"
        aria-label="Enviar"
      >
        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <line x1="22" y1="2" x2="11" y2="13"/>
          <polygon points="22 2 15 22 11 13 2 9 22 2"/>
        </svg>
      </button>
    </form>
  </div>
</template>

<script setup>
import { ref, nextTick } from 'vue'
import ServiceRepository from '@/repositories/ServiceRepository'

const emit = defineEmits(['results'])

const messages = ref([
  {
    id: 0,
    role: 'assistant',
    content: '¡Hola! Cuéntame qué tipo de servicio necesitas y te ayudaré a encontrar al profesional ideal.'
  }
])
const userInput = ref('')
const loading = ref(false)
const messagesEl = ref(null)

async function sendMessage() {
  const query = userInput.value.trim()
  if (!query) return

  messages.value.push({ id: Date.now(), role: 'user', content: query })
  userInput.value = ''
  loading.value = true
  scrollToBottom()

  try {
    const res = await ServiceRepository.aiSearch(query)
    const data = res.data
    const count = data.profesionales?.length || 0

    let replyText = data.aiMessage || ''
    if (count > 0) {
      replyText += `\n\n(Encontré ${count} profesional${count > 1 ? 'es' : ''} que coincide${count > 1 ? 'n' : ''} con tu petición)`
      emit('results', data.profesionales)
    } else if (!replyText) {
      replyText = 'No encontré profesionales disponibles para ese servicio. Intenta con otras palabras.'
    }

    messages.value.push({ id: Date.now() + 1, role: 'assistant', content: replyText })
  } catch {
    messages.value.push({
      id: Date.now() + 1,
      role: 'assistant',
      content: 'Lo siento, el asistente no está disponible ahora. Usa el buscador manual.'
    })
  } finally {
    loading.value = false
    scrollToBottom()
  }
}

function scrollToBottom() {
  nextTick(() => {
    if (messagesEl.value) {
      messagesEl.value.scrollTop = messagesEl.value.scrollHeight
    }
  })
}
</script>

<style scoped>
.chat-assistant { display: flex; flex-direction: column; gap: 1rem; height: 400px; }

.chat-header { display: flex; align-items: center; gap: 0.75rem; }
.ai-icon {
  width: 40px; height: 40px;
  border-radius: var(--r-md);
  background: var(--gradient-primary);
  display: flex; align-items: center; justify-content: center;
  flex-shrink: 0;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
  padding-right: 0.25rem;
  scrollbar-width: thin;
  scrollbar-color: var(--border) transparent;
}

.chat-message {
  padding: 0.75rem 1rem;
  border-radius: var(--r-lg);
  max-width: 85%;
  font-size: 0.9rem;
  line-height: 1.5;
}

.chat-message.user {
  background: var(--gradient-primary);
  color: white;
  align-self: flex-end;
  border-bottom-right-radius: 4px;
}

.chat-message.assistant {
  background: var(--bg-3);
  border: 1px solid var(--border);
  align-self: flex-start;
  border-bottom-left-radius: 4px;
}

.chat-input-row { display: flex; gap: 0.5rem; }
.chat-input-row .form-input { flex: 1; }

.typing-dots { display: flex; gap: 4px; align-items: center; height: 20px; }
.typing-dots span {
  width: 6px; height: 6px;
  background: var(--text-muted);
  border-radius: 50%;
  animation: bounce 1s infinite;
}
.typing-dots span:nth-child(2) { animation-delay: 0.2s; }
.typing-dots span:nth-child(3) { animation-delay: 0.4s; }

@keyframes bounce {
  0%, 60%, 100% { transform: translateY(0); }
  30% { transform: translateY(-8px); }
}
</style>
