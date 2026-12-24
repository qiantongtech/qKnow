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
  @file src/views/kg/knowledge/document/selection/documentMultiple.vue
  @description Implements the kg knowledge document selection documentMultiple view and its page interactions.
  @author chuhongen
  @created 2026-05-07
-->

<template>
    <el-dialog
        title="知识文件"
        v-model="visible"
        width="1200px"
        :append-to="$refs['app-container']"
        draggable
        destroy-on-close
        @close="handleClose"
    >
        <qt-wrap :config="{ actions: false, fullContent: false, searchShadow: false }" :columns="tableStore.columns" :table-ref="tableRef">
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
              <template #categoryName="{ row }">
                <qt-category-tag :name="row.categoryName" />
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

<script setup name="DocumentMultiple">
    // 选择弹框沿用知识文件真实类型筛选。
    import { useQtTableParams } from '@/composables/useQtTableParams';
    import { getFileIcon } from '@/utils/fileIcon';

    import { listDocument } from '@/api/kg/knowledge/document';
    const { proxy } = getCurrentInstance();
    const { kmc_file_type } = proxy.useDict('kmc_file_type');

    const data = reactive({
        queryParams: {
            pageNum: 1,
            pageSize: 10,
            syncStatus: 2,
            workspaceId: null,
            categoryId: null,
            categoryName: null,
            name: null,
            path: null,
            description: null,
            createTime: null,
            dateRange: []
        }
    });
    const { queryParams } = toRefs(data);

    const props = defineProps({
        visible: {
            type: Boolean,
            default: false
        }
    });

    // -------------------------------------------
    const visible = ref(props.visible);
    // 定义多选数据
    const multiple = ref([]);
    const pageRows = ref([]);
    // 是否分页切换
    const isAuto = ref(false);
    // 当前界面table
    const tableRef = ref(null);
    const searchStore = computed(() => ({
        items: [
            { label: '文件名称', prop: 'name', component: { is: 'input' } },
            {
                label: '文件类型',
                prop: 'fileType',
                component: { is: 'select', options: kmc_file_type.value }
            }
        ]
    }));

    const emit = defineEmits(['open', 'confirm', 'cancel', 'closeDialog']);
    const tableStore = reactive({
        config: {
            initResquest: false,
            sort: { prop: 'orderByColumn', order: 'isAsc' },
            table: {
                stripe: true,
                height: '420px',
                rowKey: 'id',
                defaultSort: { prop: 'createTime', order: 'descending' },
                onSelectionChange: handleSelectionChange,
                onRowClick: handleRowClick
            }
        },
        columns: [
            { type: 'selection', width: 55, minWidth: 55, align: 'center' },
            { label: '编号', prop: 'id', width: 60, minWidth: 60, align: 'center', sortable: 'custom' },
            {
                label: '文件名称',
                prop: 'name',
                minWidth: 400,
                align: 'left',
                showOverflowTooltip: false,
                info: {
                    icon: (row) => getFileIcon(row.name),
                    title: 'name',
                    desc: 'description'
                }
            },
            { label: '文件分类', prop: 'categoryName', slot: 'categoryName', minWidth: 150, align: 'left', showOverflowTooltip: false },
            {
                label: '备注',
                prop: 'remark',
                minWidth: 250,
                align: 'left',
                showOverflowTooltip: { effect: 'light' }
            },
            { label: '创建人', prop: 'createBy', width: 80, minWidth: 80, align: 'center' },
            {
                label: '创建时间',
                prop: 'createTime',
                minWidth: 150,
                align: 'center',
                date: '{y}-{m}-{d} {h}:{i}',
                sortable: 'custom',
                sortOrders: ['descending', 'ascending']
            }
        ],
        func: requestDocumentList,
        params: useQtTableParams(() => queryParams.value, true),
        events: {
            onDataLoaded: restorePageSelection,
            onPageCurrentChange: syncPaginationParams,
            onPageSizeChange: syncPaginationParams,
            onSortChange: syncPaginationParams
        }
    });

    function requestDocumentList(params) {
        const { dateRange, ...query } = params;
        isAuto.value = true;
        return listDocument(proxy.addDateRange(query, dateRange)).catch((error) => {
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

    watch(
        () => props.visible,
        (newOpen) => {
            console.log('------visible改变------', newOpen);
            visible.value = newOpen;
            if (newOpen) {
                nextTick(() => tableRef.value?.resetQuery());
            }
        }
    );

    function handleClose() {
        isAuto.value = true;
        tableRef.value?.elTableRef?.clearSelection();
        emit('closeDialog');
    }

    /** 合并当前页选择，保留其他页及传入的已选记录。 */
    function handleSelectionChange(selection) {
        if (isAuto.value) return;
        const pageIds = new Set(pageRows.value.map((row) => String(row.id)));
        multiple.value = [
            ...multiple.value.filter((row) => !pageIds.has(String(row.id))),
            ...selection
        ];
    }

    /** 行点击事件 */
    function handleRowClick(row) {
        tableRef.value?.elTableRef?.toggleRowSelection(row);
    }

    /**
     * 选中table的复选框
     * @param {Array} rows 选中的对象数组
     * @param {Boolean} ignoreSelectable 是否忽略可选
     */
    function setSelectionRow(rows, ignoreSelectable) {
        // 选中数据
        if (rows.length > 0) {
            rows.forEach((row) => {
                if (multiple.value.some((item) => String(item.id) === String(row.id))) {
                    tableRef.value?.elTableRef?.toggleRowSelection(row, true, ignoreSelectable);
                }
            });
        }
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
        queryParams.value.name = null;
        queryParams.value.fileType = null;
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
    }

    /**
     * 取消按钮
     * @description 取消按钮时，重置所有状态
     */
    function cancel() {
        isAuto.value = true;
        tableRef.value?.elTableRef?.clearSelection();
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

    /** 查询列表 */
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

    defineExpose({ open });
</script>
