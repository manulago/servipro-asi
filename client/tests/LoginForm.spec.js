import { mount } from '@vue/test-utils'
import LoginForm from '../src/components/LoginForm.vue'
import { describe, it, expect, vi } from 'vitest'
import { createTestingPinia } from '@pinia/testing'

describe('LoginForm', () => {
  it('renders properly', () => {
    vi.mock('vue-router', () => ({
      useRouter: () => ({ push: vi.fn() }),
      useRoute: () => ({ query: {} }),
      RouterLink: { template: '<a><slot /></a>' }
    }))

    const wrapper = mount(LoginForm, {
      global: {
        plugins: [createTestingPinia({ createSpy: vi.fn })],
        stubs: ['RouterLink']
      }
    })
    expect(wrapper.text()).toContain('Iniciar Sesión')
  })
})
