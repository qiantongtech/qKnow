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
  @file src/views/system/system/dict/data.vue
  @description Implements the system system dict data view and its page interactions.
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
                <el-form-item label="字典名称" prop="dictType">
                    <el-select v-model="queryParams.dictType" class="el-form-input-width">
                        <el-option
                          v-for="item in typeOptions"
                          :key="item.dictId"
                          :label="item.dictName"
                          :value="item.dictType"
                        />
                    </el-select>
                </el-form-item>
                <el-form-item label="字典标签" prop="dictLabel">
                    <el-input
                      v-model="queryParams.dictLabel"
                      placeholder="请输入字典标签"
                      clearable
                      @keyup.enter="handleQuery"
                      class="el-form-input-width"
                    />
                </el-form-item>
                <el-form-item label="状态" prop="status">
                    <el-select
                      v-model="queryParams.status"
                      placeholder="数据状态"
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
                    </template>
                </qt-search-bar>
            </template>
            <template #actions-data>
                <el-button
                  v-hasPermi="['system:dict:add']"
                  type="primary"
                  plain
                  icon="Plus"
                  @click="handleAdd"
                >新增</el-button>
                <el-button
                  v-hasPermi="['system:dict:edit']"
                  type="primary"
                  plain
                  icon="Edit"
                  :disabled="single"
                  @click="handleUpdate"
                >修改</el-button>
                <el-button
                  v-hasPermi="['system:dict:remove']"
                  type="danger"
                  plain
                  icon="Delete"
                  :disabled="multiple"
                  @click="handleDelete"
                >删除</el-button>
                <el-button
                  v-hasPermi="['system:dict:export']"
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
                  label="字典编码"
                  align="center"
                  prop="dictCode"
                  v-if="isColumnVisible(tableStore.columns, 'dictCode')"
                />
                <el-table-column
                  label="字典标签"
                  align="center"
                  prop="dictLabel"
                  v-if="isColumnVisible(tableStore.columns, 'dictLabel')"
                >
                    <template #default="scope">
                        <span
                          v-if="
                                (scope.row.listClass == '' || scope.row.listClass == 'default') &&
                                (scope.row.cssClass == '' || scope.row.cssClass == null)
                            "
                        >{{ scope.row.dictLabel }}</span>
                        <el-tag
                          v-else
                          :type="scope.row.listClass == 'primary' ? '' : scope.row.listClass"
                          :class="scope.row.cssClass"
                        >{{ scope.row.dictLabel }}</el-tag>
                    </template>
                </el-table-column>
                <el-table-column
                  label="字典键值"
                  align="center"
                  prop="dictValue"
                  v-if="isColumnVisible(tableStore.columns, 'dictValue')"
                />
                <el-table-column
                  label="字典排序"
                  align="center"
                  prop="dictSort"
                  v-if="isColumnVisible(tableStore.columns, 'dictSort')"
                />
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
                          icon="Edit"
                          @click="handleUpdate(scope.row)"
                        >修改</el-button>
                        <el-button
                          v-hasPermi="['system:dict:remove']"
                          link
                          type="danger"
                          icon="Delete"
                          @click="handleDelete(scope.row)"
                        >删除</el-button>
                    </template>
                </el-table-column>
                </template>
            </qt-table>
        </qt-wrap>

        <!-- 添加或修改参数配置对话框 -->
        <el-dialog
          :title="title"
          v-model="open"
          width="1000px"
          class="qt-form-dialog"
          :append-to="$refs['app-container']"
          draggable
          destroy-on-close
        >
            <el-form
              ref="dataRef"
              :model="form"
              :rules="rules"
              label-width="80px"
            >
                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item label="字典类型">
                            <el-input v-model="form.dictType" :disabled="true" />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="数据标签" prop="dictLabel">
                            <el-input v-model="form.dictLabel" placeholder="请输入数据标签" />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="数据键值" prop="dictValue">
                            <el-input v-model="form.dictValue" placeholder="请输入数据键值" />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="样式属性" prop="cssClass">
                            <el-input v-model="form.cssClass" placeholder="请输入样式属性" />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="显示排序" prop="dictSort">
                            <el-input-number
                              v-model="form.dictSort"
                              controls-position="right"
                              :min="0"
                              class="input-number-size"
                            />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="回显样式" prop="listClass">
                            <el-select v-model="form.listClass">
                                <el-option
                                  v-for="item in listClassOptions"
                                  :key="item.value"
                                  :label="item.label + '(' + item.value + ')'"
                                  :value="item.value"
                                ></el-option>
                            </el-select>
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

<script setup name="Data">
import { useQtTableParams } from '@/composables/useQtTableParams';

    import useDictStore from '@/store/system/dict.js';
