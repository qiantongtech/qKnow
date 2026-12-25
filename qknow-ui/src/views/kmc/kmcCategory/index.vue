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
  @file src/views/kmc/kmcCategory/index.vue
  @description Implements the kmc kmcCategory index view and its page interactions.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
    <div ref="app-container" class="app-container">
        <qt-guide-tip tip-id="kmc/kmcCategory.list" />
        <qt-wrap :columns="tableStore.columns" :table-ref="tableRef">
            <template #search>
                <qt-search-bar
                    :items="searchItems"
                    :params="queryParams"
                    :visible-count="4"
                    @query="handleQuery"
                    @reset="resetQuery"
                />
            </template>
            <template #actions-data>
                <el-button
                    v-hasPermi="['kmc:kmcCategory:kmcCategory:add']"
                    type="primary"
                    plain
                    @click="handleAdd()"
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
            <qt-table
                v-bind="tableStore"
                ref="tableRef"
                @sort-change="handleSortChange"
                :data="sortedRows"
                :loading="loading"
                :refresh="refreshCategory"
                stripe
                row-key="id"
                :default-expand-all="isExpandAll"
                :tree-props="{ children: 'children' }"
            >
                <template #name="{ row }">
                    <span>{{ row.name || '-' }}</span>
                </template>
                <template #operation="{ row }">
                    <qt-row-actions :actions="rowActions(row)" />
                </template>
            </qt-table>
        </qt-wrap>
        <el-dialog
            v-model="open"
            :title="title"
            width="800px"
            draggable
            :close-on-click-modal="!submitting"
            :close-on-press-escape="!submitting"
            :show-close="!submitting"
            @close="closeForm"
        >
            <el-form
                ref="kmcCategoryRef"
                v-loading="formLoading"
                :model="form"
                :rules="rules"
                :disabled="submitting"
                label-width="110px"
                @submit.prevent
            >
                <el-form-item label="知识库" prop="knowledgeBaseId">
                    <el-select v-model="form.knowledgeBaseId" disabled>
                        <el-option
                            v-for="item in knowledgeBaseList"
                            :key="item.id"
                            :label="item.name"
                            :value="item.id"
                        />
                    </el-select>
                </el-form-item>
                <el-form-item v-if="allowParent" label="上级分类" prop="parentId">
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
                <el-form-item label="知识分类名称" prop="name">
                    <el-input v-model="form.name" maxlength="256" placeholder="请输入知识分类名称" />
                </el-form-item>
                <el-form-item label="显示顺序" prop="orderNum">
                    <el-input-number
                        v-model="form.orderNum"
                        :min="0"
                        controls-position="right"
                        class="category-order-input"
                    />
                </el-form-item>
                <el-form-item label="备注" prop="remark">
                    <el-input
                        v-model="form.remark"
                        type="textarea"
                        :rows="4"
                        :maxlength="256"
                        show-word-limit
                        placeholder="请输入备注"
                    />
                </el-form-item>
            </el-form>
            <template #footer>
                <div class="dialog-footer">
                    <el-button :disabled="submitting" @click="open = false">取消</el-button>
                    <el-button
                        type="primary"
                        :loading="submitting"
                        :disabled="formLoading"
                        @click="submitForm"
                    >
                        确定
                    </el-button>
                </div>
            </template>
        </el-dialog>
        <qt-record-detail
            :key="route.params.kbId"
            ref="detailRef"
            title="知识分类详情"
            permission="kmc:kmcCategory:kmcCategory:query"
            :fields="detailFields"
        />
    </div>
</template>

