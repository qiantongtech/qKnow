<!-- 表格详情链接。只测量名称文本，合列中的描述不参与溢出判断。 -->
<template>
  <el-tooltip
    :content="name"
    :disabled="!overflow"
    :append-to="tableRoot"
    :popper-options="{ strategy: 'fixed' }"
    effect="light"
    placement="top"
  >
    <el-link
      type="primary"
      :underline="false"
      class="qt-table-name"
      @click="emit('click', $event)"
      @pointerenter="measure"
    >
      <span ref="textRef" class="qt-table-name__text">{{ name }}</span>
    </el-link>
  </el-tooltip>
</template>

<script setup>
import { computed, ref, watch } from 'vue';
import { useResizeObserver } from '@vueuse/core';

const props = defineProps({ name: { type: String, required: true } });
const emit = defineEmits(['click']);
const textRef = ref(null);
// 与列表自带的溢出提示共用当前表格的主题样式。
const tableRoot = computed(() => textRef.value?.closest('.el-table') ?? undefined);
const overflow = ref(false);

function measure() {
  const text = textRef.value;
  overflow.value = !!text && text.scrollHeight > text.clientHeight;
}

useResizeObserver(textRef, measure);
watch(() => props.name, measure, { flush: 'post' });
</script>

<style scoped>
.qt-table-name {
  min-width: 0;
  max-width: 100%;
  text-align: left;
  vertical-align: middle;
}

.qt-table-name :deep(.el-link__inner) {
  min-width: 0;
  max-width: 100%;
}

.qt-table-name__text {
  display: -webkit-box;
  min-width: 0;
  max-width: 100%;
  overflow: hidden;
  line-height: 22px;
  white-space: normal;
  overflow-wrap: anywhere;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}
</style>
