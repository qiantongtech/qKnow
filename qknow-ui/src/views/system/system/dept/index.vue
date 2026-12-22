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
  @file src/views/system/system/dept/index.vue
  @description Implements the system system dept index view and its page interactions.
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
                  :config="{ form: { class: 'btn-style' } }"
                  :params="queryParams"
                  @query="handleQuery"
                  @reset="resetQuery"
                >
                    <template #fields>
                <el-form-item label="部门名称" prop="deptName">
                    <el-input
                      v-model="queryParams.deptName"
                      placeholder="请输入部门名称"
                      clearable
                      @keyup.enter="handleQuery"
                      class="el-form-input-width"
                    />
                </el-form-item>
                <el-form-item label="状态" prop="status">
                    <el-select
                      v-model="queryParams.status"
                      placeholder="部门状态"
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
                    <template #actions>
                        <el-form-item class="search-btns">
                            <el-button type="primary" @click="handleQuery">
                                <i class="iconfont-mini icon-a-chaxunxianxing mr5"></i>查询
                            </el-button>
                            <el-button @click="resetQuery">
                                <i class="iconfont-mini icon-a-shuaxinxianxing mr5"></i>重置
                            </el-button>
                        </el-form-item>
                    </template>
                </qt-search-bar>
            </template>
            <template #actions-data>
                <el-button
                  v-hasPermi="['system:dept:add']"
                  type="primary"
                  plain
                  @click="handleAdd"
                >
                    <i class="iconfont-mini icon-xinzeng"></i>
                    新增</el-button>
                <el-button type="info" plain @click="toggleExpandAll">
                    <i class="iconfont-mini icon-paixubiaozhi"></i>展开/折叠</el-button>
            </template>
            <qt-table
              ref="tableRef"
              v-bind="tableStore"
            >
                <template #columns="{ isColumnVisible }">
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'deptName')"
                  prop="deptName"
                  label="部门名称"
                  :show-overflow-tooltip="true"
                ></el-table-column>
                <el-table-column prop="orderNum" label="排序" v-if="isColumnVisible(tableStore.columns, 'orderNum')"></el-table-column>
                <el-table-column prop="status" label="状态" v-if="isColumnVisible(tableStore.columns, 'status')">
                    <template #default="scope">
                        <qt-dict-tag :options="sys_normal_disable" :value="scope.row.status" />
                    </template>
                </el-table-column>
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'createTime')"
                  label="创建时间"
                  align="center"
                  prop="createTime"
                  width="160"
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
                          v-hasPermi="['system:dept:edit']"
                          link
                          type="primary"
                          @click="handleUpdate(scope.row)"
                        >
                            <i class="iconfont-mini icon-a-xiugaixianxing"></i>
                            修改</el-button>
                        <el-button
                          v-hasPermi="['system:dept:add']"
                          link
                          type="primary"
                          @click="handleAdd(scope.row)"
                        >
                            <i class="iconfont-mini icon-xinzeng"></i>
                            新增</el-button>
                        <el-button
                          v-if="scope.row.parentId != 0"
                          v-hasPermi="['system:dept:remove']"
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

        <!-- 添加或修改部门对话框 -->
        <el-dialog
          :title="title"
          v-model="open"
          width="800px"
          :append-to="$refs['app-container']"
          draggable
          destroy-on-close
        >
            <el-form
              ref="deptRef"
              :model="form"
              :rules="rules"
              label-width="80px"
            >
                <el-row :gutter="20">
                    <el-col v-if="form.parentId !== 0" :span="24">
                        <el-form-item label="上级部门" prop="parentId">
                            <el-tree-select
                              v-model="form.parentId"
                              :data="deptOptions"
                              :props="{
                                    value: 'deptId',
                                    label: 'deptName',
                                    children: 'children'
                                }"
                              value-key="deptId"
                              placeholder="选择上级部门"
                              check-strictly
                            />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="部门名称" prop="deptName">
                            <el-input v-model="form.deptName" placeholder="请输入部门名称" />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="显示排序" prop="orderNum">
                            <el-input-number
                              v-model="form.orderNum"
                              controls-position="right"
                              :min="0"
                              class="input-number-size"
                            />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="负责人" prop="leader">
                            <el-input
                              v-model="form.leader"
                              placeholder="请输入负责人"
                              maxlength="20"
                            />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="联系电话" prop="phone">
                            <el-input
                              v-model="form.phone"
                              placeholder="请输入联系电话"
                              maxlength="11"
                            />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="邮箱" prop="email">
                            <el-input
                              v-model="form.email"
                              placeholder="请输入邮箱"
                              maxlength="50"
                            />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="部门状态">
                            <el-radio-group v-model="form.status">
                                <el-radio
                                  v-for="dict in sys_normal_disable"
                                  :key="dict.value"
                                  :value="dict.value"
                                >{{ dict.label }}</el-radio>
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
    </div>
