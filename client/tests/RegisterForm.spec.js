import { mount } from '@vue/test-utils'
import RegisterForm from '../src/components/RegisterForm.vue'
import { describe, it, expect, vi } from 'vitest'
import { createTestingPinia } from '@pinia/testing'

describe('RegisterForm', () => {
  it('renders properly', () => {
    vi.mock('vue-router', () => ({
      useRouter: () => ({ push: vi.fn() }),
      useRoute: () => ({ query: {} }),
      RouterLink: { template: '<a><slot /></a>' }
    }))

    const wrapper = mount(RegisterForm, {
      global: {
        plugins: [createTestingPinia({ createSpy: vi.fn })],
        stubs: ['RouterLink']
      }
    })
    expect(wrapper.text()).toContain('Crear Cuenta')
  })
})
