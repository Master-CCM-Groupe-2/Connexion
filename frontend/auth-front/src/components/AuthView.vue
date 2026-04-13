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
        <div
          class="g_id_signin"
          data-type="icon"
          data-shape="circle"
          data-theme="outline"
          data-size="large"
        ></div>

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

        <div
          class="g_id_signin"
          data-type="icon"
          data-shape="circle"
          data-theme="outline"
          data-size="large"
        ></div>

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
