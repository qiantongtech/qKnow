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
      :append-to="$refs['app-container']"
      draggable
      destroy-on-close
      @close="cancel"
    >
        <qt-wrap
          :columns="tableStore.columns"
          :table-ref="tableRef"
          :config="{ fullContent: false, search: true, searchShadow: false, actions: { show: false } }"
        >
            <template #search>
                <div v-show="showSearch" class="pagecont-top">
                <qt-search-bar
                  v-bind="searchStore"
                  :params="queryParams"
                  :config="{ form: { class: 'btn-style', labelWidth: '68px' } }"
                  @query="handleQuery"
                  @reset="resetQuery"
                />
                </div>
            </template>
            <qt-table v-bind="tableStore" ref="tableRef">
                <template #startSchemaId="{ row }">
                    {{ getLabelByValue(row.startSchemaId) || '-' }}
                </template>
                <template #endSchemaId="{ row }">
                    {{ getLabelByValue(row.endSchemaId) || '-' }}
                </template>
                <template #inverseFlag="{ row }">
                    {{ row.inverseFlag === 1 ? '是' : row.inverseFlag === 0 ? '否' : '-' }}
                </template>
            </qt-table>
        </qt-wrap>
        <template #footer>
            <div class="dialog-footer">
                <el-button size="mini" @click="cancel">取 消</el-button>
                <el-button type="primary" size="mini" @click="confirm"> 确 定 </el-button>
            </div>
        </template>
    </el-dialog>
</template>

<script setup name="RelationMultiple">
    import { listRelation } from '@/api/ext/extSchemaRelation/relation';
import { getExtSchemaAllList } from '@/api/ext/extSchema/schema';
    const { proxy } = getCurrentInstance();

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
    const showSearch = ref(true);
    // 定义多选数据
    const multiple = ref([]);
    // 是否分页切换
    const isAuto = ref(false);
    // 当前界面table
    const tableRef = ref(null);
    const searchStore = reactive({
        items: [
            {
                label: '关系',
                prop: 'relation',
                component: { is: 'input', placeholder: '请输入关系', style: { width: '240px' } }
            }
        ]
    });

    const emit = defineEmits(['open', 'confirm', 'cancel']);
    const tableStore = reactive({
        config: {
            initResquest: false,
            sort: false,
            table: {
                stripe: true,
                height: '300px',
                reserveSelection: true,
                rowKey: 'id',
                onSelectionChange: handleSelectionChange
            }
        },
        columns: [
            { type: 'selection', width: 55, minWidth: 55 },
            { label: '起点', prop: 'startSchemaId', slot: 'startSchemaId' },
            { label: '关系', prop: 'relation' },
            { label: '终点', prop: 'endSchemaId', slot: 'endSchemaId' },
            { label: '是否可逆', prop: 'inverseFlag', slot: 'inverseFlag' }
        ],
        func: requestRelationList,
        params: queryParams.value,
        events: {
            onDataLoaded: restorePageSelection,
            onPageCurrentChange: syncPaginationParams,
            onPageSizeChange: syncPaginationParams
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
    }

    /** 查询概念全部数据 */
    function getAllList() {
        getExtSchemaAllList().then((response) => {
            selectOptions.value = response.data.map((item) => ({
                value: item.id,
                label: item.name
            }));
        });
    }

    const getLabelByValue = (value) => {
        const selectedOption = selectOptions.value.find((item) => item.value === value);
        return selectedOption ? selectedOption.label : '';
    };

    /** 多选框选中事件 */
    function handleSelectionChange(selection) {
        if (isAuto.value) return;
        multiple.value = selection;
    }

    /**
     * 选中table的复选框
     * @param {Array} rows 选中的对象数组
     * @param {Boolean} ignoreSelectable 是否忽略可选
     */
    function setSelectionRow(rows, ignoreSelectable) {
        rows.forEach((row) => {
            if (multiple.value.some((item) => item.id == row.id)) {
                tableRef.value?.elTableRef?.toggleRowSelection(row, true, ignoreSelectable);
            }
        });
    }

    async function restorePageSelection(rows) {
        isAuto.value = true;
        await nextTick();
        setSelectionRow(rows);
        isAuto.value = false;
    }

    function rest() {
        queryParams.value.pageNum = 1;
        queryParams.value.relation = null;
    }

    /**
     * 打开选择框
     * @param {Array} val 选中的对象数组
     */
    function open(val) {
        visible.value = true;
        showSearch.value = true;
        multiple.value = Array.isArray(val) ? [...val] : val ? [val] : [];
        queryParams.value.relation = null;
        queryParams.value.pageNum = 1;
        nextTick(() => tableRef.value?.resetQuery());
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
        tableRef.value?.resetQuery();
    }

    /** 重置按钮操作 */
    function resetQuery() {
        queryParams.value.relation = null;
        queryParams.value.pageNum = 1;
        tableRef.value?.resetQuery();
    }

    defineExpose({ open });
</script>
