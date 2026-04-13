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
          base: '#F5ECD7',
          dark: '#D6CEB9',
          light: '#FFFEF5',
        },
        primary: '#45958E',
        secondary: '#F8A57F',
        accent: '#FBE7AB',
        muted: '#B7BDA0',
        warm: '#FAD4A6',
        txt: {
          main: '#2D2D2D',
          sec: '#B7BDA0',
        }
      },
      boxShadow: {
        'neu-out': '10px 10px 10px #D6CEB9, -10px -10px 10px #FFFEF5',
        'neu-in': 'inset 2px 2px 4px #D6CEB9, inset -2px -2px 4px #FFFEF5',
        'neu-in-focus': 'inset 4px 4px 4px #D6CEB9, inset -4px -4px 4px #FFFEF5',
        'neu-btn': '8px 8px 16px #D6CEB9, -8px -8px 16px #FFFEF5',
        'neu-btn-hover': '6px 6px 10px #D6CEB9, -6px -6px 10px #FFFEF5',
        'neu-circle': 'inset 8px 8px 12px #D6CEB9, inset -8px -8px 12px #FFFEF5',
        'neu-switch': '4px 4px 10px #D6CEB9, -4px -4px 10px #FFFEF5',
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
        dosis: ['Dosis', 'sans-serif'],
        inter: ['Inter', 'sans-serif'],
      }
    },
  },
  plugins: [],
}
