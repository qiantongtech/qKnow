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
  @file src/views/system/monitor/logininfor/index.vue
  @description Implements the system monitor logininfor index view and its page interactions.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
    <div ref="app-container" class="app-container">
        <qt-wrap
          :columns="tableStore.columns"
          :table-ref="tableRef"
          :config="{
            fullContent: false,
            searchClass: 'pagecont-top',
            contentClass: 'pagecont-bottom'
          }"
        >
            <template #search>
                <qt-search-bar
                  v-bind="searchStore"
                  :params="tableStore.params"
                  :config="{ form: { class: 'btn-style', labelWidth: '68px' } }"
                  @query="handleQuery"
                  @reset="resetQuery"
                />
            </template>
            <template #actions-data>
                <el-button
                  v-hasPermi="['monitor:logininfor:remove']"
                  type="danger"
                  plain
                  :disabled="multiple"
                  @click="handleDelete"
                >
                    <i class="iconfont-mini icon-a-shanchuxianxing"></i>
                    删除</el-button>
                <el-button
                  v-hasPermi="['monitor:logininfor:remove']"
                  type="danger"
                  plain
                  @click="handleClean"
                >
                    <i class="iconfont-mini icon-a-shanchuxianxing"></i>
                    清空</el-button>
                <el-button
                  v-hasPermi="['monitor:logininfor:unlock']"
                  type="primary"
                  plain
                  icon="Unlock"
                  :disabled="single"
                  @click="handleUnlock"
                >解锁</el-button>
                <el-button
                  v-hasPermi="['monitor:logininfor:export']"
                  type="warning"
                  plain
                  @click="handleExport"
                >
                    <i class="iconfont-mini icon-daochu"></i>
                    导出</el-button>
            </template>
            <qt-table v-bind="tableStore" ref="tableRef" />
        </qt-wrap>
    </div>
</template>

<script setup name="Logininfor">
    import {
        list,
        delLogininfor,
        cleanLogininfor,
        unlockLogininfor
    } from '@/api/system/monitor/logininfor.js';

    const { proxy } = getCurrentInstance();
    const { sys_common_status } = proxy.useDict('sys_common_status');

    const ids = ref([]);
    const single = ref(true);
    const multiple = ref(true);
    const selectName = ref('');

    // 查询参数
    const queryParams = ref({
        pageNum: 1,
        pageSize: 10,
        ipaddr: undefined,
        userName: undefined,
        status: undefined,
        orderByColumn: undefined,
        isAsc: undefined,
        dateRange: []
    });
    const tableRef = ref(null);
    const searchStore = reactive({
        items: [
            {
                label: '登录地址',
                prop: 'ipaddr',
                component: { is: 'input', class: 'el-form-input-width' }
            },
            {
                label: '用户名称',
                prop: 'userName',
                component: { is: 'input', class: 'el-form-input-width' }
            },
            {
                label: '状态',
                prop: 'status',
                component: {
                    is: 'select',
                    options: sys_common_status,
                    placeholder: '登录状态',
                    class: 'el-form-input-width'
                }
            },
            {
                label: '登录时间',
                prop: 'dateRange',
                component: {
                    is: 'date-picker',
                    type: 'daterange',
                    valueFormat: 'YYYY-MM-DD HH:mm:ss',
                    rangeSeparator: '-',
                    startPlaceholder: '开始日期',
                    endPlaceholder: '结束日期',
                    defaultTime: [new Date(2000, 1, 1, 0, 0, 0), new Date(2000, 1, 1, 23, 59, 59)],
                    class: 'el-form-input-width'
                }
            }
        ]
    });
    const tableStore = reactive({
        config: {
            sort: {
                prop: 'orderByColumn',
                order: 'isAsc'
            },
            table: {
                stripe: true,
                defaultSort: { prop: 'loginTime', order: 'descending' },
                onSelectionChange: handleSelectionChange
            }
        },
        columns: [
            { type: 'selection', width: 55, minWidth: 55 },
            { label: '访问编号', prop: 'infoId' },
            { label: '用户名称', prop: 'userName', width: 120, minWidth: 120, sortable: 'custom' },
            { label: '地址', prop: 'ipaddr', showOverflowTooltip: true },
            { label: '登录地点', prop: 'loginLocation', showOverflowTooltip: true },
            { label: '操作系统', prop: 'os', showOverflowTooltip: true },
            { label: '浏览器', prop: 'browser', showOverflowTooltip: true },
            { label: '登录状态', prop: 'status', dict: 'sys_common_status' },
            { label: '描述', prop: 'msg', showOverflowTooltip: true },
            {
                label: '访问时间',
                prop: 'loginTime',
                width: 180,
                minWidth: 180,
                sortable: 'custom',
                date: '{y}-{m}-{d} {h}:{i}:{s}'
            }
        ],
        func: requestLogininfor,
        params: queryParams.value,
        events: {
            onPageCurrentChange: syncPaginationParams,
            onPageSizeChange: syncPaginationParams
        }
    });

    /** 查询登录日志列表 */
    function requestLogininfor(params) {
        const { dateRange, pageNum, pageSize, ...filters } = params;
        queryParams.value.pageNum = pageNum;
        queryParams.value.pageSize = pageSize;
        return list(proxy.addDateRange({ ...filters, pageNum, pageSize }, dateRange)).then((response) => ({
            data: { rows: response.rows, total: response.total }
        }));
    }

    function syncPaginationParams(params) {
        queryParams.value.pageNum = params.pageNum;
        queryParams.value.pageSize = params.pageSize;
    }

    /** 搜索按钮操作 */
    function handleQuery() {
        tableRef.value?.resetQuery();
    }

    /** 重置按钮操作 */
    function resetQuery() {
        queryParams.value.dateRange = [];
        queryParams.value.pageNum = 1;
        tableRef.value?.resetQuery();
    }

    /** 多选框选中数据 */
    function handleSelectionChange(selection) {
        ids.value = selection.map((item) => item.infoId);
        multiple.value = !selection.length;
        single.value = selection.length != 1;
        selectName.value = selection.map((item) => item.userName);
    }

    /** 删除按钮操作 */
    function handleDelete(row) {
        const infoIds = row.infoId || ids.value;
        proxy.$modal
            .confirm('是否确认删除访问编号为"' + infoIds + '"的数据项?')
            .then(function () {
                return delLogininfor(infoIds);
            })
            .then(() => {
                tableRef.value?.getList();
                proxy.$modal.msgSuccess('删除成功');
            })
            .catch(() => {});
    }

    /** 清空按钮操作 */
    function handleClean() {
        proxy.$modal
            .confirm('是否确认清空所有登录日志数据项?')
            .then(function () {
                return cleanLogininfor();
            })
            .then(() => {
                tableRef.value?.getList();
                proxy.$modal.msgSuccess('清空成功');
            })
            .catch(() => {});
    }

    /** 解锁按钮操作 */
    function handleUnlock() {
        const username = selectName.value;
        proxy.$modal
            .confirm('是否确认解锁用户"' + username + '"数据项?')
            .then(function () {
                return unlockLogininfor(username);
            })
            .then(() => {
                proxy.$modal.msgSuccess('用户' + username + '解锁成功');
            })
            .catch(() => {});
    }

    /** 导出按钮操作 */
    function handleExport() {
        proxy.download(
            'monitor/logininfor/export',
            {
                ...queryParams.value
            },
            `config_${new Date().getTime()}.xlsx`
        );
    }

</script>
