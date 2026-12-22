<!--
  @description 创建人列：按 creatorId 查号，姓名和电话双行展示；整列缺号时固定 80px。
  @prop rows 原生 el-table 的当前行数据；QtTable 内自动注入。prop 为姓名字段。
  @prop creatorIdKey 对应人员编号字段，默认 creatorId；其余列属性传给 el-table-column。
-->
<template>
  <el-table-column
    v-bind="$attrs"
    :label="label"
    :prop="prop"
    :width="hasPhone ? 130 : 80"
    :min-width="hasPhone ? 130 : 80"
    :align="hasPhone ? 'left' : 'center'"
    :header-align="hasPhone ? 'left' : 'center'"
    :show-overflow-tooltip="false"
  >
    <template #default="{ row }">
      <div class="creator-cell" :class="{ 'creator-cell--without-phone': !phoneOf(row) }">
        <span class="creator-cell__name" :title="String(row[prop] ?? '')">
          {{ row[prop] == null || row[prop] === '' ? '-' : row[prop] }}
        </span>
        <span v-if="phoneOf(row)" class="creator-cell__phone">{{ phoneOf(row) }}</span>
      </div>
    </template>
  </el-table-column>
</template>

<script setup name="QtCreatorColumn">
import { computed, inject, unref } from 'vue';
import { creatorTableRowsKey, useCreatorPhones } from '@/utils/useCreatorPhones';

defineOptions({ inheritAttrs: false });

const props = defineProps({
  label: { type: String, default: '创建人' },
  prop: { type: String, default: 'createBy' },
  creatorIdKey: { type: String, default: 'creatorId' },
  rows: { type: Array, default: undefined }
});
const tableRows = inject(creatorTableRowsKey, undefined);
const { creatorPhones } = useCreatorPhones();

function phoneOf(row) {
  const id = row?.[props.creatorIdKey];
  return id == null ? '' : creatorPhones.value[String(id)] || '';
}

/** 递归检查树表的子行，列宽随当前页可展示的号码变化。 */
function containsPhone(rows) {
  return Array.isArray(rows) && rows.some((row) => phoneOf(row) || containsPhone(row.children));
}

const hasPhone = computed(() => containsPhone(props.rows ?? unref(tableRows)));
</script>

<style scoped lang="scss">
.creator-cell {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  min-width: 0;
  line-height: 20px;
}

.creator-cell--without-phone {
  align-items: center;
  text-align: center;
}

.creator-cell__name {
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.creator-cell__phone {
  color: var(--el-text-color-secondary);
  font-size: 12px;
  white-space: nowrap;
}
</style>
