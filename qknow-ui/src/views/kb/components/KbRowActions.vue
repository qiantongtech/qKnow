<template>
  <div class="kb-row-actions">
    <el-button
      v-for="action in arranged.direct"
      :key="action.key"
      link
      :type="action.key === 'remove' ? 'danger' : 'primary'"
      :icon="action.icon"
      :disabled="action.disabled"
      @click.stop="run(action)"
    >
      {{ action.label }}
    </el-button>
    <el-popover
      v-if="arranged.menu.length"
      placement="bottom"
      :width="120"
      trigger="click"
      popper-class="handle-popover"
    >
      <template #reference>
        <el-button
          link
          type="primary"
          icon="ArrowDown"
          @click.stop
        >
          更多
        </el-button>
      </template>
      <div class="task-action-list">
        <el-button
          v-for="action in arranged.menu"
          :key="action.key"
          link
          :type="action.key === 'remove' ? 'danger' : 'primary'"
          :icon="action.icon"
          :disabled="action.disabled"
          @click.stop="run(action)"
        >
          {{ action.label }}
        </el-button>
      </div>
    </el-popover>
  </div>
</template>

<script setup>
import { computed } from "vue";
import { checkPermi } from "@/utils/permission";

const props = defineProps({ actions: { type: Array, default: () => [] } });
const allowed = (action) => !action.permission || checkPermi([action.permission]);
const arranged = computed(() => {
  const actions = props.actions.filter(allowed);
  const main = actions.filter((action) => !["addChild", "remove"].includes(action.key));
  const tail = actions.filter((action) => ["addChild", "remove"].includes(action.key));
  if (!tail.some((action) => action.key === "addChild") && actions.length <= 3) {
    return { direct: [...main, ...tail], menu: [] };
  }
  const rest = main.slice(2);
  return { direct: main.slice(0, 2), menu: [...rest.filter((action) => action.key === "detail"), ...rest.filter((action) => action.key !== "detail"), ...tail] };
});
function run(action) {
  if (allowed(action) && !action.disabled) action.run();
}
</script>

<style scoped>
.kb-row-actions {
  display: flex;
  align-items: center;
  justify-content: center;
  white-space: nowrap;
}

.task-action-list {
  display: flex;
  flex-direction: column;
  align-items: stretch;
  gap: 8px;
}

.task-action-list .el-button {
  margin-left: 0;
  justify-content: flex-start;
}
</style>
