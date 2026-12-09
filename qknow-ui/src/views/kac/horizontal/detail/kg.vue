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
    <qt-wrap
      :columns="columns"
      :table-ref="associationTableRef"
      :config="{ layout: 'qknow', fullContent: false, actions: { show: false } }"
    >
    <qt-table
      ref="associationTableRef"
      :columns="columns"
      :data="associationList"
      :loading="loading"
      :total="total"
      :refresh="refreshAssociationList"
      :params="queryParams"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      stripe
      height="58vh"
      :default-sort="defaultSort"
      @selection-change="handleSelectionChange"
      @sort-change="handleSortChange"
      @pagination="getList"
    >
        <template #columns>
        <el-table-column
          v-if="getColumnVisibility(1)"
          label="编号"
          align="center"
          width="55"
        >
            <template #default="scope">
                <span>{{ scope.$index + 1 }}</span>
            </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility(2)"
          label="名称"
          align="center"
          prop="graphId"
          width="250"
        >
            <template #default="scope">
                {{ getGraphInfo(scope.row.graphId, 'name') }}
            </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility(3)"
          label="挂载说明"
          align="left"
          prop="description"
          width="350"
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
        <el-table-column
          v-if="getColumnVisibility(7)"
          label="创建人"
          align="center"
          prop="createBy"
        />
        <el-table-column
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
          v-if="getColumnVisibility(8)"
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
                <img src="@/assets/common/images/empty-state/noData.png" alt="" />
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
      :append-to="$refs['app-container']"
      draggable
    >
        <template #header="{ close, titleId, titleClass }">
            <span role="heading" aria-level="2" class="el-dialog__title">
                {{ graphDialogTitle }}
            </span>
        </template>
        <qt-wrap
          :columns="graphPickerColumns"
          :table-ref="graphTableRef"
          :config="{ layout: 'qknow', fullContent: false, actions: { show: false } }"
        >
        <template #search>
            <qt-search-bar
              :items="graphSearchStore.items"
              :params="queryParamsGraph"
              :config="{ layout: 'qknow', form: { class: 'btn-style' } }"
              @query="handleQueryGraph"
              @reset="resetQueryGraph"
            />
        </template>
        <qt-table
          ref="graphTableRef"
          :columns="graphPickerColumns"
          :data="graphSelectList"
          :loading="graphLoading"
          :total="graphTotal"
          :refresh="refreshGraphSelectList"
          :params="queryParamsGraph"
          v-model:page="queryParamsGraph.pageNum"
          v-model:limit="queryParamsGraph.pageSize"
          stripe
          row-key="id"
          :row-class-name="getTableRowClassName"
          highlight-current-row
          @row-click="handleGraphRowClick"
          @pagination="getGraphSelectList"
          style="width: 1000px"
        >
            <template #columns>
            <el-table-column
              label="知识图谱名称"
              prop="name"
              align="center"
              :show-overflow-tooltip="true"
              width="200"
            />
            <el-table-column
              label="描述"
              prop="description"
              align="center"
              :show-overflow-tooltip="true"
              width="280"
            />
            <el-table-column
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
              label="创建时间"
              align="center"
              prop="createTime"
              width="180"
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
                <el-button size="mini" @click="graphDialogOpen = false">取 消</el-button>
                <el-button type="primary" size="mini" @click="submitGraphForm">确 定</el-button>
            </div>
        </template>
    </el-dialog>
</template>

