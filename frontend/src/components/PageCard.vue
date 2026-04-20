<template>
  <div class="svc-page">
    <header class="svc-hero">
      <p v-if="eyebrow" class="svc-eyebrow">{{ eyebrow }}</p>
      <h1 class="svc-title">{{ title }}</h1>
      <p v-if="subtitle" class="svc-lead">{{ subtitle }}</p>
    </header>

    <div class="svc-panel">
      <slot />
    </div>

    <div v-if="resultText" class="svc-panel">
      <p class="svc-eyebrow" style="color: var(--text-muted); margin-bottom: 8px">接口响应</p>
      <pre class="svc-json">{{ resultText }}</pre>
    </div>
  </div>
</template>

<script setup>
defineProps({
  eyebrow: { type: String, default: "" },
  title: { type: String, required: true },
  subtitle: { type: String, default: "" },
  resultText: { type: String, default: "" }
});
</script>
