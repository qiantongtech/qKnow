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
  @file src/views/kb/bot/detail/botLogTable.vue
  @description Implements the kb bot detail botLogTable view and its page interactions.
  @author fangbiao
  @created 2026-05-15
-->

<template>
    <qt-wrap
        :columns="columns"
        :table-ref="tableRef"
        :config="{
            fullContent: false,
            searchShadow: false
        }"
    >
        <template #search>
            <qt-search-bar
                :visible-count="4"
                :items="searchItems"
                :params="queryParams"
                @query="handleQuery"
                @reset="resetQuery"
            />
        </template>
        <qt-table
            :columns="columns"
            ref="tableRef"
            stripe
            :default-sort="{ prop: 'createTime', order: 'descending' }"
            height="58vh"
            :data="botLogList"
            :loading="loading"
            :total="total"
            v-model:page="queryParams.pageNum"
            v-model:limit="queryParams.pageSize"
            :refresh="queryBotLogPage"
            @sort-change="handleSortChange"
            @pagination="queryBotLogPage"
        >
            <template #columns="{ isColumnVisible }">
                <el-table-column
                  sortable="custom"
                  prop="id"
                  label="编号"
                  align="center"
                  width="60"
                  v-if="isColumnVisible(columns, 'id')"
                >
                    <template #default="scope">
                        <span>{{ scope.row.id }}</span>
                    </template>
                </el-table-column>
                <el-table-column
                    v-if="isColumnVisible(columns, 'input')"
                    :show-overflow-tooltip="{ effect: 'light' }"
                    prop="input"
                    label="输入参数"
                    align="left"
                    min-width="240"
                >
                    <template #default="scope">
                        {{ scope.row.input ?? '-' }}
                    </template>
                </el-table-column>
                <el-table-column
                    v-if="isColumnVisible(columns, 'output')"
                    :show-overflow-tooltip="{ effect: 'light' }"
                    prop="output"
                    label="输出结果"
                    align="left"
                    min-width="240"
                >
                    <template #default="scope">
                        {{ scope.row.output ?? '-' }}
                    </template>
                </el-table-column>
                <el-table-column
                  label="执行状态"
                  align="center"
                  prop="status"
                  width="100"
                  v-if="isColumnVisible(columns, 'status')"
                >
                    <template #default="scope">
                        <div>
                            <qt-dict-tag :options="bot_run_status" :value="scope.row.status" />
                        </div>
                    </template>
                </el-table-column>
                <el-table-column
                  label="运行时间"
                  align="center"
                  prop="runtime"
                  width="130"
                  v-if="isColumnVisible(columns, 'runtime')"
                >
                    <template #default="scope">
                        {{ scope.row.runtime == null ? '-' : scope.row.runtime + ' ms' }}
                    </template>
                </el-table-column>
                <qt-creator-column v-if="isColumnVisible(columns, 'createBy')" />
                <el-table-column
                    v-if="isColumnVisible(columns, 'createTime')"
                    :sort-orders="sortOrders"
                    prop="createTime"
                    label="开始时间"
                    sortable="custom"
                    align="center"
                    width="180"
                    min-width="180"
                >
                    <template #default="scope">
                        {{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}:{s}') }}
                    </template>
                </el-table-column>
                <el-table-column
                    v-if="isColumnVisible(columns, 'actions')"
                    fixed="right"
                    label="操作"
                    align="center"
                    width="100"
                    class-name="small-padding fixed-width"
                >
                    <template #default="scope">
                        <el-button link type="primary" icon="view" @click="handleDetail(scope.row)">
                            详情
                        </el-button>
                    </template>
                </el-table-column>
            </template>
            <template #empty>
                <div class="empty-bg">
                    <img src="@/assets/common/images/empty-state/no-data.png" alt="" />
                    <p>暂无记录</p>
                </div>
            </template>
        </qt-table>
    </qt-wrap>

    <qt-record-detail
        ref="detailRef"
        title="执行日志详情"
        :fields="[
            { key: 'status', label: '执行状态', options: bot_run_status },
            {
                key: 'runtime',
                label: '运行时间',
                format: (value) => (value == null ? '-' : `${value} ms`)
            },
            { key: 'input', label: '输入参数', multiline: true, height: '200px' },
            { key: 'output', label: '输出结果', multiline: true, height: '200px' }
        ]"
    />
</template>

<script setup name="botLogTable">
    import QtRecordDetail from '@/components/QtRecordDetail/index.vue';
    import { botLogPage } from '@/api/kb/bot/botLog.js';

    const columns = ref([
        { prop: 'id', label: '编号', hide: false },
        { prop: 'input', label: '输入参数', hide: false },
        { prop: 'output', label: '输出结果', hide: false },
        { prop: 'status', label: '执行状态', hide: false },
        { prop: 'runtime', label: '运行时间', hide: false },
        { prop: 'createBy', label: '创建人', hide: false },
        { prop: 'createTime', label: '开始时间', hide: false },
        { prop: 'actions', label: '操作', hide: false }
    ]);

    const searchItems = computed(() => [
        {
            label: '输入参数',
            prop: 'input',
            component: { is: 'input', placeholder: '请输入完整输入参数' }
        },
        {
            label: '执行状态',
            prop: 'status',
            component: { is: 'select', options: bot_run_status.value }
        }
    ]);

    const tableRef = ref(null);

    const detailRef = ref(null);

    const { proxy } = getCurrentInstance();
    const { bot_run_status } = proxy.useDict('bot_run_status');

    const botLogList = ref([]);

    const sortOrders = ['descending', 'ascending'];

    const loading = ref(true);
    const total = ref(0);

    const queryParams = ref({
        pageNum: 1,
        pageSize: 10,
        workspaceId: null,
        input: null,
        status: null,
        botId: null,
        orderByColumn: 'createTime',
        isAsc: 'descending'
    });

    const props = defineProps({
        botId: {
            type: Number,
            required: true
        }
    });

    let listVersion = 0;
    // 监听父组件传递的Bot列表变化
    watch(
        () => props.botId,
        () => {
            queryParams.value.pageNum = 1;
            queryBotLogPage();
        },
        { immediate: true }
    );

    async function queryBotLogPage() {
        const version = ++listVersion;
        botLogList.value = [];
        total.value = 0;
        if (!props.botId) {
            loading.value = false;
            return;
        }
        loading.value = true;
        queryParams.value.botId = props.botId;
        try {
            const response = await botLogPage({ ...queryParams.value });
            if (version !== listVersion) return;
            botLogList.value = response.data.rows;
            total.value = response.data.total;
        } catch {
            /* 接口异常由统一拦截器提示，不保留其他父记录的数据。 */
        } finally {
            if (version === listVersion) loading.value = false;
        }
    }

    /** 排序触发事件 */
    function handleSortChange({ prop, order }) {
        queryParams.value.orderByColumn = prop || 'createTime';
        queryParams.value.isAsc = order || 'descending';
        return handleQuery();
    }

    function handleDetail(row) {
        detailRef.value.show(row);
    }
    function handleQuery() {
        queryParams.value.pageNum = 1;
        return queryBotLogPage();
    }
    function resetQuery() {
        queryParams.value.input = null;
        queryParams.value.status = null;
        return handleQuery();
    }
</script>

<style scoped>
    .select-size {
        width: 100%;
    }
</style>
