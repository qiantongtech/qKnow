<template>
  <el-dialog v-model="visible" :title="title" width="800px">
    <el-form v-loading="loading" label-width="110px" @submit.prevent>
      <el-form-item v-for="field in fields" :key="field.key" :label="field.label">
        <div class="form-readonly" :class="{ textarea: field.multiline }">
          <qt-dict-tag v-if="field.options" :options="field.options" :value="record[field.key]" />
          <template v-else>
            {{
              display(field.format ? field.format(record[field.key], record) : record[field.key])
            }}
          </template>
        </div>
      </el-form-item>
      <el-form-item label="创建人">
        <div class="form-readonly">{{ display(record.createBy) }}</div>
      </el-form-item>
      <el-form-item label="联系方式">
        <div class="form-readonly">{{ display(phoneOf(record)) }}</div>
      </el-form-item>
      <el-form-item label="创建时间">
        <div class="form-readonly">{{ time(record.createTime) }}</div>
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="visible = false">关闭</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, watch } from 'vue';
import { parseTime } from '@/utils/anivia';
import { checkPermi } from '@/utils/permission';

const props = defineProps({
  title: { type: String, default: '详情' },
  fields: { type: Array, default: () => [] },
  permission: { type: [String, Array], default: '' },
  phoneOf: { type: Function, default: () => '' }
});
const visible = ref(false);
const loading = ref(false);
const record = ref({});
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
