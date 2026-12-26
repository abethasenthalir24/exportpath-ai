/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,jsx}'],
  theme: {
    extend: {
      colors: {
        navy: {
          950: '#071120',
          900: '#0B1B32',
          800: '#122644',
          700: '#1D375E',
          600: '#2A4B7C',
          100: '#E8EEF6',
          50: '#F2F5FA'
        },
        brass: {
          700: '#8E6B23',
          600: '#A98230',
          500: '#C59B43',
          400: '#D8B465',
          200: '#EEDB9F',
          100: '#F7EED3',
          50: '#FBF7EA'
        }
      },
      fontFamily: {
        sans: ['"IBM Plex Sans"', 'system-ui', '-apple-system', 'Segoe UI', 'Roboto', 'sans-serif'],
        display: ['Fraunces', 'Georgia', 'serif']
      }
    }
  },
  plugins: []
};
