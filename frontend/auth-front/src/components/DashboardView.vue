<script setup>
import { ref, computed } from 'vue'

const props = defineProps({
  user: { type: Object, required: true },
})

const emit = defineEmits(['logout'])

const showInfo = ref(false)

const initials = computed(() => {
  const name = props.user?.pseudo || props.user?.email || '?'
  return name.charAt(0).toUpperCase()
})

const roleLabel = computed(() => {
  return props.user?.role?.name === 'ADMIN' ? 'Administrateur' : 'Contributeur'
})

const logout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
  emit('logout')
}
</script>

<template>
  <div class="w-[780px] bg-neu-base rounded-xl shadow-neu-out p-[40px]">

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
            <span class="text-[12px] text-txt-sec">ID utilisateur</span>
            <span class="text-[12px] font-mono font-semibold text-txt-main">#{{ user.id }}</span>
          </div>
          <div class="flex items-center justify-between">
            <span class="text-[12px] text-txt-sec">Email</span>
            <span class="text-[12px] font-semibold text-txt-main">{{ user.email }}</span>
          </div>
          <div class="flex items-center justify-between">
            <span class="text-[12px] text-txt-sec">Rôle</span>
            <span class="text-[12px] font-semibold text-txt-main">{{ user.role?.name }}</span>
          </div>
        </div>

        <button
          @click="showInfo = !showInfo"
          class="mt-4 text-[12px] text-primary hover:underline"
        >
          {{ showInfo ? 'Masquer' : 'Voir' }} le token JWT →
        </button>

        <div v-if="showInfo" class="mt-3 p-3 bg-neu-base rounded-lg shadow-neu-in">
          <p class="text-[10px] font-mono text-txt-sec break-all leading-relaxed">
            {{ $root?.$data?.token || localStorage.getItem('token') }}
          </p>
        </div>
      </div>
    </div>

    <!-- ── Actions rapides ──────────────────────────────── -->
    <div class="bg-neu-base rounded-xl shadow-neu-in p-6">
      <h3 class="text-[14px] font-bold text-txt-main mb-4">Actions rapides</h3>
      <div class="grid grid-cols-3 gap-4">

        <button class="flex flex-col items-center gap-2 p-4 rounded-xl bg-neu-base shadow-neu-btn
                       hover:shadow-neu-btn-hover hover:scale-[0.98] active:scale-95 transition-all duration-250">
          <svg class="w-6 h-6 text-primary" fill="none" stroke="currentColor" stroke-width="1.5" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" d="M15.75 6a3.75 3.75 0 11-7.5 0 3.75 3.75 0 017.5 0zM4.501 20.118a7.5 7.5 0 0114.998 0A17.933 17.933 0 0112 21.75c-2.676 0-5.216-.584-7.499-1.632z" />
          </svg>
          <span class="text-[12px] text-txt-sec font-medium">Mon profil</span>
        </button>

        <button class="flex flex-col items-center gap-2 p-4 rounded-xl bg-neu-base shadow-neu-btn
                       hover:shadow-neu-btn-hover hover:scale-[0.98] active:scale-95 transition-all duration-250">
          <svg class="w-6 h-6 text-primary" fill="none" stroke="currentColor" stroke-width="1.5" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" d="M16.5 10.5V6.75a4.5 4.5 0 10-9 0v3.75m-.75 11.25h10.5a2.25 2.25 0 002.25-2.25v-6.75a2.25 2.25 0 00-2.25-2.25H6.75a2.25 2.25 0 00-2.25 2.25v6.75a2.25 2.25 0 002.25 2.25z" />
          </svg>
          <span class="text-[12px] text-txt-sec font-medium">Changer MDP</span>
        </button>

        <button class="flex flex-col items-center gap-2 p-4 rounded-xl bg-neu-base shadow-neu-btn
                       hover:shadow-neu-btn-hover hover:scale-[0.98] active:scale-95 transition-all duration-250">
          <svg class="w-6 h-6 text-primary" fill="none" stroke="currentColor" stroke-width="1.5" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" d="M9.594 3.94c.09-.542.56-.94 1.11-.94h2.593c.55 0 1.02.398 1.11.94l.213 1.281c.063.374.313.686.645.87.074.04.147.083.22.127.324.196.72.257 1.075.124l1.217-.456a1.125 1.125 0 011.37.49l1.296 2.247a1.125 1.125 0 01-.26 1.431l-1.003.827c-.293.24-.438.613-.431.992a6.759 6.759 0 010 .255c-.007.378.138.75.43.99l1.005.828c.424.35.534.954.26 1.43l-1.298 2.247a1.125 1.125 0 01-1.369.491l-1.217-.456c-.355-.133-.75-.072-1.076.124a6.57 6.57 0 01-.22.128c-.331.183-.581.495-.644.869l-.213 1.28c-.09.543-.56.941-1.11.941h-2.594c-.55 0-1.02-.398-1.11-.94l-.213-1.281c-.062-.374-.312-.686-.644-.87a6.52 6.52 0 01-.22-.127c-.325-.196-.72-.257-1.076-.124l-1.217.456a1.125 1.125 0 01-1.369-.49l-1.297-2.247a1.125 1.125 0 01.26-1.431l1.004-.827c.292-.24.437-.613.43-.992a6.932 6.932 0 010-.255c.007-.378-.138-.75-.43-.99l-1.004-.828a1.125 1.125 0 01-.26-1.43l1.297-2.247a1.125 1.125 0 011.37-.491l1.216.456c.356.133.751.072 1.076-.124.072-.044.146-.087.22-.128.332-.183.582-.495.644-.869l.214-1.281z" />
            <path stroke-linecap="round" stroke-linejoin="round" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
          </svg>
          <span class="text-[12px] text-txt-sec font-medium">Paramètres</span>
        </button>

      </div>
    </div>

  </div>
</template>
