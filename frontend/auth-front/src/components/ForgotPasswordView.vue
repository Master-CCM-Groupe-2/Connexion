<script setup>
import { ref, onMounted } from 'vue'
import { authApi } from '../api/auth.js'

const props = defineProps({
  resetToken: { type: String, default: null },
})

const emit = defineEmits(['back-to-login'])

// ── Mode : 'request' | 'sent' | 'reset' | 'success' ─────────
const mode = ref(props.resetToken ? 'reset' : 'request')

const email = ref('')
const newPassword = ref('')
const confirmPassword = ref('')
const loading = ref(false)
const error = ref('')
const tokenValid = ref(false)
const tokenChecked = ref(false)

// Vérifie le token dès le montage si on en a un
onMounted(async () => {
  if (props.resetToken) {
    try {
      await authApi.validateResetToken(props.resetToken)
      tokenValid.value = true
    } catch {
      tokenValid.value = false
    } finally {
      tokenChecked.value = true
    }
  }
})

const requestReset = async () => {
  error.value = ''
  if (!email.value.trim()) {
    error.value = 'Saisis ton adresse email.'
    return
  }
  loading.value = true
  try {
    await authApi.requestPasswordReset(email.value)
    mode.value = 'sent'
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}

const resetPassword = async () => {
  error.value = ''
  if (newPassword.value.length < 8) {
    error.value = 'Le mot de passe doit contenir au moins 8 caractères.'
    return
  }
  if (newPassword.value !== confirmPassword.value) {
    error.value = 'Les mots de passe ne correspondent pas.'
    return
  }
  loading.value = true
  try {
    await authApi.resetPassword(props.resetToken, newPassword.value)
    mode.value = 'success'
    // Nettoie l'URL
    window.history.replaceState({}, document.title, window.location.pathname)
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="w-[480px] bg-neu-base rounded-xl shadow-neu-out p-[50px] flex flex-col items-center">

    <!-- ── Demande de reset ──────────────────────────────── -->
    <template v-if="mode === 'request'">
      <div class="w-12 h-12 rounded-full bg-neu-base shadow-neu-btn flex items-center justify-center mb-6">
        <svg class="w-5 h-5 text-primary" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" d="M16.5 10.5V6.75a4.5 4.5 0 10-9 0v3.75m-.75 11.25h10.5a2.25 2.25 0 002.25-2.25v-6.75a2.25 2.25 0 00-2.25-2.25H6.75a2.25 2.25 0 00-2.25 2.25v6.75a2.25 2.25 0 002.25 2.25z" />
        </svg>
      </div>

      <h2 class="text-[26px] font-bold text-txt-main mb-2">Mot de passe oublié ?</h2>
      <p class="text-[13px] text-txt-sec text-center mb-8 leading-relaxed">
        Saisis ton email et on t'envoie un lien pour réinitialiser ton mot de passe.
      </p>

      <input
        class="w-full h-[44px] pl-[20px] text-[13px] border-none outline-none bg-neu-base rounded-lg
               shadow-neu-in focus:shadow-neu-in-focus transition-all duration-250 placeholder-gray-400"
        type="email"
        placeholder="ton@email.com"
        v-model="email"
        @keyup.enter="requestReset"
      />

      <p v-if="error" class="mt-3 text-red-500 text-[12px] text-center">{{ error }}</p>

      <button
        :disabled="loading"
        @click="requestReset"
        class="w-full h-[48px] rounded-[24px] mt-6 font-bold text-[14px] tracking-[1.15px]
               bg-primary text-neu-light shadow-neu-btn hover:shadow-neu-btn-hover
               hover:scale-[0.985] active:scale-95 transition-all duration-250
               disabled:opacity-60 disabled:cursor-not-allowed"
      >
        {{ loading ? 'Envoi...' : 'ENVOYER LE LIEN' }}
      </button>

      <button
        @click="emit('back-to-login')"
        class="mt-5 text-[13px] text-txt-sec hover:text-primary transition-colors flex items-center gap-1"
      >
        <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" d="M10.5 19.5L3 12m0 0l7.5-7.5M3 12h18" />
        </svg>
        Retour à la connexion
      </button>
    </template>

    <!-- ── Email envoyé ──────────────────────────────────── -->
    <template v-else-if="mode === 'sent'">
      <div class="w-16 h-16 rounded-full bg-neu-base shadow-neu-btn flex items-center justify-center mb-6">
        <svg class="w-7 h-7 text-green-500" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" d="M21.75 6.75v10.5a2.25 2.25 0 01-2.25 2.25h-15a2.25 2.25 0 01-2.25-2.25V6.75m19.5 0A2.25 2.25 0 0019.5 4.5h-15a2.25 2.25 0 00-2.25 2.25m19.5 0v.243a2.25 2.25 0 01-1.07 1.916l-7.5 4.615a2.25 2.25 0 01-2.36 0L3.32 8.91a2.25 2.25 0 01-1.07-1.916V6.75" />
        </svg>
      </div>

      <h2 class="text-[24px] font-bold text-txt-main mb-2">Email envoyé !</h2>
      <p class="text-[13px] text-txt-sec text-center leading-relaxed mb-2">
        Si <strong class="text-txt-main">{{ email }}</strong> est bien enregistré, tu vas recevoir un lien de réinitialisation.
      </p>
      <p class="text-[12px] text-txt-sec text-center leading-relaxed mb-8">
        Pense à vérifier tes spams. Le lien est valable <strong class="text-txt-main">1 heure</strong>.
      </p>

      <button
        @click="emit('back-to-login')"
        class="w-full h-[48px] rounded-[24px] font-bold text-[14px] tracking-[1.15px]
               bg-primary text-neu-light shadow-neu-btn hover:shadow-neu-btn-hover
               hover:scale-[0.985] active:scale-95 transition-all duration-250"
      >
        RETOUR À LA CONNEXION
      </button>
    </template>

    <!-- ── Reset password (token dans URL) ───────────────── -->
    <template v-else-if="mode === 'reset'">
      <!-- Token en cours de vérification -->
      <div v-if="!tokenChecked" class="flex flex-col items-center gap-4">
        <div class="w-8 h-8 border-2 border-primary border-t-transparent rounded-full animate-spin"></div>
        <p class="text-[13px] text-txt-sec">Vérification du lien...</p>
      </div>

      <!-- Token invalide -->
      <template v-else-if="!tokenValid">
        <div class="w-14 h-14 rounded-full bg-neu-base shadow-neu-btn flex items-center justify-center mb-5">
          <svg class="w-6 h-6 text-red-400" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" d="M12 9v3.75m-9.303 3.376c-.866 1.5.217 3.374 1.948 3.374h14.71c1.73 0 2.813-1.874 1.948-3.374L13.949 3.378c-.866-1.5-3.032-1.5-3.898 0L2.697 16.126zM12 15.75h.007v.008H12v-.008z" />
          </svg>
        </div>
        <h2 class="text-[22px] font-bold text-txt-main mb-2">Lien invalide</h2>
        <p class="text-[13px] text-txt-sec text-center leading-relaxed mb-8">
          Ce lien est expiré ou déjà utilisé. Fais une nouvelle demande.
        </p>
        <button
          @click="mode = 'request'"
          class="w-full h-[48px] rounded-[24px] font-bold text-[14px] tracking-[1.15px]
                 bg-primary text-neu-light shadow-neu-btn hover:shadow-neu-btn-hover
                 hover:scale-[0.985] active:scale-95 transition-all duration-250"
        >
          NOUVELLE DEMANDE
        </button>
      </template>

      <!-- Token valide — formulaire reset -->
      <template v-else>
        <div class="w-12 h-12 rounded-full bg-neu-base shadow-neu-btn flex items-center justify-center mb-6">
          <svg class="w-5 h-5 text-primary" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" d="M16.5 10.5V6.75a4.5 4.5 0 10-9 0v3.75m-.75 11.25h10.5a2.25 2.25 0 002.25-2.25v-6.75a2.25 2.25 0 00-2.25-2.25H6.75a2.25 2.25 0 00-2.25 2.25v6.75a2.25 2.25 0 002.25 2.25z" />
          </svg>
        </div>

        <h2 class="text-[26px] font-bold text-txt-main mb-2">Nouveau mot de passe</h2>
        <p class="text-[13px] text-txt-sec text-center mb-8">Minimum 8 caractères.</p>

        <input
          class="w-full h-[44px] pl-[20px] text-[13px] border-none outline-none bg-neu-base rounded-lg
                 shadow-neu-in focus:shadow-neu-in-focus transition-all duration-250 placeholder-gray-400 mb-3"
          type="password"
          placeholder="Nouveau mot de passe"
          v-model="newPassword"
        />
        <input
          class="w-full h-[44px] pl-[20px] text-[13px] border-none outline-none bg-neu-base rounded-lg
                 shadow-neu-in focus:shadow-neu-in-focus transition-all duration-250 placeholder-gray-400"
          type="password"
          placeholder="Confirmer le mot de passe"
          v-model="confirmPassword"
          @keyup.enter="resetPassword"
        />

        <p v-if="error" class="mt-3 text-red-500 text-[12px] text-center">{{ error }}</p>

        <button
          :disabled="loading"
          @click="resetPassword"
          class="w-full h-[48px] rounded-[24px] mt-6 font-bold text-[14px] tracking-[1.15px]
                 bg-primary text-neu-light shadow-neu-btn hover:shadow-neu-btn-hover
                 hover:scale-[0.985] active:scale-95 transition-all duration-250
                 disabled:opacity-60 disabled:cursor-not-allowed"
        >
          {{ loading ? 'Mise à jour...' : 'RÉINITIALISER' }}
        </button>
      </template>
    </template>

    <!-- ── Succès reset ──────────────────────────────────── -->
    <template v-else-if="mode === 'success'">
      <div class="w-16 h-16 rounded-full bg-neu-base shadow-neu-btn flex items-center justify-center mb-6">
        <svg class="w-7 h-7 text-green-500" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" d="M9 12.75L11.25 15 15 9.75M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
        </svg>
      </div>

      <h2 class="text-[24px] font-bold text-txt-main mb-2">Mot de passe mis à jour !</h2>
      <p class="text-[13px] text-txt-sec text-center leading-relaxed mb-8">
        Tu peux maintenant te connecter avec ton nouveau mot de passe.
      </p>

      <button
        @click="emit('back-to-login')"
        class="w-full h-[48px] rounded-[24px] font-bold text-[14px] tracking-[1.15px]
               bg-primary text-neu-light shadow-neu-btn hover:shadow-neu-btn-hover
               hover:scale-[0.985] active:scale-95 transition-all duration-250"
      >
        SE CONNECTER
      </button>
    </template>

  </div>
</template>
