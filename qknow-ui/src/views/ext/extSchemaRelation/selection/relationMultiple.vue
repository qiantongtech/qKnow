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
  @file src/views/ext/extSchemaRelation/selection/relationMultiple.vue
  @description Implements the ext extSchemaRelation selection relationMultiple view and its page interactions.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
    <el-dialog
        title="关系配置-多选"
        v-model="visible"
        width="1200px"
        :append-to="appendTo"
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
            <qt-table v-bind="tableStore" ref="tableRef">
                <template #startSchemaId="{ row }">
                    {{ getLabelByValue(row.startSchemaId) || '-' }}
                </template>
                <template #endSchemaId="{ row }">
                    {{ getLabelByValue(row.endSchemaId) || '-' }}
                </template>
                <template #inverseFlag="{ row }">
                    <qt-dict-tag :options="inverseOptions" :value="row.inverseFlag" />
                </template>
            </qt-table>
        </qt-wrap>
        <template #footer>
            <div class="dialog-footer">
                <el-button @click="cancel">取 消</el-button>
                <el-button type="primary" @click="confirm">确 定</el-button>
            </div>
        </template>
    </el-dialog>
</template>

<script setup name="RelationMultiple">
    import { useQtTableParams } from '@/composables/useQtTableParams';

    import { listRelation } from '@/api/ext/extSchemaRelation/relation';
    import { getExtSchemaAllList } from '@/api/ext/extSchema/schema';
    defineProps({ appendTo: { type: [Object, String], default: undefined } });
    const { proxy } = getCurrentInstance();
    const { sys_yes_no } = proxy.useDict('sys_yes_no');
    // 关系接口使用 1/0，系统是否字典使用 Y/N。
    const inverseOptions = computed(() =>
        sys_yes_no.value
            .filter(({ value }) => value === 'Y' || value === 'N')
            .map((option) => ({ ...option, value: option.value === 'Y' ? 1 : 0 }))
    );

    const data = reactive({
        queryParams: {
            pageNum: 1,
            pageSize: 10,
            workspaceId: null,
            startSchemaId: null,
            relation: null,
            endSchemaId: null,
            inverseFlag: null,
            createTime: null,
            dateRange: []
        }
    });
    const { queryParams } = toRefs(data);
    const selectOptions = ref([]);

    // -------------------------------------------
    const visible = ref(false);
    // 定义多选数据
    const multiple = ref([]);
    const pageRows = ref([]);
    // 是否分页切换
    const isAuto = ref(false);
    // 当前界面table
    const tableRef = ref(null);
    const searchStore = computed(() => ({
        items: [
            { label: '关系', prop: 'relation', component: { is: 'input' } },
            {
                label: '是否可逆',
                prop: 'inverseFlag',
                component: {
                    is: 'select',
                    options: inverseOptions.value
                }
            }
        ]
    }));

    const emit = defineEmits(['open', 'confirm', 'cancel']);
    const tableStore = reactive({
        config: {
            initResquest: false,
            sort: { prop: 'orderByColumn', order: 'isAsc' },
            table: {
                stripe: true,
                height: '300px',
                rowKey: 'id',
                defaultSort: { prop: 'createTime', order: 'descending' },
                onSelectionChange: handleSelectionChange
            }
        },
        columns: [
            { type: 'selection', width: 55, minWidth: 55, align: 'center' },
            { label: '编号', prop: 'id', width: 60, minWidth: 60, align: 'center', sortable: 'custom' },
            {
                label: '起点',
                prop: 'startSchemaId',
                slot: 'startSchemaId',
                minWidth: 150,
                align: 'center',
                showOverflowTooltip: { effect: 'light' }
            },
            {
                label: '关系',
                prop: 'relation',
                minWidth: 150,
                align: 'center',
                showOverflowTooltip: { effect: 'light' }
            },
            {
                label: '终点',
                prop: 'endSchemaId',
                slot: 'endSchemaId',
                minWidth: 150,
                align: 'center',
                showOverflowTooltip: { effect: 'light' }
            },
            { label: '是否可逆', prop: 'inverseFlag', slot: 'inverseFlag' },
            { label: '创建人', prop: 'createBy', width: 80, minWidth: 80, align: 'center' },
            {
                label: '创建时间',
                prop: 'createTime',
                minWidth: 150,
                align: 'center',
                sortable: 'custom',
                sortOrders: ['descending', 'ascending'],
                date: '{y}-{m}-{d} {h}:{i}'
            }
        ],
        func: requestRelationList,
        params: useQtTableParams(() => queryParams.value, true),
        events: {
            onDataLoaded: restorePageSelection,
            onPageCurrentChange: syncPaginationParams,
            onPageSizeChange: syncPaginationParams,
            onSortChange: syncPaginationParams
        }
    });

    function requestRelationList(params) {
        const { dateRange, ...query } = params;
        isAuto.value = true;
        return listRelation(proxy.addDateRange(query, dateRange)).catch((error) => {
            isAuto.value = false;
            throw error;
        });
    }

    function syncPaginationParams(params) {
        queryParams.value.pageNum = params.pageNum;
        queryParams.value.pageSize = params.pageSize;
        queryParams.value.orderByColumn = params.orderByColumn;
        queryParams.value.isAsc = params.isAsc;
    }

    /** 查询概念全部数据 */
    function getAllList() {
        return getExtSchemaAllList().then((response) => {
            selectOptions.value = response.data.map((item) => ({
                value: item.id,
                label: item.name
            }));
        });
    }

    const getLabelByValue = (value) => {
        const selectedOption = selectOptions.value.find((item) => String(item.value) === String(value));
        return selectedOption ? selectedOption.label : '';
    };

    /** 多选框选中事件 */
    function handleSelectionChange(selection) {
        if (isAuto.value) return;
        const pageIds = new Set(pageRows.value.map((row) => String(row.id)));
        multiple.value = [
            ...multiple.value.filter((row) => !pageIds.has(String(row.id))),
            ...selection
        ];
    }

    /**
     * 选中table的复选框
     * @param {Array} rows 选中的对象数组
     * @param {Boolean} ignoreSelectable 是否忽略可选
     */
    function setSelectionRow(rows, ignoreSelectable) {
        rows.forEach((row) => {
            if (multiple.value.some((item) => String(item.id) === String(row.id))) {
                tableRef.value?.elTableRef?.toggleRowSelection(row, true, ignoreSelectable);
            }
        });
    }

    async function restorePageSelection(rows) {
        isAuto.value = true;
        pageRows.value = rows;
        await nextTick();
        setSelectionRow(rows);
        isAuto.value = false;
    }

    function rest() {
        queryParams.value.pageNum = 1;
        queryParams.value.relation = null;
        queryParams.value.inverseFlag = null;
    }

    /**
     * 打开选择框
     * @param {Array} val 选中的对象数组
     */
    function open(val) {
        visible.value = true;
        multiple.value = Array.isArray(val) ? [...val] : val ? [val] : [];
        rest();
        nextTick(handleQuery);
        getAllList();
    }

    /**
     * 取消按钮
     * @description 取消按钮时，重置所有状态
     */
    function cancel() {
        rest();
        visible.value = false;
    }

    /**
     * 确定按钮
     * @description 确定按钮时，emit confirm 事件，以便父组件接收到选中的数据
     */
    function confirm() {
        if (multiple.value.length == 0) {
            proxy.$modal.msgWarning('未选择数据！');
            return;
        }
        emit('confirm', [...multiple.value]);
        rest();
        visible.value = false;
    }

    /** 查询字典类型列表 */
    /** 搜索按钮操作 */
    function handleQuery() {
        queryParams.value.pageNum = 1;
        tableStore.config.pagination = {
            params: { pageNum: 1, pageSize: queryParams.value.pageSize || 10 }
        };
        tableRef.value?.resetQuery();
    }

    /** 重置按钮操作 */
    function resetQuery() {
        rest();
        handleQuery();
    }

    defineExpose({ open, getAllList, getLabelByValue });
</script>
