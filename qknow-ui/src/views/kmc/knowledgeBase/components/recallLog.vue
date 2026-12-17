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
    <div ref="app-container" class="app-container">
        <qt-wrap
          :columns="tableStore.columns"
          :table-ref="tableRef"
          :config="{ fullContent: true }"
        >
            <template #search>
                <qt-search-bar
                  :items="searchStore.items"
                  :params="queryParams"
                  :config="{ form: { class: 'btn-style' } }"
                  @query="handleQuery"
                  @reset="resetQuery"
                />
            </template>
            <qt-table v-bind="tableStore" ref="tableRef">
                <template #updateBy="{ row }">{{ row.createBy || '-' }}</template>
                <template #updateTime="{ row }">
                    <span>{{ parseTime(row.createTime, '{y}-{m}-{d} {h}:{i}') }}</span>
                </template>
                <template #empty>
                    <div class="empty-bg">
                        <img src="@/assets/common/images/empty-state/no-data.png" alt="" />
                        <p>暂无记录</p>
                    </div>
                </template>
            </qt-table>
        </qt-wrap>
    </div>
</template>

<script setup name="Log">
import { useQtTableParams } from '@/composables/useQtTableParams';

    import { ref } from 'vue';

import { listLog } from '@/api/kmc/knowledgeBase/log';

    const route = useRoute();

    const tableRef = ref(null);
    const searchStore = reactive({
        items: [
            {
                label: '问题',
                prop: 'query',
                component: { is: 'input', placeholder: '请输入问题', class: 'el-form-input-width' }
            }
        ]
    });

    const data = reactive({
        queryParams: {
            pageNum: 1,
            pageSize: 10,
            knowledgeId: null,
            query: null,
            createTime: null,
            orderByColumn: 'createTime',
            isAsc: 'desc'
        }
    });

    const { queryParams } = toRefs(data);

    const tableStore = reactive({
        config: {
            sort: true,
            table: {
                stripe: true,
                defaultSort: { prop: 'createTime', order: 'descending' }
            }
        },
        columns: [
            { label: '编号', prop: 'id', width: 80, minWidth: 80, sortable: 'custom' },
            { label: '问题', prop: 'query', width: 300, minWidth: 300, align: 'left', showOverflowTooltip: { effect: 'light' } },
            { label: '创建人', prop: 'createBy' },
            { label: '创建时间', prop: 'createTime', width: 180, minWidth: 180, sortable: 'custom', date: '{y}-{m}-{d} {h}:{i}' },
            { label: '更新人', prop: 'upadteBy', slot: 'updateBy' },
            { label: '更新时间', prop: 'updateTime', width: 180, minWidth: 180, sortable: 'custom', slot: 'updateTime' }
        ],
        func: listLog,
        params: useQtTableParams(() => queryParams.value, true),
        events: {
            onSortChange: (params) => {
                queryParams.value.orderByColumn = params.orderByColumn;
                queryParams.value.isAsc = params.isAsc;
            }
        }
    });

    watch(
        () => route.params.kbId,
        (newKbId) => {
            if (newKbId) {
                queryParams.value.knowledgeId = Number(newKbId);
                tableRef.value?.resetQuery();
            }
        },
        { deep: true, immediate: true }
    );

    /** 搜索按钮操作 */
    function handleQuery() {
        queryParams.value.pageNum = 1;
        tableRef.value?.resetQuery();
    }

    /** 重置按钮操作 */
    function resetQuery() {
        handleQuery();
    }

</script>
