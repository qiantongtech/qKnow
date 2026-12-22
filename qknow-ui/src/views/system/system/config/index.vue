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
  @file src/views/system/system/config/index.vue
  @description Implements the system system config index view and its page interactions.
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
                <el-form-item label="参数名称" prop="configName">
                    <el-input
                      v-model="queryParams.configName"
                      placeholder="请输入参数名称"
                      clearable
                      @keyup.enter="handleQuery"
                      class="el-form-input-width"
                    />
                </el-form-item>
                <el-form-item label="参数键名" prop="configKey">
                    <el-input
                      v-model="queryParams.configKey"
                      placeholder="请输入参数键名"
                      clearable
                      @keyup.enter="handleQuery"
                      class="el-form-input-width"
                    />
                </el-form-item>
                <el-form-item label="系统内置" prop="configType">
                    <el-select
                      v-model="queryParams.configType"
                      placeholder="系统内置"
                      clearable
                      class="el-form-input-width"
                    >
                        <el-option
                          v-for="dict in sys_yes_no"
                          :key="dict.value"
                          :label="dict.label"
                          :value="dict.value"
                        />
                    </el-select>
                </el-form-item>
                <el-form-item label="创建时间">
                    <el-date-picker
                      v-model="dateRange"
                      value-format="YYYY-MM-DD"
                      type="daterange"
                      range-separator="-"
                      start-placeholder="开始日期"
                      end-placeholder="结束日期"
                      class="el-form-input-width"
                    ></el-date-picker>
                </el-form-item>
                    </template>
                </qt-search-bar>
            </template>
            <template #actions-data>
                <el-button
                  v-hasPermi="['system:config:add']"
                  type="primary"
                  plain
                  @click="handleAdd"
                >
                    <i class="iconfont-mini icon-xinzeng"></i>
                    新增</el-button>
                <el-button
                  v-hasPermi="['system:config:edit']"
                  type="primary"
                  plain
                  :disabled="single"
                  @click="handleUpdate"
                >
                    <i class="iconfont-mini icon-a-xiugaixianxing"></i>
                    修改</el-button>
                <el-button
                  v-hasPermi="['system:config:remove']"
                  type="danger"
                  plain
                  :disabled="multiple"
                  @click="handleDelete"
                >
                    <i class="iconfont-mini icon-a-shanchuxianxing"></i>
                    删除</el-button>
                <el-button
                  v-hasPermi="['system:config:export']"
                  type="warning"
                  plain
                  @click="handleExport"
                >
                    <i class="iconfont-mini icon-daochu"></i>
                    导出</el-button>
                <el-button
                  v-hasPermi="['system:config:remove']"
                  type="danger"
                  plain
                  @click="handleRefreshCache"
                >
                    <i class="iconfont-mini icon-a-shuaxinxianxing"></i>
                    刷新缓存</el-button>
            </template>
            <qt-table v-bind="tableStore" ref="tableRef">
                <template #columns="{ isColumnVisible }">
                <el-table-column type="selection" width="55" align="center" />
                <el-table-column
                  label="参数主键"
                  align="center"
                  prop="configId"
                  v-if="isColumnVisible(tableStore.columns, 'configId')"
                />
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'configName')"
                  label="参数名称"
                  align="center"
                  prop="configName"
                  :show-overflow-tooltip="true"
                />
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'configKey')"
                  label="参数键名"
                  align="center"
                  prop="configKey"
                  :show-overflow-tooltip="true"
                />
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'configValue')"
                  label="参数键值"
                  align="center"
                  prop="configValue"
                  :show-overflow-tooltip="true"
                >
                    <template #default="scope">
                        <span>{{ scope.row.configValue || '-' }}</span>
                    </template>
                </el-table-column>
                <el-table-column
                  label="系统内置"
                  align="center"
                  prop="configType"
                  v-if="isColumnVisible(tableStore.columns, 'configType')"
                >
                    <template #default="scope">
                        <qt-dict-tag :options="sys_yes_no" :value="scope.row.configType" />
                    </template>
                </el-table-column>
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'remark')"
                  label="备注"
                  align="center"
                  prop="remark"
                  :show-overflow-tooltip="true"
                />
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'createTime')"
                  label="创建时间"
                  align="center"
                  prop="createTime"
                  width="180"
                >
                    <template #default="scope">
                        <span>{{ parseTime(scope.row.createTime) }}</span>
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
                        <el-button
                          v-hasPermi="['system:config:edit']"
                          link
                          type="primary"
                          @click="handleUpdate(scope.row)"
                        >
                            <i class="iconfont-mini icon-a-xiugaixianxing"></i>
                            修改</el-button>
                        <el-button
                          v-hasPermi="['system:config:remove']"
                          link
                          type="danger"
                          @click="handleDelete(scope.row)"
                        >
                            <i class="iconfont-mini icon-a-shanchuxianxing"></i>
                            删除</el-button>
                    </template>
                </el-table-column>
                </template>
            </qt-table>
        </qt-wrap>

        <!-- 添加或修改参数配置对话框 -->
        <el-dialog
          :title="title"
          v-model="open"
          width="800px"
          :append-to="$refs['app-container']"
          draggable
          destroy-on-close
        >
            <el-form
              ref="configRef"
              :model="form"
              :rules="rules"
              label-width="80px"
            >
                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item label="参数名称" prop="configName">
                            <el-input v-model="form.configName" placeholder="请输入参数名称" />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="参数键名" prop="configKey">
                            <el-input v-model="form.configKey" placeholder="请输入参数键名" />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="参数键值" prop="configValue">
                            <el-input v-model="form.configValue" placeholder="请输入参数键值" />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="系统内置" prop="configType">
                            <el-radio-group v-model="form.configType">
                                <el-radio
                                  v-for="dict in sys_yes_no"
                                  :key="dict.value"
                                  :value="dict.value"
                                >{{ dict.label }}</el-radio>
                            </el-radio-group>
                        </el-form-item>
                    </el-col>
                    <el-col :span="24">
                        <el-form-item label="备注" prop="remark">
                            <el-input show-word-limit :maxlength="256"
                              v-model="form.remark"
                              type="textarea"
                              placeholder="请输入备注"
                            />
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
    </div>
