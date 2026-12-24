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
  @file src/views/kac/horizontal/detail/kg.vue
  @description Implements the kac horizontal detail kg view and its page interactions.
  @author chuhongen
  @created 2026-05-15
-->

<template>
    <qt-wrap
      :table-ref="associationTableRef"
      :columns="tableStore.columns"
      :config="{ fullContent: false, actions: { table: { search: false } } }"
    >
    <qt-table
      ref="associationTableRef"
      v-bind="tableStore"
     :columns="tableSortColumns"
>
        <template #columns>
        <el-table-column
          v-if="getColumnVisibility(1)"
          label="编号"
          prop="id"
          align="center"
          width="60"
          sortable="custom"
        />
        <el-table-column
          v-if="getColumnVisibility(2)"
          label="知识图谱名称"
          align="left"
          prop="graphId"
          width="300"
        >
            <template #default="scope">
                {{ getGraphInfo(scope.row.graphId, 'name') }}
            </template>
        </el-table-column>
        <el-table-column
          :show-overflow-tooltip="{ effect: 'light' }"
          v-if="getColumnVisibility(3)"
          label="挂载说明"
          align="left"
          prop="description"
          min-width="300"
        >
            <template #default="scope">
                {{ scope.row.description || '-' }}
            </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility(4)"
          label="标签"
          align="center"
          prop="graphId"
        >
            <template #default="scope">
                <div class="multiline-ellipsis">
                    <el-tag
                      v-for="(tag, tagIndex) in getTags(getGraphInfo(scope.row.graphId, 'tags'))"
                      :key="tagIndex"
                      class="card-tag"
                    >
                        {{ tag.name }}
                    </el-tag>
                    <span
                      v-if="getTags(getGraphInfo(scope.row.graphId, 'tags')).length <= 0"
                    >-</span>
                </div>
            </template>
        </el-table-column>
        <qt-creator-column v-if="getColumnVisibility(7)" />
        <el-table-column
          min-width="150"
          v-if="getColumnVisibility(8)"
          label="创建时间"
          align="center"
          prop="createTime"
          sortable="custom"
          :sort-orders="['descending', 'ascending']"
        >
            <template #default="scope">
                <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}') }}</span>
            </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility(9)"
          label="最后更新时间"
          align="center"
          prop="updateTime"
          sortable="custom"
          :sort-orders="['descending', 'ascending']"
        >
            <template #default="scope">
                <span>{{ parseTime(scope.row.updateTime, '{y}-{m}-{d} {h}:{i}') }}</span>
            </template>
        </el-table-column>
        <el-table-column
          v-if="props.source === 'myApp'"
          label="操作"
          align="center"
          class-name="small-padding fixed-width"
        >
            <template #default="scope">
                <el-button
                  link
                  type="primary"
                  icon="Switch"
                  @click="handleUpdate(scope.row)"
                >替换</el-button>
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

    <!-- 选择知识图谱对话框 -->
    <el-dialog
      :title="graphDialogTitle"
      v-model="graphDialogOpen"
      width="1000px"
      style="max-width: calc(100% - 32px)"
      :append-to="$refs['app-container']"
      draggable
    >
        <template #header="{ close, titleId, titleClass }">
            <span role="heading" aria-level="2" class="el-dialog__title">
                {{ graphDialogTitle }}
            </span>
        </template>
        <qt-wrap
          :table-ref="graphTableRef"
          :columns="graphTableStore.columns"
          :config="{ fullContent: false, actions: false }"
        >
        <template #search>
            <qt-search-bar
              :items="graphSearchStore.items"
              :params="queryParamsGraph"
              :config="{ form: { class: 'btn-style' } }"
              @query="handleQueryGraph"
              @reset="resetQueryGraph"
            />
        </template>
        <qt-table
          ref="graphTableRef"
          v-bind="graphTableStore"
        >
            <template #columns="{ isColumnVisible }">
            <el-table-column label="编号" prop="id" width="60" align="center" sortable="custom" />
            <el-table-column
              v-if="isColumnVisible(graphTableStore.columns, 'name')"
              label="知识图谱名称"
              prop="name"
              align="left"
              :show-overflow-tooltip="true"
              width="300"
            />
            <el-table-column
              v-if="isColumnVisible(graphTableStore.columns, 'description')"
              label="描述"
              prop="description"
              align="left"
              :show-overflow-tooltip="{ effect: 'light' }"
              min-width="300"
            />
            <el-table-column
              v-if="isColumnVisible(graphTableStore.columns, 'tags')"
              label="标签"
              prop="tags"
              align="center"
              :show-overflow-tooltip="true"
              width="180"
            >
                <template #default="scope">
                    <el-tag
                      v-for="(tag, index) in getTags(scope.row.tags)"
                      :key="index"
                      class="card-tag"
                    >
                        {{ tag.name }}
                    </el-tag>
                </template>
            </el-table-column>
            <el-table-column
              sortable="custom"
              v-if="isColumnVisible(graphTableStore.columns, 'createTime')"
              label="创建时间"
              align="center"
              prop="createTime"
              min-width="150"
            >
                <template #default="scope">
                    <span>{{
                        scope.row.createTime
                            ? parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}')
                            : '-'
                    }}</span>
                </template>
            </el-table-column>
            <el-table-column
              v-if="isColumnVisible(graphTableStore.columns, 'updateTime')"
              label="最后更新时间"
              align="center"
              prop="updateTime"
              width="180"
            >
                <template #default="scope">
                    <span>{{
                        scope.row.updateTime
                            ? parseTime(scope.row.updateTime, '{y}-{m}-{d} {h}:{i}')
                            : '-'
                    }}</span>
                </template>
            </el-table-column>
            </template>
        </qt-table>
        </qt-wrap>
        <template #footer>
            <div class="dialog-footer">
                <el-button @click="graphDialogOpen = false">取 消</el-button>
                <el-button type="primary" @click="submitGraphForm">确 定</el-button>
            </div>
        </template>
    </el-dialog>
