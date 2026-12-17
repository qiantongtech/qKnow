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
  @file src/views/kg/knowledge/category/index.vue
  @description Implements the kg knowledge category index view and its page interactions.
  @author chuhongen
  @created 2026-05-07
-->

<template>
    <div ref="app-container" class="app-container">
        <qt-guide-tip tip-id="kg/knowledge/category.list" />
        <qt-wrap
          :columns="tableStore.columns"
          :table-ref="tableRef"
          :config="{ fullContent: true }"
        >
            <template #search>
                <qt-search-bar
                  :items="searchStore.items"
                  :params="queryParams"
                  :config="{ form: { class: 'btn-style' } }"
                  @query="handleQuery"
                  @reset="resetQuery"
                />
            </template>
            <template #actions-data>
                <el-button
                  v-hasPermi="['kg:knowledge:category:add']"
                  type="primary"
                  plain
                  @click="handleAdd"
                  @mousedown="(e) => e.preventDefault()"
                >
                    <i class="iconfont-mini icon-xinzeng mr5"></i>新增
                </el-button>
                <el-button
                  type="primary"
                  plain
                  @click="toggleExpandAll"
                  class="toggle-expand-all"
                >
                    <qt-svg-icon v-if="isExpandAll" icon-class="toggle" />
                    <qt-svg-icon v-else icon-class="expand" />
                    <span>{{ isExpandAll ? '折叠' : '展开' }}</span>
                </el-button>
            </template>
            <qt-table v-bind="tableStore" ref="tableRef">
                <template #operation="{ row }">
                    <el-button
                      v-hasPermi="['kg:knowledge:category:add']"
                      link
                      type="primary"
                      icon="Plus"
                      @click="handleAdd(row)"
                    >新增</el-button>
                    <el-button
                      v-hasPermi="['kg:knowledge:category:edit']"
                      link
                      type="primary"
                      icon="Edit"
                      @click="handleUpdate(row)"
                    >修改</el-button>
                    <el-button
                      v-hasPermi="['kg:knowledge:category:remove']"
                      link
                      type="danger"
                      icon="Delete"
                      @click="handleDelete(row)"
                    >删除</el-button>
                </template>
                <template #empty>
                    <div class="empty-bg">
                        <img src="@/assets/common/images/empty-state/no-data.png" alt="" />
                        <p>暂无记录</p>
                    </div>
                </template>
            </qt-table>
        </qt-wrap>

        <!-- 添加或修改知识分类对话框 -->
        <el-dialog
          :title="title"
          v-model="open"
          width="800px"
          :append-to="$refs['app-container']"
          draggable
        >
            <template #header="{ close, titleId, titleClass }">
                <span role="heading" aria-level="2" class="el-dialog__title">
                    {{ title }}
                </span>
            </template>
            <el-form
              ref="kgCategoryRef"
              :model="form"
              :rules="rules"
              label-width="80px"
              @submit.prevent
            >
                <el-row v-if="result" :gutter="20">
                    <el-col :span="24">
                        <el-form-item label="上级类型" prop="parentId">
                            <el-tree-select
                              v-model="form.parentId"
                              :data="categoryOptions"
                              :props="{ value: 'id', label: 'name', children: 'children' }"
                              value-key="id"
                              placeholder="选择上级类型"
                              check-strictly
                              clearable
                            />
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col :span="24">
                        <el-form-item label="分类名称" prop="name">
                            <el-input v-model="form.name" placeholder="请输入分类名称" />
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col :span="24">
                        <el-form-item label="显示顺序" prop="orderNum">
                            <el-input-number
                              v-model="form.orderNum"
                              placeholder="请输入显示顺序"
                              controls-position="right"
                              :min="0"
                              class="input-number-size"
                            />
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col :span="24">
                        <el-form-item label="备注" prop="remark">
                            <el-input
                              v-model="form.remark"
                              type="textarea"
                              placeholder="请输入备注"
                              maxlength="512"
                              show-word-limit
                            />
                        </el-form-item>
                    </el-col>
                </el-row>
            </el-form>
            <template #footer>
                <div class="dialog-footer">
                    <el-button size="mini" @click="cancel">取 消</el-button>
                    <el-button type="primary" size="mini" @click="submitForm">确 定</el-button>
                </div>
            </template>
        </el-dialog>
    </div>