</template>

<script setup name="Config">
import { useQtTableParams } from '@/composables/useQtTableParams';

    import {
        listConfig,
        getConfig,
        delConfig,
        addConfig,
        updateConfig,
        refreshCache
    } from '@/api/system/system/config.js';

    const { proxy } = getCurrentInstance();
    const { sys_yes_no } = proxy.useDict('sys_yes_no');

    const open = ref(false);
    const ids = ref([]);
    const single = ref(true);
    const multiple = ref(true);
    const title = ref('');
    const dateRange = ref([]);
    const tableRef = ref(null);
    const searchRef = ref(null);

    const data = reactive({
        form: {},
        queryParams: {
            pageNum: 1,
            pageSize: 10,
            configName: undefined,
            configKey: undefined,
            configType: undefined
        },
        rules: {
            configName: [{ required: true, message: '参数名称不能为空', trigger: 'blur' }],
            configKey: [{ required: true, message: '参数键名不能为空', trigger: 'blur' }],
            configValue: [{ required: true, message: '参数键值不能为空', trigger: 'blur' }]
        }
    });

    const { queryParams, form, rules } = toRefs(data);

    const tableStore = reactive({
        columns: [
            { prop: 'configId', label: '参数主键', hide: false },
            { prop: 'configName', label: '参数名称', hide: false },
            { prop: 'configKey', label: '参数键名', hide: false },
            { prop: 'configValue', label: '参数键值', hide: false },
            { prop: 'configType', label: '系统内置', hide: false },
            { prop: 'remark', label: '备注', hide: false },
            { prop: 'createTime', label: '创建时间', hide: false },
            { prop: 'actions', label: '操作', hide: false }
        ],
        config: {
            sort: false,
            table: {
                stripe: true,
                onSelectionChange: handleSelectionChange
            }
        },
        func: requestConfigList,
        params: useQtTableParams(() => queryParams),
        events: {
            onPageCurrentChange: syncPaginationParams,
            onPageSizeChange: syncPaginationParams
        }
    });

    function requestConfigList(params) {
        return listConfig(proxy.addDateRange(params, dateRange.value)).then((response) => ({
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
            configId: undefined,
            configName: undefined,
            configKey: undefined,
            configValue: undefined,
            configType: 'Y',
            remark: undefined
        };
        proxy.resetForm('configRef');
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

    /** 多选框选中数据 */
    function handleSelectionChange(selection) {
        ids.value = selection.map((item) => item.configId);
        single.value = selection.length != 1;
        multiple.value = !selection.length;
    }

    /** 新增按钮操作 */
    function handleAdd() {
        reset();
        open.value = true;
        title.value = '添加参数';
    }

    /** 修改按钮操作 */
    function handleUpdate(row) {
        reset();
        const configId = row.configId || ids.value;
        getConfig(configId).then((response) => {
            form.value = response.data;
            open.value = true;
            title.value = '修改参数';
        });
    }

    /** 提交按钮 */
    function submitForm() {
        proxy.$refs['configRef'].validate((valid) => {
            if (valid) {
                if (form.value.configId != undefined) {
                    updateConfig(form.value).then((response) => {
                        proxy.$modal.msgSuccess('修改成功');
                        open.value = false;
                        getList();
                    });
                } else {
                    addConfig(form.value).then((response) => {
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
        const configIds = row.configId || ids.value;
        proxy.$modal
            .confirm('是否确认删除参数编号为"' + configIds + '"的数据项？')
            .then(function () {
                return delConfig(configIds);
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
            'system/config/export',
            {
                ...queryParams.value
            },
            `config_${new Date().getTime()}.xlsx`
        );
    }

    /** 刷新缓存按钮操作 */
    function handleRefreshCache() {
        refreshCache().then(() => {
            proxy.$modal.msgSuccess('刷新缓存成功');
        });
    }

</script>
