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
  @file src/views/system/monitor/job/log.vue
  @description Implements the system monitor job log view and its page interactions.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
    <div ref="app-container" class="app-container">
        <qt-wrap
          :columns="tableStore.columns"
          :table-ref="tableRef"
        >
            <template #search>
                <qt-search-bar
                  ref="searchRef"
                  :config="{ form: { class: 'btn-style' } }"
                  :params="queryParams"
                  @query="handleQuery"
                  @reset="resetQuery"
                >
                    <template #fields>
                <el-form-item label="任务名称" prop="jobName">
                    <el-input
                      v-model="queryParams.jobName"
                      placeholder="请输入任务名称"
                      clearable
                      @keyup.enter="handleQuery"
                      class="input-size"
                    />
                </el-form-item>
                <el-form-item label="任务组名" prop="jobGroup">
                    <el-select
                      v-model="queryParams.jobGroup"
                      placeholder="请选择任务组名"
                      clearable
                      class="input-size"
                    >
                        <el-option
                          v-for="dict in sys_job_group"
                          :key="dict.value"
                          :label="dict.label"
                          :value="dict.value"
                        />
                    </el-select>
                </el-form-item>
                <el-form-item label="执行状态" prop="status">
                    <el-select
                      v-model="queryParams.status"
                      placeholder="请选择执行状态"
                      clearable
                      class="input-size"
                    >
                        <el-option
                          v-for="dict in sys_common_status"
                          :key="dict.value"
                          :label="dict.label"
                          :value="dict.value"
                        />
                    </el-select>
                </el-form-item>
                <el-form-item label="执行时间" class="form-item-size">
                    <el-date-picker
                      v-model="dateRange"
                      value-format="YYYY-MM-DD"
                      type="daterange"
                      range-separator="-"
                      start-placeholder="开始日期"
                      end-placeholder="结束日期"
                    ></el-date-picker>
                </el-form-item>
                    </template>
                </qt-search-bar>
            </template>
            <template #actions-data>
                <el-button
                  v-hasPermi="['monitor:job:remove']"
                  type="danger"
                  plain
                  icon="Delete"
                  :disabled="multiple"
                  @click="handleDelete"
                >删除</el-button>
                <el-button
                  v-hasPermi="['monitor:job:remove']"
                  type="danger"
                  plain
                  icon="Delete"
                  @click="handleClean"
                >清空</el-button>
                <el-button
                  v-hasPermi="['monitor:job:export']"
                  type="warning"
                  plain
                  icon="Download"
                  @click="handleExport"
                >导出</el-button>
                <el-button
                  type="warning"
                  plain
                  icon="Close"
                  @click="handleClose"
                >关闭</el-button>
            </template>
            <qt-table v-bind="tableStore" ref="tableRef">
                <template #columns="{ isColumnVisible }">
                <el-table-column type="selection" width="55" align="center" />
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'jobLogId')"
                  label="日志编号"
                  width="80"
                  align="center"
                  prop="jobLogId"
                />
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'jobName')"
                  label="任务名称"
                  align="center"
                  prop="jobName"
                  :show-overflow-tooltip="true"
                />
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'jobGroup')"
                  label="任务组名"
                  align="center"
                  prop="jobGroup"
                  :show-overflow-tooltip="true"
                >
                    <template #default="scope">
                        <qt-dict-tag :options="sys_job_group" :value="scope.row.jobGroup" />
                    </template>
                </el-table-column>
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'invokeTarget')"
                  label="调用目标字符串"
                  align="center"
                  prop="invokeTarget"
                  :show-overflow-tooltip="true"
                />
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'jobMessage')"
                  label="日志信息"
                  align="center"
                  prop="jobMessage"
                  :show-overflow-tooltip="true"
                />
                <el-table-column
                  label="执行状态"
                  align="center"
                  prop="status"
                  v-if="isColumnVisible(tableStore.columns, 'status')"
                >
                    <template #default="scope">
                        <qt-dict-tag :options="sys_common_status" :value="scope.row.status" />
                    </template>
                </el-table-column>
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'createTime')"
                  label="执行时间"
                  align="center"
                  prop="createTime"
                  width="180"
                >
                    <template #default="scope">
                        <span>{{ parseTime(scope.row.createTime) }}</span>
                    </template>
                </el-table-column>
                <el-table-column
                  label="操作"
                  align="center"
                  class-name="small-padding fixed-width"
                  v-if="isColumnVisible(tableStore.columns, 'actions')"
                >
                    <template #default="scope">
                        <el-button
                          v-hasPermi="['monitor:job:query']"
                          link
                          type="primary"
                          icon="View"
                          @click="handleView(scope.row)"
                        >详细</el-button>
                    </template>
                </el-table-column>
                </template>
            </qt-table>
        </qt-wrap>

        <!-- 调度日志详细 -->
        <el-dialog
          title="调度日志详情"
          v-model="open"
          width="1000px"
          :append-to="$refs['app-container']"
          draggable
          destroy-on-close
          class="qt-record-detail-dialog"
        >
            <el-form :model="form" label-width="80px">
                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item label="日志序号">
                            <div class="form-value-ifon">{{ form.jobLogId }}</div>
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="任务名称">
                            <div class="form-value-ifon">{{ form.jobName }}</div>
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="任务分组">
                            <qt-dict-tag :options="sys_job_group" :value="form.jobGroup" />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="执行时间">
                            <div class="form-value-ifon">{{ form.createTime }}</div>
                        </el-form-item>
                    </el-col>
                    <el-col :span="24">
                        <el-form-item label="调用方法">
                            <div class="form-value-ifon">{{ form.invokeTarget }}</div>
                        </el-form-item>
                    </el-col>
                    <el-col :span="24">
                        <el-form-item label="日志信息">
                            <div class="form-value-ifon">{{ form.jobMessage }}</div>
                        </el-form-item>
                    </el-col>
                    <el-col :span="24">
                        <el-form-item label="执行状态">
                            <qt-dict-tag :options="sys_common_status" :value="form.status" />
                        </el-form-item>
                    </el-col>
                    <el-col :span="24">
                        <el-form-item v-if="form.status == 1" label="异常信息">
                            <div class="form-value-ifon">{{ form.exceptionInfo }}</div>
                        </el-form-item>
                    </el-col>
                </el-row>
            </el-form>
            <template #footer>
                <div class="dialog-footer">
                    <el-button auto-insert-space @click="open = false">关闭</el-button>
                </div>
            </template>
        </el-dialog>
    </div>
