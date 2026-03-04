<script setup>
import { ref, onMounted, computed } from 'vue'
import AuthView from './components/AuthView.vue'
import DashboardView from './components/DashboardView.vue'
import ForgotPasswordView from './components/ForgotPasswordView.vue'
import { authApi } from './api/auth.js'

// ── Vues possibles : 'auth' | 'dashboard' | 'forgot' | 'reset' ──
const currentView = ref('auth')
const currentUser = ref(null)
const resetToken = ref(null)

// Détecte un token de reset dans l'URL (?token=xxx)
const detectResetToken = () => {
  const params = new URLSearchParams(window.location.search)
  const token = params.get('token')
  if (token) {
    resetToken.value = token
    currentView.value = 'reset'
  }
}

// Vérifie si une session est déjà active au chargement
const checkExistingSession = async () => {
  const stored = localStorage.getItem('user')
  const token = localStorage.getItem('token')
  if (!stored || !token) return

  try {
    await authApi.verifyToken()
    currentUser.value = JSON.parse(stored)
    currentView.value = 'dashboard'
  } catch {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }
}

onMounted(async () => {
  detectResetToken()
  if (currentView.value !== 'reset') {
    await checkExistingSession()
  }
})

const onLoggedIn = (user) => {
  currentUser.value = user
  currentView.value = 'dashboard'
}

const onLogout = () => {
  currentUser.value = null
  currentView.value = 'auth'
}

const goToForgot = () => {
  currentView.value = 'forgot'
}

const goToLogin = () => {
  currentView.value = 'auth'
  resetToken.value = null
}
</script>

<template>
  <div>
    <div id="g_id_onload"
      data-client_id="124099044979-bre5c1uqev8q9cipnmp8vh5dnjthnafk.apps.googleusercontent.com"
      data-callback="handleGoogleLogin"
      data-auto_prompt="false">
    </div>

    <transition name="fade" mode="out-in">

      <!-- AUTH : Login / Register -->
      <AuthView
        v-if="currentView === 'auth'"
        @logged-in="onLoggedIn"
        @forgot-password="goToForgot"
      />

      <!-- DASHBOARD : utilisateur connecté -->
      <DashboardView
        v-else-if="currentView === 'dashboard'"
        :user="currentUser"
        @logout="onLogout"
      />

      <!-- MOT DE PASSE OUBLIÉ (sans token = demande d'email) -->
      <ForgotPasswordView
        v-else-if="currentView === 'forgot'"
        @back-to-login="goToLogin"
      />

      <!-- RESET PASSWORD (avec token dans URL) -->
      <ForgotPasswordView
        v-else-if="currentView === 'reset'"
        :reset-token="resetToken"
        @back-to-login="goToLogin"
      />

    </transition>
  </div>
</template>

<style>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease, transform 0.2s ease;
}
.fade-enter-from {
  opacity: 0;
  transform: translateY(8px);
}
.fade-leave-to {
  opacity: 0;
  transform: translateY(-8px);
}
</style>