</template>

<script setup name="Dept">
import { useQtTableParams } from '@/composables/useQtTableParams';

    import {
        listDept,
        getDept,
        delDept,
        addDept,
        updateDept,
        listDeptExcludeChild
    } from '@/api/system/system/dept.js';

    const { proxy } = getCurrentInstance();
    const { sys_normal_disable } = proxy.useDict('sys_normal_disable');

    const open = ref(false);
    const tableRef = ref(null);
    const title = ref('');
    const deptOptions = ref([]);
    const isExpandAll = ref(true);

    const data = reactive({
        form: {},
        queryParams: {
            deptName: undefined,
            status: undefined
        },
        rules: {
            parentId: [{ required: true, message: '上级部门不能为空', trigger: 'blur' }],
            deptName: [{ required: true, message: '部门名称不能为空', trigger: 'blur' }],
            orderNum: [{ required: true, message: '显示排序不能为空', trigger: 'blur' }],
            email: [
                { type: 'email', message: '请输入正确的邮箱地址', trigger: ['blur', 'change'] }
            ],
            phone: [
                {
                    pattern: /^1[3|4|5|6|7|8|9][0-9]\d{8}$/,
                    message: '请输入正确的手机号码',
                    trigger: 'blur'
                }
            ]
        }
    });

    const { queryParams, form, rules } = toRefs(data);

    const tableStore = reactive({
        config: {
            notPagination: true,
            table: {
                rowKey: 'deptId',
                defaultExpandAll: isExpandAll.value,
                treeProps: { children: 'children', hasChildren: 'hasChildren' }
            }
        },
        columns: [
            { prop: 'deptName', label: '部门名称', showOverflowTooltip: true },
            { prop: 'orderNum', label: '排序' },
            { prop: 'status', label: '状态' },
            { prop: 'createTime', label: '创建时间', width: 160, minWidth: 160 },
            { prop: 'actions', label: '操作', width: 240, minWidth: 240, fixed: 'right' }
        ],
        func: (params) => listDept(params).then((response) => ({
            data: { rows: proxy.handleTree(response.data, 'deptId') }
        })),
        params: useQtTableParams(() => queryParams)
    });

    /** 取消按钮 */
    function cancel() {
        open.value = false;
        reset();
    }

    /** 表单重置 */
    function reset() {
        form.value = {
            deptId: undefined,
            parentId: undefined,
            deptName: undefined,
            orderNum: 0,
            leader: undefined,
            phone: undefined,
            email: undefined,
            status: '0'
        };
        proxy.resetForm('deptRef');
    }

    /** 搜索按钮操作 */
    function handleQuery() {
        tableRef.value?.resetQuery();
    }

    /** 重置按钮操作 */
    function resetQuery() {
        tableRef.value?.resetQuery();
    }

    /** 新增按钮操作 */
    function handleAdd(row) {
        reset();
        listDept().then((response) => {
            deptOptions.value = proxy.handleTree(response.data, 'deptId');
        });
        if (row != undefined) {
            form.value.parentId = row.deptId;
        }
        open.value = true;
        title.value = '添加部门';
    }

    /** 展开/折叠操作 */
    function toggleExpandAll() {
        isExpandAll.value = !isExpandAll.value;
        tableStore.config.table.defaultExpandAll = isExpandAll.value;
        tableRef.value?.reload();
    }

    /** 修改按钮操作 */
    function handleUpdate(row) {
        reset();
        listDeptExcludeChild(row.deptId).then((response) => {
            deptOptions.value = proxy.handleTree(response.data, 'deptId');
        });
        getDept(row.deptId).then((response) => {
            form.value = response.data;
            open.value = true;
            title.value = '修改部门';
        });
    }

    /** 提交按钮 */
    function submitForm() {
        proxy.$refs['deptRef'].validate((valid) => {
            if (valid) {
                if (form.value.deptId != undefined) {
                    updateDept(form.value).then(() => {
                        proxy.$modal.msgSuccess('修改成功');
                        open.value = false;
                        tableRef.value?.getList();
                    });
                } else {
                    addDept(form.value).then(() => {
                        proxy.$modal.msgSuccess('新增成功');
                        open.value = false;
                        tableRef.value?.getList();
                    });
                }
            }
        });
    }

    /** 删除按钮操作 */
    function handleDelete(row) {
        proxy.$modal
            .confirm('是否确认删除名称为"' + row.deptName + '"的数据项?')
            .then(function () {
                return delDept(row.deptId);
            })
            .then(() => {
                tableRef.value?.getList();
                proxy.$modal.msgSuccess('删除成功');
            })
            .catch(() => {});
    }

</script>

<style scoped>
.input-number-size {
  width: 100%;
}
</style>
