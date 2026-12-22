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
  @file src/views/system/system/dict/index.vue
  @description Implements the system system dict index view and its page interactions.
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
                <el-form-item label="字典名称" prop="dictName">
                    <el-input
                      v-model="queryParams.dictName"
                      placeholder="请输入字典名称"
                      clearable
                      @keyup.enter="handleQuery"
                      class="el-form-input-width"
                    />
                </el-form-item>
                <el-form-item label="字典类型" prop="dictType">
                    <el-input
                      v-model="queryParams.dictType"
                      placeholder="请输入字典类型"
                      clearable
                      @keyup.enter="handleQuery"
                      class="el-form-input-width"
                    />
                </el-form-item>
                <el-form-item label="状态" prop="status">
                    <el-select
                      v-model="queryParams.status"
                      placeholder="字典状态"
                      clearable
                      class="el-form-input-width"
                    >
                        <el-option
                          v-for="dict in sys_normal_disable"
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
                  v-hasPermi="['system:dict:add']"
                  type="primary"
                  plain
                  @click="handleAdd"
                >
                    <i class="iconfont-mini icon-xinzeng"></i>
                    新增</el-button>
                <el-button
                  v-hasPermi="['system:dict:edit']"
                  type="primary"
                  plain
                  :disabled="single"
                  @click="handleUpdate"
                >
                    <i class="iconfont-mini icon-a-xiugaixianxing"></i>
                    修改</el-button>
                <el-button
                  v-hasPermi="['system:dict:remove']"
                  type="danger"
                  plain
                  :disabled="multiple"
                  @click="handleDelete"
                >
                    <i class="iconfont-mini icon-a-shanchuxianxing"></i>
                    删除</el-button>
                <el-button
                  v-hasPermi="['system:dict:export']"
                  type="warning"
                  plain
                  @click="handleExport"
                >
                    <i class="iconfont-mini icon-daochu"></i>
                    导出</el-button>
                <el-button
                  type="primary"
                  plain
                  :disabled="multiple"
                  @click="handleEnum"
                >
                    <i class="iconfont-mini icon-daoru"></i> 下载</el-button>
                <el-button
                  v-hasPermi="['system:dict:remove']"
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
                  label="字典编号"
                  align="center"
                  prop="dictId"
                  v-if="isColumnVisible(tableStore.columns, 'dictId')"
                />
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'dictName')"
                  label="字典名称"
                  align="center"
                  prop="dictName"
                  :show-overflow-tooltip="true"
                />
                <el-table-column
                  label="字典类型"
                  align="center"
                  :show-overflow-tooltip="true"
                  v-if="isColumnVisible(tableStore.columns, 'dictType')"
                >
                    <template #default="scope">
                        <router-link
                          :to="'/system/dict-data/index/' + scope.row.dictId"
                          class="link-type"
                        >
                            <span>{{ scope.row.dictType }}</span>
                        </router-link>
                    </template>
                </el-table-column>
                <el-table-column
                  label="状态"
                  align="center"
                  prop="status"
                  v-if="isColumnVisible(tableStore.columns, 'status')"
                >
                    <template #default="scope">
                        <qt-dict-tag :options="sys_normal_disable" :value="scope.row.status" />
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
                          v-hasPermi="['system:dict:edit']"
                          link
                          type="primary"
                          @click="handleUpdate(scope.row)"
                        >
                            <i class="iconfont-mini icon-a-xiugaixianxing"></i>
                            修改</el-button>
                        <el-button
                          v-hasPermi="['system:dict:remove']"
                          link
                          type="danger"
                          @click="handleDelete(scope.row)"
                        >
                            <i class="iconfont-mini icon-a-shanchuxianxing"></i>
                            删除</el-button>
                        <el-button link type="primary" @click="handleEnum(scope.row)">
                            <i class="iconfont-mini icon-daoru"></i>下载</el-button>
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
              ref="dictRef"
              :model="form"
              :rules="rules"
              label-width="80px"
            >
                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item label="字典名称" prop="dictName">
                            <el-input v-model="form.dictName" placeholder="请输入字典名称" />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="字典类型" prop="dictType">
                            <el-input v-model="form.dictType" placeholder="请输入字典类型" />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="状态" prop="status">
                            <el-radio-group v-model="form.status">
                                <el-radio
                                  v-for="dict in sys_normal_disable"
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
                            ></el-input>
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

