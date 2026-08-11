<template>
  <div class="min-h-screen flex relative">
    <!-- 左栏：水墨山品牌 -->
    <div class="hidden lg:flex w-[46%] relative overflow-hidden items-end">
      <img :src="mountain" alt="" class="absolute inset-0 w-full h-full object-cover" />
      <div class="absolute inset-0" style="background: linear-gradient(180deg, rgba(20,20,18,.15) 0%, rgba(20,20,18,.55) 100%)"></div>
      <div class="relative p-12 text-white">
        <div class="seal px-3 py-1 text-sm bg-white/10 !border-white/70 !text-white mb-6">节气韵养</div>
        <div class="font-title text-4xl leading-snug tracking-widest drop-shadow">应天顺时<br />以养其生</div>
        <div class="mt-4 text-sm opacity-80 tracking-widest">二十四节气 · 中医养生</div>
      </div>
    </div>

    <!-- 右栏：表单区 -->
    <div class="flex-1 flex items-center justify-center px-6 py-12">
      <div class="w-full max-w-md animate-fade-in">
        <slot />
      </div>
    </div>
  </div>
</template>

<script setup>
import mountain from '@/assets/auth/mountain.jpg'
</script>