<script setup name="Method">
    import { listKacGraph, getKacGraph, updateKacGraph } from '@/api/kac/applyGraph/applyGraph.js';
    // import { listSimple } from "@/api/kg/graph/graph.js";

    const { proxy } = getCurrentInstance();

    const associationList = ref([]);
    const graphAllList = ref([]);
    const graphName = ref('');

    const graphDialogTitle = ref('');
    const graphDialogOpen = ref(false);
    const graphLoading = ref(true);
    const graphSelectList = ref([]);
    const graphTotal = ref(0);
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
        { key: 1, label: '编号', visible: true },
        { key: 2, label: '名称', visible: true },
        { key: 3, label: '挂载说明', visible: true },
        { key: 4, label: '标签', visible: true },
        { key: 5, label: '创建人', visible: true },
        { key: 6, label: '创建时间', visible: true },
        { key: 8, label: '最后更新时间', visible: true }
    ]);

    const getColumnVisibility = (key) => {
        const column = columns.value.find((col) => col.key === key);
        if (!column) return true;
        return column.visible;
    };

    const loading = ref(true);
    const showSearch = ref(true);
    const ids = ref([]);
    const single = ref(true);
    const multiple = ref(true);
    const total = ref(0);
    const defaultSort = ref({ prop: 'createTime', order: 'desc' });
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
        { label: '知识图谱名称', prop: 'name', width: 200, minWidth: 200 },
        { label: '描述', prop: 'description', width: 280, minWidth: 280 },
        { label: '标签', prop: 'tags', width: 180, minWidth: 180 },
        { label: '创建时间', prop: 'createTime', width: 180, minWidth: 180 },
        { label: '最后更新时间', prop: 'updateTime', width: 180, minWidth: 180 }
    ];

    const getGraphInfo = (id, field) => {
        if (!id) return '-';
        const target = graphAllList.value.find((item) => item.id == id);
        if (!target) return '-';
        if (field === 'tags') {
            return target[field];
        }
        return target[field] != null && target[field] !== '' ? target[field] : '-';
    };

    /** 查询应用关联知识图谱列表 */
    function refreshAssociationList() {
        loading.value = true;
        queryParams.value.applyId = props.applyId;
        return listKacGraph(queryParams.value).then((response) => {
            associationList.value = response.data.rows;
            total.value = response.data.total;
            loading.value = false;
        });
    }

    function getList() {
        if (associationTableRef.value) {
            associationTableRef.value.getList();
            return;
        }
        return refreshAssociationList();
    }

    // 监听父组件传递的知识图谱列表变化
    watch(
        () => props.graphList,
        (newList) => {
            if (newList && newList.length > 0) {
                graphAllList.value = newList;
                loading.value = false;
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
        queryParams.value.pageNum = 1;
        getList();
    }

    // 多选框选中数据
    function handleSelectionChange(selection) {
        ids.value = selection.map((item) => item.id);
        single.value = selection.length != 1;
        multiple.value = !selection.length;
    }

    /** 排序触发事件 */
    function handleSortChange(sortState) {
        queryParams.value.orderByColumn = sortState.prop;
        queryParams.value.isAsc = sortState.order;
        getList();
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
            graphLoading.value = true;
            queryParamsGraph.value.pageNum = 1;
            queryParamsGraph.value.name = null;
            selectedGraph.value = form.value.graphId ? { id: form.value.graphId } : null;
            graphDialogOpen.value = true;
            getGraphSelectList();
        });
    }

    function refreshGraphSelectList() {
        // graphLoading.value = true;
        // listSimple(queryParamsGraph.value).then(response => {
        //   graphLoading.value = false;
        //   graphSelectList.value = response.data.rows;
        //   graphTotal.value = response.data.total;
        //   nextTick(() => {
        //     // 【修复点 2】：利用 nextTick 确保列表 DOM 渲染后，通知表格进行选中高亮
        //     if (selectedGraph.value && graphTableRef.value) {
        //       const data = graphSelectList.value.find(item => item.id == selectedGraph.value.id);
        //       if (data) {
        //         selectedGraph.value = data;
        //         graphTableRef.value.elTableRef?.setCurrentRow(data); // 触发 Element 原生高亮
        //       } else {
        //         graphTableRef.value.elTableRef?.setCurrentRow(); // 未找到则清除高亮
        //       }
        //     }
        //   });
        // });
    }

    function getGraphSelectList() {
        if (graphTableRef.value) {
            graphTableRef.value.getList();
            return;
        }
        return refreshGraphSelectList();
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
        queryParamsGraph.value.pageNum = 1;
        graphTableRef.value?.resetQuery();
    }

    function resetQueryGraph() {
        queryParamsGraph.value.pageNum = 1;
        queryParamsGraph.value.pageSize = 10;
        queryParamsGraph.value.name = null;
        graphTableRef.value?.resetQuery();
    }

    function getTableRowClassName({ row }) {
        if (selectedGraph.value && selectedGraph.value.id == row.id) {
            return 'selected-row';
        }
        return '';
    }

    getList();
</script>

<style lang="scss" scoped>
    .card-tag {
        margin: 2px;
    }

    :deep(.el-table .selected-row > td.el-table__cell) {
        background-color: #e6f7ff !important;
    }
</style>
