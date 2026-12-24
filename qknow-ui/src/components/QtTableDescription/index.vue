<template>
  <el-tooltip
    :content="text"
    :disabled="!overflow"
    :append-to="tableRoot"
    :popper-options="{ strategy: 'fixed' }"
    effect="light"
    placement="top"
  >
    <div ref="textRef" class="info-desc text-ellipsis" @pointerenter="measure">
      {{ text || '-' }}
    </div>
  </el-tooltip>
</template>

<script setup>
import { computed, ref, watch } from 'vue';
import { useResizeObserver } from '@vueuse/core';

const props = defineProps({ text: { type: String, default: '' } });
const textRef = ref(null);
const tableRoot = computed(() => textRef.value?.closest('.el-table') ?? undefined);
const overflow = ref(false);

// 合列只测量描述或备注自身，避免触发名称的全文提示。
function measure() {
  const el = textRef.value;
  overflow.value = !!props.text && !!el &&
    (el.scrollHeight > el.clientHeight || el.scrollWidth > el.clientWidth);
}

useResizeObserver(textRef, measure);
watch(() => props.text, measure, { flush: 'post' });
</script>
