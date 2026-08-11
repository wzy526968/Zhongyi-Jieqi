/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{vue,js}'],
  theme: {
    extend: {
      colors: {
        // 由主题系统运行时注入的 CSS 变量色（随节气/天气变化）
        themep: 'var(--theme-primary)',
        themes: 'var(--theme-secondary)',
        bgc: 'var(--bg-color)'
      },
      animation: {
        'fade-in': 'fadeIn .6s ease-out',
        'float-up': 'floatUp .8s ease-out',
        'kenburns': 'kenburns 18s ease-in-out 1 alternate'
      },
      keyframes: {
        fadeIn: { from: { opacity: '0' }, to: { opacity: '1' } },
        floatUp: { from: { opacity: '0', transform: 'translateY(16px)' }, to: { opacity: '1', transform: 'translateY(0)' } },
        kenburns: { from: { transform: 'scale(1)' }, to: { transform: 'scale(1.08)' } }
      }
    }
  },
  plugins: []
}
