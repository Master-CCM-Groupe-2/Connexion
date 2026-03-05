<script setup>
import { ref, onMounted } from 'vue'
import AuthView from './components/AuthView.vue'
import DashboardView from './components/DashboardView.vue'
import ForgotPasswordView from './components/ForgotPasswordView.vue'
import { authApi } from './api/auth.js'

const currentView = ref('auth')
const currentUser = ref(null)
const resetToken = ref(null)

// Client ID depuis variable Vite (défini dans .env.local)
const googleClientId = import.meta.env.VITE_GOOGLE_CLIENT_ID

const detectResetToken = () => {
  const params = new URLSearchParams(window.location.search)
  const token = params.get('token')
  if (token) {
    resetToken.value = token
    currentView.value = 'reset'
  }
}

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
</script>

<template>
  <div>
    <!-- g_id_onload global — le SDK Google initialise ici avec le bon client ID -->
    <div
      id="g_id_onload"
      :data-client_id="googleClientId"
      data-callback="handleGoogleLogin"
      data-auto_prompt="false"
    ></div>

    <transition name="fade" mode="out-in">
    <AuthView
      v-if="currentView === 'auth'"
      @logged-in="onLoggedIn"
      @forgot-password="currentView = 'forgot'"
    />
    <DashboardView
      v-else-if="currentView === 'dashboard'"
      :user="currentUser"
      @logout="onLogout"
    />
    <ForgotPasswordView
      v-else-if="currentView === 'forgot'"
      @back-to-login="currentView = 'auth'"
    />
    <ForgotPasswordView
      v-else-if="currentView === 'reset'"
      :reset-token="resetToken"
      @back-to-login="currentView = 'auth'; resetToken = null"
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
