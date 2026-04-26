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

    <div v-if="showResult" class="svc-panel svc-result-panel">
      <p class="svc-eyebrow svc-result-eyebrow">{{ resultTitle }}</p>
      <dl v-if="resultRows.length" class="svc-result-dl">
        <div v-for="(row, idx) in resultRows" :key="idx" class="svc-result-row">
          <dt>{{ row.label }}</dt>
          <dd>{{ formatCell(row.value) }}</dd>
        </div>
      </dl>
      <div v-if="$slots.result" class="svc-result-slot" :class="{ 'svc-result-slot--tight': !resultRows.length }">
        <slot name="result" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from "vue";

const props = defineProps({
  eyebrow: { type: String, default: "" },
  title: { type: String, required: true },
  subtitle: { type: String, default: "" },
  /** 结果区标题 */
  resultTitle: { type: String, default: "返回信息" },
  /** 键值行：{ label, value } */
  resultRows: {
    type: Array,
    default: () => []
  },
  /**
   * 是否展示结果面板。默认仅在有 resultRows 时展示，避免「空插槽」仍占一块区域。
   * 若仅有自定义 `#result` 而无 resultRows，可传 true。
   */
  resultVisible: { type: Boolean, default: undefined }
});

const formatCell = (v) => {
  if (v === null || v === undefined || v === "") return "—";
  return v;
};

const showResult = computed(() => {
  if (props.resultVisible === false) return false;
  if (props.resultVisible === true) return true;
  return props.resultRows.length > 0;
});
</script>
