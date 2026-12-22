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
  @file src/views/kb/mcp/detail/mcpToolList.vue
  @description Implements the kb mcp detail mcpToolList view and its page interactions.
  @author fangbiao
  @created 2026-07-30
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
            :data="mcpConfigList"
            :loading="loading"
            :total="total"
            v-model:page="queryParams.pageNum"
            v-model:limit="queryParams.pageSize"
            :refresh="queryMcpToolPage"
            :default-sort="defaultSort"
            @sort-change="handleSortChange"
            @pagination="queryMcpToolPage"
        >
            <template #columns="{ isColumnVisible }">
                <el-table-column
                  label="编号"
                  align="center"
                  prop="id"
                  width="60"
                  v-if="isColumnVisible(columns, 'id')"
                />
                <el-table-column
                    v-if="isColumnVisible(columns, 'name')"
                    label="MCP工具名称"
                    align="left"
                    prop="name"
                    min-width="300"
                    show-overflow-tooltip
                >
                    <template #default="scope">
                        <el-link
                            type="primary"
                            :underline="false"
                            @click="detailRef.show(scope.row)"
                        >
                            {{ scope.row.name || '-' }}
                        </el-link>
                    </template>
                </el-table-column>
                <el-table-column
                  min-width="300"
                  label="描述"
                  align="left"
                  prop="description"
                  v-if="isColumnVisible(columns, 'description')"
                >
                    <template #default="scope">
                        {{ scope.row.description || '-' }}
                    </template>
                </el-table-column>
                <qt-creator-column v-if="isColumnVisible(columns, 'createBy')" />
                <el-table-column
                    v-if="isColumnVisible(columns, 'createTime')"
                    label="创建时间"
                    prop="createTime"
                    min-width="150"
                    align="center"
                    sortable="custom"
                    :sort-orders="['descending', 'ascending']"
                >
                    <template #default="{ row }">
                        {{ parseTime(row.createTime, '{y}-{m}-{d} {h}:{i}') || '-' }}
                    </template>
                </el-table-column>
                <el-table-column
                  label="操作"
                  fixed="right"
                  width="100"
                  align="center"
                  v-if="isColumnVisible(columns, 'actions')"
                >
                    <template #default="{ row }">
                        <el-button link type="primary" icon="View" @click="detailRef.show(row)">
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
        title="MCP 工具详情"
        :fields="[
            { key: 'name', label: 'MCP工具名称' },
            { key: 'description', label: '描述', multiline: true }
        ]"
    />
</template>

<script setup name="McpToolList">
    import QtRecordDetail from '@/components/QtRecordDetail/index.vue';
    import { mcpToolPage } from '@/api/kb/mcp/mcpTool';

    const columns = ref([
        { prop: 'id', label: '编号', hide: false },
        { prop: 'name', label: 'MCP工具名称', hide: false },
        { prop: 'description', label: '描述', hide: false },
        { prop: 'createBy', label: '创建人', hide: false },
        { prop: 'createTime', label: '创建时间', hide: false },
        { prop: 'actions', label: '操作', hide: false }
    ]);

    const tableRef = ref(null);
    const detailRef = ref(null);
    const searchItems = [
        { label: 'MCP工具名称', prop: 'name', component: { is: 'input' } },
        {
            label: '描述',
            prop: 'description',
            component: { is: 'input', placeholder: '请输入完整描述' }
        }
    ];

    const { proxy } = getCurrentInstance();

    const mcpConfigList = ref([]);
    const loading = ref(true);
    const total = ref(0);
    const defaultSort = ref({ prop: 'createTime', order: 'descending' });

    const data = reactive({
        mcpConfigDetail: {},
        form: {},
        queryParams: {
            pageNum: 1,
            pageSize: 10,
            name: null,
            description: null,
            orderByColumn: 'createTime',
            isAsc: 'descending'
        }
    });

    const { queryParams, form } = toRefs(data);

    const props = defineProps({
        mcpId: {
            type: Number,
            required: true
        }
    });

    let listVersion = 0;
    // 监听父组件传递的Bot列表变化
    watch(
        () => props.mcpId,
        () => {
            queryParams.value.pageNum = 1;
            queryMcpToolPage();
        },
        { immediate: true }
    );

    /** 查询mcp 配置列表 */
    async function queryMcpToolPage() {
        const version = ++listVersion;
        mcpConfigList.value = [];
        total.value = 0;
        if (!props.mcpId) {
            loading.value = false;
            return;
        }
        loading.value = true;
        queryParams.value.mcpId = props.mcpId;
        try {
            const response = await mcpToolPage({ ...queryParams.value });
            if (version !== listVersion) return;
            mcpConfigList.value = response.data.rows;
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

    function handleQuery() {
        queryParams.value.pageNum = 1;
        return queryMcpToolPage();
    }
    function resetQuery() {
        queryParams.value.name = null;
        queryParams.value.description = null;
        return handleQuery();
    }
</script>
