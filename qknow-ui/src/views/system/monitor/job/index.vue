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
  @file src/views/system/monitor/job/index.vue
  @description Implements the system monitor job index view and its page interactions.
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
                      class="el-form-input-width"
                    />
                </el-form-item>
                <el-form-item label="任务组名" prop="jobGroup">
                    <el-select
                      v-model="queryParams.jobGroup"
                      placeholder="请选择任务组名"
                      clearable
                      class="el-form-input-width"
                    >
                        <el-option
                          v-for="dict in sys_job_group"
                          :key="dict.value"
                          :label="dict.label"
                          :value="dict.value"
                        />
                    </el-select>
                </el-form-item>
                <el-form-item label="任务状态" prop="status">
                    <el-select
                      v-model="queryParams.status"
                      placeholder="请选择任务状态"
                      clearable
                      class="el-form-input-width"
                    >
                        <el-option
                          v-for="dict in sys_job_status"
                          :key="dict.value"
                          :label="dict.label"
                          :value="dict.value"
                        />
                    </el-select>
                </el-form-item>
                    </template>
                </qt-search-bar>
            </template>
            <template #actions-data>
                <el-button
                  v-hasPermi="['monitor:job:add']"
                  type="primary"
                  plain
                  @click="handleAdd"
                >
                    <i class="iconfont-mini icon-xinzeng mr5"></i>
                    新增</el-button>
                <el-button
                  v-hasPermi="['monitor:job:edit']"
                  type="primary"
                  plain
                  :disabled="single"
                  @click="handleUpdate"
                >
                    <i class="iconfont-mini icon-a-xiugaixianxing mr5"></i>
                    修改</el-button>
                <el-button
                  v-hasPermi="['monitor:job:remove']"
                  type="danger"
                  plain
                  :disabled="multiple"
                  @click="handleDelete"
                >
                    <i class="iconfont-mini icon-a-shanchuxianxing mr5"></i>
                    删除</el-button>
                <el-button
                  v-hasPermi="['monitor:job:export']"
                  type="warning"
                  plain
                  @click="handleExport"
                >
                    <i class="iconfont-mini icon-daochu mr5"></i>
                    导出</el-button>
                <el-button
                  v-hasPermi="['monitor:job:query']"
                  type="info"
                  plain
                  icon="Operation"
                  @click="handleJobLog"
                >日志</el-button>
            </template>
            <qt-table v-bind="tableStore" ref="tableRef">
                <template #columns="{ isColumnVisible }">
                <el-table-column type="selection" width="55" align="center" />
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'jobId')"
                  label="任务编号"
                  width="100"
                  align="center"
                  prop="jobId"
                />
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'jobName')"
                  label="任务名称"
                  align="center"
                  prop="jobName"
                  :show-overflow-tooltip="true"
                />
                <el-table-column
                  label="任务组名"
                  align="center"
                  prop="jobGroup"
                  v-if="isColumnVisible(tableStore.columns, 'jobGroup')"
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
                  width="300px"
                />
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'cronExpression')"
                  label="cron执行表达式"
                  align="center"
                  prop="cronExpression"
                  :show-overflow-tooltip="true"
                  width="300px"
                />
                <el-table-column label="状态" align="center" v-if="isColumnVisible(tableStore.columns, 'status')">
                    <template #default="scope">
                        <el-switch
                          v-model="scope.row.status"
                          active-value="0"
                          inactive-value="1"
                          @change="handleStatusChange(scope.row)"
                        ></el-switch>
                    </template>
                </el-table-column>
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'actions')"
                  label="操作"
                  align="center"
                  class-name="small-padding fixed-width"
                  fixed="right"
                  width="240"
                >
                    <template #default="scope">
                        <!-- <el-tooltip content="修改" placement="top">
                     <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['monitor:job:edit']"></el-button>
                  </el-tooltip>
                  <el-tooltip content="删除" placement="top">
                     <el-button link type="danger" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['monitor:job:remove']"></el-button>
                  </el-tooltip>
                  <el-tooltip content="执行一次" placement="top">
                     <el-button link type="primary" icon="CaretRight" @click="handleRun(scope.row)" v-hasPermi="['monitor:job:changeStatus']"></el-button>
                  </el-tooltip>
                  <el-tooltip content="任务详细" placement="top">
                     <el-button link type="primary" icon="View" @click="handleView(scope.row)" v-hasPermi="['monitor:job:query']"></el-button>
                  </el-tooltip>
                  <el-tooltip content="调度日志" placement="top">
                     <el-button link type="primary" icon="Operation" @click="handleJobLog(scope.row)" v-hasPermi="['monitor:job:query']"></el-button>
                  </el-tooltip> -->
                        <el-button
                          v-hasPermi="['monitor:job:edit']"
                          link
                          type="primary"
                          @click="handleUpdate(scope.row)"
                        >
                            <i class="iconfont-mini icon-a-xiugaixianxing mr5"></i>
                            修改</el-button>
                        <el-button
                          v-hasPermi="['monitor:job:remove']"
                          link
                          type="danger"
                          @click="handleDelete(scope.row)"
                        >
                            <i class="iconfont-mini icon-a-shanchuxianxing mr5"></i>
                            删除</el-button>
                        <el-popover placement="bottom" :width="150" trigger="click">
                            <template #reference>
                                <el-button link type="primary" icon="More">更多</el-button>
                            </template>
                            <div class="butgdlist div-size">
                                <el-button
                                  v-hasPermi="['monitor:job:changeStatus']"
                                  link
                                  type="primary"
                                  icon="CaretRight"
                                  @click="handleRun(scope.row)"
                                  class="button-spacing"
                                >执行一次</el-button>
                                <el-button
                                  v-hasPermi="['monitor:job:query']"
                                  link
                                  type="primary"
                                  @click="handleView(scope.row)"
                                >
                                    <i class="iconfont-mini icon-a-yincangkuaizhuang mr5"></i>
                                    任务详细</el-button>
                                <el-button
                                  v-hasPermi="['monitor:job:query']"
                                  link
                                  type="primary"
                                  icon="Operation"
                                  @click="handleJobLog(scope.row)"
                                >调度日志</el-button>
                            </div>
                        </el-popover>
                    </template>
                </el-table-column>
                </template>
            </qt-table>
        </qt-wrap>

        <!-- 添加或修改定时任务对话框 -->
        <el-dialog
          :title="title"
          v-model="open"
          width="850px"
          :append-to="$refs['app-container']"
          draggable
          destroy-on-close
        >
            <el-form
              ref="jobRef"
              :model="form"
              :rules="rules"
              label-width="100px"
            >
                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item label="任务名称" prop="jobName">
                            <el-input v-model="form.jobName" placeholder="请输入任务名称" />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="任务分组" prop="jobGroup">
                            <el-select v-model="form.jobGroup" placeholder="请选择">
                                <el-option
                                  v-for="dict in sys_job_group"
                                  :key="dict.value"
                                  :label="dict.label"
                                  :value="dict.value"
                                ></el-option>
                            </el-select>
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item prop="invokeTarget">
                            <template #label>
                                <span>
                                    调用方法
                                    <el-tooltip placement="top">
                                        <template #content>
                                            <div>
                                                Bean调用示例：bfTask.bfParams('bf')
                                                <br />Class类调用示例：tech.qiantong.quartz.task.BfTask.bfParams('bf')
                                                <br />参数说明：支持字符串，布尔类型，长整型，浮点型，整型
                                            </div>
                                        </template>
                                        <el-icon class="icon-text"><info-filled /></el-icon>
                                    </el-tooltip>
                                </span>
                            </template>
                            <el-input
                              v-model="form.invokeTarget"
                              placeholder="请输入调用目标字符串"
                            />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="cron表达式" prop="cronExpression">
                            <el-input
                              v-model="form.cronExpression"
                              placeholder="请输入cron执行表达式"
                            >
                                <template #append>
                                    <el-button type="primary" @click="handleShowCron">
                                        生成
                                        <i class="el-icon-time el-icon--right"></i>
                                    </el-button>
                                </template>
                            </el-input>
                        </el-form-item>
                    </el-col>
                    <el-col v-if="form.jobId !== undefined" :span="12">
                        <el-form-item label="状态">
                            <el-radio-group v-model="form.status">
                                <el-radio
                                  v-for="dict in sys_job_status"
                                  :key="dict.value"
                                  :value="dict.value"
                                >{{ dict.label }}</el-radio>
                            </el-radio-group>
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="执行策略" prop="misfirePolicy">
                            <el-radio-group v-model="form.misfirePolicy">
                                <el-radio-button value="1">立即执行</el-radio-button>
                                <el-radio-button value="2">执行一次</el-radio-button>
                                <el-radio-button value="3">放弃执行</el-radio-button>
                            </el-radio-group>
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="是否并发" prop="concurrent">
                            <el-radio-group v-model="form.concurrent">
                                <el-radio-button value="0">允许</el-radio-button>
                                <el-radio-button value="1">禁止</el-radio-button>
                            </el-radio-group>
                        </el-form-item>
                    </el-col>
                </el-row>
            </el-form>
            <template #footer>
                <div class="dialog-footer">
                    <el-button @click="cancel">取 消</el-button>
                    <el-button type="primary" @click="submitForm">确 定</el-button>
                </div>
            </template>
        </el-dialog>

        <el-dialog
          title="Cron表达式生成器"
          v-model="openCron"
          :append-to="$refs['app-container']"
          destroy-on-close
        >
            <qt-cron-editor
              ref="crontabRef"
              :expression="expression"
              @hide="openCron = false"
              @fill="crontabFill"
            ></qt-cron-editor>
        </el-dialog>

        <!-- 任务日志详细 -->
        <el-dialog
          title="任务详情"
          v-model="openView"
          width="1000px"
          :append-to="$refs['app-container']"
          draggable
          destroy-on-close
          class="qt-record-detail-dialog"
        >
            <el-form :model="form" label-width="120px">
                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item label="任务编号：">
                            <div class="form-value-ifon">{{ form.jobId }}</div>
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="任务名称：">
                            <div class="form-value-ifon">{{ form.jobName }}</div>
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="任务分组：">
                            <qt-dict-tag :options="sys_job_group" :value="form.jobGroup" />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="创建时间：">
                            <div class="form-value-ifon">{{ form.createTime }}</div>
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="cron表达式：">
                            <div class="form-value-ifon">{{ form.cronExpression }}</div>
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="下次执行时间：">
                            <div class="form-value-ifon">{{ parseTime(form.nextValidTime) }}</div>
                        </el-form-item>
                    </el-col>
                    <el-col :span="24">
                        <el-form-item label="调用目标方法：">
                            <div class="form-value-ifon">{{ form.invokeTarget }}</div>
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="任务状态：">
                            <qt-dict-tag :options="sys_job_status" :value="form.status" />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="是否并发：">
                            <qt-dict-tag
                                :options="[
                                    { label: '允许', value: '0' },
                                    { label: '禁止', value: '1' }
                                ]"
                                :value="form.concurrent"
                            />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="执行策略：">
                            <qt-dict-tag
                                :options="[
                                    { label: '默认策略', value: '0' },
                                    { label: '立即执行', value: '1' },
                                    { label: '执行一次', value: '2' },
                                    { label: '放弃执行', value: '3' }
                                ]"
                                :value="form.misfirePolicy"
                            />
                        </el-form-item>
                    </el-col>
                </el-row>
            </el-form>
            <template #footer>
                <div class="dialog-footer">
                    <el-button auto-insert-space @click="openView = false">关闭</el-button>
                </div>
            </template>
        </el-dialog>
    </div>
