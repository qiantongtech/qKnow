<template>
  <div class="qt-row-actions">
    <slot />
    <template v-for="action in arranged.direct" :key="action.key">
      <el-button
        link
        :type="action.key === 'remove' ? 'danger' : 'primary'"
        :icon="action.icon"
        :disabled="action.disabled"
        :title="action.reason"
        @click.stop="run(action)"
      >
        {{ action.label }}
      </el-button>
    </template>
    <el-popover
      v-if="arranged.menu.length"
      placement="bottom"
      :width="140"
      trigger="click"
      popper-class="handle-popover"
    >
      <template #reference>
        <el-button link type="primary" icon="ArrowDown" @click.stop>更多</el-button>
      </template>
      <div class="task-action-list">
        <el-button
          v-for="action in arranged.menu"
          :key="action.key"
          link
          :type="action.key === 'remove' ? 'danger' : 'primary'"
          :icon="action.icon"
          :disabled="action.disabled"
          :title="action.reason"
          @click.stop="run(action)"
        >
          {{ action.label }}
        </el-button>
      </div>
    </el-popover>
  </div>
</template>

<script setup>
import { computed } from 'vue';
import { checkPermi } from '@/utils/permission';
import { arrangeRowActions } from '@/utils/recordActions';

const props = defineProps({
  actions: { type: Array, default: () => [] },
  menuOnly: { type: Boolean, default: false }
});
const allowed = (action) =>
  !action.permission ||
  checkPermi(Array.isArray(action.permission) ? action.permission : [action.permission]);
const arranged = computed(() => {
  const actions = props.actions.filter(allowed);
  return props.menuOnly ? { direct: [], menu: actions } : arrangeRowActions(actions);
});
function run(action) {
  if (allowed(action) && !action.disabled) action.run();
}
</script>

<style scoped>
.qt-row-actions {
  display: inline-flex;
  align-items: center;
  gap: 12px;
}
.qt-row-actions :deep(.el-button + .el-button) {
  margin-left: 0;
}
</style>
