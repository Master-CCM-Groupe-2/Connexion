<script setup>
import { ref, computed } from 'vue'

const props = defineProps({
  user: { type: Object, required: true },
})

const emit = defineEmits(['logout', 'forgot-password'])

const initials = computed(() => {
  const name = props.user?.pseudo || props.user?.email || '?'
  return name.charAt(0).toUpperCase()
})

const roleLabel = computed(() => {
  return props.user?.role?.name === 'ADMIN' ? 'Administrateur' : 'Contributeur'
})

const userWebhook = ref('')

const logout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
  emit('logout')
}

const saveWebhook = () => {
  if (!userWebhook.value) return;
  console.log('Webhook à envoyer au backend :', userWebhook.value)
  // TODO : Ton collègue devra appeler l'API ici (ex: axios.post('/api/webhook', { url: userWebhook.value }))
  alert('Webhook sauvegardé (Simulation) : ' + userWebhook.value)
}
</script>

<template>
  <div class="w-[600px] bg-neu-base rounded-xl shadow-neu-out p-[40px]">

    <!-- ── Header ───────────────────────────────────────── -->
    <div class="flex items-center justify-between mb-10">
      <div>
        <h1 class="text-[28px] font-bold text-txt-main leading-tight">
          Bonjour, {{ user.pseudo || 'Utilisateur' }} 👋
        </h1>
        <p class="text-[13px] text-txt-sec mt-1">Bienvenue sur ton espace personnel.</p>
      </div>

      <button
        @click="logout"
        class="flex items-center gap-2 px-5 py-2.5 rounded-[20px] text-[13px] font-semibold
               text-txt-sec bg-neu-base shadow-neu-btn hover:shadow-neu-btn-hover
               hover:text-red-400 hover:scale-[0.985] active:scale-95 transition-all duration-250"
      >
        <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" d="M15.75 9V5.25A2.25 2.25 0 0013.5 3h-6a2.25 2.25 0 00-2.25 2.25v13.5A2.25 2.25 0 007.5 21h6a2.25 2.25 0 002.25-2.25V15m3 0l3-3m0 0l-3-3m3 3H9" />
        </svg>
        Déconnexion
      </button>
    </div>

    <!-- ── Cards stats ───────────────────────────────────── -->
    <div class="grid grid-cols-3 gap-5 mb-8">

      <!-- Avatar / Profil -->
      <div class="col-span-1 bg-neu-base rounded-xl shadow-neu-in p-6 flex flex-col items-center gap-3">
        <div class="w-16 h-16 rounded-full bg-primary flex items-center justify-center
                    text-white text-[24px] font-bold shadow-neu-btn">
          {{ initials }}
        </div>
        <div class="text-center">
          <p class="text-[15px] font-bold text-txt-main">{{ user.pseudo }}</p>
          <p class="text-[12px] text-txt-sec truncate max-w-[160px]">{{ user.email }}</p>
        </div>
        <span class="px-3 py-1 rounded-full text-[11px] font-semibold"
              :class="user.role?.name === 'ADMIN'
                ? 'bg-purple-100 text-purple-600'
                : 'bg-blue-100 text-blue-600'">
          {{ roleLabel }}
        </span>
      </div>

      <!-- Info token -->
      <div class="col-span-2 bg-neu-base rounded-xl shadow-neu-in p-6">
        <div class="flex items-center justify-between mb-4">
          <h3 class="text-[14px] font-bold text-txt-main">Session active</h3>
          <div class="flex items-center gap-1.5">
            <span class="w-2 h-2 rounded-full bg-green-400 animate-pulse"></span>
            <span class="text-[12px] text-green-500 font-medium">Connecté</span>
          </div>
        </div>

        <div class="space-y-2.5">
          <div class="flex items-center justify-between">
            <span class="text-[12px] text-txt-sec">Email</span>
            <span class="text-[12px] font-semibold text-txt-main">{{ user.email }}</span>
          </div>
          <div class="flex items-center justify-between">
            <span class="text-[12px] text-txt-sec">Rôle</span>
            <span class="text-[12px] font-semibold text-txt-main">{{ user.role?.name }}</span>
          </div>
        </div>

      </div>
    </div>

    <!-- ── Actions rapides ──────────────────────────────── -->
    <div class="bg-neu-base rounded-xl shadow-neu-in p-6 mb-8">
      <h3 class="text-[14px] font-bold text-txt-main mb-4">Actions rapides</h3>
      <div class="grid grid-cols-2 gap-4">

        <button class="flex flex-col items-center gap-2 p-4 rounded-xl bg-neu-base shadow-neu-btn
                       hover:shadow-neu-btn-hover hover:scale-[0.98] active:scale-95 transition-all duration-250">
          <svg class="w-6 h-6 text-primary" fill="none" stroke="currentColor" stroke-width="1.5" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" d="M15.75 6a3.75 3.75 0 11-7.5 0 3.75 3.75 0 017.5 0zM4.501 20.118a7.5 7.5 0 0114.998 0A17.933 17.933 0 0112 21.75c-2.676 0-5.216-.584-7.499-1.632z" />
          </svg>
          <span class="text-[12px] text-txt-sec font-medium">Mon profil</span>
        </button>

        <button
         type="button"
         class="flex flex-col items-center gap-2 p-4 rounded-xl bg-neu-base shadow-neu-btn
                       hover:shadow-neu-btn-hover hover:scale-[0.98] active:scale-95 transition-all duration-250"
          @click="emit('forgot-password')"
          >
          <svg class="w-6 h-6 text-primary" fill="none" stroke="currentColor" stroke-width="1.5" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" d="M16.5 10.5V6.75a4.5 4.5 0 10-9 0v3.75m-.75 11.25h10.5a2.25 2.25 0 002.25-2.25v-6.75a2.25 2.25 0 00-2.25-2.25H6.75a2.25 2.25 0 00-2.25 2.25v6.75a2.25 2.25 0 002.25 2.25z" />
          </svg>
          <span class="text-[12px] text-txt-sec font-medium">Changer MDP</span>
        </button>

      </div>
    </div>

    <div class="bg-neu-base rounded-xl shadow-neu-in p-6">
      <h3 class="text-[14px] font-bold text-txt-main mb-4 flex items-center gap-2">
        <svg class="w-5 h-5 text-primary" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" d="M13.19 8.688a4.5 4.5 0 011.242 7.244l-4.5 4.5a4.5 4.5 0 01-6.364-6.364l1.757-1.757m13.35-.622l1.757-1.757a4.5 4.5 0 00-6.364-6.364l-4.5 4.5a4.5 4.5 0 001.242 7.244" />
        </svg>
        Configuration Webhook
      </h3>

      <div class="flex flex-col gap-4">
        <p class="text-[12px] text-txt-sec">Renseigne l'URL de ton webhook pour recevoir les notifications en temps réel.</p>

        <div class="flex gap-3">
          <input
            v-model="userWebhook"
            type="url"
            placeholder="https://discord.com/api/webhooks/..."
            class="flex-1 bg-neu-base rounded-[12px] shadow-neu-in-focus px-4 py-3 text-[13px]
                   text-txt-main placeholder-txt-sec/50 outline-none focus:ring-2 focus:ring-primary/20 transition-all"
          />
          <button
            @click="saveWebhook"
            class="px-5 py-3 rounded-[12px] text-[13px] font-semibold text-white bg-primary
                   shadow-neu-btn hover:shadow-neu-btn-hover hover:scale-[0.985] active:scale-95 transition-all"
          >
            Sauvegarder
          </button>
        </div>
      </div>
    </div>

  </div>
</template>
