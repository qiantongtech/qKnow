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
  @file src/views/ext/extTaskLog/index.vue
  @description Implements the ext extTaskLog index view and its page interactions.
  @author fangbiao
  @created 2026-01-29
-->

<template>
    <div ref="app-container" class="app-container">
        <qt-wrap :columns="columns" :table-ref="tableRef">
            <template #search>
                <qt-search-bar
                    v-bind="searchStore"
                    :params="queryParams"
                    :config="{ form: { class: 'btn-style' } }"
                    @query="handleQuery"
                    @reset="resetQuery"
                    :visible-count="4"
                >
                    <template #taskName="{ params }">
                        <el-input
                            v-model="params.taskName"
                            placeholder="请输入任务名称"
                            clearable
                            @keyup.enter="handleQuery"
                            class="el-form-input-width"
                        />
                    </template>
                    <template #status="{ params }">
                        <el-select
                            v-model="params.status"
                            placeholder="请选择执行状态"
                            clearable
                            class="select-size"
                        >
                            <el-option
                                v-for="dict in ext_log_status"
                                :key="dict.value"
                                :label="dict.label"
                                :value="parseInt(dict.value)"
                            ></el-option>
                        </el-select>
                    </template>
                </qt-search-bar>
            </template>
            <template #actions-data>
                <el-button
                    type="danger"
                    plain
                    icon="Delete"
                    @mousedown="(e) => e.preventDefault()"
                    @click="handleBatchDelete"
                    :disabled="!selectedRows.length || deleting"
                    :loading="deleting"
                >
                    批量删除
                </el-button>
            </template>
            <template #default>
                <qt-table ref="tableRef" v-bind="tableStore" :columns="tableSortColumns">
                    <template #columns>
                        <el-table-column type="selection" width="55" align="center" />
                        <el-table-column
                            v-if="getColumnVisibility(1)"
                            label="编号"
                            prop="id"
                            sortable="custom"
                            :sort-orders="['descending', 'ascending']"
                            show-overflow-tooltip
                            width="60"
                            align="center"
                        />
                        <el-table-column
                            v-if="getColumnVisibility(2)"
                            label="任务名称"
                            prop="taskName"
                            min-width="300"
                            align="left"
                        >
                            <template #default="scope">
                                <el-link
                                    v-if="checkPermi(logPermissions)"
                                    type="primary"
                                    :underline="false"
                                    @click="showRecordDetail(scope.row)"
                                >
                                    {{ scope.row.taskName || '-' }}
                                </el-link>
                                <span v-else>{{ scope.row.taskName || '-' }}</span>
                            </template>
                        </el-table-column>
                        <el-table-column
                            v-if="getColumnVisibility(3)"
                            label="执行类型"
                            align="center"
                            prop="taskType"
                            width="150"
                        >
                            <template #default="scope">
                                <div>
                                    <qt-dict-tag
                                        :options="ext_task_log_type"
                                        :value="scope.row.taskType"
                                    />
                                </div>
                            </template>
                        </el-table-column>
                        <el-table-column
                            v-if="getColumnVisibility(4)"
                            label="执行状态"
                            align="center"
                            prop="status"
                        >
                            <template #default="scope">
                                <div>
                                    <qt-dict-tag
                                        :options="ext_log_status"
                                        :value="scope.row.status"
                                    />
                                </div>
                            </template>
                        </el-table-column>
                        <el-table-column
                            v-if="getColumnVisibility(5)"
                            label="开始时间"
                            prop="startTime"
                            sortable="custom"
                            :sort-orders="['descending', 'ascending']"
                            min-width="150"
                            align="center"
                        >
                            <template #default="scope">
                                <span>
                                    {{ parseTime(scope.row.startTime, '{y}-{m}-{d} {h}:{i}') }}
                                </span>
                            </template>
                        </el-table-column>
                        <el-table-column
                            v-if="getColumnVisibility(6)"
                            label="结束时间"
                            prop="endTime"
                            sortable="custom"
                            :sort-orders="['descending', 'ascending']"
                            min-width="150"
                            align="center"
                        >
                            <template #default="scope">
                                <span>
                                    {{ parseTime(scope.row.endTime, '{y}-{m}-{d} {h}:{i}') }}
                                </span>
                            </template>
                        </el-table-column>
                        <qt-creator-column v-if="getColumnVisibility(7)" />
                        <el-table-column
                            v-if="getColumnVisibility(8)"
                            label="创建时间"
                            prop="createTime"
                            min-width="150"
                            align="center"
                        >
                            <template #default="scope">
                                <span>
                                    {{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}') }}
                                </span>
                            </template>
                        </el-table-column>
                        <el-table-column
                            v-if="getColumnVisibility(9)"
                            label="操作"
                            align="center"
                            class-name="small-padding fixed-width"
                            fixed="right"
                            width="200"
                        >
                            <template #default="scope">
                                <QtRowActions :actions="rowActions(scope.row)" />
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
            </template>
        </qt-wrap>

        <!-- 查看具体步骤 -->
        <el-dialog
          v-model="open"
          width="1000px"
          :append-to="$refs['app-container']"
          draggable
          class="qt-record-detail-dialog"
        >
            <template #header>
                <span role="heading" aria-level="2" class="el-dialog__title">抽取步骤</span>
            </template>

            <qt-wrap
                :table-ref="detailTableRef"
                :columns="detailTableStore.columns"
                :config="{
                    fullContent: false,
                    searchShadow: false,
                    search: false,
                    actions: { table: { search: false } }
                }"
            >
                <qt-table
                    ref="detailTableRef"
                    :key="logId"
                    v-bind="detailTableStore"
                    :columns="tableSortColumns2"
                >
                    <template #columns="{ isColumnVisible }">
                        <el-table-column
                            v-if="isColumnVisible(detailTableStore.columns, 'id')"
                            type="index"
                            label="编号"
                            align="center"
                            prop="id"
                            width="60"
                        >
                            <template #default="scope">
                                {{ scope.$index + 1 || '-' }}
                            </template>
                        </el-table-column>
                        <el-table-column
                          label="执行步骤"
                          align="left"
                          prop="step"
                          v-if="isColumnVisible(detailTableStore.columns, 'step')"
                        >
                            <template #default="scope">
                                <span>{{ scope.row.step || '-' }}</span>
                            </template>
                        </el-table-column>
                        <el-table-column
                            v-if="isColumnVisible(detailTableStore.columns, 'createTime')"
                            label="执行时间"
                            prop="createTime"
                            sortable="custom"
                            :sort-orders="['descending', 'ascending']"
                            min-width="150"
                            align="center"
                        >
                            <template #default="scope">
                                <span>
                                    {{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}') }}
                                </span>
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
            <template #footer>
                <div class="dialog-footer">
                    <el-button auto-insert-space @click="cancel">关闭</el-button>
                </div>
            </template>
        </el-dialog>

        <!-- 查看错误消息 -->
        <el-dialog
          v-model="centerDialogVisible"
          width="800px"
          destroy-on-close
          class="qt-record-detail-dialog"
        >
            <template #header>
                <span role="heading" aria-level="2" class="el-dialog__title">错误日志</span>
            </template>
            <div class="wrap-line">
                {{ errorMsg }}
            </div>
            <template #footer>
                <div class="dialog-footer">
                    <el-button auto-insert-space @click="centerDialogVisible = false">关闭</el-button>
                </div>
            </template>
        </el-dialog>
        <QtRecordDetail
            ref="recordDetailRef"
            title="抽取任务日志详情"
            :fields="detailFields"
            :permission="[
                'ext:extTasklog:tasklog:list',
                'ext:extUnstructTask:unstructtask:taskLog'
            ]"
        />
    </div>
