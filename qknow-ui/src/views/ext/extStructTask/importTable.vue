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
          :columns="tableStore.columns"
          :table-ref="tableRef"
          :config="{ layout: 'qknow', fullContent: false, search: true, actions: { show: false } }"
        >
            <template #search>
                <qt-search-bar
                  v-bind="searchStore"
                  v-model:params="queryParams"
                  :config="{ layout: 'qknow', form: { class: 'btn-style' } }"
                  @query="handleQuery"
                  @reset="resetQuery"
                />
            </template>
            <qt-table
              ref="tableRef"
              :data="dbTableList"
              :loading="loading"
              :total="total"
              v-model:page="queryParams.pageNum"
              v-model:limit="queryParams.pageSize"
              :refresh="getList"
              height="480px"
              row-key="tableName"
              :columns="tableStore.columns"
              @row-click="clickRow"
              @selection-change="handleSelectionChange"
              @pagination="changePage"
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
    import { getDaDatasourceTableList } from '@/api/da/datasource/daDatasource';
    const total = ref(0);
    const visible = ref(false);
    const tables = ref([]);
    const dbTableList = ref([]);
    const { proxy } = getCurrentInstance();
    const loading = ref(true);
    const tableRef = ref(null);
    const searchStore = reactive({
        items: [
            {
                label: '表名称',
                prop: 'tableName',
                component: { is: 'input', placeholder: '请输入表名称', style: { width: '240px' } }
            }
        ]
    });
    const tableStore = reactive({
        columns: [
            { type: 'selection', width: 55, minWidth: 55 },
            { prop: 'tableName', label: '表名称', showOverflowTooltip: true },
            { prop: 'tableComment', label: '表描述', showOverflowTooltip: true }
        ]
    });

    const queryParams = reactive({
        pageNum: 1,
        pageSize: 10,
        tableName: undefined,
        tableComment: undefined
    });

    const emit = defineEmits(['ok', 'importDataTable', 'close-dialog']);

    const handleClose = () => {
        emit('close-dialog');
    };

    const dataSourceId = ref(null);
    const allDataList = ref([]);
    /** 查询参数列表 */
    function show(val) {
        console.log('---导入表----val----', val);
        dataSourceId.value = val.dataSourceId;
        getList();
        visible.value = true;
    }

    /** 单击选择行 */
    function clickRow(row) {
        tableRef.value?.elTableRef?.toggleRowSelection(row);
    }

    /** 多选框选中数据 */
    function handleSelectionChange(selection) {
        tables.value = selection.map((item) => item.tableName);
    }

    const dataList = ref([]);
    /** 查询表数据 */
    function getList() {
        loading.value = true;
        getDaDatasourceTableList(dataSourceId.value).then((res) => {
            allDataList.value = res.data;
            updateFilteredList();
            loading.value = false;
        });
    }

    function updateFilteredList() {
        dataList.value = allDataList.value.filter((item) =>
            !queryParams.tableName || item.tableName.includes(queryParams.tableName)
        );
        total.value = dataList.value.length;
        changePage();
    }

    // 切换分页
    const changePage = () => {
        const startIdx = (queryParams.pageNum - 1) * queryParams.pageSize;
        const endIdx = startIdx + queryParams.pageSize;
        dbTableList.value = dataList.value.slice(startIdx, endIdx);
    };

    /** 搜索按钮操作 */
    function handleQuery() {
        queryParams.pageNum = 1;
        updateFilteredList();
    }

    /** 重置按钮操作 */
    function resetQuery() {
        queryParams.tableName = undefined;
        queryParams.pageNum = 1;
        updateFilteredList();
    }

    /** 导入按钮操作 */
    function handleImportTable() {
        console.log('---导入表----tables----', tables);
        const tableNames = tables.value.join(',');
        if (tableNames == '') {
            proxy.$modal.msgError('请选择要导入的表');
            return;
        }
        const dataTableList = dbTableList.value.filter((e) => tables.value.includes(e.tableName));
        console.log('-------dataTableList----', dataTableList);
        emit('importDataTable', dataTableList);
        visible.value = false;
        emit('ok');
    }

    defineExpose({
        show
    });
</script>
