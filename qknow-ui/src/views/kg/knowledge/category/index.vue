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
        <qt-wrap :columns="tableStore.columns" :table-ref="tableRef">
            <template #search>
                <qt-search-bar
                    :items="searchStore.items"
                    :params="queryParams"
                    :config="{ form: { class: 'btn-style' } }"
                    @query="handleQuery"
                    @reset="resetQuery"
                    :visible-count="4"
                />
            </template>
            <template #actions-data>
                <el-button
                    v-hasPermi="['kg:knowledge:category:add']"
                    type="primary"
                    plain
                    @click="handleAdd()"
                    @mousedown="(e) => e.preventDefault()"
                >
                    <i class="iconfont-mini icon-xinzeng mr5"></i>
                    新增
                </el-button>
                <el-button type="primary" plain @click="toggleExpandAll" class="toggle-expand-all">
                    <qt-svg-icon v-if="isExpandAll" icon-class="toggle" />
                    <qt-svg-icon v-else icon-class="expand" />
                    <span>{{ isExpandAll ? '折叠' : '展开' }}</span>
                </el-button>
            </template>
            <qt-table v-bind="tableStore" ref="tableRef">
                <template #name="{ row }">
                    <el-link
                        v-if="checkPermi(['kg:knowledge:category:query'])"
                        type="primary"
                        :underline="false"
                        @click="handleDetail(row)"
                    >
                        {{ row.name }}
                    </el-link>
                    <span v-else>{{ row.name }}</span>
                </template>
                <template #operation="{ row }">
                    <QtRowActions :actions="rowActions(row)" />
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
            :close-on-click-modal="!saving"
            :close-on-press-escape="!saving"
            :show-close="!saving"
        >
            <template #header>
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
                v-loading="formLoading"
                :disabled="saving || formLoading"
            >
                <el-row v-if="result" :gutter="20">
                    <el-col :span="24">
                        <el-form-item label="上级分类" prop="parentId">
                            <el-tree-select
                                v-model="form.parentId"
                                :data="categoryOptions"
                                :props="{ value: 'id', label: 'name', children: 'children' }"
                                value-key="id"
                                placeholder="请选择上级分类"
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
                                :rows="4"
                            />
                        </el-form-item>
                    </el-col>
                </el-row>
            </el-form>
            <template #footer>
                <div class="dialog-footer">
                    <el-button @click="cancel" :disabled="saving">取 消</el-button>
                    <el-button
                        type="primary"
                        @click="submitForm"
                        :loading="saving"
                        :disabled="formLoading"
                    >
                        确 定
                    </el-button>
                </div>
            </template>
        </el-dialog>
    </div>
    <QtRecordDetail
        ref="recordDetailRef"
        title="知识分类详情"
        :fields="detailFields"
        permission="kg:knowledge:category:query"
    />
</template>

