<template>
  <el-dialog
    v-model="visible"
    :title="title"
    width="800px"
    class="qt-record-detail-dialog"
  >
    <el-form v-loading="loading" label-width="110px" @submit.prevent>
      <el-form-item v-for="field in fields" :key="field.key" :label="field.label">
        <qt-category-tag v-if="field.category" :name="record[field.key]" />
        <template v-else-if="field.options">
          <qt-dict-tag
            v-if="record[field.key] != null && record[field.key] !== ''"
            :options="field.options"
            :value="record[field.key]"
          />
          <span v-else>-</span>
        </template>
        <div
          v-else
          class="form-readonly"
          :class="{ textarea: field.multiline, 'form-readonly--fixed-height': field.height }"
          :style="{ '--record-detail-field-height': field.height }"
        >
          {{
            display(field.format ? field.format(record[field.key], record) : record[field.key])
          }}
        </div>
      </el-form-item>
      <el-form-item label="创建人">
        <div class="form-readonly">{{ display(record.createBy) }}</div>
      </el-form-item>
      <el-form-item :label="phoneLabel">
        <div class="form-readonly">{{ display(creatorPhone) }}</div>
      </el-form-item>
      <el-form-item label="创建时间">
        <div class="form-readonly">{{ time(record.createTime) }}</div>
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button auto-insert-space @click="visible = false">关闭</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, ref, watch } from 'vue';
import { parseTime } from '@/utils/anivia';
import { checkPermi } from '@/utils/permission';
import { useCreatorPhones } from '@/utils/useCreatorPhones';

const props = defineProps({
  title: { type: String, default: '详情' },
  // 字段可通过 height 指定只读内容的固定高度，例如 '300px'。
  fields: { type: Array, default: () => [] },
  permission: { type: [String, Array], default: '' },
  phoneLabel: { type: String, default: '联系方式' },
  phoneOf: { type: Function, default: () => '' }
});
const visible = ref(false);
const loading = ref(false);
const record = ref({});
const { getPhoneNum } = useCreatorPhones();
const creatorPhone = computed(() => props.phoneOf(record.value) || getPhoneNum(record.value.creatorId));
let version = 0;
const display = (value) => (value == null || value === '' ? '-' : value);
const time = (value) =>
  value == null || value === '' ? '-' : parseTime(value, '{y}-{m}-{d} {h}:{i}');
watch(
  visible,
  (value) => {
    if (!value) version++;
  },
  { flush: 'sync' }
);
async function show(row, fetchRecord) {
  if (
    props.permission &&
    !checkPermi(Array.isArray(props.permission) ? props.permission : [props.permission])
  )
    return;
  const current = ++version;
  record.value = {};
  loading.value = true;
  visible.value = true;
  try {
    const response = fetchRecord ? await fetchRecord(row.id) : { data: row };
    if (current === version) record.value = { ...response.data };
  } catch {
    if (current === version) visible.value = false;
  } finally {
    if (current === version) loading.value = false;
  }
}
defineExpose({ show });
</script>

<style scoped>
.form-readonly--fixed-height {
  height: var(--record-detail-field-height);
  overflow-y: auto;
}
</style>
