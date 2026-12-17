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
        <qt-wrap
          :config="{ fullContent: false, searchShadow: false, actions: { show: false } }"
        >
            <template #search>
                <qt-search-bar
                  v-bind="searchStore"
                  :params="queryParams"
                  :config="{ form: { class: 'btn-style' } }"
                  @query="handleQuery"
                  @reset="resetQuery"
                />
            </template>
            <qt-table v-bind="tableStore" ref="tableRef" />
        </qt-wrap>
        <template #footer>
            <div class="dialog-footer">
                <el-button size="mini" @click="cancel">取 消</el-button>
                <el-button type="primary" size="mini" @click="confirm"> 确 定 </el-button>
            </div>
        </template>
    </el-dialog>
</template>

<script setup name="DocumentMultiple">
import { useQtTableParams } from '@/composables/useQtTableParams';

    import { listDocument } from '@/api/kg/knowledge/document';
    const { proxy } = getCurrentInstance();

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
    // 定义上次勾选数据==用于对比删除
    const oldSelection = ref([]);
    // 是否分页切换
    const isAuto = ref(false);
    // 当前界面table
    const tableRef = ref(null);
    const searchStore = reactive({
        items: [
            {
                label: '文件名称',
                prop: 'name',
                component: { is: 'input', placeholder: '请输入文件名称', style: { width: '240px' } }
            }
        ]
    });

    const emit = defineEmits(['open', 'confirm', 'cancel', 'closeDialog']);
    const tableStore = reactive({
        config: {
            initResquest: false,
            sort: false,
            table: {
                stripe: true,
                height: '420px',
                reserveSelection: true,
                rowKey: 'id',
                onSelectionChange: handleSelectionChange,
                onRowClick: handleRowClick
            }
        },
        columns: [
            { type: 'selection', width: 55, minWidth: 55 },
            { label: '知识分类名称', prop: 'categoryName' },
            { label: '文件名称', prop: 'name', width: 300, minWidth: 300 },
            { label: '文件描述', prop: 'description' },
            { label: '创建人', prop: 'createBy', width: 120, minWidth: 120 },
            { label: '创建时间', prop: 'createTime', width: 120, minWidth: 120, date: '{y}-{m}-{d}' },
            { label: '备注', prop: 'remark' }
        ],
        func: requestDocumentList,
        params: useQtTableParams(() => queryParams.value),
        events: {
            onDataLoaded: restorePageSelection,
            onPageCurrentChange: syncPaginationParams,
            onPageSizeChange: syncPaginationParams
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
        // 清空选中的数据
        tableRef.value?.elTableRef?.clearSelection();
        emit('closeDialog');
    }

    /** 多选框选中事件 */
    function handleSelectionChange(selection) {
        if (isAuto.value) {
            oldSelection.value = selection;
            return;
        }
        // console.log(selection, "===handleSelectionChange");
        if (selection.length > 0) {
            // 如果选中值不是空值且少选了一个值
            if (oldSelection.value.length > selection.length) {
                oldSelection.value.forEach((item) => {
                    let index = selection.findIndex((ece) => ece.id == item.id);
                    if (index == -1) {
                        multiple.value = multiple.value.filter((ece) => item.id != ece.id);
                    }
                });
            }
            if (multiple.value.length > 0) {
                selection.forEach((item) => {
                    let index = multiple.value.findIndex((ece) => ece.id == item.id);
                    if (index == -1) {
                        multiple.value.push(item);
                    }
                });
            } else {
                multiple.value.push(...selection);
            }
        } else {
            // 如果不是分页导致的
            if (!isAuto.value) {
                // 如果选中值，取消到没有选择任何值
                oldSelection.value.forEach((item) => {
                    let index = selection.findIndex((ece) => ece.id == item.id);
                    if (index == -1) {
                        multiple.value = multiple.value.filter((ece) => item.id != ece.id);
                    }
                });
            }
        }
        oldSelection.value = selection;
    }

    /** 行点击事件 */
    function handleRowClick(row) {
        // 检查当前行是否已经在 multiple 中
        const index = multiple.value.findIndex((item) => item.id === row.id);

        // 如果行已经被选中，移除它
        if (index > -1) {
            multiple.value = multiple.value.filter((item) => item.id !== row.id);
        } else {
            // 如果行未被选中，添加到 multiple 中
            multiple.value.push(row);
        }

        // 同步更新表格的选中状态
        tableRef.value?.elTableRef?.toggleRowSelection(row, index === -1);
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
                if (multiple.value.some((item) => item.id == row.id)) {
                    tableRef.value?.elTableRef?.toggleRowSelection(row, true, ignoreSelectable);
                }
            });
        }
    }

    async function restorePageSelection(rows) {
        isAuto.value = true;
        await nextTick();
        setSelectionRow(rows);
        isAuto.value = false;
    }

    function rest() {
        oldSelection.value = [];
        queryParams.value.pageNum = 1;
        queryParams.value.name = null;
    }

    /**
     * 打开选择框
     * @param {Array} val 选中的对象数组
     */
    function open(val) {
        visible.value = true;
        multiple.value = Array.isArray(val) ? [...val] : val ? [val] : [];
        queryParams.value.name = null;
        queryParams.value.pageNum = 1;
        nextTick(() => tableRef.value?.resetQuery());
    }

    /**
     * 取消按钮
     * @description 取消按钮时，重置所有状态
     */
    function cancel() {
        // 清空选中的数据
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
        tableRef.value?.resetQuery();
    }

    /** 重置按钮操作 */
    function resetQuery() {
        oldSelection.value = [];
        queryParams.value.name = null;
        queryParams.value.pageNum = 1;
        tableRef.value?.resetQuery();
    }

    defineExpose({ open });
</script>
