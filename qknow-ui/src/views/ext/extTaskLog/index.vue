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
    <div ref="app-container" class="app-container">
        <qt-wrap
          v-model:show-search="showSearch"
          :columns="columns"
          :table-ref="tableRef"
          :config="{ layout: 'qknow', fullContent: false, searchClass: 'pagecont-top', contentClass: 'pagecont-bottom', actionsClass: 'justify-between mb15', actions: { table: { search: false, refresh: false, columns: false } } }"
        >
        <template #search>
            <qt-search-bar
              v-bind="searchStore"
              :params="queryParams"
              :config="{ layout: 'qknow', form: { class: 'btn-style', labelWidth: '75px' } }"
              @query="handleQuery"
              @reset="resetQuery"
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
                      style="width: 200px"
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
              :disabled="multiple"
              icon="Delete"
              @click="handleDelete"
              @mousedown="(e) => e.preventDefault()"
            >
                删除
            </el-button>
        </template>
        <template #actions-table>
            <qt-right-toolbar
              v-model:showSearch="showSearch"
              :columns="columns"
              @queryTable="getList"
            ></qt-right-toolbar>
        </template>
        <template #default>
            <qt-table
              ref="tableRef"
              stripe
              :data="taskLogList"
              :loading="loading"
              :total="total"
              v-model:page="queryParams.pageNum"
              v-model:limit="queryParams.pageSize"
              :refresh="getList"
              :default-sort="defaultSort"
              :tooltip-options="tooltipOptions"
              @selection-change="handleSelectionChange"
              @sort-change="handleSortChange"
              @pagination="getList"
            >
                <template #columns>
                <el-table-column type="selection" width="55" align="center" />
                <el-table-column
                  v-if="getColumnVisibility(1)"
                  label="编号"
                  align="center"
                  prop="id"
                  width="100"
                  sortable="custom"
                  :sort-orders="['descending', 'ascending']"
                  show-overflow-tooltip
                />
                <el-table-column
                  v-if="getColumnVisibility(2)"
                  label="任务名称"
                  align="left"
                  prop="taskName"
                  width="260"
                >
                    <template #default="scope">
                        {{ scope.row.taskName || '-' }}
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
                            <qt-dict-tag :options="ext_task_log_type" :value="scope.row.taskType" />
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
                            <qt-dict-tag :options="ext_log_status" :value="scope.row.status" />
                        </div>
                    </template>
                </el-table-column>
                <el-table-column
                  v-if="getColumnVisibility(5)"
                  label="开始时间"
                  align="center"
                  prop="startTime"
                  width="160"
                  sortable="custom"
                  :sort-orders="['descending', 'ascending']"
                >
                    <template #default="scope">
                        <span>{{ parseTime(scope.row.startTime, '{y}-{m}-{d} {h}:{i}') }}</span>
                    </template>
                </el-table-column>
                <el-table-column
                  v-if="getColumnVisibility(6)"
                  label="结束时间"
                  align="center"
                  prop="endTime"
                  width="160"
                  sortable="custom"
                  :sort-orders="['descending', 'ascending']"
                >
                    <template #default="scope">
                        <span>{{ parseTime(scope.row.endTime, '{y}-{m}-{d} {h}:{i}') }}</span>
                    </template>
                </el-table-column>
                <el-table-column
                  v-if="getColumnVisibility(7)"
                  label="创建人"
                  align="center"
                  prop="createBy"
                  width="160"
                >
                    <template #default="scope">
                        {{ scope.row.createBy || '-' }}
                    </template>
                </el-table-column>
                <el-table-column
                  v-if="getColumnVisibility(8)"
                  label="创建时间"
                  align="center"
                  prop="createTime"
                  width="160"
                  sortable="custom"
                  :sort-orders="['descending', 'ascending']"
                >
                    <template #default="scope">
                        <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}') }}</span>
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
                        <!-- <el-button link type="primary" icon="view"
                       @click="handleDetail(scope.row)"
                       v-if="scope.row.errorMsg"
            >查看错误日志
            </el-button> -->

                        <el-button
                          link
                          type="primary"
                          icon="view"
                          @click="showLogDetail(scope.row)"
                        >查看步骤
                        </el-button>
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
        </template>
        </qt-wrap>

        <!-- 查看具体步骤 -->
        <el-dialog
          v-model="open"
          width="800px"
          :append-to="$refs['app-container']"
          draggable
        >
            <template #header="{ close, titleId, titleClass }">
                <span role="heading" aria-level="2" class="el-dialog__title"> 抽取步骤 </span>
            </template>

            <qt-wrap
              :table-ref="detailTableRef"
              :config="{ layout: 'qknow', fullContent: false, search: false, actions: { show: false } }"
            >
            <qt-table
              ref="detailTableRef"
              stripe
              height="48vh"
              :data="taskLogDetailList"
              :loading="detailPageLoading"
              :total="detailPageTotal"
              v-model:page="logDetailParams.pageNum"
              v-model:limit="logDetailParams.pageSize"
              :refresh="getDetailList"
              @sort-change="handleLogDetailSortChange"
              @pagination="getDetailList"
            >
                <template #columns>
                <el-table-column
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
                <el-table-column label="执行步骤" align="left" prop="step">
                    <template #default="scope">
                        <span>{{ scope.row.step || '-' }}</span>
                    </template>
                </el-table-column>
                <el-table-column
                  label="执行时间"
                  align="center"
                  prop="createTime"
                  sortable="custom"
                  :sort-orders="['descending', 'ascending']"
                >
                    <template #default="scope">
                        <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}') }}</span>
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
            <template #footer>
                <div class="dialog-footer">
                    <el-button size="mini" @click="cancel">关 闭</el-button>
                </div>
            </template>
        </el-dialog>

        <!-- 查看错误消息 -->
        <el-dialog v-model="centerDialogVisible" width="800px" destroy-on-close>
            <template #header="{ close, titleId, titleClass }">
                <span role="heading" aria-level="2" class="el-dialog__title"> 错误日志 </span>
            </template>
            <div class="wrap-line">
                {{ errorMsg }}
            </div>
            <template #footer>
                <div class="dialog-footer">
                    <el-button size="mini" @click="centerDialogVisible = false">关 闭</el-button>
                </div>
            </template>
        </el-dialog>
    </div>
