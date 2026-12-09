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
    <div ref="app-container" class="app-container">
        <qt-wrap
          :columns="tableStore.columns"
          :table-ref="tableRef"
          :config="{ layout: 'qknow', fullContent: true, searchClass: 'pagecont-top', contentClass: 'pagecont-bottom' }"
        >
            <template #search>
                <qt-search-bar
                  :items="searchStore.items"
                  :params="queryParams"
                  :config="{ layout: 'qknow', form: { class: 'btn-style' } }"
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
                        <img src="@/assets/common/images/empty-state/noData.png" alt="" />
                        <p>暂无记录</p>
                    </div>
                </template>
            </qt-table>
        </qt-wrap>
    </div>
</template>

<script setup name="Log">
    import { listLog, delLog } from '@/api/kmc/knowledgeBase/log';
    import { ref } from 'vue';

    const { proxy } = getCurrentInstance();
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
            sort: false,
            table: {
                stripe: true,
                defaultSort: { prop: 'createTime', order: 'descending' }
            }
        },
        columns: [
            { label: '编号', prop: 'id', width: 80, minWidth: 80, sortable: true },
            { label: '问题', prop: 'query', width: 300, minWidth: 300, align: 'left', showOverflowTooltip: { effect: 'light' } },
            { label: '创建人', prop: 'createBy' },
            { label: '创建时间', prop: 'createTime', width: 180, minWidth: 180, sortable: true, date: '{y}-{m}-{d} {h}:{i}' },
            { label: '更新人', prop: 'upadteBy', slot: 'updateBy' },
            { label: '更新时间', prop: 'updateTime', width: 180, minWidth: 180, sortable: true, slot: 'updateTime' }
        ],
        func: listLog,
        params: queryParams.value,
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

    /** 查询召回记录列表 */
    function getList() {
        tableRef.value?.getList();
    }

    /** 搜索按钮操作 */
    function handleQuery() {
        queryParams.value.pageNum = 1;
        tableRef.value?.resetQuery();
    }

    /** 重置按钮操作 */
    function resetQuery() {
        handleQuery();
    }

    /** 删除按钮操作 */
    function handleDelete(row) {
        const _ids = row.id || ids.value;
        proxy.$modal
            .confirm('是否确认删除召回记录编号为"' + _ids + '"的数据项？')
            .then(function () {
                return delLog(_ids);
            })
            .then(() => {
                getList();
                proxy.$modal.msgSuccess('删除成功');
            })
            .catch(() => {});
    }
</script>