import { optionselect as getDictOptionselect, getType } from '@/api/system/system/dict/type.js';
import {
        listData,
        getData,
        delData,
        addData,
        updateData
    } from '@/api/system/system/dict/data.js';

    const { proxy } = getCurrentInstance();
    const { sys_normal_disable } = proxy.useDict('sys_normal_disable');

    const open = ref(false);
    const ids = ref([]);
    const single = ref(true);
    const multiple = ref(true);
    const title = ref('');
    const defaultDictType = ref('');
    const typeOptions = ref([]);
    const route = useRoute();
    const tableRef = ref(null);
    const searchRef = ref(null);
    // 数据标签回显样式
    const listClassOptions = ref([
        { value: 'default', label: '默认' },
        { value: 'primary', label: '主要' },
        { value: 'success', label: '成功' },
        { value: 'info', label: '信息' },
        { value: 'warning', label: '警告' },
        { value: 'danger', label: '危险' }
    ]);

    const data = reactive({
        form: {},
        queryParams: {
            pageNum: 1,
            pageSize: 10,
            dictType: undefined,
            dictLabel: undefined,
            status: undefined
        },
        rules: {
            dictLabel: [{ required: true, message: '数据标签不能为空', trigger: 'blur' }],
            dictValue: [{ required: true, message: '数据键值不能为空', trigger: 'blur' }],
            dictSort: [{ required: true, message: '数据顺序不能为空', trigger: 'blur' }]
        }
    });

    const { queryParams, form, rules } = toRefs(data);

    const tableStore = reactive({
        columns: [
            { prop: 'dictCode', label: '字典编码', hide: false },
            { prop: 'dictLabel', label: '字典标签', hide: false },
            { prop: 'dictValue', label: '字典键值', hide: false },
            { prop: 'dictSort', label: '字典排序', hide: false },
            { prop: 'status', label: '状态', hide: false },
            { prop: 'remark', label: '备注', hide: false },
            { prop: 'createTime', label: '创建时间', hide: false },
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
        func: requestDictDataList,
        params: useQtTableParams(() => queryParams),
        events: {
            onPageCurrentChange: syncPaginationParams,
            onPageSizeChange: syncPaginationParams
        }
    });

    /** 查询字典类型详细 */
    function getTypes(dictId) {
        getType(dictId).then((response) => {
            queryParams.value.dictType = response.data.dictType;
            defaultDictType.value = response.data.dictType;
            nextTick(() => tableRef.value?.resetQuery());
        });
    }

    /** 查询字典类型列表 */
    function getTypeList() {
        getDictOptionselect().then((response) => {
            typeOptions.value = response.data;
        });
    }

    function requestDictDataList(params) {
        return listData(params).then((response) => ({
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
            dictCode: undefined,
            dictLabel: undefined,
            dictValue: undefined,
            cssClass: undefined,
            listClass: 'default',
            dictSort: 0,
            status: '0',
            remark: undefined
        };
        proxy.resetForm('dataRef');
    }

    /** 搜索按钮操作 */
    function handleQuery() {
        tableRef.value?.resetQuery();
    }

    /** 返回按钮操作 */
    function handleClose() {
        const obj = { path: '/system/dict' };
        proxy.$tab.closeOpenPage(obj);
    }

    /** 重置按钮操作 */
    function resetQuery() {
        searchRef.value?.resetFields();
        queryParams.value.dictType = defaultDictType.value;
        tableRef.value?.resetQuery();
    }

    /** 新增按钮操作 */
    function handleAdd() {
        reset();
        open.value = true;
        title.value = '添加字典数据';
        form.value.dictType = queryParams.value.dictType;
    }

    /** 多选框选中数据 */
    function handleSelectionChange(selection) {
        ids.value = selection.map((item) => item.dictCode);
        single.value = selection.length != 1;
        multiple.value = !selection.length;
    }

    /** 修改按钮操作 */
    function handleUpdate(row) {
        reset();
        const dictCode = row.dictCode || ids.value;
        getData(dictCode).then((response) => {
            form.value = response.data;
            open.value = true;
            title.value = '修改字典数据';
        });
    }

    /** 提交按钮 */
    function submitForm() {
        proxy.$refs['dataRef'].validate((valid) => {
            if (valid) {
                if (form.value.dictCode != undefined) {
                    updateData(form.value).then((response) => {
                        useDictStore().removeDict(queryParams.value.dictType);
                        proxy.$modal.msgSuccess('修改成功');
                        open.value = false;
                        getList();
                    });
                } else {
                    addData(form.value).then((response) => {
                        useDictStore().removeDict(queryParams.value.dictType);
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
        const dictCodes = row.dictCode || ids.value;
        proxy.$modal
            .confirm('是否确认删除字典编码为"' + dictCodes + '"的数据项？')
            .then(function () {
                return delData(dictCodes);
            })
            .then(() => {
                getList();
                proxy.$modal.msgSuccess('删除成功');
                useDictStore().removeDict(queryParams.value.dictType);
            })
            .catch(() => {});
    }

    /** 导出按钮操作 */
    function handleExport() {
        proxy.download(
            'system/dict/data/export',
            {
                ...queryParams.value
            },
            `dict_data_${new Date().getTime()}.xlsx`
        );
    }

    getTypes(route.params && route.params.dictId);
    getTypeList();
</script>

<style scoped>
.input-number-size {
  width: 100%;
}
</style>
