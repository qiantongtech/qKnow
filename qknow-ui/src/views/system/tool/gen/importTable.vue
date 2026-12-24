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
  @file src/views/system/tool/gen/importTable.vue
  @description Implements the system tool gen importTable view and its page interactions.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
    <!-- 导入表 -->
    <el-dialog
      title="导入表"
      v-model="visible"
      width="800px"
      top="5vh"
      :append-to="$refs['app-container']"
      draggable
      destroy-on-close
    >
        <qt-wrap
          :table-ref="tableRef"
          :columns="tableStore.columns"
          :config="{
            actions: false,
            searchShadow: false,
            searchPadding: false
          }"
        >
            <template #search>
                <qt-search-bar
                  ref="searchRef"
                  :config="{ form: { class: 'btn-style' } }"
                  :params="queryParams"
                  @query="handleQuery"
                  @reset="resetQuery"
                >
                    <template #fields>
                        <el-form-item label="表名称" prop="tableName">
                            <el-input
                              v-model="queryParams.tableName"
                              placeholder="请输入表名称"
                              clearable
                              @keyup.enter="handleQuery"
                              class="el-form-input-width"
                            />
                        </el-form-item>
                    </template>
                </qt-search-bar>
            </template>
            <qt-table v-bind="tableStore" ref="tableRef">
                <template #columns="{ isColumnVisible }">
            <el-table-column type="selection" width="55"></el-table-column>
            <el-table-column
              align="left"
              width="300"
              v-if="isColumnVisible(tableStore.columns, 'tableName')"
              prop="tableName"
              label="表名称"
              :show-overflow-tooltip="true"
            ></el-table-column>
            <el-table-column
              align="left"
              min-width="300"
              v-if="isColumnVisible(tableStore.columns, 'tableComment')"
              prop="tableComment"
              label="表描述"
              :show-overflow-tooltip="{ effect: 'light' }"
            ></el-table-column>
            <el-table-column
              v-if="isColumnVisible(tableStore.columns, 'createTime')"
              label="创建时间"
              prop="createTime"
              align="center"
              min-width="150"
              sortable="custom"
              :formatter="row => parseTime(row.createTime, '{y}-{m}-{d} {h}:{i}') || '-'"
            />
            <el-table-column prop="updateTime" label="更新时间" v-if="isColumnVisible(tableStore.columns, 'updateTime')"></el-table-column>
                </template>
            </qt-table>
        </qt-wrap>
        <template #footer>
            <div class="dialog-footer">
                <el-button @click="visible = false">取 消</el-button>
                <el-button type="primary" @click="handleImportTable">确 定</el-button>
            </div>
        </template>
    </el-dialog>
</template>

<script setup>
import { useQtTableParams } from '@/composables/useQtTableParams';

    import { listDbTable, importTable } from '@/api/system/tool/gen.js';

    const visible = ref(false);
    const tables = ref([]);
    const { proxy } = getCurrentInstance();
    const tableRef = ref(null);
    const searchRef = ref(null);

    const queryParams = reactive({
        pageNum: 1,
        pageSize: 10,
        tableName: undefined,
        tableComment: undefined
    });

    const emit = defineEmits(['ok']);

    const tableStore = reactive({
        config: {
            initResquest: false,
            sort: true,
            table: {
                height: '380px',
                onRowClick: clickRow,
                onSelectionChange: handleSelectionChange
            }
        },
        columns: [
            { type: 'selection', width: 55, minWidth: 55 },
            { label: '表名称', prop: 'tableName', align: 'left', width: 300, minWidth: 300, showOverflowTooltip: { effect: 'light' } },
            { label: '表描述', prop: 'tableComment', align: 'left', minWidth: 300, showOverflowTooltip: { effect: 'light' } },
            { label: '创建时间', prop: 'createTime', minWidth: 150, sortable: 'custom' },
            { label: '更新时间', prop: 'updateTime' }
        ],
        func: requestDbTableList,
        params: useQtTableParams(() => queryParams),
        events: {
            onPageCurrentChange: syncPaginationParams,
            onPageSizeChange: syncPaginationParams
        }
    });

    /** 查询参数列表 */
    function show() {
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

    function requestDbTableList(params) {
        return listDbTable(params).then((response) => ({
            data: { rows: response.rows, total: response.total }
        }));
    }

    function syncPaginationParams(params) {
        queryParams.pageNum = params.pageNum;
        queryParams.pageSize = params.pageSize;
    }

    /** 搜索按钮操作 */
    function handleQuery() {
        tableRef.value?.resetQuery();
    }

    /** 重置按钮操作 */
    function resetQuery() {
        searchRef.value?.resetFields();
        tableRef.value?.resetQuery();
    }

    /** 导入按钮操作 */
    function handleImportTable() {
        const tableNames = tables.value.join(',');
        if (tableNames == '') {
            proxy.$modal.msgError('请选择要导入的表');
            return;
        }
        importTable({ tables: tableNames }).then((res) => {
            proxy.$modal.msgSuccess(res.msg);
            if (res.code === 200) {
                visible.value = false;
                emit('ok');
            }
        });
    }

    defineExpose({
        show
    });
</script>
