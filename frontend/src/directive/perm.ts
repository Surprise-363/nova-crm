import type { Directive } from 'vue'
import { useUserStore } from '@/stores/user'

const perm: Directive = {
  mounted(el, binding) {
    const store = useUserStore()
    if (binding.value && !store.hasPerm(binding.value)) {
      el.parentNode?.removeChild(el)
    }
  }
}

export default perm