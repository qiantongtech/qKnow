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
  @file src/views/ext/extTaskLog/taskLogDialog.vue
  @description Implements the ext extTaskLog taskLogDialog view and its page interactions.
  @author fangbiao
  @created 2026-01-29
-->

<template>
    <el-dialog v-model="logIsShow" width="1000px" class="qt-record-detail-dialog">
        <template #header>
            <span role="heading" aria-level="2" class="el-dialog__title">执行日志</span>
        </template>
        <qt-wrap
            :columns="columns"
            :table-ref="tableRef"
            :key="taskId"
            :config="{
                fullContent: false,
                searchShadow: false,
                actions: { table: { search: false } }
            }"
        >
            <qt-table ref="tableRef" v-bind="tableStore" :columns="tableSortColumns">
                <template #columns>
                    <el-table-column
                        v-if="!columns[0].hide"
                        label="编号"
                        prop="id"
                        width="60"
                        align="center"
                    />
                    <el-table-column
                        v-if="!columns[1].hide"
                        label="执行状态"
                        align="center"
                        prop="status"
                    >
                        <template #default="scope">
                            <div>
                                <qt-dict-tag :options="ext_log_status" :value="scope.row.status" />
                            </div>
                        </template>
                    </el-table-column>
                    <el-table-column
                        v-if="!columns[2].hide"
                        label="执行开始时间"
                        prop="startTime"
                        sortable="custom"
                        :sort-orders="['descending', 'ascending']"
                        min-width="150"
                        align="center"
                    >
                        <template #default="scope">
                            <span>
                                {{ parseTime(scope.row.startTime, '{y}-{m}-{d} {h}:{i}:{s}') }}
                            </span>
                        </template>
                    </el-table-column>
                    <el-table-column
                        v-if="!columns[3].hide"
                        label="执行结束时间"
                        prop="endTime"
                        sortable="custom"
                        :sort-orders="['descending', 'ascending']"
                        min-width="150"
                        align="center"
                    >
                        <template #default="scope">
                            <span>
                                {{ parseTime(scope.row.endTime, '{y}-{m}-{d} {h}:{i}:{s}') }}
                            </span>
                        </template>
                    </el-table-column>
                    <el-table-column
                        label="操作"
                        align="center"
                        class-name="small-padding fixed-width"
                        width="240"
                    >
                        <template #default="scope">
                            <el-button
                                v-if="scope.row.errorMsg"
                                link
                                type="primary"
                                icon="view"
                                @click="handleDetail(scope.row)"
                            >
                                查看错误日志
                            </el-button>

                            <el-button
                                link
                                type="primary"
                                icon="view"
                                @click="showLogDetail(scope.row)"
                            >
                                查看具体步骤
                            </el-button>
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
                <el-button auto-insert-space @click="logIsShow = false">关闭</el-button>
            </div>
        </template>

        <!-- 查看具体步骤 -->
        <el-dialog
          v-model="open"
          width="1000px"
          :append-to="$refs['app-container']"
          draggable
          class="qt-record-detail-dialog"
        >
            <template #header>
                <span role="heading" aria-level="2" class="el-dialog__title">操作步骤</span>
            </template>
            <qt-wrap
                :columns="detailTableStore.columns"
                :table-ref="detailTableRef"
                :key="logId"
                :config="{
                    fullContent: false,
                    searchShadow: false,
                    actions: { table: { search: false } }
                }"
            >
                <qt-table
                    ref="detailTableRef"
                    v-bind="detailTableStore"
                    :columns="tableSortColumns2"
                >
                    <template #columns>
                        <el-table-column
                            v-if="!detailColumns[0].hide"
                            label="执行步骤"
                            align="center"
                            prop="step"
                        >
                            <template #default="scope">
                                <span>{{ scope.row.step || '-' }}</span>
                            </template>
                        </el-table-column>
                        <el-table-column
                            v-if="!detailColumns[1].hide"
                            label="执行时间"
                            prop="createTime"
                            sortable="custom"
                            :sort-orders="['descending', 'ascending']"
                            min-width="150"
                            align="center"
                        >
                            <template #default="scope">
                                <span>
                                    {{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}:{s}') }}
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
    </el-dialog>
</template>

<script setup name="ExtTaskLog">
    import { useQtTableParams } from '@/composables/useQtTableParams';

    import { listTaskLog, getDetailPage } from '@/api/ext/extTaskLog/extTaskLog';

    const { proxy } = getCurrentInstance();

    const tableRef = ref(null);
    const detailTableRef = ref(null);
    const { ext_log_status } = proxy.useDict('ext_log_status');

    // 列显隐信息
    const columns = ref([
        { prop: 'id', label: 'id', hide: false },
        { prop: 'status', label: '执行状态', hide: false },
        { prop: 'startTime', label: '执行开始时间', hide: false },
        { prop: 'endTime', label: '执行结束时间', hide: false }
    ]);
    const detailColumns = ref([
        { prop: 'step', label: '执行步骤', hide: false },
        { prop: 'createTime', label: '执行时间', hide: false }
    ]);

    const open = ref(false);
    const centerDialogVisible = ref(false);
    const errorMsg = ref('');
    const logId = ref(0);
    const logDetailParams = ref({
        pageNum: 1,
        pageSize: 10,
        logId: null,
        orderByColumn: 'createTime',
        isAsc: 'descending'
    });
    const taskId = ref(0);
    const taskType = ref(0);
    const logIsShow = ref(false);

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
            initResquest: false,
            sort: { prop: 'orderByColumn', order: 'isAsc' },
            table: {
                stripe: true,
                defaultSort: { prop: 'startTime', order: 'descending' }
            }
        },
        columns,
        func: (params) =>
            listTaskLog({
                ...params,
                taskId: taskId.value,
                taskType: taskType.value
            }).then((response) => ({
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
        config: {
            initResquest: false,
            sort: { prop: 'orderByColumn', order: 'isAsc' },
            table: {
                stripe: true,
                defaultSort: { prop: 'createTime', order: 'descending' }
            }
        },
        columns: detailColumns,
        func: getDetailList,
        params: useQtTableParams(() => logDetailParams, true),
        events: {
            onPageCurrentChange: syncDetailTableParams,
            onPageSizeChange: syncDetailTableParams,
            onSortChange: syncDetailTableParams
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

    function show(taskIds, taskTypes) {
        logIsShow.value = true;
        taskId.value = taskIds;
        taskType.value = taskTypes;
        nextTick(() => tableRef.value?.resetQuery());
    }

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

    /** 详情按钮操作 */
    function handleDetail(row) {
        reset();
        errorMsg.value = row.errorMsg;
        centerDialogVisible.value = true;
    }

    defineExpose({ show });

    // 排序列顺序与实际显示的自定义列一致。
    const tableSortColumns = computed(() => [
        ...(!columns.value[0].hide ? [{ prop: 'id' }] : []),
        ...(!columns.value[1].hide ? [{ prop: 'status' }] : []),
        ...(!columns.value[2].hide ? [{ prop: 'startTime' }] : []),
        ...(!columns.value[3].hide ? [{ prop: 'endTime' }] : []),
        {}
    ]);

    // 排序列顺序与实际显示的自定义列一致。
    const tableSortColumns2 = computed(() => [
        ...(!detailColumns.value[0].hide ? [{ prop: 'step' }] : []),
        ...(!detailColumns.value[1].hide ? [{ prop: 'createTime' }] : [])
    ]);
</script>

<style scoped>
    .wrap-line {
        white-space: pre-wrap;
    }
    .app-container .pagecont-bottom {
        margin: -10px 0px 0px 0px;
        padding: 0px;
    }
    .app-container :deep(.qt-wrap--actions) {
        margin-top: -10px;
        margin-bottom: 10px;
    }
</style>
