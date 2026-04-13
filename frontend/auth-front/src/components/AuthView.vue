<script setup>
import { ref, onMounted } from 'vue'
import { authApi } from '../api/auth.js'

const emit = defineEmits(['logged-in', 'forgot-password'])

const isSignUpMode = ref(false)
const isMoving = ref(false)

const loginData = ref({ email: '', password: '' })
const registerData = ref({ pseudo: '', email: '', password: '' })

const loginError = ref('')
const registerError = ref('')
const loading = ref(false)

// Client ID lu depuis la variable d'environnement Vite
const googleClientId = import.meta.env.VITE_GOOGLE_CLIENT_ID

const toggleMode = () => {
  isMoving.value = true
  loginError.value = ''
  registerError.value = ''
  setTimeout(() => (isMoving.value = false), 1500)
  isSignUpMode.value = !isSignUpMode.value
}

const handleLogin = async () => {
  loginError.value = ''
  loading.value = true
  try {
    const data = await authApi.login(loginData.value.email, loginData.value.password)
    localStorage.setItem('token', data.token)
    localStorage.setItem('user', JSON.stringify(data.user))
    emit('logged-in', data.user)
  } catch (e) {
    loginError.value = e.message
  } finally {
    loading.value = false
  }
}

const handleGoogleButtonClick = () => {
  // Déclenche le popup Google Sign-In via le SDK déjà chargé
  if (window.google?.accounts?.id) {
    window.google.accounts.id.prompt()
  } else {
    loginError.value = 'SDK Google non chargé, réessaie dans un instant.'
  }
}

const handleRegister = async () => {
  registerError.value = ''
  loading.value = true
  try {
    const data = await authApi.register(
      registerData.value.pseudo,
      registerData.value.email,
      registerData.value.password
    )
    localStorage.setItem('token', data.token)
    localStorage.setItem('user', JSON.stringify(data.user))
    emit('logged-in', data.user)
  } catch (e) {
    registerError.value = e.message
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  window.handleGoogleLogin = async (response) => {
    try {
      const data = await authApi.googleLogin(response.credential)
      localStorage.setItem('token', data.token)
      localStorage.setItem('user', JSON.stringify(data.user))
      emit('logged-in', data.user)
    } catch (e) {
      loginError.value = 'Erreur Google Auth : ' + e.message
    }
  }
})
</script>