<script setup name="Category">
    import { useRecordDelete } from '@/composables/useRecordDelete';
    import QtRecordDetail from '@/components/QtRecordDetail/index.vue';
    import QtRowActions from '@/components/QtRowActions/index.vue';
    import { checkPermi } from '@/utils/permission';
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
    const searchStore = computed(() => ({
        items: [
            { label: '分类名称', prop: 'name', component: { is: 'input' } },
            {
                label: '上级分类',
                prop: 'parentId',
                component: {
                    is: 'tree-select',
                    data: categoryOptions.value,
                    props: { value: 'id', label: 'name', children: 'children' },
                    checkStrictly: true
                }
            }
        ]
    }));

    const open = ref(false);
    const openDetail = ref(false);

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
            {
                label: '分类名称',
                prop: 'name',
                slot: 'name',
                minWidth: 300,
                align: 'left',
                showOverflowTooltip: true
            },
            { label: '显示顺序', prop: 'orderNum', width: 100, minWidth: 100 },
            {
                label: '备注',
                prop: 'remark',
                minWidth: 300,
                align: 'left',
                showOverflowTooltip: { effect: 'light' }
            },
            { label: '创建人', prop: 'createBy', width: 80, minWidth: 80, align: 'center' },
            {
                label: '创建时间',
                prop: 'createTime',
                minWidth: 150,
                align: 'center',
                date: '{y}-{m}-{d} {h}:{i}'
            },
            {
                label: '操作',
                slot: 'operation',
                align: 'center',
                fixed: 'right',
                width: 240,
                minWidth: 240
            }
        ],
        func: getAllList,
        params: useQtTableParams(() => queryParams.value),
        events: {
            formatData: (rows) => proxy.handleTree(rows, 'id')
        }
    });

    /** 查询知识分类列表 */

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
        if (!checkPermi(['kg:knowledge:category:add'])) return;
        formVersion++;
        formLoading.value = false;
        reset();
        result.value = true;
        if (row?.id != null) form.value.parentId = row.id;
        open.value = true;
        title.value = '新增知识分类';
    }

    /** 修改按钮操作 */
    async function handleUpdate(row) {
        if (!checkPermi(['kg:knowledge:category:edit'])) return;
        reset();
        const version = ++formVersion;
        open.value = true;
        title.value = '修改知识分类';
        formLoading.value = true;
        try {
            const response = await getCategory(row.id);
            if (version !== formVersion) return;
            form.value = { ...response.data };
            result.value = String(form.value.ancestors || '').includes(',');
        } catch {
            if (version === formVersion) open.value = false;
        } finally {
            if (version === formVersion) formLoading.value = false;
        }
    }

    /** 提交按钮 */
    async function submitForm() {
        if (saving.value || formLoading.value || !open.value) return;
        if (!checkPermi(['kg:knowledge:category:' + (form.value.id != null ? 'edit' : 'add')]))
            return;
        saving.value = true;
        try {
            if (!(await proxy.$refs['kgCategoryRef'].validate().catch(() => false))) return;

            const payload = { ...form.value, parentId: form.value.parentId ?? 0 };
            const editing = payload.id != null;
            await (editing ? updateCategory(payload) : addCategory(payload));
            proxy.$modal.msgSuccess(editing ? '修改成功' : '新增成功');
            open.value = false;
            tableRef.value?.getList();
        } catch {
            /* 接口异常由统一拦截器提示，保留表单输入。 */
        } finally {
            saving.value = false;
        }
    }

    /** 删除按钮操作 */
    function handleDelete(row) {
        return removeRows([row]);
    }

    /** 展开/折叠操作 */
    function toggleExpandAll() {
        isExpandAll.value = !isExpandAll.value;
        tableStore.config.table.defaultExpandAll = isExpandAll.value;
        tableRef.value?.reload();
    }

    const recordDetailRef = ref(null);

    const detailFields = [
        { key: 'id', label: '编号' },
        { key: 'name', label: '分类名称' },
        { key: 'parentId', label: '上级分类', format: (value) => categoryName(value) },
        { key: 'orderNum', label: '显示顺序' },
        { key: 'remark', label: '备注', multiline: true }
    ];
    function categoryName(id) {
        if (id == null || Number(id) === 0) return '顶级分类';
        function find(nodes) {
            for (const node of nodes) {
                if (String(node.id) === String(id)) return node.name;
                const name = find(node.children || []);
                if (name) return name;
            }
        }
        return find(categoryOptions.value) || id;
    }
    function handleDetail(row) {
        recordDetailRef.value?.show(row, getCategory);
    }
    function rowActions(row) {
        return [
            {
                key: 'detail',
                label: '详情',
                icon: 'View',
                permission: 'kg:knowledge:category:query',
                run: () => handleDetail(row)
            },
            {
                key: 'edit',
                label: '修改',
                icon: 'Edit',
                permission: 'kg:knowledge:category:edit',
                run: () => handleUpdate(row)
            },
            {
                key: 'addChild',
                label: '新增下级',
                icon: 'Plus',
                permission: 'kg:knowledge:category:add',
                run: () => handleAdd(row)
            },
            {
                key: 'remove',
                label: '删除',
                icon: 'Delete',
                permission: 'kg:knowledge:category:remove',
                disabled: deleting.value || !!row.children?.length,
                reason: row.children?.length ? '该分类下有子分类，不可删除' : '',
                run: () => handleDelete(row)
            }
        ];
    }
    onMounted(() =>
        getAllList({}).then((res) => {
            categoryOptions.value = proxy.handleTree(res.data, 'id');
        })
    );

    const saving = ref(false);
    const formLoading = ref(false);
    let formVersion = 0;
    watch(
        open,
        (value) => {
            if (!value) formVersion++;
        },
        { flush: 'sync' }
    );

    const { deleting, removeRows } = useRecordDelete({
        proxy,
        permission: 'kg:knowledge:category:remove',
        noun: '知识分类',
        remove: (ids) => delCategory(ids),

        canDelete: async (row) => {
            const [documents, children] = await Promise.all([
                listDocument({ categoryId: row.id, pageNum: 1, pageSize: 1 }),
                getAllList({ parentId: row.id })
            ]);
            return Number(documents.data.total) === 0 && children.data.length === 0;
        },

        refresh: () => handleQuery()
    });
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
