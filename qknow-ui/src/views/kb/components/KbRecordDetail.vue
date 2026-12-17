<template>
  <el-dialog
    v-model="visible"
    :title="title"
    width="800px"
    class="kb-standard-dialog kb-record-detail"
    append-to-body
  >
    <el-form
      v-loading="loading"
      label-width="100px"
      @submit.prevent
    >
      <el-form-item
        v-for="field in fields"
        :key="field.key"
        :label="field.label"
      >
        <div
          class="form-readonly"
          :class="{ textarea: field.multiline }"
        >
          <qt-dict-tag
            v-if="field.options"
            :options="field.options"
            :value="record[field.key]"
          />
          <template v-else>{{ display(field.format ? field.format(record[field.key], record) : record[field.key]) }}</template>
        </div>
      </el-form-item>
      <el-form-item label="创建人">
        <div class="form-readonly">{{ display(record.createBy) }}</div>
      </el-form-item>
      <el-form-item label="联系方式">
        <div class="form-readonly">-</div>
      </el-form-item>
      <el-form-item label="创建时间">
        <div class="form-readonly">
          {{ record.createTime ? parseTime(record.createTime, "{y}-{m}-{d} {h}:{i}") : "-" }}
        </div>
      </el-form-item>
    </el-form>
    <template #footer><el-button @click="visible = false">关闭</el-button></template>
  </el-dialog>
</template>

<script setup>
import "@/views/kb/components/standard.scss";

import { ref, watch } from "vue";
import { parseTime } from "@/utils/anivia";
import { checkPermi } from "@/utils/permission";

const props = defineProps({ title: { type: String, default: "详情" }, fields: { type: Array, default: () => [] }, permission: { type: String, default: "" } });
const visible = ref(false);
const loading = ref(false);
const record = ref({});
let version = 0;
const display = (value) => (value == null || value === "" ? "-" : value);
watch(visible, (value) => {
  if (!value) version++;
});
async function show(row, fetchRecord) {
  if (props.permission && !checkPermi([props.permission])) return;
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
.form-readonly {
  width: 100%;
  min-height: 34px;
  padding: 6px 10px;
  box-sizing: border-box;
  background: var(--el-fill-color-light);
  border: 1px solid var(--el-border-color-light);
  white-space: pre-wrap;
  overflow-wrap: anywhere;
}

.textarea {
  min-height: 80px;
}
</style>
