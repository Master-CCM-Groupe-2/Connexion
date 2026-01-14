/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{vue,js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        neu: {
          base: '#ecf0f3',
          dark: '#d1d9e6',
          light: '#f9f9f9',
        },
        primary: '#4B70E2',
        txt: {
          main: '#181818',
          sec: '#a0a5a8'
        }
      },
      boxShadow: {
        'neu-out': '10px 10px 10px #d1d9e6, -10px -10px 10px #f9f9f9',
        'neu-in': 'inset 2px 2px 4px #d1d9e6, inset -2px -2px 4px #f9f9f9',
        'neu-in-focus': 'inset 4px 4px 4px #d1d9e6, inset -4px -4px 4px #f9f9f9',
        'neu-btn': '8px 8px 16px #d1d9e6, -8px -8px 16px #f9f9f9',
        'neu-btn-hover': '6px 6px 10px #d1d9e6, -6px -6px 10px #f9f9f9',
        'neu-circle': 'inset 8px 8px 12px #d1d9e6, inset -8px -8px 12px #f9f9f9',
        'neu-switch': '4px 4px 10px #d1d9e6, -4px -4px 10px #f9f9f9'
      },
      keyframes: {
        'is-gx': {
          '0%, 10%, 100%': { width: '400px' },
          '30%, 50%': { width: '500px' },
        }
      },
      animation: {
        'gx': 'is-gx 1.25s',
      },
      fontFamily: {
        montserrat: ['Montserrat', 'sans-serif'],
      }
    },
  },
  plugins: [],
}