</template>

<script setup name="Category">
import { useQtTableParams } from '@/composables/useQtTableParams';

    import { ref } from 'vue';

import {
        getAllList,
        getCategory,
        delCategory,
        addCategory,
        updateCategory
    } from '@/api/kg/knowledge/category';
import { listDocument } from '@/api/kg/knowledge/document.js';

    const { proxy } = getCurrentInstance();

    const graphList = ref([]);
    const tableRef = ref(null);
    const searchStore = reactive({
        items: [
            {
                label: '分类名称',
                prop: 'name',
                component: { is: 'input', placeholder: '请输入分类名称', class: 'el-form-input-width' }
            }
        ]
    });

    const open = ref(false);
    const openDetail = ref(false);
    const ids = ref([]);
    const title = ref('');
    const categoryOptions = ref([]);
    const isExpandAll = ref(true);
    const result = ref(true);
    const router = useRouter();
    const route = useRoute();

    const data = reactive({
        form: {},
        queryParams: {
            pageNum: 1,
            pageSize: 10,
            workspaceId: null,
            parentId: null,
            name: null,
            orderNum: null,
            ancestors: null,
            createTime: null,
            orderByColumn: 'orderNum',
            isAsc: 'ascending'
        },
        rules: {
            name: [{ required: true, message: '分类名称不能为空', trigger: 'blur' }]
        }
    });

    const { queryParams, form, rules } = toRefs(data);

    const tableStore = reactive({
        config: {
            notPagination: true,
            initResquest: true,
            sort: false,
            table: {
                rowKey: 'id',
                treeProps: { children: 'children', hasChildren: 'hasChildren' },
                defaultExpandAll: isExpandAll.value
            }
        },
        columns: [
            { label: '分类名称', prop: 'name', width: 250, minWidth: 250, showOverflowTooltip: true },
            { label: '显示顺序', prop: 'orderNum', width: 100, minWidth: 100 },
            { label: '备注', prop: 'remark', width: 300, minWidth: 300, align: 'left', showOverflowTooltip: { effect: 'light' } },
            { label: '创建人', prop: 'createBy' },
            { label: '创建时间', prop: 'createTime', width: 180, minWidth: 180, date: '{y}-{m}-{d} {h}:{i}' },
            { label: '操作', slot: 'operation', align: 'center', fixed: 'right', width: 240, minWidth: 240 }
        ],
        func: getAllList,
        params: useQtTableParams(() => queryParams.value),
        events: {
            formatData: (rows) => proxy.handleTree(rows, 'id')
        }
    });

    /** 查询知识分类列表 */
    function getList() {
        tableRef.value?.getList();
    }
    // 判断是不是一级分类
    const isValidData = (ancestors) => {
        if (ancestors && ancestors.includes(',')) {
            return true;
        }
        return false;
    };

    // 取消按钮
    function cancel() {
        open.value = false;
        openDetail.value = false;
        reset();
    }

    // 表单重置
    function reset() {
        form.value = {
            id: null,
            workspaceId: null,
            parentId: null,
            name: null,
            orderNum: 0,
            ancestors: null,
            validFlag: '0',
            delFlag: null,
            createBy: null,
            creatorId: null,
            createTime: null,
            updateBy: null,
            updaterId: null,
            updateTime: null,
            remark: null
        };
        proxy.resetForm('kgCategoryRef');
    }

    /** 搜索按钮操作 */
    function handleQuery() {
        queryParams.value.pageNum = 1;
        tableRef.value?.resetQuery();
    }

    /** 搜索按钮操作 */
    function handleQueryAdd() {
        let param = {
            pageSize: 10,
            pageNum: 1
        };
        getAllList(param).then((response) => {
            categoryOptions.value = proxy.handleTree(response.data, 'id');
        });
        // 清空已选的上级信息
        form.value.parentId = null;
    }

    /** 重置按钮操作 */
    function resetQuery() {
        handleQuery();
    }

    /** 新增按钮操作 */
    function handleAdd(row) {
        reset();
        getAllList(queryParams.value).then((response) => {
            categoryOptions.value = proxy.handleTree(response.data, 'id');
        });
        if (row != undefined) {
            form.value.parentId = row.id;
        }

        open.value = true;
        title.value = '新增知识分类';
    }

    /** 修改按钮操作 */
    function handleUpdate(row) {
        reset();
        getAllList(queryParams.value).then((response) => {
            categoryOptions.value = proxy.handleTree(response.data, 'id');
        });
        const _id = row.id || ids.value;
        getCategory(_id).then((response) => {
            form.value = response.data;
            result.value = form.value.ancestors.includes(',') ? true : false;
            open.value = true;
            title.value = '修改知识分类';
        });
    }

    /** 提交按钮 */
    function submitForm() {
        proxy.$refs['kgCategoryRef'].validate((valid) => {
            if (valid) {
                if (form.value.parentId == null) {
                    form.value.parentId = 0;
                }
                if (form.value.id != null) {
                    updateCategory(form.value)
                        .then((response) => {
                            proxy.$modal.msgSuccess('修改成功');
                            open.value = false;
                            getList();
                        })
                        .catch((error) => {});
                } else {
                    console.log(form.value);
                    addCategory(form.value)
                        .then((response) => {
                            proxy.$modal.msgSuccess('新增成功');
                            open.value = false;
                            getList();
                        })
                        .catch((error) => {});
                }
            }
        });
    }

    /** 删除按钮操作 */
    function handleDelete(row) {
        const _ids = row.id || ids.value;
        const name = row.name;

        // 获取该分类下的文档列表
        listDocument({ ids: _ids }).then((res) => {
            console.log(res.data.total);

            // 判断该分类下是否存在文件
            if (res.data.total !== 0) {
                proxy.$modal.msgWarning('该分类下存有文件，不可删除');
                return;
            } else {
                // 获取该分类下的子分类
                getAllList({ parentId: row.id }).then((res) => {
                    if (res.data.length !== 0) {
                        proxy.$modal.msgWarning('该分类下存有子分类，不可删除');
                        return;
                    } else {
                        // 提示确认删除
                        proxy.$modal
                            .confirm('是否确认删除知识分类名称为"' + name + '"的数据项？')
                            .then(function () {
                                return delCategory(_ids);
                            })
                            .then(() => {
                                getList();
                                proxy.$modal.msgSuccess('删除成功');
                            })
                            .catch(() => {});
                    }
                });
            }
        });
    }

    /** 展开/折叠操作 */
    function toggleExpandAll() {
        isExpandAll.value = !isExpandAll.value;
        tableStore.config.table.defaultExpandAll = isExpandAll.value;
        tableRef.value?.reload();
    }
</script>

<style scoped lang="scss">
    /* 表格单元格悬浮提示样式 - 多行显示 */
    :deep(.el-table .cell.el-tooltip) {
        display: -webkit-box !important;
        overflow: hidden;
        text-overflow: ellipsis;
        word-break: break-all;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical !important;
        white-space: normal;
    }

    :deep(.el-popper.is-light) {
        box-shadow: 0px 2px 8px 1px rgba(0, 0, 0, 0.15);
        max-width: 600px;
        font-size: var(--qt-font-size-base);
        padding: var(--qt-space-4);
        line-height: 22px;
    }
</style>

<style scoped>
.input-number-size {
  width: 100%;
}
</style>