</template>

<script setup name="Job">
import { useQtTableParams } from '@/composables/useQtTableParams';

    import {
        listJob,
        getJob,
        delJob,
        addJob,
        updateJob,
        runJob,
        changeJobStatus
    } from '@/api/system/monitor/job.js';
import QtCronEditor from '@/components/QtCronEditor/index.vue';
    const router = useRouter();
    const { proxy } = getCurrentInstance();
    const { sys_job_group, sys_job_status } = proxy.useDict('sys_job_group', 'sys_job_status');

    const open = ref(false);
    const ids = ref([]);
    const single = ref(true);
    const multiple = ref(true);
    const title = ref('');
    const openView = ref(false);
    const openCron = ref(false);
    const expression = ref('');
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
        },
        rules: {
            jobName: [{ required: true, message: '任务名称不能为空', trigger: 'blur' }],
            invokeTarget: [{ required: true, message: '调用目标字符串不能为空', trigger: 'blur' }],
            cronExpression: [
                { required: true, message: 'cron执行表达式不能为空', trigger: 'change' }
            ]
        }
    });

    const { queryParams, form, rules } = toRefs(data);

    const tableStore = reactive({
        columns: [
            { prop: 'jobId', label: '任务编号', hide: false },
            { prop: 'jobName', label: '任务名称', hide: false },
            { prop: 'jobGroup', label: '任务组名', hide: false },
            { prop: 'invokeTarget', label: '调用目标字符串', hide: false },
            { prop: 'cronExpression', label: 'cron执行表达式', hide: false },
            { prop: 'status', label: '状态', hide: false },
            { prop: 'actions', label: '操作', hide: false }
        ],
        config: {
            sort: false,
            table: {
                stripe: true,
                onSelectionChange: handleSelectionChange
            }
        },
        func: requestJobList,
        params: useQtTableParams(() => queryParams),
        events: {
            onPageCurrentChange: syncPaginationParams,
            onPageSizeChange: syncPaginationParams
        }
    });

    function requestJobList(params) {
        return listJob(params).then((response) => ({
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

    /** 取消按钮 */
    function cancel() {
        open.value = false;
        reset();
    }

    /** 表单重置 */
    function reset() {
        form.value = {
            jobId: undefined,
            jobName: undefined,
            jobGroup: undefined,
            invokeTarget: undefined,
            cronExpression: undefined,
            misfirePolicy: 1,
            concurrent: 1,
            status: '0'
        };
        proxy.resetForm('jobRef');
    }

    /** 搜索按钮操作 */
    function handleQuery() {
        tableRef.value?.resetQuery();
    }

    /** 重置按钮操作 */
    function resetQuery() {
        searchRef.value?.resetFields();
        tableRef.value?.resetQuery();
    }

    // 多选框选中数据
    function handleSelectionChange(selection) {
        ids.value = selection.map((item) => item.jobId);
        single.value = selection.length != 1;
        multiple.value = !selection.length;
    }

    // 更多操作触发
    function handleCommand(command, row) {
        switch (command) {
            case 'handleRun':
                handleRun(row);
                break;
            case 'handleView':
                handleView(row);
                break;
            case 'handleJobLog':
                handleJobLog(row);
                break;
            default:
                break;
        }
    }

    // 任务状态修改
    function handleStatusChange(row) {
        let text = row.status === '0' ? '启用' : '停用';
        proxy.$modal
            .confirm('确认要"' + text + '""' + row.jobName + '"任务吗?')
            .then(function () {
                return changeJobStatus(row.jobId, row.status);
            })
            .then(() => {
                proxy.$modal.msgSuccess(text + '成功');
            })
            .catch(function () {
                row.status = row.status === '0' ? '1' : '0';
            });
    }

    /* 立即执行一次 */
    function handleRun(row) {
        proxy.$modal
            .confirm('确认要立即执行一次"' + row.jobName + '"任务吗?')
            .then(function () {
                return runJob(row.jobId, row.jobGroup);
            })
            .then(() => {
                proxy.$modal.msgSuccess('执行成功');
            })
            .catch(() => {});
    }

    /** 任务详细信息 */
    function handleView(row) {
        getJob(row.jobId).then((response) => {
            form.value = response.data;
            openView.value = true;
        });
    }

    /** cron表达式按钮操作 */
    function handleShowCron() {
        expression.value = form.value.cronExpression;
        openCron.value = true;
    }

    /** 确定后回传值 */
    function crontabFill(value) {
        form.value.cronExpression = value;
    }

    /** 任务日志列表查询 */
    function handleJobLog(row) {
        const jobId = row.jobId || 0;
        router.push('/monitor/job-log/index/' + jobId);
    }

    /** 新增按钮操作 */
    function handleAdd() {
        reset();
        open.value = true;
        title.value = '添加任务';
    }

    /** 修改按钮操作 */
    function handleUpdate(row) {
        reset();
        const jobId = row.jobId || ids.value;
        getJob(jobId).then((response) => {
            form.value = response.data;
            open.value = true;
            title.value = '修改任务';
        });
    }

    /** 提交按钮 */
    function submitForm() {
        proxy.$refs['jobRef'].validate((valid) => {
            if (valid) {
                if (form.value.jobId != undefined) {
                    updateJob(form.value).then((response) => {
                        proxy.$modal.msgSuccess('修改成功');
                        open.value = false;
                        getList();
                    });
                } else {
                    addJob(form.value).then((response) => {
                        proxy.$modal.msgSuccess('新增成功');
                        open.value = false;
                        getList();
                    });
                }
            }
        });
    }

    /** 删除按钮操作 */
    function handleDelete(row) {
        const jobIds = row.jobId || ids.value;
        proxy.$modal
            .confirm('是否确认删除定时任务编号为"' + jobIds + '"的数据项?')
            .then(function () {
                return delJob(jobIds);
            })
            .then(() => {
                getList();
                proxy.$modal.msgSuccess('删除成功');
            })
            .catch(() => {});
    }

    /** 导出按钮操作 */
    function handleExport() {
        proxy.download(
            'monitor/job/export',
            {
                ...queryParams.value
            },
            `job_${new Date().getTime()}.xlsx`
        );
    }

</script>

<style scoped>
.div-size {
  width: 90px;
}

.el-button.button-spacing {
  padding-left: 14px;
}

.icon-text {
  color: #909399;
}
</style>
