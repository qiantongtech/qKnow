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
  @file src/views/kb/tool/selection/methodMultipleSelection.vue
  @description Implements the kb tool selection methodMultipleSelection view and its page interactions.
  @author chuhongen
  @created 2026-05-07
-->

<template>
  <el-dialog
    title="工具方法-多选"
    v-model="visible"
    width="1200px"
    style="max-width: calc(100% - 32px)"
    :append-to="$refs['app-container']"
    draggable
    destroy-on-close
    @close="cancel"
  >
    <qt-wrap
      :columns="tableStore.columns"
      :table-ref="tableRef"
      :config="{ actions: false, fullContent: false, searchShadow: false }"
    >
      <template #search>
        <qt-search-bar
          :visible-count="4"
          v-bind="searchStore"
          :params="queryParams"
          @query="handleQuery"
          @reset="resetQuery"
        />
      </template>
      <qt-table v-bind="tableStore" ref="tableRef">
        <template #tags="{ row }">
          <div class="multiline-ellipsis">
            <el-tag
              v-for="(tag, tagIndex) in getTags(row)"
              :key="tagIndex"
              size="medium"
              class="card-tag"
            >
              {{ tag.name }}
            </el-tag>
            <span v-if="getTags(row).length <= 0">-</span>
          </div>
        </template>
      </qt-table>
    </qt-wrap>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="cancel">取 消</el-button>
        <el-button type="primary" @click="confirm">确 定</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup name="MethodMultiple">
import { useQtTableParams } from '@/composables/useQtTableParams';
import { listTool } from '@/api/kb/tool/tool';

const { proxy } = getCurrentInstance();
const data = reactive({
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    code: null,
    name: null,
    status: 1,
    orderByColumn: 'createTime',
    isAsc: 'desc',
    dateRange: []
  }
});
const { queryParams } = toRefs(data);
const tableRef = ref(null);
const searchStore = reactive({
  items: [
    {
      label: '工具方法名称',
      prop: 'name',
      component: { is: 'input', placeholder: '请输入工具方法名称', style: { width: '240px' } }
    },
    {
      label: '描述',
      prop: 'description',
      component: { is: 'input', placeholder: '请输入完整描述', style: { width: '240px' } }
    }
  ]
});

// -------------------------------------------
const visible = ref(false);
// 定义多选数据
const multiple = ref([]);
// 当前页记录用于合并跨页选择。
const pageRows = ref([]);
// 是否分页切换
const isAuto = ref(false);
// 当前界面table
const tableStore = reactive({
  config: {
    initResquest: false,
    sort: { prop: 'orderByColumn', order: 'isAsc' },
    table: {
      stripe: true,
      defaultSort: { prop: 'createTime', order: 'descending' },

      rowKey: 'id',
      onSelectionChange: handleSelectionChange,
      onRowClick: handleRowClick
    }
  },
  columns: [
    { type: 'selection', width: 55, minWidth: 55 },
    { label: '编号', prop: 'id', width: 60, minWidth: 60, sortable: 'custom' },
    { label: '工具方法名称', prop: 'name', width: 300, align: 'left', minWidth: 300 },
    {
      label: '描述',
      prop: 'description',
      width: 300,
      align: 'left',
      minWidth: 300,
      showOverflowTooltip: { effect: 'light' }
    },
    { label: '标签', prop: 'tags', align: 'left', width: 250, minWidth: 250, slot: 'tags' },
    { label: '创建人', prop: 'createBy', width: 80, minWidth: 80, align: 'center' },
    {
      label: '创建时间',
      prop: 'createTime',
      sortable: 'custom',
      date: '{y}-{m}-{d} {h}:{i}',
      minWidth: 150,
      align: 'center'
    }
  ],
  func: requestToolList,
  params: useQtTableParams(() => queryParams.value, true),
  events: {
    onDataLoaded: restorePageSelection,
    onPageCurrentChange: syncPaginationParams,
    onPageSizeChange: syncPaginationParams,
    onSortChange: syncPaginationParams
  }
});

function requestToolList(params) {
  const { dateRange, ...query } = params;
  isAuto.value = true;
  return listTool(proxy.addDateRange(query, dateRange)).catch((error) => {
    isAuto.value = false;
    throw error;
  });
}

function syncPaginationParams(params) {
  queryParams.value.pageNum = params.pageNum;
  queryParams.value.pageSize = params.pageSize;
  queryParams.value.orderByColumn = params.orderByColumn;
  queryParams.value.isAsc = params.isAsc;
}

const emit = defineEmits(['open', 'confirm', 'cancel']);

/** 多选框选中事件 */
function handleSelectionChange(selection) {
  if (isAuto.value) return;
  const pageIds = new Set(pageRows.value.map((row) => String(row.id)));
  multiple.value = [...multiple.value.filter((row) => !pageIds.has(String(row.id))), ...selection];
}

/** 行单机事件 */
function handleRowClick(row, column) {
  if (column?.type !== 'selection') tableRef.value?.elTableRef?.toggleRowSelection(row);
}

/**
 * 选中table的复选框
 * @param {Array} rows 选中的对象数组
 * @param {Boolean} ignoreSelectable 是否忽略可选
 */
function setSelectionRow(rows, ignoreSelectable) {
  // 选中数据
  if (rows.length > 0) {
    rows.forEach((row) => {
      if (multiple.value.some((item) => String(item.id) === String(row.id))) {
        tableRef.value?.elTableRef?.toggleRowSelection(row, true, ignoreSelectable);
      }
    });
  }
}

async function restorePageSelection(rows) {
  isAuto.value = true;
  pageRows.value = rows;
  await nextTick();
  setSelectionRow(rows);
  isAuto.value = false;
}

function rest() {
  queryParams.value.pageNum = 1;
  queryParams.value.name = null;
  queryParams.value.description = null;
}

/**
 * 打开选择框
 * @param {Array} val 选中的对象数组
 */
function open(val) {
  visible.value = true;
  multiple.value = Array.isArray(val) ? [...val] : val ? [val] : [];
  queryParams.value.name = null;
  queryParams.value.description = null;
  queryParams.value.status = 1;
  queryParams.value.pageNum = 1;
  nextTick(handleQuery);
}

/**
 * 取消按钮
 * @description 取消按钮时，重置所有状态
 */
function cancel() {
  rest();
  visible.value = false;
}

/**
 * 确定按钮
 * @description 确定按钮时，emit confirm 事件，以便父组件接收到选中的数据
 */
function confirm() {
  if (multiple.value.length == 0) {
    proxy.$modal.msgWarning('未选择数据！');
    return;
  }
  emit('confirm', [...multiple.value]);
  rest();
  visible.value = false;
}

/** 查询字典类型列表 */
/** 搜索按钮操作 */
function handleQuery() {
  queryParams.value.pageNum = 1;
  tableStore.config.pagination = {
    params: { pageNum: 1, pageSize: queryParams.value.pageSize || 10 }
  };
  tableRef.value?.resetQuery();
}

/** 重置按钮操作 */
function resetQuery() {
  rest();
  handleQuery();
}

function getTags(row) {
  if (!row.tags) {
    return [];
  }
  return JSON.parse(row.tags);
}

defineExpose({ open });
</script>