</template>

<script setup name="JobLog">
import { useQtTableParams } from '@/composables/useQtTableParams';

    import { getJob } from '@/api/system/monitor/job.js';
import { listJobLog, delJobLog, cleanJobLog } from '@/api/system/monitor/jobLog.js';

    const { proxy } = getCurrentInstance();
    const { sys_common_status, sys_job_group } = proxy.useDict(
        'sys_common_status',
        'sys_job_group'
    );

    const open = ref(false);
    const ids = ref([]);
    const multiple = ref(true);
    const dateRange = ref([]);
    const route = useRoute();
    const tableRef = ref(null);
    const searchRef = ref(null);

    const data = reactive({
        form: {},
        queryParams: {
            pageNum: 1,
            pageSize: 10,
            jobName: undefined,
            jobGroup: undefined,
            status: undefined
        }
    });

    const { queryParams, form, rules } = toRefs(data);

    const tableStore = reactive({
        columns: [
            { prop: 'jobLogId', label: '日志编号', hide: false },
            { prop: 'jobName', label: '任务名称', hide: false },
            { prop: 'jobGroup', label: '任务组名', hide: false },
            { prop: 'invokeTarget', label: '调用目标字符串', hide: false },
            { prop: 'jobMessage', label: '日志信息', hide: false },
            { prop: 'status', label: '执行状态', hide: false },
            { prop: 'createTime', label: '执行时间', hide: false },
            { prop: 'actions', label: '操作', hide: false }
        ],
        config: {
            initResquest: false,
            sort: false,
            table: {
                stripe: true,
                onSelectionChange: handleSelectionChange
            }
        },
        func: requestJobLogList,
        params: useQtTableParams(() => queryParams),
        events: {
            onPageCurrentChange: syncPaginationParams,
            onPageSizeChange: syncPaginationParams
        }
    });

    function requestJobLogList(params) {
        return listJobLog(proxy.addDateRange(params, dateRange.value)).then((response) => ({
            data: { rows: response.rows, total: response.total }
        }));
    }

    function getList() {
        tableRef.value?.getList();
    }

    function syncPaginationParams(params) {
        queryParams.value.pageNum = params.pageNum;
        queryParams.value.pageSize = params.pageSize;
    }

    // 返回按钮
    function handleClose() {
        const obj = { path: '/monitor/job' };
        proxy.$tab.closeOpenPage(obj);
    }

    /** 搜索按钮操作 */
    function handleQuery() {
        tableRef.value?.resetQuery();
    }

    /** 重置按钮操作 */
    function resetQuery() {
        dateRange.value = [];
        searchRef.value?.resetFields();
        tableRef.value?.resetQuery();
    }

    // 多选框选中数据
    function handleSelectionChange(selection) {
        ids.value = selection.map((item) => item.jobLogId);
        multiple.value = !selection.length;
    }

    /** 详细按钮操作 */
    function handleView(row) {
        open.value = true;
        form.value = row;
    }

    /** 删除按钮操作 */
    function handleDelete(row) {
        proxy.$modal
            .confirm('是否确认删除调度日志编号为"' + ids.value + '"的数据项?')
            .then(function () {
                return delJobLog(ids.value);
            })
            .then(() => {
                getList();
                proxy.$modal.msgSuccess('删除成功');
            })
            .catch(() => {});
    }

    /** 清空按钮操作 */
    function handleClean() {
        proxy.$modal
            .confirm('是否确认清空所有调度日志数据项?')
            .then(function () {
                return cleanJobLog();
            })
            .then(() => {
                getList();
                proxy.$modal.msgSuccess('清空成功');
            })
            .catch(() => {});
    }

    /** 导出按钮操作 */
    function handleExport() {
        proxy.download(
            'monitor/jobLog/export',
            {
                ...queryParams.value
            },
            `job_log_${new Date().getTime()}.xlsx`
        );
    }

    (() => {
        const jobId = route.params && route.params.jobId;
        if (jobId !== undefined && jobId != 0) {
            getJob(jobId).then((response) => {
                queryParams.value.jobName = response.data.jobName;
                queryParams.value.jobGroup = response.data.jobGroup;
                nextTick(getList);
            });
        } else {
            nextTick(getList);
        }
    })();
</script>

<style scoped lang="scss">
    .form-value-ifon {
        width: 100%;
        border: 1px solid #c0c4cc;
        padding: 0px 10px;
        min-height: 34px;
    }
</style>

<style scoped>
.input-size {
  width: 240px;
}

.form-item-size {
  width: 308px;
}
</style>
