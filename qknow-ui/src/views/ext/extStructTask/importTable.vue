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
      :append-to="$refs['app-container']"
      draggable
      destroy-on-close
      @close="handleClose"
    >
        <qt-wrap
          :config="{ fullContent: false, search: true, actions: { show: false } }"
        >
            <template #search>
                <qt-search-bar
                  v-bind="searchStore"
                  v-model:params="queryParams"
                  :config="{ form: { class: 'btn-style' } }"
                  @query="handleQuery"
                  @reset="resetQuery"
                />
            </template>
            <qt-table
              ref="tableRef"
              v-bind="tableStore"
            />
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

import { nextTick } from 'vue';

import { getDaDatasourceTableList } from '@/api/da/datasource/daDatasource';
    const visible = ref(false);
    const tables = ref([]);
    const { proxy } = getCurrentInstance();
    const tableRef = ref(null);
    const searchStore = reactive({
        items: [
            {
                label: '表名称',
                prop: 'tableName',
                component: { is: 'input', placeholder: '请输入表名称', class: 'import-table-search' }
            }
        ]
    });
    const queryParams = reactive({
        pageNum: 1,
        pageSize: 10,
        tableName: undefined,
        tableComment: undefined
    });
    const dataSourceId = ref(null);
    const allDataList = ref([]);
    let loadedDataSourceId;
    const tableStore = reactive({
        config: {
            initResquest: false,
            autoPagination: true,
            table: {
                height: '480px',
                rowKey: 'tableName',
                onRowClick: clickRow,
                onSelectionChange: handleSelectionChange
            }
        },
        columns: [
            { type: 'selection', width: 55, minWidth: 55, reserveSelection: true },
            { prop: 'tableName', label: '表名称', showOverflowTooltip: true },
            { prop: 'tableComment', label: '表描述', showOverflowTooltip: true }
        ],
        func: () => {
            if (loadedDataSourceId === dataSourceId.value) {
                return Promise.resolve({ data: allDataList.value });
            }
            return getDaDatasourceTableList(dataSourceId.value).then((response) => {
                allDataList.value = response.data || [];
                loadedDataSourceId = dataSourceId.value;
                return { data: allDataList.value };
            });
        },
        params: useQtTableParams(() => queryParams),
        events: {
            formatData: (rows, params) => rows.filter((item) =>
                !params.tableName || item.tableName.includes(params.tableName)
            )
        }
    });

    const emit = defineEmits(['ok', 'importDataTable', 'close-dialog']);

    const handleClose = () => {
        emit('close-dialog');
    };

    /** 查询参数列表 */
    async function show(val) {
        dataSourceId.value = val.dataSourceId;
        loadedDataSourceId = undefined;
        queryParams.tableName = undefined;
        tables.value = [];
        visible.value = true;
        await nextTick();
        tableRef.value?.resetQuery();
    }

    /** 单击选择行 */
    function clickRow(row) {
        tableRef.value?.elTableRef?.toggleRowSelection(row);
    }

    /** 多选框选中数据 */
    function handleSelectionChange(selection) {
        tables.value = selection.map((item) => item.tableName);
    }

    /** 搜索按钮操作 */
    function handleQuery() {
        tableRef.value?.resetQuery();
    }

    /** 重置按钮操作 */
    function resetQuery() {
        queryParams.tableName = undefined;
        tableRef.value?.resetQuery();
    }

    /** 导入按钮操作 */
    function handleImportTable() {
        console.log('---导入表----tables----', tables);
        const tableNames = tables.value.join(',');
        if (tableNames == '') {
            proxy.$modal.msgError('请选择要导入的表');
            return;
        }
        const dataTableList = allDataList.value.filter((item) => tables.value.includes(item.tableName));
        emit('importDataTable', dataTableList);
        visible.value = false;
        emit('ok');
    }

    defineExpose({
        show
    });
</script>

<style scoped>
.import-table-search {
  width: 240px;
}
</style>