<template>
  <div
    class="relative w-[1000px] min-w-[1000px] h-[600px] p-[25px] bg-neu-base rounded-xl overflow-hidden shadow-neu-out
           xl:scale-75 lg:scale-60 md:scale-50 sm:scale-40 transition-transform duration-500"
  >
    <!-- ── Panneau INSCRIPTION ─────────────────────────────── -->
    <div
      class="absolute top-0 w-[600px] h-full p-[25px] bg-neu-base flex justify-center items-center transition-all duration-[1250ms] z-[100]"
      :class="isSignUpMode ? 'left-0 origin-right' : 'left-[calc(100%-600px)]'"
    >
      <form class="flex flex-col justify-center items-center w-full h-full" @submit.prevent="handleRegister">
        <h2 class="text-[34px] font-bold leading-[3] text-txt-main">Créer un compte</h2>

        <!-- Google Sign-In button — rendu par le SDK Google -->
        <div
          :data-client_id="googleClientId"
          data-callback="handleGoogleLogin"
          data-auto_prompt="false"
          id="g_id_onload_register"
        ></div>
        <!-- Bouton Google custom — remplace les divs g_id_signin -->
        <button
          type="button"
          @click="handleGoogleButtonClick"
          class="w-[44px] h-[44px] rounded-full bg-white flex items-center justify-center
                shadow-neu-btn hover:shadow-neu-btn-hover hover:scale-[0.985]
                active:scale-95 transition-all duration-250 border border-gray-200"
        >
          <svg width="20" height="20" viewBox="0 0 48 48">
            <path fill="#EA4335" d="M24 9.5c3.54 0 6.71 1.22 9.21 3.6l6.85-6.85C35.9 2.38 30.47 0 24 0 14.62 0 6.51 5.38 2.56 13.22l7.98 6.19C12.43 13.72 17.74 9.5 24 9.5z"/>
            <path fill="#4285F4" d="M46.98 24.55c0-1.57-.15-3.09-.38-4.55H24v9.02h12.94c-.58 2.96-2.26 5.48-4.78 7.18l7.73 6c4.51-4.18 7.09-10.36 7.09-17.65z"/>
            <path fill="#FBBC05" d="M10.53 28.59c-.48-1.45-.76-2.99-.76-4.59s.27-3.14.76-4.59l-7.98-6.19C.92 16.46 0 20.12 0 24c0 3.88.92 7.54 2.56 10.78l7.97-6.19z"/>
            <path fill="#34A853" d="M24 48c6.48 0 11.93-2.13 15.89-5.81l-7.73-6c-2.18 1.48-4.97 2.31-8.16 2.31-6.26 0-11.57-4.22-13.47-9.91l-7.98 6.19C6.51 42.62 14.62 48 24 48z"/>
            <path fill="none" d="M0 0h48v48H0z"/>
          </svg>
        </button>

        <span class="mt-[20px] mb-[12px] text-[13px]">ou utilise ton email</span>

        <input
          class="w-[350px] h-[40px] my-1 pl-[25px] text-[13px] border-none outline-none bg-neu-base rounded-lg
                 shadow-neu-in focus:shadow-neu-in-focus transition-all duration-250 placeholder-gray-400"
          type="text" placeholder="Pseudo" v-model="registerData.pseudo" required
        />
        <input
          class="w-[350px] h-[40px] my-1 pl-[25px] text-[13px] border-none outline-none bg-neu-base rounded-lg
                 shadow-neu-in focus:shadow-neu-in-focus transition-all duration-250 placeholder-gray-400"
          type="email" placeholder="Email" v-model="registerData.email" required
        />
        <input
          class="w-[350px] h-[40px] my-1 pl-[25px] text-[13px] border-none outline-none bg-neu-base rounded-lg
                 shadow-neu-in focus:shadow-neu-in-focus transition-all duration-250 placeholder-gray-400"
          type="password" placeholder="Mot de passe (8 car. min)" v-model="registerData.password" required
        />

        <p v-if="registerError" class="mt-2 text-red-500 text-[12px] max-w-[350px] text-center">
          {{ registerError }}
        </p>

        <button
          :disabled="loading"
          class="w-[180px] h-[50px] rounded-[25px] mt-[30px] font-bold text-[14px] tracking-[1.15px]
                 bg-primary text-neu-light shadow-neu-btn hover:shadow-neu-btn-hover hover:scale-[0.985]
                 active:scale-95 transition-all duration-250 disabled:opacity-60 disabled:cursor-not-allowed"
        >
          {{ loading ? '...' : "S'INSCRIRE" }}
        </button>
      </form>
    </div>

    <!-- ── Panneau CONNEXION ───────────────────────────────── -->
    <div
      class="absolute top-0 w-[600px] h-full p-[25px] bg-neu-base flex justify-center items-center transition-all duration-[1250ms]"
      :class="isSignUpMode ? 'left-0 origin-right z-[200]' : 'left-[calc(100%-600px)] z-0'"
    >
      <form class="flex flex-col justify-center items-center w-full h-full" @submit.prevent="handleLogin">
        <h2 class="text-[34px] font-bold leading-[3] text-txt-main">Se connecter</h2>

        <!-- Bouton Google custom — remplace les divs g_id_signin -->
        <button
          type="button"
          @click="handleGoogleButtonClick"
          class="w-[44px] h-[44px] rounded-full bg-white flex items-center justify-center
                shadow-neu-btn hover:shadow-neu-btn-hover hover:scale-[0.985]
                active:scale-95 transition-all duration-250 border border-gray-200"
        >
          <svg width="20" height="20" viewBox="0 0 48 48">
            <path fill="#EA4335" d="M24 9.5c3.54 0 6.71 1.22 9.21 3.6l6.85-6.85C35.9 2.38 30.47 0 24 0 14.62 0 6.51 5.38 2.56 13.22l7.98 6.19C12.43 13.72 17.74 9.5 24 9.5z"/>
            <path fill="#4285F4" d="M46.98 24.55c0-1.57-.15-3.09-.38-4.55H24v9.02h12.94c-.58 2.96-2.26 5.48-4.78 7.18l7.73 6c4.51-4.18 7.09-10.36 7.09-17.65z"/>
            <path fill="#FBBC05" d="M10.53 28.59c-.48-1.45-.76-2.99-.76-4.59s.27-3.14.76-4.59l-7.98-6.19C.92 16.46 0 20.12 0 24c0 3.88.92 7.54 2.56 10.78l7.97-6.19z"/>
            <path fill="#34A853" d="M24 48c6.48 0 11.93-2.13 15.89-5.81l-7.73-6c-2.18 1.48-4.97 2.31-8.16 2.31-6.26 0-11.57-4.22-13.47-9.91l-7.98 6.19C6.51 42.62 14.62 48 24 48z"/>
            <path fill="none" d="M0 0h48v48H0z"/>
          </svg>
        </button>

        <span class="mt-[20px] mb-[12px] text-[13px]">ou utilise ton email</span>

        <input
          class="w-[350px] h-[40px] my-1 pl-[25px] text-[13px] border-none outline-none bg-neu-base rounded-lg
                 shadow-neu-in focus:shadow-neu-in-focus transition-all duration-250 placeholder-gray-400"
          type="email" placeholder="Email" v-model="loginData.email" required
        />
        <input
          class="w-[350px] h-[40px] my-1 pl-[25px] text-[13px] border-none outline-none bg-neu-base rounded-lg
                 shadow-neu-in focus:shadow-neu-in-focus transition-all duration-250 placeholder-gray-400"
          type="password" placeholder="Mot de passe" v-model="loginData.password" required
        />

        <p v-if="loginError" class="mt-2 text-red-500 text-[12px] max-w-[350px] text-center">
          {{ loginError }}
        </p>

        <button
          type="button"
          class="text-txt-main text-[13px] mt-[16px] border-b border-txt-sec leading-loose cursor-pointer hover:text-primary transition-colors"
          @click="emit('forgot-password')"
        >
          Mot de passe oublié ?
        </button>

        <button
          :disabled="loading"
          class="w-[180px] h-[50px] rounded-[25px] mt-[20px] font-bold text-[14px] tracking-[1.15px]
                 bg-primary text-neu-light shadow-neu-btn hover:shadow-neu-btn-hover hover:scale-[0.985]
                 active:scale-95 transition-all duration-250 disabled:opacity-60 disabled:cursor-not-allowed"
        >
          {{ loading ? '...' : 'SE CONNECTER' }}
        </button>
      </form>
    </div>

    <!-- ── Panneau glissant ────────────────────────────────── -->
    <div
      class="absolute top-0 h-full w-[400px] p-[50px] z-[200] bg-neu-base overflow-hidden shadow-neu-switch transition-all duration-[1250ms]"
      :class="[
        isSignUpMode ? 'left-[calc(100%-400px)] origin-left' : 'left-0',
        isMoving ? 'animate-gx' : ''
      ]"
    >
      <div
        class="absolute w-[500px] h-[500px] rounded-full bg-neu-base shadow-neu-circle -bottom-[60%] -left-[60%] transition-all duration-[1250ms]"
        :class="isSignUpMode ? 'left-[60%] top-[-30%] w-[300px] h-[300px]' : ''"
      ></div>
      <div
        class="absolute w-[300px] h-[300px] rounded-full bg-neu-base shadow-neu-circle top-[-30%] left-[60%] transition-all duration-[1250ms]"
        :class="isSignUpMode ? 'left-[-60%] bottom-[-60%] w-[500px] h-[500px] top-auto' : ''"
      ></div>

      <div
        class="absolute left-0 top-0 h-full w-[400px] p-[50px] flex flex-col justify-center items-center transition-all duration-[1250ms]"
        :class="isSignUpMode ? 'invisible opacity-0' : 'visible opacity-100'"
      >
        <h2 class="text-[34px] font-bold leading-[3] text-txt-main">Bon retour !</h2>
        <p class="text-[14px] tracking-wider text-center leading-[1.6]">
          Tu as déjà un compte ? Connecte-toi pour continuer.
        </p>
        <button
          @click="toggleMode"
          class="w-[180px] h-[50px] rounded-[25px] mt-[50px] font-bold text-[14px] tracking-[1.15px]
                 bg-primary text-neu-light shadow-neu-btn hover:shadow-neu-btn-hover hover:scale-[0.985]
                 active:scale-95 transition-all duration-250"
        >
          SE CONNECTER
        </button>
      </div>

      <div
        class="absolute left-0 top-0 h-full w-[400px] p-[50px] flex flex-col justify-center items-center transition-all duration-[1250ms]"
        :class="!isSignUpMode ? 'invisible opacity-0' : 'visible opacity-100'"
      >
        <h2 class="text-[34px] font-bold leading-[3] text-txt-main">Bonjour !</h2>
        <p class="text-[14px] tracking-wider text-center leading-[1.6]">
          Pas encore de compte ? Rejoins-nous en quelques secondes.
        </p>
        <button
          @click="toggleMode"
          class="w-[180px] h-[50px] rounded-[25px] mt-[50px] font-bold text-[14px] tracking-[1.15px]
                 bg-primary text-neu-light shadow-neu-btn hover:shadow-neu-btn-hover hover:scale-[0.985]
                 active:scale-95 transition-all duration-250"
        >
          S'INSCRIRE
        </button>
      </div>
    </div>
  </div>
</template>