</template>

<script setup name="ExtTaskLog">
    import { useRecordDelete } from '@/composables/useRecordDelete';
    import QtRecordDetail from '@/components/QtRecordDetail/index.vue';
    import QtRowActions from '@/components/QtRowActions/index.vue';
    import { checkPermi } from '@/utils/permission';
    import { useQtTableParams } from '@/composables/useQtTableParams';

    import { listTaskLog, getDetailPage, delTaskLog } from '@/api/ext/extTaskLog/extTaskLog';

    const { proxy } = getCurrentInstance();

    const tableRef = ref(null);
    const detailTableRef = ref(null);
    const searchStore = reactive({
        items: [
            { label: '任务名称', prop: 'taskName', component: { is: 'input' } },
            { label: '执行状态', prop: 'status', component: { is: 'select' } }
        ]
    });
    const { ext_task_log_type, ext_log_status } = proxy.useDict(
        'ext_task_log_type',
        'ext_log_status'
    );

    // 列显隐信息
    const columns = ref([
        { prop: 1, label: '编号', hide: false },
        { prop: 2, label: '任务名称', hide: false },
        { prop: 3, label: '执行类型', hide: false },
        { prop: 4, label: '执行状态', hide: false },
        { prop: 5, label: '开始时间', hide: false },
        { prop: 6, label: '结束时间', hide: false },
        { prop: 7, label: '创建人', hide: false },
        { prop: 8, label: '创建时间', hide: false },
        { prop: 9, label: '操作', hide: false }
    ]);

    const getColumnVisibility = (key) => {
        const column = columns.value.find((col) => col.prop === key);
        // 如果没有找到对应列配置，默认显示
        if (!column) return true;
        return !column.hide;
    };

    const open = ref(false);
    const centerDialogVisible = ref(false);
    const errorMsg = ref('');
    const logId = ref(0);
    const hasLoadedDetailTable = ref(false);
    const logDetailParams = ref({
        pageNum: 1,
        pageSize: 10,
        logId: null,
        orderByColumn: 'createTime',
        isAsc: 'descending'
    });
    const router = useRouter();

    const ids = ref([]);
    const single = ref(true);
    const multiple = ref(true);

    const data = reactive({
        form: {},
        queryParams: {
            pageNum: 1,
            pageSize: 10,
            workspaceId: null,
            logId: null,
            step: null,
            createTime: null,
            taskName: '',
            orderByColumn: 'startTime',
            isAsc: 'descending'
        }
    });

    const { queryParams, form } = toRefs(data);

    const tableStore = reactive({
        config: {
            sort: { prop: 'orderByColumn', order: 'isAsc' },
            table: {
                stripe: true,
                defaultSort: { prop: 'startTime', order: 'descending' },
                onSelectionChange: handleSelectionChange
            }
        },
        columns,
        func: (params) =>
            listTaskLog(params).then((response) => ({
                data: { rows: response.data.rows, total: response.data.total }
            })),
        params: useQtTableParams(() => queryParams, true),
        events: {
            onPageCurrentChange: syncTableParams,
            onPageSizeChange: syncTableParams,
            onSortChange: syncTableParams
        }
    });

    const detailTableStore = reactive({
        columns: [
            { prop: 'id', label: '编号', hide: false },
            { prop: 'step', label: '执行步骤', hide: false },
            { prop: 'createTime', label: '执行时间', hide: false }
        ],
        config: {
            initResquest: false,
            sort: { prop: 'orderByColumn', order: 'isAsc' },
            table: {
                stripe: true,
                height: '48vh',
                defaultSort: { prop: 'createTime', order: 'descending' }
            }
        },
        func: getDetailList,
        params: useQtTableParams(() => logDetailParams, true),
        events: {
            onPageCurrentChange: syncDetailTableParams,
            onPageSizeChange: syncDetailTableParams,
            onSortChange: syncDetailTableParams,
            onDataLoaded: () => {
                hasLoadedDetailTable.value = true;
            }
        }
    });

    function syncTableParams(params) {
        queryParams.value.pageNum = params.pageNum;
        queryParams.value.pageSize = params.pageSize;
        queryParams.value.orderByColumn = params.orderByColumn;
        queryParams.value.isAsc = params.isAsc;
    }

    function syncDetailTableParams(params) {
        logDetailParams.value.pageNum = params.pageNum;
        logDetailParams.value.pageSize = params.pageSize;
        logDetailParams.value.orderByColumn = params.orderByColumn;
        logDetailParams.value.isAsc = params.isAsc;
    }

    /** 查询抽取任务执行日志详情列表 */
    /**
     * 打开日志详情页面弹窗
     * @param row
     */
    function showLogDetail(row) {
        logId.value = row.id;
        logDetailParams.value.pageNum = 1;
        open.value = true;
        nextTick(() => detailTableRef.value?.resetQuery());
    }

    function getDetailList(params) {
        return getDetailPage({ ...params, logId: logId.value }).then((response) => ({
            data: { rows: response.data.rows, total: response.data.total }
        }));
    }

    // 取消按钮
    function cancel() {
        open.value = false;
        reset();
    }

    // 表单重置
    function reset() {
        form.value = {
            id: null,
            workspaceId: null,
            logId: null,
            step: null,
            validFlag: null,
            delFlag: null,
            createBy: null,
            creatorId: null,
            createTime: null,
            updateBy: null,
            updaterId: null,
            updateTime: null,
            remark: null
        };
        proxy.resetForm('taskLogDetailRef');
    }

    /** 搜索按钮操作 */
    function handleQuery() {
        queryParams.value.pageNum = 1;
        tableStore.config.pagination = {
            ...tableStore.config.pagination,
            params: { pageNum: 1, pageSize: queryParams.value.pageSize || 10 }
        };
        tableRef.value?.resetQuery();
    }

    /** 重置按钮操作 */
    function resetQuery() {
        queryParams.value.taskName = '';
        queryParams.value.status = null;
        handleQuery();
    }

    /** 详情按钮操作 */
    function handleDetail(row) {
        reset();
        console.log(row.errorMsg);
        errorMsg.value = row.errorMsg;
        centerDialogVisible.value = true;
    }

    // 多选框选中数据
    function handleSelectionChange(selection) {
        selectedRows.value = selection;
        ids.value = selection.map((item) => item.id);
        single.value = selection.length != 1;
        multiple.value = !selection.length;
    }

    /** 批量删除按钮操作 */
    function handleBatchDelete() {
        return removeRows(selectedRows.value);
    }

    // 排序列顺序与实际显示的自定义列一致。
    const tableSortColumns = computed(() => [
        {},
        ...(getColumnVisibility(1) ? [{ prop: 'id' }] : []),
        ...(getColumnVisibility(2) ? [{ prop: 'taskName' }] : []),
        ...(getColumnVisibility(3) ? [{ prop: 'taskType' }] : []),
        ...(getColumnVisibility(4) ? [{ prop: 'status' }] : []),
        ...(getColumnVisibility(5) ? [{ prop: 'startTime' }] : []),
        ...(getColumnVisibility(6) ? [{ prop: 'endTime' }] : []),
        ...(getColumnVisibility(7) ? [{ prop: 'createBy' }] : []),
        ...(getColumnVisibility(8) ? [{ prop: 'createTime' }] : []),
        ...(getColumnVisibility(9) ? [{}] : [])
    ]);

    // 排序列顺序与实际显示的自定义列一致。
    const tableSortColumns2 = computed(() => [
        { prop: 'id' },
        { prop: 'step' },
        { prop: 'createTime' }
    ]);

    const selectedRows = ref([]);

    const recordDetailRef = ref(null);

    const logPermissions = [
        'ext:extTasklog:tasklog:list',
        'ext:extUnstructTask:unstructtask:taskLog'
    ];
    const detailFields = computed(() => [
        { key: 'id', label: '编号' },
        { key: 'taskName', label: '任务名称' },
        { key: 'taskType', label: '执行类型', options: ext_task_log_type.value },
        { key: 'status', label: '执行状态', options: ext_log_status.value },
        {
            key: 'startTime',
            label: '开始时间',
            format: (val) => (val ? proxy.parseTime(val, '{y}-{m}-{d} {h}:{i}') : '-')
        },
        {
            key: 'endTime',
            label: '结束时间',
            format: (val) => (val ? proxy.parseTime(val, '{y}-{m}-{d} {h}:{i}') : '-')
        },
        { key: 'errorMsg', label: '错误消息', multiline: true },
        { key: 'remark', label: '备注', multiline: true }
    ]);
    function showRecordDetail(row) {
        recordDetailRef.value?.show(row);
    }
    function rowActions(row) {
        return [
            {
                key: 'steps',
                label: '查看步骤',
                icon: 'List',
                permission: logPermissions,
                run: () => showLogDetail(row)
            },
            {
                key: 'detail',
                label: '详情',
                icon: 'View',
                permission: logPermissions,
                run: () => showRecordDetail(row)
            }
        ];
    }

    const { deleting, removeRows } = useRecordDelete({
        proxy,
        noun: '抽取日志',
        remove: (ids) => delTaskLog(ids),

        canDelete: () => true,

        refresh: () => {
            selectedRows.value = [];
            ids.value = [];
            handleQuery();
        }
    });
</script>

<style scoped>
    .wrap-line {
        white-space: pre-wrap;
    }
</style>

<style scoped>
    .select-size {
        width: 200px;
    }
</style>
