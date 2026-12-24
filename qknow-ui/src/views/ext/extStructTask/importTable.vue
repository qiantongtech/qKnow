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
  @file src/views/ext/extStructTask/importTable.vue
  @description Implements the ext extStructTask importTable view and its page interactions.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
  <!-- 导入表 -->
  <el-dialog
    title="导入表"
    v-model="visible"
    width="1000px"
    top="5vh"
    draggable
    destroy-on-close
    @close="handleClose"
  >
    <qt-search-bar :items="searchItems" :params="queryParams" :table-ref="tableRef" />
    <qt-table v-bind="tableStore" ref="tableRef" />
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="visible = false">取 消</el-button>
        <el-button type="primary" @click="handleImportTable">确 定</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { getDaDatasourceTableList } from "@/api/da/datasource/daDatasource";
const visible = ref(false);
const tables = ref([]);
const { proxy } = getCurrentInstance();
const tableRef = ref();

const queryParams = reactive({
  tableName: undefined,
});
const searchItems = [{ label: "表名称", prop: "tableName", component: { is: "input" } }];

const tableStore = reactive({
  config: {
    initResquest: false,
    autoPagination: true,
    table: {
      height: 480,
      stripe: true,
      rowKey: "tableName",
      onRowClick: clickRow,
      onSelectionChange: handleSelectionChange,
    },
    pagination: { notAutoScroll: true },
  },
  columns: [
    { type: "selection", width: 55, minWidth: 55 },
    {
      label: "表名称",
      prop: "tableName",
      width: 300,
      minWidth: 300,
      align: 'left',
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "表描述",
      prop: "tableComment",
      width: 300,
      minWidth: 300,
      align: 'left',
      showOverflowTooltip: { effect: "light" },
    },
  ],
  func: loadTableData,
  params: queryParams,
});

const emit = defineEmits(["ok", "importDataTable", "closeDialog"]);

const handleClose = () => {
  emit("closeDialog");
};

const dataSourceId = ref(null);
/** 查询参数列表 */
function show(val) {
  tables.value = [];
  queryParams.tableName = undefined;
  dataSourceId.value = val.dataSourceId;
  visible.value = true;
  nextTick(() => tableRef.value?.resetQuery());
}

/** 单击选择行 */
function clickRow(row) {
  tableRef.value?.elTableRef?.toggleRowSelection(row);
}

/** 多选框选中数据 */
function handleSelectionChange(selection) {
  tables.value = selection.map((item) => item.tableName);
}

/** 查询表数据并交给 qt-table 统一分页、加载和空状态。 */
async function loadTableData(params) {
  const res = await getDaDatasourceTableList({
    dataSourceId: dataSourceId.value,
    tableName: params.tableName,
  });
  const rows = Array.isArray(res.data) ? res.data : res.data?.rows || res.data?.list || [];
  const keyword = String(params.tableName || '').toLowerCase();
  return { data: rows.filter(row => !keyword || String(row.tableName).toLowerCase().includes(keyword)) };
}

/** 导入按钮操作 */
function handleImportTable() {
  const tableNames = tables.value.join(",");
  if (tableNames == "") {
    proxy.$modal.msgError("请选择要导入的表");
    return;
  }
  const dataTableList =
    tableRef.value?.elTableRef
      ?.getSelectionRows()
      ?.filter((item) => tables.value.includes(item.tableName)) || [];
  emit("importDataTable", dataTableList);
  visible.value = false;
  emit("ok");
}

defineExpose({
  show,
});
</script>
