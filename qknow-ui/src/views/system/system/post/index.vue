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
  @file src/views/system/system/post/index.vue
  @description Implements the system system post index view and its page interactions.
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
                <el-form-item label="岗位编码" prop="postCode">
                    <el-input
                      v-model="queryParams.postCode"
                      placeholder="请输入岗位编码"
                      clearable
                      @keyup.enter="handleQuery"
                      class="el-form-input-width"
                    />
                </el-form-item>
                <el-form-item label="岗位名称" prop="postName">
                    <el-input
                      v-model="queryParams.postName"
                      placeholder="请输入岗位名称"
                      clearable
                      @keyup.enter="handleQuery"
                      class="el-form-input-width"
                    />
                </el-form-item>
                <el-form-item label="状态" prop="status">
                    <el-select
                      v-model="queryParams.status"
                      placeholder="岗位状态"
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
                            <el-button
                              type="primary"
                              @click="handleQuery"
                              @mousedown="(e) => e.preventDefault()"
                            >
                                <i class="iconfont-mini icon-a-chaxunxianxing mr5"></i>查询
                            </el-button>
                            <el-button @click="resetQuery" @mousedown="(e) => e.preventDefault()">
                                <i class="iconfont-mini icon-a-shuaxinxianxing mr5"></i>重置
                            </el-button>
                        </el-form-item>
                    </template>
                </qt-search-bar>
            </template>
            <template #actions-data>
                <el-button
                  v-hasPermi="['system:post:add']"
                  type="primary"
                  plain
                  @click="handleAdd"
                >
                    <i class="iconfont-mini icon-xinzeng"></i>
                    新增</el-button>
                <el-button
                  v-hasPermi="['system:post:edit']"
                  type="primary"
                  plain
                  :disabled="single"
                  @click="handleUpdate"
                >
                    <i class="iconfont-mini icon-a-xiugaixianxing"></i>
                    修改</el-button>
                <el-button
                  v-hasPermi="['system:post:remove']"
                  type="danger"
                  plain
                  :disabled="multiple"
                  @click="handleDelete"
                >
                    <i class="iconfont-mini icon-a-shanchuxianxing"></i>
                    删除</el-button>
                <el-button
                  v-hasPermi="['system:post:export']"
                  type="warning"
                  plain
                  @click="handleExport"
                >
                    <i class="iconfont-mini icon-daochu"></i>
                    导出</el-button>
            </template>
            <qt-table v-bind="tableStore" ref="tableRef">
                <template #columns="{ isColumnVisible }">
                <el-table-column type="selection" width="55" align="center" />
                <el-table-column
                  label="岗位编号"
                  align="center"
                  prop="postId"
                  v-if="isColumnVisible(tableStore.columns, 'postId')"
                />
                <el-table-column
                  label="岗位编码"
                  align="center"
                  prop="postCode"
                  v-if="isColumnVisible(tableStore.columns, 'postCode')"
                />
                <el-table-column
                  label="岗位名称"
                  align="center"
                  prop="postName"
                  v-if="isColumnVisible(tableStore.columns, 'postName')"
                />
                <el-table-column
                  label="岗位排序"
                  align="center"
                  prop="postSort"
                  v-if="isColumnVisible(tableStore.columns, 'postSort')"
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
                          v-hasPermi="['system:post:edit']"
                          link
                          type="primary"
                          @click="handleUpdate(scope.row)"
                        >
                            <i class="iconfont-mini icon-a-xiugaixianxing"></i>
                            修改</el-button>
                        <el-button
                          v-hasPermi="['system:post:remove']"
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

        <!-- 添加或修改岗位对话框 -->
        <el-dialog
          :title="title"
          v-model="open"
          width="800px"
          :append-to="$refs['app-container']"
          draggable
          destroy-on-close
        >
            <el-form
              ref="postRef"
              :model="form"
              :rules="rules"
              label-width="80px"
            >
                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item label="岗位名称" prop="postName">
                            <el-input v-model="form.postName" placeholder="请输入岗位名称" />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="岗位编码" prop="postCode">
                            <el-input v-model="form.postCode" placeholder="请输入编码名称" />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="岗位顺序" prop="postSort">
                            <el-input-number
                              v-model="form.postSort"
                              controls-position="right"
                              :min="0"
                              class="input-number-size"
                            />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="岗位状态" prop="status">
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

<script setup name="Post">
import { useQtTableParams } from '@/composables/useQtTableParams';

    import { listPost, addPost, delPost, getPost, updatePost } from '@/api/system/system/post.js';

    const { proxy } = getCurrentInstance();
    const { sys_normal_disable } = proxy.useDict('sys_normal_disable');

    const open = ref(false);
    const ids = ref([]);
    const single = ref(true);
    const multiple = ref(true);
    const title = ref('');
    const tableRef = ref(null);
    const searchRef = ref(null);

    const data = reactive({
        form: {},
        queryParams: {
            pageNum: 1,
            pageSize: 10,
            postCode: undefined,
            postName: undefined,
            status: undefined
        },
        rules: {
            postName: [{ required: true, message: '岗位名称不能为空', trigger: 'blur' }],
            postCode: [{ required: true, message: '岗位编码不能为空', trigger: 'blur' }],
            postSort: [{ required: true, message: '岗位顺序不能为空', trigger: 'blur' }]
        }
    });

    const { queryParams, form, rules } = toRefs(data);

    const tableStore = reactive({
        columns: [
            { prop: 'postId', label: '岗位编号', hide: false },
            { prop: 'postCode', label: '岗位编码', hide: false },
            { prop: 'postName', label: '岗位名称', hide: false },
            { prop: 'postSort', label: '岗位排序', hide: false },
            { prop: 'status', label: '状态', hide: false },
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
        func: requestPostList,
        params: useQtTableParams(() => queryParams),
        events: {
            onPageCurrentChange: syncPaginationParams,
            onPageSizeChange: syncPaginationParams
        }
    });

    function requestPostList(params) {
        return listPost(params).then((response) => ({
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
            postId: undefined,
            postCode: undefined,
            postName: undefined,
            postSort: 0,
            status: '0',
            remark: undefined
        };
        proxy.resetForm('postRef');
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

    /** 多选框选中数据 */
    function handleSelectionChange(selection) {
        ids.value = selection.map((item) => item.postId);
        single.value = selection.length != 1;
        multiple.value = !selection.length;
    }

    /** 新增按钮操作 */
    function handleAdd() {
        reset();
        open.value = true;
        title.value = '添加岗位';
    }

    /** 修改按钮操作 */
    function handleUpdate(row) {
        reset();
        const postId = row.postId || ids.value;
        getPost(postId).then((response) => {
            form.value = response.data;
            open.value = true;
            title.value = '修改岗位';
        });
    }

    /** 提交按钮 */
    function submitForm() {
        proxy.$refs['postRef'].validate((valid) => {
            if (valid) {
                if (form.value.postId != undefined) {
                    updatePost(form.value).then((response) => {
                        proxy.$modal.msgSuccess('修改成功');
                        open.value = false;
                        getList();
                    });
                } else {
                    addPost(form.value).then((response) => {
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
        const postIds = row.postId || ids.value;
        proxy.$modal
            .confirm('是否确认删除岗位编号为"' + postIds + '"的数据项？')
            .then(function () {
                return delPost(postIds);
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
            'system/post/export',
            {
                ...queryParams.value
            },
            `post_${new Date().getTime()}.xlsx`
        );
    }

</script>

<style scoped>
.input-number-size {
  width: 100%;
}
</style>