</template>

<script setup name="ExtTaskLog">
    import { listTaskLog, getDetailPage, delTaskLog } from '@/api/ext/extTaskLog/extTaskLog';

    const { proxy } = getCurrentInstance();

    const taskLogList = ref([]);
    const taskLogDetailList = ref([]);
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
        { key: 1, label: '编号', visible: true },
        { key: 2, label: '任务名称', visible: true },
        { key: 3, label: '执行类型', visible: true },
        { key: 4, label: '执行状态', visible: true },
        { key: 5, label: '开始时间', visible: true },
        { key: 6, label: '结束时间', visible: true },
        { key: 7, label: '创建人', visible: true },
        { key: 8, label: '创建时间', visible: true },
        { key: 9, label: '操作', visible: true }
    ]);

    const getColumnVisibility = (key) => {
        const column = columns.value.find((col) => col.key === key);
        // 如果没有找到对应列配置，默认显示
        if (!column) return true;
        // 如果找到对应列配置，根据visible属性来控制显示
        return column.visible;
    };

    const open = ref(false);
    const centerDialogVisible = ref(false);
    const errorMsg = ref('');
    const loading = ref(true);
    const detailPageLoading = ref(true);
    const showSearch = ref(true);
    const total = ref(0);
    const detailPageTotal = ref(0);
    const logId = ref(0);
    const defaultSort = ref({ prop: 'createTime', order: 'desc' });
    const logDetailParams = ref({
        pageNum: 1,
        pageSize: 10,
        logId: null,
        orderByColumn: 'createTime',
        isAsc: 'descending'
    });
    const tooltipOptions = ref({ effect: 'light' });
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

    /** 查询抽取任务执行日志详情列表 */
    function getList() {
        loading.value = true;
        listTaskLog(queryParams.value).then((response) => {
            taskLogList.value = response.data.rows;
            total.value = response.data.total;
            loading.value = false;
        });
    }

    /**
     * 打开日志详情页面弹窗
     * @param row
     */
    function showLogDetail(row) {
        if (row) {
            logId.value = row.id;
            logDetailParams.value.pageNum = 1;
        }
        return getDetailList();
    }

    function getDetailList() {
        detailPageLoading.value = true;
        logDetailParams.value.logId = logId.value;
        return getDetailPage(logDetailParams.value).then((response) => {
            taskLogDetailList.value = response.data.rows;
            detailPageTotal.value = response.data.total;
            detailPageLoading.value = false;
            open.value = true;
        });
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
        tableRef.value?.resetQuery();
    }

    /** 重置按钮操作 */
    function resetQuery() {
        queryParams.value.taskName = '';
        queryParams.value.status = null;
        queryParams.value.pageNum = 1;
        handleQuery();
    }

    /** 排序触发事件 */
    function handleSortChange({ prop, order }) {
        queryParams.value.orderByColumn = prop;
        queryParams.value.isAsc = order;
        queryParams.value.pageNum = 1;
        getList();
    }

    /** 日志详情排序触发事件 */
    function handleLogDetailSortChange({ prop, order }) {
        logDetailParams.value.orderByColumn = prop;
        logDetailParams.value.isAsc = order;
        logDetailParams.value.pageNum = 1;
        getDetailList();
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
        ids.value = selection.map((item) => item.id);
        single.value = selection.length != 1;
        multiple.value = !selection.length;
    }

    /** 删除按钮操作 */
    function handleDelete(row) {
        const _ids = row.id || ids.value;
        proxy.$modal
            .confirm('是否确认删除抽取日志编号为"' + _ids + '"的数据项？')
            .then(function () {
                return delTaskLog(_ids);
            })
            .then(() => {
                getList();
                proxy.$modal.msgSuccess('删除成功');
            })
            .catch(() => {});
    }

    getList();
</script>

<style scoped>
    .wrap-line {
        white-space: pre-wrap;
    }
</style>