<script setup name="KmcCategory">
    import { sortTableRows } from '@/utils/tableSort';
    import { computed, getCurrentInstance, nextTick, reactive, ref, watch } from 'vue';
    import { useRoute } from 'vue-router';
    import QtRowActions from '@/components/QtRowActions/index.vue';
    import QtRecordDetail from '@/components/QtRecordDetail/index.vue';
    import { useRecordDelete } from '@/composables/useRecordDelete';
    import { checkPermi } from '@/utils/permission';
    import {
        getAllList,
        getKmcCategory,
        addKmcCategory,
        updateKmcCategory,
        delKmcCategory
    } from '@/api/kmc/kmcCategory/kmcCategory';
    import { listDocument, getFileTypes } from '@/api/kmc/kmcDocument/kmcDocument';
    import { getKmcKnowledgeBaseList } from '@/api/kmc/knowledgeBase/knowledgeBase';

    const { proxy } = getCurrentInstance();
    const route = useRoute();
    const tableRef = ref(null);
    const detailRef = ref(null);
    const rows = ref([]);
    const tableSort = ref({});
    const sortedRows = computed(() => sortTableRows(rows.value, tableSort.value));
    function handleSortChange({ prop, order }) {
      tableSort.value = { orderByColumn: prop, isAsc: order };
    }
    const allCategories = ref([]);
    const fileCategoryIds = ref(new Set());
    const knowledgeBaseList = ref([]);
    const loading = ref(false);
    const open = ref(false);
    const formLoading = ref(false);
    const submitting = ref(false);
    const title = ref('');
    const allowParent = ref(true);
    const form = ref({});
    const isExpandAll = ref(true);
    let listVersion = 0;
    let optionsVersion = 0;
    let formVersion = 0;
    const queryParams = reactive({ name: null, parentId: null });
    const rules = {
        knowledgeBaseId: [{ required: true, message: '知识库不能为空', trigger: 'change' }],
        name: [{ required: true, message: '知识分类名称不能为空', trigger: 'blur' }]
    };
    const searchItems = computed(() => [
        {
            label: '知识分类名称',
            prop: 'name',
            component: { is: 'input', placeholder: '请输入知识分类名称', class: 'el-form-input-width' }
        },
        {
            label: '上级分类',
            prop: 'parentId',
            component: {
                is: 'select',
                options: allCategories.value.map((item) => ({ label: item.name, value: item.id })),
                filterable: true,
                placeholder: '请选择上级分类',
                class: 'el-form-input-width'
            }
        }
    ]);
    const categoryOptions = computed(() => {
        const excluded = new Set();
        if (form.value.id != null) {
            excluded.add(String(form.value.id));
            let changed = true;
            while (changed) {
                changed = false;
                for (const item of allCategories.value) {
                    if (excluded.has(String(item.parentId)) && !excluded.has(String(item.id))) {
                        excluded.add(String(item.id));
                        changed = true;
                    }
                }
            }
        }
        return proxy.handleTree(
            allCategories.value
                .filter((item) => !excluded.has(String(item.id)))
                .map((item) => ({ ...item })),
            'id'
        );
    });
    const tableStore = reactive({
        config: {
            sort: false,
            notPagination: true,
            table: {
                stripe: true,
                rowKey: 'id',
                defaultExpandAll: true,
                treeProps: { children: 'children' }
            }
        },
        columns: [
            { label: '知识分类名称', prop: 'name', width: 300, slot: 'name', minWidth: 300, align: 'left' },
            {
                label: '备注',
                prop: 'remark',
                minWidth: 300,
                align: 'left',
                showOverflowTooltip: { effect: 'light' }
            },
            { label: '显示顺序', prop: 'orderNum', sortable: 'custom', width: 100, minWidth: 100, align: 'center' },
            { label: '创建人', prop: 'createBy', width: 80, minWidth: 80, align: 'center' },
            {
                label: '创建时间',
                prop: 'createTime',
                sortable: 'custom',
                minWidth: 150,
                align: 'center',
                date: '{y}-{m}-{d} {h}:{i}'
            },
            {
                label: '操作',
                slot: 'operation',
                width: 240,
                minWidth: 240,
                fixed: 'right',
                align: 'center'
            }
        ]
    });
    const detailFields = [
        { key: 'name', label: '知识分类名称' },
        {
            key: 'knowledgeBaseId',
            label: '知识库',
            format: (id) =>
                knowledgeBaseList.value.find((item) => String(item.id) === String(id))?.name || id
        },
        {
            key: 'parentId',
            label: '上级分类',
            format: (id) =>
                id == null || String(id) === '0'
                    ? '无'
                    : allCategories.value.find((item) => String(item.id) === String(id))?.name || id
        },
        { key: 'orderNum', label: '显示顺序' },
        { key: 'remark', label: '备注', multiline: true }
    ];
    const { deleting, removeRows } = useRecordDelete({
        proxy,
        permission: 'kmc:kmcCategory:kmcCategory:remove',
        noun: '知识分类',
        remove: (ids) => delKmcCategory(ids.join(',')),
        loadRecord: async (row) => {
            const kbId = route.params.kbId;
            const response = await getAllList({ id: row.id, knowledgeBaseId: kbId });
            return response.data?.[0];
        },
        canDelete: async (row) => {
            if (String(row.knowledgeBaseId) !== String(route.params.kbId)) return false;
            const [files, children] = await Promise.all([
                listDocument({
                    knowledgeBaseId: row.knowledgeBaseId,
                    categoryId: row.id,
                    pageNum: 1,
                    pageSize: 1
                }),
                getAllList({ knowledgeBaseId: row.knowledgeBaseId, parentId: row.id })
            ]);
            return (
                String(row.knowledgeBaseId) === String(route.params.kbId) &&
                Number(files.data.total) === 0 &&
                children.data.length === 0
            );
        },
        refresh: refreshCategory
    });

    function rowActions(row) {
        const hasFiles = fileCategoryIds.value.has(String(row.id));
        const hasChildren = allCategories.value.some(
            (item) => String(item.parentId) === String(row.id)
        );
        return [
            {
                key: 'detail',
                label: '详情',
                icon: 'View',
                permission: 'kmc:kmcCategory:kmcCategory:query',
                run: () => handleDetail(row)
            },
            {
                key: 'edit',
                label: '修改',
                icon: 'Edit',
                permission: 'kmc:kmcCategory:kmcCategory:edit',
                run: () => handleUpdate(row)
            },
            {
                key: 'addChild',
                label: '新增子级',
                icon: 'Plus',
                permission: 'kmc:kmcCategory:kmcCategory:add',
                run: () => handleAdd(row)
            },
            {
                key: 'remove',
                label: '删除',
                icon: 'Delete',
                permission: 'kmc:kmcCategory:kmcCategory:remove',
                disabled: deleting.value || hasChildren || hasFiles,
                reason: hasChildren ? '存在子分类，不可删除' : hasFiles ? '存在文件，不可删除' : '',
                run: () => handleDelete(row)
            }
        ];
    }
    async function getList() {
        const current = ++listVersion;
        const kbId = route.params.kbId;
        if (!kbId) {
            rows.value = [];
            return;
        }
        loading.value = true;
        try {
            const response = await getAllList({ ...queryParams, knowledgeBaseId: kbId });
            if (current === listVersion) {
                rows.value = proxy.handleTree(
                    response.data.map((item) => ({ ...item })),
                    'id'
                );
            }
        } catch {
            if (current === listVersion) rows.value = [];
        } finally {
            if (current === listVersion) loading.value = false;
        }
    }

    async function refreshCategory() {
        await Promise.all([getList(), loadOptions(route.params.kbId)]);
    }
    async function loadOptions(kbId) {
        const current = ++optionsVersion;
        const [categories, bases, stats] = await Promise.all([
            getAllList({ knowledgeBaseId: kbId }),
            getKmcKnowledgeBaseList(),
            getFileTypes(kbId)
        ]);
        if (current !== optionsVersion || String(kbId) !== String(route.params.kbId)) return;
        allCategories.value = categories.data;
        knowledgeBaseList.value = bases.data;
        const fileCategories = new Set();
        const collect = (nodes) =>
            nodes.forEach((node) => {
                if (Number(node.count) > 0) fileCategories.add(String(node.id));
                if (node.children) collect(node.children);
            });
        collect(stats.data || []);
        fileCategoryIds.value = fileCategories;
    }

    function handleQuery() {
        getList();
    }
    function resetQuery() {
        queryParams.name = null;
        queryParams.parentId = null;
        handleQuery();
    }

    function toggleExpandAll() {
        isExpandAll.value = !isExpandAll.value;
        const visit = (rows) =>
            rows.forEach((row) => {
                tableRef.value?.elTableRef?.toggleRowExpansion(row, isExpandAll.value);
                if (row.children) visit(row.children);
            });
        visit(rows.value);
    }

    function closeForm() {
        formVersion++;
        formLoading.value = false;
    }
    function handleAdd(row) {
        allowParent.value = true;
        if (submitting.value || !checkPermi(['kmc:kmcCategory:kmcCategory:add'])) return;
        formVersion++;
        formLoading.value = false;
        form.value = {
            knowledgeBaseId:
                knowledgeBaseList.value.find(
                    (item) => String(item.id) === String(route.params.kbId)
                )?.id || route.params.kbId,
            parentId: row?.id ?? null,
            name: '',
            orderNum: 0,
            remark: ''
        };
        title.value = '新增知识分类';
        open.value = true;
        nextTick(() => proxy.$refs.kmcCategoryRef?.clearValidate());
    }
    async function handleUpdate(row) {
        if (submitting.value || !checkPermi(['kmc:kmcCategory:kmcCategory:edit'])) return;
        const current = ++formVersion;
        form.value = {};
        title.value = '修改知识分类';
        open.value = true;
        formLoading.value = true;
        try {
            const response = await getKmcCategory(row.id);
            if (current !== formVersion || !open.value) return;
            if (String(response.data?.knowledgeBaseId) !== String(route.params.kbId)) {
                open.value = false;
                return;
            }
            allowParent.value = String(response.data.ancestors || '').includes(',');
            form.value = {
                ...response.data,
                parentId: String(response.data.parentId) === '0' ? null : response.data.parentId
            };
            nextTick(() => proxy.$refs.kmcCategoryRef?.clearValidate());
        } catch {
            if (current === formVersion) open.value = false;
        } finally {
            if (current === formVersion) formLoading.value = false;
        }
    }
    function handleDetail(row) {
        if (String(row.knowledgeBaseId) !== String(route.params.kbId)) return;
        detailRef.value?.show(row, getKmcCategory);
    }
    async function submitForm() {
        const permission = form.value.id != null ? 'edit' : 'add';
        if (
            submitting.value ||
            formLoading.value ||
            !checkPermi(['kmc:kmcCategory:kmcCategory:' + permission])
        )
            return;
        submitting.value = true;
        const current = formVersion;
        try {
            const valid = await proxy.$refs.kmcCategoryRef.validate().catch(() => false);
            if (!valid || current !== formVersion || !open.value) return;
            const payload = {
                ...form.value,
                parentId: form.value.parentId ?? 0
            };
            const update = payload.id != null;
            await (update ? updateKmcCategory(payload) : addKmcCategory(payload));
            if (current !== formVersion) return;
            proxy.$modal.msgSuccess(update ? '修改成功' : '新增成功');
            open.value = false;
            await Promise.all([getList(), loadOptions(route.params.kbId)]);
        } catch {
            // 接口异常由请求层提示，保留草稿供重试。
        } finally {
            submitting.value = false;
        }
    }
    function handleDelete(row) {
        return removeRows([row]);
    }
    watch(
        () => route.params.kbId,
        async (kbId) => {
            open.value = false;
            closeForm();
            rows.value = [];
            allCategories.value = [];
            fileCategoryIds.value = new Set();
            queryParams.name = null;
            queryParams.parentId = null;
            await Promise.allSettled([getList(), kbId ? loadOptions(kbId) : Promise.resolve()]);
        },
        { immediate: true }
    );
</script>

<style scoped>
.category-order-input {
  width: 100%;
}
</style>
