<!-- 分类筛选列表共用的分类标签。空分类仅显示占位符。 -->
<template>
  <el-tag
    v-if="label && label !== '-' && label !== '—'"
    :title="label"
    class="file-category-tag"
    type="primary"
  >
    {{ label }}
  </el-tag>
  <span v-else>—</span>
</template>

<script setup>
import { computed } from 'vue';

const props = defineProps({ name: { type: String, default: '' } });
const label = computed(() => props.name?.trim());
</script>

<style scoped>
.file-category-tag {
  max-width: 100%;
}

.file-category-tag :deep(.el-tag__content) {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
