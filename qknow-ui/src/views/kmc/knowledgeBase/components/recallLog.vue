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
  @file src/views/kmc/knowledgeBase/components/recallLog.vue
  @description Implements the kmc knowledgeBase components recallLog view and its page interactions.
  @author chuhongen
  @created 2026-05-07
-->

<template>
    <div class="app-container">
        <qt-wrap :columns="columns" :table-ref="tableRef">
            <template #search>
                <qt-search-bar
                    :items="searchItems"
                    :params="queryParams"
                    :visible-count="4"
                    @query="handleQuery"
                    @reset="resetQuery"
                />
            </template>
            <template #actions-data>
                <el-button icon="Back" @click="back">返回</el-button>
            </template>
            <qt-table
                ref="tableRef"
                :columns="columns"
                :data="rows"
                :loading="loading"
                :total="total"
                :refresh="getList"
                v-model:page="queryParams.pageNum"
                v-model:limit="queryParams.pageSize"
                stripe
                row-key="id"
                :default-sort="{ prop: 'createTime', order: 'descending' }"
                @pagination="getList"
                @sort-change="handleSortChange"
            >
                <template #query="{ row }">
                    <el-button link type="primary" @click="detailRef.show(row)">
                        {{ row.query || '-' }}
                    </el-button>
                </template>
                <template #operation="{ row }">
                    <el-button link type="primary" icon="View" @click="detailRef.show(row)">
                        详情
                    </el-button>
                </template>
            </qt-table>
        </qt-wrap>
        <qt-record-detail
            :key="route.params.kbId"
            ref="detailRef"
            title="召回记录详情"
            :fields="detailFields"
        />
    </div>
</template>

<script setup name="RecallLog">
    import { getCurrentInstance, reactive, ref, watch } from 'vue';
    import { useRoute } from 'vue-router';
    import { listLog } from '@/api/kmc/knowledgeBase/log';
    import QtRecordDetail from '@/components/QtRecordDetail/index.vue';

    const { proxy } = getCurrentInstance();
    const route = useRoute();
    const tableRef = ref(null);
    const detailRef = ref(null);
    const rows = ref([]);
    const loading = ref(false);
    const total = ref(0);
    let version = 0;
    const queryParams = reactive({
        pageNum: 1,
        pageSize: 10,
        query: null,
        createTime: null,
        orderByColumn: 'createTime',
        isAsc: 'descending'
    });
    const searchItems = [
        {
            label: '问题',
            prop: 'query',
            component: { is: 'input', placeholder: '请输入问题', class: 'el-form-input-width' }
        },
        {
            label: '创建时间',
            prop: 'createTime',
            component: {
                is: 'date-picker',
                type: 'datetime',
                format: 'YYYY-MM-DD HH:mm:ss',
                valueFormat: 'YYYY-MM-DD HH:mm:ss',
                placeholder: '请选择创建时间（精确匹配）',
                class: 'el-form-input-width'
            }
        }
    ];
    const columns = ref([
        { label: '编号', prop: 'id', width: 60, minWidth: 60, align: 'center', sortable: 'custom' },
        {
            label: '问题',
            prop: 'query',
            slot: 'query',
            minWidth: 300,
            align: 'left',
            showOverflowTooltip: true
        },
        { label: '创建人', prop: 'createBy', width: 80, minWidth: 80, align: 'center' },
        {
            label: '创建时间',
            prop: 'createTime',
            minWidth: 150,
            align: 'center',
            date: '{y}-{m}-{d} {h}:{i}',
            sortable: 'custom'
        },
        {
            label: '操作',
            slot: 'operation',
            width: 90,
            minWidth: 90,
            align: 'center',
            fixed: 'right'
        }
    ]);
    const detailFields = [
        { key: 'id', label: '编号' },
        { key: 'query', label: '问题', multiline: true }
    ];
    async function getList() {
        const current = ++version;
        const knowledgeId = route.params.kbId;
        if (!knowledgeId) return;
        loading.value = true;
        try {
            const response = await listLog({ ...queryParams, knowledgeId });
            if (current !== version) return;
            rows.value = response.data.rows;
            total.value = response.data.total;
        } catch {
            if (current === version) {
                rows.value = [];
                total.value = 0;
            }
        } finally {
            if (current === version) loading.value = false;
        }
    }
    function handleQuery() {
        queryParams.pageNum = 1;
        getList();
    }
    function resetQuery() {
        queryParams.query = null;
        queryParams.createTime = null;
        handleQuery();
    }
    function handleSortChange({ prop, order }) {
        queryParams.orderByColumn = order ? prop : 'createTime';
        queryParams.isAsc = order || 'descending';
        handleQuery();
    }
    function back() {
        proxy.$tab.closeOpenPage({ path: '/kmc/' + route.params.kbId + '/recall' });
    }
    watch(
        () => route.params.kbId,
        () => {
            rows.value = [];
            total.value = 0;
            resetQuery();
        },
        { immediate: true }
    );
</script>