</template>

<script setup name="Method">
import { sortTableRows } from '@/utils/tableSort';
import { useQtTableParams } from '@/composables/useQtTableParams';

    import { listKacGraph, getKacGraph, updateKacGraph } from '@/api/kac/applyGraph/applyGraph.js';
    // import { listSimple } from "@/api/kg/graph/graph.js";

    const { proxy } = getCurrentInstance();

    const graphAllList = ref([]);
    const graphName = ref('');

    const graphDialogTitle = ref('');
    const graphDialogOpen = ref(false);
    const selectedGraph = ref(null);
    const associationTableRef = ref(null);
    const graphTableRef = ref(null);
    const currentEditRow = ref(null);

    const props = defineProps({
        applyId: {
            type: Number,
            required: true
        },
        graphList: {
            type: Array,
            default: () => []
        },
        source: {
            type: String,
            default: 'horizontal',
            validator: (value) => ['horizontal', 'vertical', 'myApp'].includes(value)
        }
    });

    // 列显隐信息
    const columns = ref([
        { key: 1, label: '编号', hide: false },
        { key: 2, label: '知识图谱名称', hide: false },
        { key: 3, label: '挂载说明', hide: false },
        { key: 4, label: '标签', hide: false },
        { key: 7, label: '创建人', hide: false },
        { key: 8, label: '创建时间', hide: false },
        { key: 9, label: '最后更新时间', hide: false }
    ]);

    const getColumnVisibility = (key) => {
        const column = columns.value.find((col) => col.key === key);
        if (!column) return true;
        return !column.hide;
    };

    const ids = ref([]);
    const single = ref(true);
    const multiple = ref(true);
    const data = reactive({
        form: {},
        queryParams: {
            pageNum: 1,
            pageSize: 10,
            workspaceId: null,
            applyId: null,
            graphId: null,
            trenchKey: null,
            createTime: null
        },
        queryParamsGraph: {
            pageNum: 1,
            pageSize: 10,
            name: null
        },
        rules: {}
    });

    const { queryParams, queryParamsGraph, form, rules } = toRefs(data);

    const graphSearchStore = reactive({
        items: [
            {
                label: '知识图谱名称',
                prop: 'name',
                component: { is: 'input', placeholder: '请输入知识图谱名称', class: 'el-form-input-width' }
            }
        ]
    });
    const graphPickerColumns = [
        { label: '编号', prop: 'id', width: 60, minWidth: 60, sortable: 'custom' },
        { label: '知识图谱名称', prop: 'name', align: 'left', width: 300, minWidth: 300 },
        { label: '描述', prop: 'description', align: 'left', minWidth: 300 },
        { label: '标签', prop: 'tags', width: 180, minWidth: 180 },
        { label: '创建时间', prop: 'createTime', sortable: 'custom', minWidth: 150 },
        { label: '最后更新时间', prop: 'updateTime', width: 180, minWidth: 180 }
    ];

    const tableStore = reactive({
        config: {
            sort: { prop: 'orderByColumn', order: 'isAsc' },
            table: {
                stripe: true,
                height: '58vh',
                defaultSort: { prop: 'createTime', order: 'descending' },
                onSelectionChange: handleSelectionChange
            }
        },
        columns,
        func: (params) => listKacGraph({ ...params, applyId: props.applyId }).then((response) => ({
            data: { rows: response.data.rows, total: response.data.total }
        })),
        params: useQtTableParams(() => queryParams, true),
        events: {
            onPageCurrentChange: syncAssociationParams,
            onPageSizeChange: syncAssociationParams,
            onSortChange: syncAssociationParams
        }
    });

    const graphTableStore = reactive({
        config: {
            sort: true,
            initResquest: false,
            table: {
                stripe: true,
                rowKey: 'id',
                rowClassName: getTableRowClassName,
                highlightCurrentRow: true,
                class: 'qt-table-size',
                onRowClick: handleGraphRowClick
            }
        },
        columns: graphPickerColumns,
        func: (params) => {
            const keyword = params.name?.trim().toLowerCase();
            const rows = graphAllList.value.filter((item) =>
                !keyword || [item.name, item.description].some((value) =>
                    String(value || '').toLowerCase().includes(keyword)
                )
            );
            const pageNum = Number(params.pageNum) || 1;
            const pageSize = Number(params.pageSize) || 10;
            const start = (pageNum - 1) * pageSize;
            return Promise.resolve({
                data: { rows: sortTableRows(rows, params).slice(start, start + pageSize), total: rows.length }
            });
        },
        params: useQtTableParams(() => queryParamsGraph),
        events: {
            onPageCurrentChange: syncGraphPickerParams,
            onPageSizeChange: syncGraphPickerParams,
            onDataLoaded: selectCurrentGraphRow
        }
    });

    function syncAssociationParams(params) {
        queryParams.value.pageNum = params.pageNum;
        queryParams.value.pageSize = params.pageSize;
        queryParams.value.orderByColumn = params.orderByColumn;
        queryParams.value.isAsc = params.isAsc;
    }

    function syncGraphPickerParams(params) {
        queryParamsGraph.value.pageNum = params.pageNum;
        queryParamsGraph.value.pageSize = params.pageSize;
    }

    function selectCurrentGraphRow(rows) {
        if (!selectedGraph.value || !graphTableRef.value) return;
        const current = rows.find((item) => item.id == selectedGraph.value.id);
        if (current) {
            selectedGraph.value = current;
            graphTableRef.value.elTableRef?.setCurrentRow(current);
            return;
        }
        graphTableRef.value.elTableRef?.setCurrentRow();
    }

    const getGraphInfo = (id, field) => {
        if (!id) return '-';
        const target = graphAllList.value.find((item) => item.id == id);
        if (!target) return '-';
        if (field === 'tags') {
            return target[field];
        }
        return target[field] != null && target[field] !== '' ? target[field] : '-';
    };

    function getList() {
        return associationTableRef.value?.getList();
    }

    // 监听父组件传递的知识图谱列表变化
    watch(
        () => props.graphList,
        (newList) => {
            if (newList && newList.length > 0) {
                graphAllList.value = newList;
                if (graphDialogOpen.value) {
                    nextTick(() => graphTableRef.value?.resetQuery());
                }
            }
        },
        { immediate: true, deep: true }
    );

    function getTags(data) {
        if (!data) {
            return [];
        }
        if (typeof data === 'string') {
            try {
                return JSON.parse(data);
            } catch (e) {
                return [];
            }
        }
        if (Array.isArray(data)) {
            return data;
        }
        return [];
    }

    /** 搜索按钮操作 */
    function handleQuery() {
        associationTableRef.value?.resetQuery();
    }

    // 多选框选中数据
    function handleSelectionChange(selection) {
        ids.value = selection.map((item) => item.id);
        single.value = selection.length != 1;
        multiple.value = !selection.length;
    }

    /** 重置按钮操作 */
    function resetQuery() {
        proxy.resetForm('queryRef');
        handleQuery();
    }

    // 表单重置
    function reset() {
        form.value = {
            id: null,
            workspaceId: null,
            appId: null,
            graphId: null,
            trenchKey: null,
            validFlag: null,
            delFlag: null,
            createBy: null,
            creatorId: null,
            createTime: null,
            updateBy: null,
            updaterId: null,
            updateTime: null,
            remark: null,
            description: null
        };
        proxy.resetForm('graphRef');
    }

    /** 修改按钮操作 */
    function handleUpdate(row) {
        currentEditRow.value = { ...row };
        reset();
        const _id = row.id || ids.value;
        getKacGraph(_id).then((response) => {
            form.value = response.data;
            graphName.value = getGraphInfo(form.value.graphId, 'name');
            graphDialogTitle.value = '替换关联知识图谱';
            queryParamsGraph.value.pageNum = 1;
            queryParamsGraph.value.name = null;
            selectedGraph.value = form.value.graphId ? { id: form.value.graphId } : null;
            graphDialogOpen.value = true;
            nextTick(() => graphTableRef.value?.resetQuery());
        });
    }

    function handleGraphRowClick(row) {
        if (selectedGraph.value && selectedGraph.value.id == row.id) {
            // 【修复点 3】：反选时需要清除 el-table 的内部高亮记录
            selectedGraph.value = null;
            if (graphTableRef.value) {
                graphTableRef.value.elTableRef?.setCurrentRow();
            }
        } else {
            selectedGraph.value = row;
        }
    }

    function submitGraphForm() {
        if (!selectedGraph.value) {
            proxy.$modal.msgError('请选择一个知识图谱');
            return;
        }
        form.value.graphId = selectedGraph.value.id;
        graphName.value = selectedGraph.value.name;

        updateKacGraph(form.value)
            .then((response) => {
                proxy.$modal.msgSuccess('替换成功');
                graphDialogOpen.value = false;
                getList();
            })
            .catch((error) => {});
    }

    function handleQueryGraph() {
        graphTableRef.value?.resetQuery();
    }

    function resetQueryGraph() {
        queryParamsGraph.value.name = null;
        graphTableRef.value?.resetQuery();
    }

    function getTableRowClassName({ row }) {
        if (selectedGraph.value && selectedGraph.value.id == row.id) {
            return 'selected-row';
        }
        return '';
    }

// 排序列顺序与实际显示的自定义列一致。
const tableSortColumns = computed(() => [
  ...(getColumnVisibility(1) ? [{ prop: "id" }] : []),
  ...(getColumnVisibility(2) ? [{ prop: "graphId" }] : []),
  ...(getColumnVisibility(3) ? [{ prop: "description" }] : []),
  ...(getColumnVisibility(4) ? [{ prop: "graphId" }] : []),
  ...(getColumnVisibility(7) ? [{ prop: "createBy" }] : []),
  ...(getColumnVisibility(8) ? [{ prop: "createTime" }] : []),
  ...(getColumnVisibility(9) ? [{ prop: "updateTime" }] : []),
  ...(props.source === 'myApp' ? [{}] : [])
]);
</script>

<style lang="scss" scoped>
    .card-tag {
        margin: 2px;
    }

    :deep(.el-table .selected-row > td.el-table__cell) {
        background-color: #e6f7ff !important;
    }
</style>

<style scoped>
.qt-table :deep(.el-table.qt-table-size) {
  width: 1000px;
}
</style>
