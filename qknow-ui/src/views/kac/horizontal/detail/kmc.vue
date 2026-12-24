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
  @file src/views/kac/horizontal/detail/kmc.vue
  @description Implements the kac horizontal detail kmc view and its page interactions.
  @author chuhongen
  @created 2026-05-15
-->

<template>
    <!--  <div class="justify-between mb15">-->
    <!--    <el-row :gutter="15" class="btn-style">-->
    <!--    </el-row>-->
    <!--    <div class="justify-end top-right-btn">-->
    <!--      <qt-right-toolbar v-model:showSearch="showSearch" @queryTable="getList" :columns="columns"></qt-right-toolbar>-->
    <!--    </div>-->
    <!--  </div>-->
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
          label="知识库名称"
          align="left"
          prop="knowledgeId"
          width="300"
        >
            <template #default="scope">
                {{ getKnowledgeInfo(scope.row.knowledgeId, 'name') }}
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
          prop="knowledgeId"
        >
            <template #default="scope">
                <div class="multiline-ellipsis">
                    <el-tag
                      v-for="(tag, tagIndex) in getTags(
                            getKnowledgeInfo(scope.row.knowledgeId, 'tags')
                        )"
                      :key="tagIndex"
                      class="card-tag"
                    >
                        {{ tag.name }}
                    </el-tag>
                    <span
                      v-if="getTags(getKnowledgeInfo(scope.row.knowledgeId, 'tags')).length <= 0"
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

    <!-- 选择知识库对话框 -->
    <el-dialog
      :title="knowledgeDialogTitle"
      v-model="knowledgeDialogOpen"
      width="1000px"
      style="max-width: calc(100% - 32px)"
      :append-to="$refs['app-container']"
      draggable
    >
        <template #header="{ close, titleId, titleClass }">
            <span role="heading" aria-level="2" class="el-dialog__title">
                {{ knowledgeDialogTitle }}
            </span>
        </template>
        <qt-wrap
          :table-ref="knowledgeTableRef"
          :columns="knowledgeTableStore.columns"
          :config="{ fullContent: false, actions: false }"
        >
        <template #search>
            <qt-search-bar
              :items="knowledgeSearchStore.items"
              :params="queryParamsKnowledge"
              :config="{ form: { class: 'btn-style' } }"
              @query="handleQueryKnowledge"
              @reset="resetQueryKnowledge"
            />
        </template>
        <qt-table
          ref="knowledgeTableRef"
          v-bind="knowledgeTableStore"
        >
            <template #columns="{ isColumnVisible }">
            <el-table-column label="编号" prop="id" width="60" align="center" sortable="custom" />
            <el-table-column
              v-if="isColumnVisible(knowledgeTableStore.columns, 'name')"
              label="知识库名称"
              prop="name"
              align="left"
              :show-overflow-tooltip="true"
              width="300"
            />
            <el-table-column
              v-if="isColumnVisible(knowledgeTableStore.columns, 'description')"
              label="描述"
              prop="description"
              align="left"
              :show-overflow-tooltip="{ effect: 'light' }"
              min-width="300"
            />
            <el-table-column
              v-if="isColumnVisible(knowledgeTableStore.columns, 'tags')"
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
            <qt-creator-column v-if="isColumnVisible(knowledgeTableStore.columns, 'createBy')" />
            <el-table-column
              sortable="custom"
              v-if="isColumnVisible(knowledgeTableStore.columns, 'createTime')"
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
              v-if="isColumnVisible(knowledgeTableStore.columns, 'updateTime')"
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
                <el-button @click="knowledgeDialogOpen = false">取 消</el-button>
                <el-button type="primary" @click="submitKnowledgeForm">确 定</el-button>
            </div>
        </template>
    </el-dialog>
</template>

<script setup name="Method">
import { useQtTableParams } from '@/composables/useQtTableParams';

    import {
        listKnowledge,
        getKnowledge,
        updateKnowledge
    } from '@/api/kac/applyKnowledge/applyKnowledge.js';
