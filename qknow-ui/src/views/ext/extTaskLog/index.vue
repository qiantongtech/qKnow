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
  @file src/views/ext/extTaskLog/index.vue
  @description Implements the ext extTaskLog index view and its page interactions.
  @author fangbiao
  @created 2026-01-29
-->



<template>
  <div ref="appContainer" class="app-container">
    <qt-wrap :columns="tableStore.columns" :table-ref="tableRef">
      <template #search>
        <qt-search-bar
          :items="searchStore.items"
          :params="tableStore.params"
          :table-ref="tableRef"
        />
      </template>

      <qt-table v-bind="tableStore" ref="tableRef">
        <template #taskType="{ row }">
          <qt-dict-tag :options="ext_task_log_type" :value="row.taskType" />
        </template>
        <template #status="{ row }">
          <qt-dict-tag :options="ext_log_status" :value="row.status" />
        </template>
        <template #creator="{ row }">
          <div class="flex-column overflow-hidden">
            <span class="text-ellipsis" :title="row.createBy || ''">{{
              row.createBy || "-"
            }}</span>
            <span v-if="creatorPhones[row.creatorId]" class="desc-text">{{
              creatorPhones[row.creatorId]
            }}</span>
          </div>
        </template>
        <template #handle="{ row }">
          <el-button v-if="checkPermi(['ext:extTasklog:tasklog:list', 'ext:extUnstructTask:unstructtask:taskLog'])" link type="primary" icon="View" @click="showDetail(row)">查看步骤</el-button>
        </template>
      </qt-table>
    </qt-wrap>

    <el-dialog
      v-model="detailOpen"
      title="抽取步骤"
      :append-to="appContainer"
      width="800px"
      draggable
    >
      <template #header>
        <span role="heading" aria-level="2" class="el-dialog__title">
          抽取步骤
        </span>
      </template>
      <qt-table :key="detailTableStore.params.logId" v-bind="detailTableStore" ref="detailTableRef" />
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="detailOpen = false">关 闭</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="AppTaskLog">
import { getDetailPage, listTaskLog } from "@/api/ext/extTaskLog/extTaskLog";
import { checkPermi } from "@/utils/permission";
import { useSystemUsers } from "@/composables/useSystemUsers";

const { proxy } = getCurrentInstance();
const { ext_task_log_type, ext_log_status } = proxy.useDict(
  "ext_task_log_type",
  "ext_log_status"
);
const { creatorPhones } = useSystemUsers();

const appContainer = ref();
const tableRef = ref();
const detailOpen = ref(false);
const detailTableRef = ref();
const currentLogId = ref();

const tableStore = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      rowKey: "id",
      defaultSort: { prop: "createTime", order: "descending" },
    },
  },
  columns: [
    // { type: "selection", width: 55, minWidth: 55 },
    {
      label: "编号",
      prop: "id",
      width: 60,
      minWidth: 60,
      sortable: "custom",
    },
    {
      label: "任务名称",
      prop: "taskName",
      width: 300,
      minWidth: 300,
      align: 'left',
      showOverflowTooltip: { effect: "light" },
    },
    { label: "执行类型", prop: "taskType", slot: "taskType", width: 150 },
    { label: "执行状态", prop: "status", slot: "status", width: 120 },
    {
      label: "开始时间",
      prop: "startTime",
      date: true,
      width: 160,
      sortable: "custom",
    },
    {
      label: "结束时间",
      prop: "endTime",
      date: true,
      width: 160,
      sortable: "custom",
    },
    {
      label: "创建人",
      slot: "creator",
      width: 120,
      align: "left",
      headerAlign: "left",
    },
    {
      label: "创建时间",
      prop: "createTime",
      date: true,
      width: 160,
      sortable: "custom",
    },
    {
      label: "操作",
      slot: "handle",
      fixed: "right",
      width: 240,
      minWidth: 240,
    },
  ],
  func: listTaskLog,
  params: {
    taskName: null,
    taskType: null,
    status: null,
  },
});

const searchStore = reactive({
  items: [
    { label: "任务名称", prop: "taskName", component: { is: "input" } },
    {
      label: "执行类型",
      prop: "taskType",
      component: { is: "select", options: ext_task_log_type },
    },
    {
      label: "执行状态",
      prop: "status",
      component: { is: "select", options: ext_log_status },
    },
  ],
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

function showDetail(row) {
  currentLogId.value = row.id;
  detailTableStore.params.logId = currentLogId.value;
  detailOpen.value = true;
  nextTick(() => detailTableRef.value?.resetQuery());
}

</script>
