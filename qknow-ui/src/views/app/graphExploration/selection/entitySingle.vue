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
  @file src/views/app/graphExploration/selection/entitySingle.vue
  @description Implements the app graphExploration selection entitySingle view and its page interactions.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
    <el-dialog
        title="实体-单选"
        v-model="visible"
        width="1200px"
        style="max-width: calc(100% - 32px)"
        :append-to="$refs['app-container']"
        draggable
        destroy-on-close
        @close="cancel"
    >
        <qt-wrap
            :table-ref="tableRef"
            :columns="tableStore.columns"
            :config="{
                actions: false,
                fullContent: false,
                search: true,
                searchShadow: false
            }"
        >
            <template #search>
                <qt-search-bar
                    v-bind="searchStore"
                    :params="queryParams"
                    :config="{ form: { class: 'btn-style' } }"
                    @query="handleQuery"
                    @reset="resetQuery"
                    :visible-count="4"
                />
            </template>
            <qt-table v-bind="tableStore" ref="tableRef" />
        </qt-wrap>

        <template #footer>
            <div class="dialog-footer">
                <el-button @click="cancel">取 消</el-button>
                <el-button type="primary" @click="confirm">确 定</el-button>
            </div>
        </template>
    </el-dialog>
</template>

<script setup name="ParameterSingle">
    import { useQtTableParams } from '@/composables/useQtTableParams';

    import { getGraphPage } from '@/api/app/graph';
    const { proxy } = getCurrentInstance();

    const props = defineProps({
        graphId: {
            default: {}
        },
        entityType: {
            default: null
        }
    });
    const id = computed(() => props.graphId.id);
    const entityType = computed(() => props.graphId.pageType);
    const data = reactive({
        queryParams: {
            graphId: id.value,
            entityType: entityType.value,
            pageNum: 1,
            pageSize: 10,
            name: null
        }
    });
    const { queryParams } = toRefs(data);
    const tableRef = ref(null);
    const searchStore = reactive({
        items: [
            {
                label: '实体名称',
                prop: 'name',
                component: { is: 'input', placeholder: '请输入实体名称', style: { width: '240px' } }
            }
        ]
    });

    // -------------------------------------------
    const visible = ref(false);
    // 定义单选数据
    const single = ref();
    // 当前界面table
    const emit = defineEmits(['open', 'confirm', 'cancel']);
    const tableStore = reactive({
        config: {
            initResquest: false,
            sort: true,
            table: {
                stripe: true,
                height: '400px',
                highlightCurrentRow: true,
                rowKey: 'id',
                onCurrentChange: handleCurrentChange
            }
        },
        columns: [
            { label: '编号', prop: 'id', width: 60, minWidth: 60, align: 'center', sortable: 'custom' },
            {
                label: '实体名称',
                prop: 'name',
                width: 300,
                minWidth: 300,
                align: 'left',
                showOverflowTooltip: { effect: 'light' }
            },
            {
                label: '描述',
                prop: 'description',
                minWidth: 300,
                align: 'left',
                showOverflowTooltip: { effect: 'light' }
            },
            {
                label: '创建时间',
                prop: 'createTime',
                sortable: 'custom',
                minWidth: 150,
                align: 'center',
                date: '{y}-{m}-{d} {h}:{i}'
            }
        ],
        func: requestGraphPage,
        params: useQtTableParams(() => queryParams.value),
        events: {
            onDataLoaded: restoreCurrentRow,
            onPageCurrentChange: syncPaginationParams,
            onPageSizeChange: syncPaginationParams
        }
    });

    function requestGraphPage(params) {
        return getGraphPage(params);
    }

    function syncPaginationParams(params) {
        queryParams.value.pageNum = params.pageNum;
        queryParams.value.pageSize = params.pageSize;
    }

    /** 单选选中事件 */
    function handleCurrentChange(selection) {
        if (selection) {
            single.value = selection;
        }
    }

    /**
     * 设置当前行
     * @param {Object} row 行对象
     * @returns 更改选中对象
     */
    function setCurrentRow(row, rows = []) {
        if (row) {
            const currentRow = rows.find((item) => item.id == row.id);
            if (currentRow) tableRef.value?.elTableRef?.setCurrentRow(currentRow);
        }
    }

    async function restoreCurrentRow(rows) {
        await nextTick();
        setCurrentRow(single.value, rows);
    }

    /**
     * 打开选择框
     * @param {Array} val 选中的对象数组
     */
    function open(val) {
        queryParams.value.graphId = id.value;
        queryParams.value.entityType = entityType.value;
        queryParams.value.name = null;
        queryParams.value.pageNum = 1;
        visible.value = true;
        single.value = val;
        nextTick(() => tableRef.value?.resetQuery());
    }

    /**
     * 取消按钮
     * @description 取消按钮时，重置所有状态
     */
    function cancel() {
        queryParams.value.pageNum = 1;
        queryParams.value.name = null;
        visible.value = false;
    }

    /**
     * 确定按钮
     * @description 确定按钮时，emit confirm 事件，以便父组件接收到选中的数据
     */
    function confirm() {
        if (!single.value) {
            proxy.$modal.msgWarning('请选择数据！');
            return;
        }
        emit('confirm', single.value);
        visible.value = false;
    }

    /** 查询字典类型列表 */
    /** 搜索按钮操作 */
    function handleQuery() {
        tableRef.value?.resetQuery();
    }

    /** 重置按钮操作 */
    function resetQuery() {
        queryParams.value.name = null;
        queryParams.value.pageNum = 1;
        tableRef.value?.resetQuery();
    }

    defineExpose({ open });
</script>