<script setup name="Dict">
import { useQtTableParams } from '@/composables/useQtTableParams';

    import useDictStore from '@/store/system/dict.js';
import {
        listType,
        getType,
        delType,
        addType,
        updateType,
        refreshCache
    } from '@/api/system/system/dict/type.js';
import { genCode } from '@/api/system/tool/gen.js';

    const { proxy } = getCurrentInstance();
    const { sys_normal_disable } = proxy.useDict('sys_normal_disable');

    const open = ref(false);
    const ids = ref([]);
    const single = ref(true);
    const multiple = ref(true);
    const title = ref('');
    const dateRange = ref([]);
    const dictTypes = ref([]);
    const tableRef = ref(null);
    const searchRef = ref(null);

    const data = reactive({
        form: {},
        queryParams: {
            pageNum: 1,
            pageSize: 10,
            dictName: undefined,
            dictType: undefined,
            status: undefined
        },
        rules: {
            dictName: [{ required: true, message: '字典名称不能为空', trigger: 'blur' }],
            dictType: [{ required: true, message: '字典类型不能为空', trigger: 'blur' }]
        }
    });

    const { queryParams, form, rules } = toRefs(data);

    const tableStore = reactive({
        columns: [
            { prop: 'dictId', label: '字典编号', hide: false },
            { prop: 'dictName', label: '字典名称', hide: false },
            { prop: 'dictType', label: '字典类型', hide: false },
            { prop: 'status', label: '状态', hide: false },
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
        func: requestDictTypeList,
        params: useQtTableParams(() => queryParams),
        events: {
            onPageCurrentChange: syncPaginationParams,
            onPageSizeChange: syncPaginationParams
        }
    });

    function requestDictTypeList(params) {
        return listType(proxy.addDateRange(params, dateRange.value)).then((response) => ({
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
            dictId: undefined,
            dictName: undefined,
            dictType: undefined,
            status: '0',
            remark: undefined
        };
        proxy.resetForm('dictRef');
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

    /** 新增按钮操作 */
    function handleAdd() {
        reset();
        open.value = true;
        title.value = '添加字典类型';
    }

    /** 多选框选中数据 */
    function handleSelectionChange(selection) {
        ids.value = selection.map((item) => item.dictId);
        single.value = selection.length != 1;
        multiple.value = !selection.length;
        dictTypes.value = selection.map((item) => item.dictType);
    }

    /** 修改按钮操作 */
    function handleUpdate(row) {
        reset();
        const dictId = row.dictId || ids.value;
        getType(dictId).then((response) => {
            form.value = response.data;
            open.value = true;
            title.value = '修改字典类型';
        });
    }

    /** 提交按钮 */
    function submitForm() {
        proxy.$refs['dictRef'].validate((valid) => {
            if (valid) {
                if (form.value.dictId != undefined) {
                    updateType(form.value).then((response) => {
                        proxy.$modal.msgSuccess('修改成功');
                        open.value = false;
                        getList();
                    });
                } else {
                    addType(form.value).then((response) => {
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
        const dictIds = row.dictId || ids.value;
        proxy.$modal
            .confirm('是否确认删除字典编号为"' + dictIds + '"的数据项？')
            .then(function () {
                return delType(dictIds);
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
            'system/dict/type/export',
            {
                ...queryParams.value
            },
            `dict_${new Date().getTime()}.xlsx`
        );
    }

    /** 刷新缓存按钮操作 */
    function handleRefreshCache() {
        refreshCache().then(() => {
            proxy.$modal.msgSuccess('刷新成功');
            useDictStore().cleanDict();
        });
    }

    /** 生成枚举类操作 */
    function handleEnum(row) {
        const dtNames = row.dictType || dictTypes.value;
        if (dtNames == '') {
            proxy.$modal.msgError('请选择要生成的字典');
            return;
        }

        proxy.$download.zip('/system/dict/type/batchDictData?dictTypes=' + dtNames, 'anivia.zip');
    }

</script>