import { listKnowledgeBase } from '@/api/kmc/knowledgeBase/knowledgeBase.js';

    const { proxy } = getCurrentInstance();

    const knowledgeBaseOptions = ref([]);
    const knowledgeName = ref('');

    const knowledgeDialogTitle = ref('');
    const knowledgeDialogOpen = ref(false);
    const selectedKnowledge = ref(null);
    const associationTableRef = ref(null);
    const knowledgeTableRef = ref(null);
    const currentEditRow = ref(null);

    const props = defineProps({
        applyId: {
            type: Number,
            required: true
        },
        knowledgeBaseList: {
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
        { key: 2, label: '知识库名称', hide: false },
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

    const showSearch = ref(true);
    const ids = ref([]);
    const single = ref(true);
    const multiple = ref(true);
    const open = ref(false);
    const openDetail = ref(false);
    const title = ref('');
    const data = reactive({
        form: {},
        queryParams: {
            pageNum: 1,
            pageSize: 10,
            workspaceId: null,
            applyId: null,
            knowledgeId: null,
            trenchKey: null,
            createTime: null
        },
        queryParamsKnowledge: {
            pageNum: 1,
            pageSize: 10,
            name: null
        },
        rules: {}
    });

    const { queryParams, queryParamsKnowledge, form, rules } = toRefs(data);

    const knowledgeSearchStore = reactive({
        items: [
            {
                label: '知识库名称',
                prop: 'name',
                component: { is: 'input', placeholder: '请输入知识库名称', class: 'el-form-input-width' }
            }
        ]
    });
    const knowledgePickerColumns = [
        { label: '编号', prop: 'id', width: 60, minWidth: 60, sortable: 'custom' },
        { label: '知识库名称', prop: 'name', align: 'left', width: 300, minWidth: 300 },
        { label: '描述', prop: 'description', align: 'left', minWidth: 300 },
        { label: '标签', prop: 'tags', width: 180, minWidth: 180 },
        { label: '创建人', prop: 'createBy', width: 100, minWidth: 100 },
        { label: '创建时间', prop: 'createTime', sortable: 'custom', minWidth: 150 },
        { label: '最后更新时间', prop: 'updateTime', width: 180, minWidth: 180 }
    ];

    const tableStore = reactive({
        config: {
            sort: { prop: 'orderByColumn', order: 'isAsc' },
            table: {
                stripe: true,
                height: '58vh',
                defaultSort: { prop: 'createTime', order: 'descending' }
            }
        },
        columns,
        func: (params) => listKnowledge({ ...params, applyId: props.applyId }).then((response) => ({
            data: { rows: response.data.rows, total: response.data.total }
        })),
        params: useQtTableParams(() => queryParams, true),
        events: {
            onPageCurrentChange: syncAssociationParams,
            onPageSizeChange: syncAssociationParams,
            onSortChange: syncAssociationParams
        }
    });

    const knowledgeTableStore = reactive({
        config: {
            sort: true,
            initResquest: false,
            table: {
                stripe: true,
                rowKey: 'id',
                rowClassName: getTableRowClassName,
                highlightCurrentRow: true,
                class: 'qt-table-size',
                onRowClick: handleKnowledgeRowClick
            }
        },
        columns: knowledgePickerColumns,
        func: (params) => listKnowledgeBase(params).then((response) => ({
            data: { rows: response.data.rows, total: response.data.total }
        })),
        params: useQtTableParams(() => queryParamsKnowledge),
        events: {
            onPageCurrentChange: syncKnowledgePickerParams,
            onPageSizeChange: syncKnowledgePickerParams,
            onDataLoaded: selectCurrentKnowledgeRow
        }
    });

    function syncAssociationParams(params) {
        queryParams.value.pageNum = params.pageNum;
        queryParams.value.pageSize = params.pageSize;
        queryParams.value.orderByColumn = params.orderByColumn;
        queryParams.value.isAsc = params.isAsc;
    }

    function syncKnowledgePickerParams(params) {
        queryParamsKnowledge.value.pageNum = params.pageNum;
        queryParamsKnowledge.value.pageSize = params.pageSize;
    }

    function selectCurrentKnowledgeRow(rows) {
        if (!selectedKnowledge.value || !knowledgeTableRef.value) return;
        const current = rows.find((item) => item.id == selectedKnowledge.value.id);
        if (current) {
            selectedKnowledge.value = current;
            knowledgeTableRef.value.elTableRef?.setCurrentRow(current);
            return;
        }
        knowledgeTableRef.value.elTableRef?.setCurrentRow();
    }

    const getKnowledgeInfo = (id, field) => {
        if (!id) return '-';
        const target = knowledgeBaseOptions.value.find((item) => item.id == id);
        return target && target[field] != null && target[field] !== '' ? target[field] : '-';
    };

    /** 查询应用关联知识库列表 */
    function getList() {
        return associationTableRef.value?.getList();
    }

    // 监听父组件传递的知识库列表变化
    watch(
        () => props.knowledgeBaseList,
        (newList) => {
            if (newList && newList.length > 0) {
                console.log('newList', newList);
                knowledgeBaseOptions.value = newList;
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
            knowledgeId: null,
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
        proxy.resetForm('knowledgeRef');
    }

    /** 修改按钮操作 */
    function handleUpdate(row) {
        currentEditRow.value = { ...row };
        reset();
        const _id = row.id || ids.value;
        getKnowledge(_id).then((response) => {
            form.value = response.data;
            knowledgeName.value = getKnowledgeInfo(form.value.knowledgeId, 'name');
            knowledgeDialogTitle.value = '替换关联知识库';
            queryParamsKnowledge.value.pageNum = 1;
            queryParamsKnowledge.value.name = null;
            selectedKnowledge.value = form.value.knowledgeId
                ? { id: form.value.knowledgeId }
                : null;
            knowledgeDialogOpen.value = true;
            nextTick(() => knowledgeTableRef.value?.resetQuery());
        });
    }

    function handleKnowledgeRowClick(row) {
        if (selectedKnowledge.value && selectedKnowledge.value.id == row.id) {
            selectedKnowledge.value = null;
            if (knowledgeTableRef.value) {
                knowledgeTableRef.value.elTableRef?.setCurrentRow();
            }
        } else {
            selectedKnowledge.value = row;
        }
    }

    function submitKnowledgeForm() {
        if (!selectedKnowledge.value) {
            proxy.$modal.msgError('请选择一个知识库');
            return;
        }
        form.value.knowledgeId = selectedKnowledge.value.id;
        knowledgeName.value = selectedKnowledge.value.name;

        updateKnowledge(form.value)
            .then((response) => {
                proxy.$modal.msgSuccess('替换成功');
                knowledgeDialogOpen.value = false;
                getList();
            })
            .catch((error) => {});
    }

    function handleQueryKnowledge() {
        knowledgeTableRef.value?.resetQuery();
    }

    function resetQueryKnowledge() {
        queryParamsKnowledge.value.name = null;
        knowledgeTableRef.value?.resetQuery();
    }

    function getTableRowClassName({ row }) {
        if (selectedKnowledge.value && selectedKnowledge.value.id == row.id) {
            return 'selected-row';
        }
        return '';
    }

// 排序列顺序与实际显示的自定义列一致。
const tableSortColumns = computed(() => [
  ...(getColumnVisibility(1) ? [{ prop: "id" }] : []),
  ...(getColumnVisibility(2) ? [{ prop: "knowledgeId" }] : []),
  ...(getColumnVisibility(3) ? [{ prop: "description" }] : []),
  ...(getColumnVisibility(4) ? [{ prop: "knowledgeId" }] : []),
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
