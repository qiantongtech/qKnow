<!--
  This file is part of qKnow.

  Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.

  Use, reproduction, modification, and distribution of this file are
  subject to the terms of the LICENSE file in the project root directory.

  For both commercial and non-commercial use, you must comply with the
  requirements in LICENSE to retain the qKnow logo, copyright notices,
  license notices, and attribution information. Any removal, concealment,
  obscuring, replacement, or modification of such marks or notices requires
  a separate commercial license obtained in advance from
  Jiangsu Qiantong Technology Co., Ltd.

  When reproducing, modifying, or distributing this file or derivative
  source code, you must retain this file header notice in its entirety.

  This notice is a summary of the license terms. The LICENSE file governs
  the specific rights and obligations.

  Commercial licensing inquiries: https://docs.qknow.tech/business/policy.html
-->

<!--
  @file src/views/ext/extTaskLog/taskLogDialog.vue
  @description Implements the ext extTaskLog taskLogDialog view and its page interactions.
  @author fangbiao
  @created 2026-01-29
-->



<template>
  <el-dialog
    v-model="logVisible"
    title="执行日志"
    width="1000px"
    :append-to="appendTo"
    draggable
  >
    <qt-table :key="[logTableStore.params.taskId, logTableStore.params.taskType].join(':')" v-bind="logTableStore" ref="logTableRef">
      <template #status="{ row }">
        <qt-dict-tag :options="ext_log_status" :value="row.status" />
      </template>
      <template #handle="{ row }">
        <el-button
          v-if="row.errorMsg"
          icon="View"
          link
          type="primary"
          @click="showError(row)"
          >查看错误日志</el-button>
        <el-button icon="View" link type="primary" @click="showLogDetail(row)">查看具体步骤</el-button>
      </template>
    </qt-table>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="logVisible = false">关 闭</el-button>
      </div>
    </template>
  </el-dialog>

  <el-dialog
    v-model="detailVisible"
    title="操作步骤"
    width="800px"
    :append-to="appendTo"
    draggable
  >
    <qt-table :key="detailTableStore.params.logId" v-bind="detailTableStore" ref="detailTableRef" />
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="detailVisible = false">关 闭</el-button>
      </div>
    </template>
  </el-dialog>

  <el-dialog
    v-model="errorVisible"
    title="错误日志"
    width="800px"
    :append-to="appendTo"
    destroy-on-close
  >
    <div class="wrap-line">{{ errorMessage }}</div>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="errorVisible = false">关 闭</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup name="AppTaskLogDialog">
import { getDetailPage, listTaskLog } from "@/api/ext/extTaskLog/extTaskLog";

const { proxy } = getCurrentInstance();
defineProps({
  appendTo: {
    type: [Object, String],
    default: undefined,
  },
});
const { ext_log_status } = proxy.useDict("ext_log_status");
const logVisible = ref(false);
const detailVisible = ref(false);
const errorVisible = ref(false);
const logTableRef = ref();
const detailTableRef = ref();
const errorMessage = ref("");
const currentLogId = ref();

const logTableStore = reactive({
  config: {
    initResquest: false,
    sort: true,
    table: {
      stripe: true,
      rowKey: "id",
      defaultSort: { prop: "createTime", order: "descending" },
    },
    pagination: {
      notAutoScroll: true,
    },
  },
  columns: [
    { label: "编号", prop: "id", minWidth: 60, width: 60, sortable: "custom" },
    { label: "执行状态", prop: "status", slot: "status", width: 130 },
    {
      label: "执行开始时间",
      prop: "startTime",
      date: "{y}-{m}-{d} {h}:{i}",
      width: 190,
      sortable: "custom",
    },
    {
      label: "执行结束时间",
      prop: "endTime",
      date: "{y}-{m}-{d} {h}:{i}",
      width: 190,
      sortable: "custom",
    },
    { label: "操作", slot: "handle", fixed: "right", width: 240 },
  ],
  func: listTaskLog,
  params: {
    taskId: undefined,
    taskType: 1,
  },
});

const detailTableStore = reactive({
  config: {
    initResquest: false,
    sort: true,
    table: {
      stripe: true,
      defaultSort: { prop: "createTime", order: "descending" },
    },
    pagination: { notAutoScroll: true },
  },
  columns: [
    { label: "编号", prop: "id", minWidth: 60, width: 60, sortable: "custom" },
    {
      label: "执行步骤",
      prop: "step",
      minWidth: 330,
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "执行时间",
      prop: "createTime",
      width: 190,
      sortable: "custom",
      date: "{y}-{m}-{d} {h}:{i}",
    },
  ],
  func: getDetailPage,
  params: { logId: undefined },
});

/** 打开执行日志弹框，并按当前任务重新加载日志。 */
function show(taskId, taskType = 1) {
  logTableStore.params.taskId = taskId;
  logTableStore.params.taskType = taskType;
  logVisible.value = true;
  nextTick(() => logTableRef.value?.resetQuery());
}

function showLogDetail(row) {
  currentLogId.value = row.id;
  detailTableStore.params.logId = currentLogId.value;
  detailVisible.value = true;
  nextTick(() => detailTableRef.value?.resetQuery());
}

function showError(row) {
  errorMessage.value = row.errorMsg;
  errorVisible.value = true;
}

defineExpose({ show });
</script>

<style scoped>
.wrap-line {
  white-space: pre-wrap;
}
</style>
