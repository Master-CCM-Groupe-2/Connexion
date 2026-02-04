<script setup>
import { ref, onMounted } from 'vue';

// --- CONFIGURATION ---
const API_URL = "http://localhost:8081/api/users"; // Ton backend Java

// --- ÉTATS REACTIFS (Pour l'animation et les formulaires) ---
const isSignUpMode = ref(false); // Est-ce qu'on est sur l'écran inscription ?
const isMoving = ref(false);     // Est-ce que l'animation est en cours ?

// Données des formulaires
const loginData = ref({ email: '', password: '' });
const registerData = ref({ prenom: '', email: '', password: '' });

// --- LOGIQUE D'ANIMATION (Traduction de ton login_animation.js) ---
const toggleMode = () => {
  isMoving.value = true;
  setTimeout(() => {
    isMoving.value = false;
  }, 1500);

  isSignUpMode.value = !isSignUpMode.value;
};


const handleLogin = async () => {
  try {
    const response = await fetch(`${API_URL}/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(loginData.value)
    });
    const data = await response.json();

    if (response.ok) {
      alert("Connexion réussie !");
      localStorage.setItem('token', data.token);
      // Redirection ou autre action ici
    } else {
      alert("Erreur : " + (data.error || "Login échoué"));
    }
  } catch (err) {
    console.error(err);
    alert("Erreur serveur");
  }
};

const handleRegister = async () => {
  try {
    const response = await fetch(`${API_URL}/register`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(registerData.value)
    });
    const data = await response.json();

    if (response.ok) {
      alert("Compte créé ! Bienvenue " + data.user.prenom);
      localStorage.setItem('token', data.token);
    } else {
      alert("Erreur : " + (data.error || "Problème inconnu"));
    }
  } catch (err) {
    console.error(err);
    alert("Erreur serveur");
  }
};

// --- GOOGLE AUTH ---
// On doit charger le script Google une fois le composant monté
onMounted(() => {
  // Fonction globale appelée par Google
  window.handleGoogleLogin = (response) => {
    const idToken = response.credential;
    fetch(`${API_URL}/auth/google`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ idToken })
    })
    .then(res => res.json())
    .then(data => {
        if (data.token) {
            alert("Connecté via Google !");
            localStorage.setItem('token', data.token);
        } else {
            alert("Erreur Google Auth");
        }
    })
    .catch(err => console.error(err));
  };
});
</script>

<template>
  <div class="relative w-[1000px] min-w-[1000px] h-[600px] p-[25px] bg-neu-base rounded-xl overflow-hidden shadow-neu-out
              xl:scale-75 lg:scale-60 md:scale-50 sm:scale-40 transition-transform duration-500">

    <div class="absolute top-0 w-[600px] h-full p-[25px] bg-neu-base flex justify-center items-center transition-all duration-[1250ms] z-[100]"
         :class="isSignUpMode ? 'left-0 origin-right' : 'left-[calc(100%-600px)]'">

      <form class="flex flex-col justify-center items-center w-full h-full" @submit.prevent="handleRegister">
        <h2 class="text-[34px] font-bold leading-[3] text-txt-main">Create Account</h2>

        <div class="flex justify-center items-center">
          <div id="g_id_onload"
              data-client_id="1058049854172-c3lb2pvvp3ltop081r6tt73s2edguk8i.apps.googleusercontent.com"
              data-callback="handleGoogleLogin"
              data-auto_prompt="false">
          </div>

          <button type="button"
                  class="w-[50px] h-[50px] rounded-full bg-neu-base shadow-neu-btn flex justify-center items-center hover:shadow-neu-btn-hover hover:scale-[0.985] active:scale-95 transition-all duration-250"
                  @click="triggerGoogleLogin">

              <svg class="w-6 h-6" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 48 48">
                  <path fill="#FFC107" d="M43.611,20.083H42V20H24v8h11.303c-1.649,4.657-6.08,8-11.303,8c-6.627,0-12-5.373-12-12c0-6.627,5.373-12,12-12c3.059,0,5.842,1.154,7.961,3.039l5.657-5.657C34.046,6.053,29.268,4,24,4C12.955,4,4,12.955,4,24c0,11.045,8.955,20,20,20c11.045,0,20-8.955,20-20C44,22.659,43.862,21.35,43.611,20.083z"/>
                  <path fill="#FF3D00" d="M6.306,14.691l6.571,4.819C14.655,15.108,18.961,12,24,12c3.059,0,5.842,1.154,7.961,3.039l5.657-5.657C34.046,6.053,29.268,4,24,4C16.318,4,9.656,8.337,6.306,14.691z"/>
                  <path fill="#4CAF50" d="M24,44c5.166,0,9.86-1.977,13.409-5.192l-6.19-5.238C29.211,35.091,26.715,36,24,36c-5.202,0-9.619-3.317-11.283-7.946l-6.522,5.025C9.505,39.556,16.227,44,24,44z"/>
                  <path fill="#1976D2" d="M43.611,20.083H42V20H24v8h11.303c-0.792,2.237-2.231,4.166-4.087,5.571c0.001-0.001,0.002-0.001,0.003-0.002l6.19,5.238C36.971,39.205,44,34,44,24C44,22.659,43.862,21.35,43.611,20.083z"/>
              </svg>
          </button>
      </div>

        <span class="mt-[30px] mb-[12px]">or use email for registration</span>

        <input class="w-[350px] h-[40px] my-1 pl-[25px] text-[13px] border-none outline-none bg-neu-base rounded-lg
                      shadow-neu-in focus:shadow-neu-in-focus transition-all duration-250 placeholder-gray-400"
               type="text" placeholder="Name" v-model="registerData.prenom" required />
        <input class="w-[350px] h-[40px] my-1 pl-[25px] text-[13px] border-none outline-none bg-neu-base rounded-lg
                      shadow-neu-in focus:shadow-neu-in-focus transition-all duration-250 placeholder-gray-400"
               type="text" placeholder="Email" v-model="registerData.email" required />
        <input class="w-[350px] h-[40px] my-1 pl-[25px] text-[13px] border-none outline-none bg-neu-base rounded-lg
                      shadow-neu-in focus:shadow-neu-in-focus transition-all duration-250 placeholder-gray-400"
               type="password" placeholder="Password" v-model="registerData.password" required />

        <button class="w-[180px] h-[50px] rounded-[25px] mt-[50px] font-bold text-[14px] tracking-[1.15px] bg-primary text-neu-light
                       shadow-neu-btn hover:shadow-neu-btn-hover hover:scale-[0.985] active:scale-95 transition-all duration-250">
          SIGN UP
        </button>
      </form>
    </div>

    <div class="absolute top-0 w-[600px] h-full p-[25px] bg-neu-base flex justify-center items-center transition-all duration-[1250ms]"
         :class="isSignUpMode ? 'left-0 origin-right z-[200]' : 'left-[calc(100%-600px)] z-0'">

      <form class="flex flex-col justify-center items-center w-full h-full" @submit.prevent="handleLogin">
        <h2 class="text-[34px] font-bold leading-[3] text-txt-main">Sign in to Website</h2>
        <button type="button"
                class="w-[50px] h-[50px] rounded-full bg-neu-base shadow-neu-btn flex justify-center items-center hover:shadow-neu-btn-hover hover:scale-[0.985] active:scale-95 transition-all duration-250"
                @click="triggerGoogleLogin">

            <svg class="w-6 h-6" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 48 48">
                <path fill="#FFC107" d="M43.611,20.083H42V20H24v8h11.303c-1.649,4.657-6.08,8-11.303,8c-6.627,0-12-5.373-12-12c0-6.627,5.373-12,12-12c3.059,0,5.842,1.154,7.961,3.039l5.657-5.657C34.046,6.053,29.268,4,24,4C12.955,4,4,12.955,4,24c0,11.045,8.955,20,20,20c11.045,0,20-8.955,20-20C44,22.659,43.862,21.35,43.611,20.083z"/>
                <path fill="#FF3D00" d="M6.306,14.691l6.571,4.819C14.655,15.108,18.961,12,24,12c3.059,0,5.842,1.154,7.961,3.039l5.657-5.657C34.046,6.053,29.268,4,24,4C16.318,4,9.656,8.337,6.306,14.691z"/>
                <path fill="#4CAF50" d="M24,44c5.166,0,9.86-1.977,13.409-5.192l-6.19-5.238C29.211,35.091,26.715,36,24,36c-5.202,0-9.619-3.317-11.283-7.946l-6.522,5.025C9.505,39.556,16.227,44,24,44z"/>
                <path fill="#1976D2" d="M43.611,20.083H42V20H24v8h11.303c-0.792,2.237-2.231,4.166-4.087,5.571c0.001-0.001,0.002-0.001,0.003-0.002l6.19,5.238C36.971,39.205,44,34,44,24C44,22.659,43.862,21.35,43.611,20.083z"/>
            </svg>
        </button>
        <span class="mt-[30px] mb-[12px]">or use your email account</span>

        <input class="w-[350px] h-[40px] my-1 pl-[25px] text-[13px] border-none outline-none bg-neu-base rounded-lg
                      shadow-neu-in focus:shadow-neu-in-focus transition-all duration-250 placeholder-gray-400"
               type="text" placeholder="Email" v-model="loginData.email" required />
        <input class="w-[350px] h-[40px] my-1 pl-[25px] text-[13px] border-none outline-none bg-neu-base rounded-lg
                      shadow-neu-in focus:shadow-neu-in-focus transition-all duration-250 placeholder-gray-400"
               type="password" placeholder="Password" v-model="loginData.password" required />

        <a class="text-txt-main text-[15px] mt-[25px] border-b border-txt-sec leading-loose cursor-pointer">Forgot your password?</a>

        <button class="w-[180px] h-[50px] rounded-[25px] mt-[50px] font-bold text-[14px] tracking-[1.15px] bg-primary text-neu-light
                       shadow-neu-btn hover:shadow-neu-btn-hover hover:scale-[0.985] active:scale-95 transition-all duration-250">
          SIGN IN
        </button>
      </form>
    </div>

    <div class="absolute top-0 h-full w-[400px] p-[50px] z-[200] bg-neu-base overflow-hidden shadow-neu-switch transition-all duration-[1250ms]"
        :class="[
            isSignUpMode ? 'left-[calc(100%-400px)] origin-left' : 'left-0',
            isMoving ? 'animate-gx' : ''
        ]">

      <div class="absolute w-[500px] h-[500px] rounded-full bg-neu-base shadow-neu-circle -bottom-[60%] -left-[60%] transition-all duration-[1250ms]"
          :class="isSignUpMode ? 'left-[60%] top-[-30%] w-[300px] h-[300px]' : ''"></div>

      <div class="absolute w-[300px] h-[300px] rounded-full bg-neu-base shadow-neu-circle top-[-30%] left-[60%] transition-all duration-[1250ms]"
          :class="isSignUpMode ? 'left-[-60%] bottom-[-60%] w-[500px] h-[500px] top-auto' : ''"></div>

      <div class="absolute left-0 top-0 h-full w-[400px] p-[50px] flex flex-col justify-center items-center transition-all duration-[1250ms]"
          :class="isSignUpMode ? 'invisible opacity-0' : 'visible opacity-100'">
        <h2 class="text-[34px] font-bold leading-[3] text-txt-main">Welcome Back !</h2>
        <p class="text-[14px] tracking-wider text-center leading-[1.6]">To keep connected with us please login with your personal info</p>
        <button @click="toggleMode"
                class="w-[180px] h-[50px] rounded-[25px] mt-[50px] font-bold text-[14px] tracking-[1.15px] bg-primary text-neu-light
                      shadow-neu-btn hover:shadow-neu-btn-hover hover:scale-[0.985] active:scale-95 transition-all duration-250">
          SIGN IN
        </button>
      </div>

      <div class="absolute left-0 top-0 h-full w-[400px] p-[50px] flex flex-col justify-center items-center transition-all duration-[1250ms]"
          :class="!isSignUpMode ? 'invisible opacity-0' : 'visible opacity-100'">
        <h2 class="text-[34px] font-bold leading-[3] text-txt-main">Hello Friend !</h2>
        <p class="text-[14px] tracking-wider text-center leading-[1.6]">Enter your personal details and start journey with us</p>
        <button @click="toggleMode"
                class="w-[180px] h-[50px] rounded-[25px] mt-[50px] font-bold text-[14px] tracking-[1.15px] bg-primary text-neu-light
                      shadow-neu-btn hover:shadow-neu-btn-hover hover:scale-[0.985] active:scale-95 transition-all duration-250">
          SIGN UP
        </button>
      </div>
    </div>

  </div>
</template>
