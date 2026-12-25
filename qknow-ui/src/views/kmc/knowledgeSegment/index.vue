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
  @file src/views/kmc/knowledgeSegment/index.vue
  @description Implements the kmc knowledgeSegment index view and its page interactions.
  @author chuhongen
  @created 2026-05-07
-->

<template>
    <div class="app-container complex-detail-page">
        <qt-detail-info
            v-loading="documentLoading"
            :data="document"
            :header="{
                idKey: 'id',
                nameKey: 'name',
                statusKey: 'syncStatus',
                statusOptions: document_sync_status,
                routerBack: false
            }"
            :items="documentItems"
            :default-span="8"
            mode="free"
            @back="back"
        />
        <div class="pagecont-bottom">
            <el-tabs v-model="activeTab">
                <el-tab-pane label="文件分段" name="segments">
                    <qt-wrap
                        :key="model"
                        :columns="columns"
                        :table-ref="tableRef"
                        :config="{ fullContent: false, searchShadow: false }"
                    >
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
                                v-hasPermi="['kmc:knowledgeSegment:knowledgesegment:add']"
                                type="primary"
                                plain
                                @click="handleAdd()"
                            >
                                <i class="iconfont-mini icon-xinzeng mr5"></i>
                                新增
                            </el-button>
                            <el-button
                                v-if="model !== 'hierarchical_model'"
                                v-hasPermi="['kmc:knowledgeSegment:knowledgesegment:remove']"
                                type="danger"
                                plain
                                icon="Delete"
                                :disabled="!selectedRows.length || deleting"
                                :loading="deleting"
                                @click="handleBatchDelete"
                            >
                                批量删除
                            </el-button>
                            <el-button
                                v-if="model !== 'hierarchical_model'"
                                v-hasPermi="['kmc:knowledgeSegment:knowledgesegment:export']"
                                type="warning"
                                plain
                                :disabled="!selectedRows.length"
                                @click="handleSegmentExport"
                            >
                                <i class="iconfont-mini icon-daochu mr5"></i>
                                导出
                            </el-button>
                        </template>
                        <!-- 普通表等文件和列就绪后再挂载，确保默认排序能匹配创建时间列。 -->
                        <qt-table
                            v-if="model === 'hierarchical_model' || document.id"
                            ref="tableRef"
                            :columns="columns"
                            :data="segmentList"
                            :total="total"
                            :loading="loading"
                            :refresh="getList"
                            v-model:page="queryParams.pageNum"
                            v-model:limit="queryParams.pageSize"
                            stripe
                            row-key="id"
                            :tree-props="{ children: 'children' }"
                            :default-sort="
                                model === 'hierarchical_model'
                                    ? {}
                                    : { prop: 'createTime', order: 'descending' }
                            "
                            @selection-change="handleSelectionChange"
                            @sort-change="handleSortChange"
                            @pagination="getList"
                        >
                            <template #content="{ row }">
                                <qt-table-name
                                  v-if="model !== 'hierarchical_model' && checkPermi(['kmc:knowledgeSegment:knowledgesegment:query'])"
                                  :name="row.content || '-'"
                                  @click="handleDetail(row)"
                                />
                                <span v-else>{{ row.content || '-' }}</span>
                            </template>
                            <template #operation="{ row }">
                                <qt-row-actions :actions="rowActions(row)" />
                            </template>
                        </qt-table>
                    </qt-wrap>
                </el-tab-pane>
            </el-tabs>
        </div>
        <el-dialog
            v-model="open"
            :title="title"
            width="800px"
            class="qt-form-dialog"
            draggable
            :close-on-click-modal="!submitting"
            :close-on-press-escape="!submitting"
            :show-close="!submitting"
            @close="closeForm"
        >
            <el-form
                ref="knowledgeSegmentRef"
                v-loading="formLoading"
                :model="form"
                :rules="rules"
                :disabled="submitting"
                label-width="90px"
                @submit.prevent
            >
                <el-form-item
                    v-if="model === 'hierarchical_model'"
                    label="上级分段"
                    prop="parentId"
                >
                    <el-select v-model="form.parentId" clearable placeholder="请选择上级分段">
                        <el-option
                            v-for="item in parentOptions"
                            :key="item.qmSegmentId"
                            :label="item.content"
                            :value="item.qmSegmentId"
                        />
                    </el-select>
                </el-form-item>
                <el-form-item :label="model === 'qa_model' ? '问题' : '分段内容'" prop="content">
                    <el-input
                        v-model="form.content"
                        type="textarea"
                        :autosize="{ minRows: 6 }"
                        maxlength="3000"
                        show-word-limit
                        :placeholder="model === 'qa_model' ? '请输入问题' : '请输入分段内容'"
                    />
                </el-form-item>
                <el-form-item v-if="model === 'qa_model'" label="答案" prop="answer">
                    <el-input
                        v-model="form.answer"
                        type="textarea"
                        :rows="4"
                        placeholder="请输入答案"
                    />
                </el-form-item>
            </el-form>
            <template #footer>
                <div class="dialog-footer">
                    <el-button auto-insert-space :disabled="submitting" @click="open = false">取消</el-button>
                    <el-button
                        type="primary"
                        auto-insert-space
                        :disabled="formLoading"
                        :loading="submitting"
                        @click="submitForm"
                    >
                        确定
                    </el-button>
                </div>
            </template>
        </el-dialog>
        <qt-record-detail
            :key="document.id"
            ref="segmentDetailRef"
            :fields="segmentDetailFields"
            title="文件分段详情"
            phone-label="手机号"
            permission="kmc:knowledgeSegment:knowledgesegment:query"
        />
        <segment-export-dialog
            ref="segmentExportDialogRef"
            idType="segment"
            :documentIdList="ids"
        />
    </div>
</template>

<script setup name="KnowledgeSegment">
    import { sortTableRows } from '@/utils/tableSort';
    import { computed, getCurrentInstance, nextTick, reactive, ref, watch } from 'vue';
    import { useRoute } from 'vue-router';
    import QtRecordDetail from '@/components/QtRecordDetail/index.vue';
    import QtRowActions from '@/components/QtRowActions/index.vue';
    import { useRecordDelete } from '@/composables/useRecordDelete';
    import { checkPermi } from '@/utils/permission';
    import {
        listKnowledgeSegment,
        listKnowledgeSegmentTree,
        getAllLevelNodes,
        getKnowledgeSegment,
        delKnowledgeSegment,
        addKnowledgeSegment,
        updateKnowledgeSegment
    } from '@/api/kmc/knowledgeSegment/knowledgeSegment';
    import { selectList } from '@/api/kmc/kmcDocument/kmcDocument';
    import SegmentExportDialog from '@/views/kmc/knowledgeSegment/selection/segmentExportDialog.vue';

    const route = useRoute();
    const { proxy } = getCurrentInstance();
    const { document_sync_status, kmc_file_type } = proxy.useDict(
        'document_sync_status',
        'kmc_file_type'
    );
    const activeTab = ref('segments');
    const tableRef = ref(null);
    const segmentDetailRef = ref(null);
    const segmentDetailFields = [
        { key: 'content', label: '分段内容', multiline: true, height: '300px' },
        { key: 'remark', label: '备注', multiline: true }
    ];
    const segmentExportDialogRef = ref(null);
    const document = ref({});
    const documentLoading = ref(false);
    const segmentList = ref([]);
    const selectedRows = ref([]);
    const parentOptions = ref([]);
    const total = ref(0);
    const loading = ref(false);
    const open = ref(false);
    const formLoading = ref(false);
    const submitting = ref(false);
    const title = ref('');
    const form = ref({});
    const model = computed(() => document.value.docForm || route.query.mode || 'text_model');
    const ids = computed(() => selectedRows.value.map((row) => row.id));
    const queryParams = reactive({
        pageNum: 1,
        pageSize: 10,
        content: null,
        answer: null,
        orderByColumn: 'createTime',
        isAsc: 'descending'
    });
    let contextVersion = 0;
    let listVersion = 0;
    let formVersion = 0;
    const rules = {
        content: [{ required: true, message: '分段内容或问题不能为空', trigger: 'blur' }],
        answer: [{ required: true, message: '答案不能为空', trigger: 'blur' }]
    };
    const documentItems = computed(() => [
        { label: '知识分类', key: 'categoryName' },
        { label: '文件类型', key: 'fileType', dictOptions: kmc_file_type.value },
        { label: '解析结果数量', key: 'parseResultCount' },
        { label: '文件描述', key: 'description', span: 24, className: 'mt2 mb2' },
        { label: '创建人', key: 'createBy', span: 8 },
        { label: '创建时间', key: 'createTime', type: 'time', span: 8 },
        { label: '更新时间', key: 'updateTime', type: 'time', span: 8 }
    ]);
    const searchItems = computed(() => [
        {
            label: model.value === 'qa_model' ? '问题' : '分段内容',
            prop: 'content',
            component: {
                is: 'input',
                placeholder: '请输入' + (model.value === 'qa_model' ? '问题' : '分段内容'),
                class: 'el-form-input-width'
            }
        },
        ...(model.value === 'qa_model'
            ? [
                  {
                      label: '答案',
                      prop: 'answer',
                      component: {
                          is: 'input',
                          placeholder: '请输入答案',
                          class: 'el-form-input-width'
                      }
                  }
              ]
            : [])
    ]);
    const columns = ref([]);
    /**
     * 获取当前知识库的文件及其解析结果总数。
     * @param {string|number} knowledgeBaseId 知识库 ID
     * @param {string|number} documentId 文件 ID
     * @returns {Promise<object|undefined>} 文件信息
     */
    async function fetchDocument(knowledgeBaseId, documentId) {
        const response = await selectList({ id: documentId, knowledgeBaseId });
        return response.data.find(
            (item) =>
                String(item.id) === String(documentId) &&
                String(item.knowledgeBaseId) === String(knowledgeBaseId)
        );
    }

    /** 分段增删后刷新文件总数，避免将搜索结果条数用于页头。 */
    async function refreshDocumentCount() {
        const current = contextVersion;
        const { id, knowledgeBaseId } = document.value;
        if (!id) return;
        const latest = await fetchDocument(knowledgeBaseId, id);
        if (latest && current === contextVersion) {
            document.value.parseResultCount = latest.parseResultCount;
        }
    }

    function setColumns() {
        const tree = model.value === 'hierarchical_model';
        columns.value = [
            ...(!tree ? [{ type: 'selection', width: 55, minWidth: 55, align: 'center' }] : []),
            {
                label: '编号',
                prop: 'id',
                width: 60,
                minWidth: 60,
                align: 'center',
                sortable: 'custom'
            },
            {
                label: model.value === 'qa_model' ? '问题' : '分段内容',
                prop: 'content',
                slot: 'content',
                minWidth: 300,
                align: 'left',
                showOverflowTooltip: tree || !checkPermi(['kmc:knowledgeSegment:knowledgesegment:query'])
                    ? { effect: 'light' }
                    : false
            },
            ...(model.value === 'qa_model'
                ? [
                      {
                          label: '答案',
                          prop: 'answer',
                          minWidth: 300,
                          align: 'left',
                          showOverflowTooltip: { effect: 'light' }
                      }
                  ]
                : []),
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
                date: '{y}-{m}-{d} {h}:{i}',
                sortable: 'custom'
            },
            {
                label: '操作',
                slot: 'operation',
                width: 240,
                minWidth: 240,
                fixed: 'right',
                align: 'center'
            }
        ];
    }
    function flatten(rows) {
        return rows.flatMap((row) => [row, ...flatten(row.children || [])]);
    }
    async function requestSegments(params) {
        const tree = model.value === 'hierarchical_model';
        const response = await (tree
            ? listKnowledgeSegmentTree(params)
            : listKnowledgeSegment(params));
        if (!tree) return response;
        return {
            data: {
                rows: sortTableRows(
                    proxy.handleTree(response.data.rows.map((row) => ({ ...row })), 'qmSegmentId'),
                    params
                ),
                total: response.data.total
            }
        };
    }
    async function getList() {
        const current = ++listVersion;
        if (!route.query.id || !document.value.id) return;
        loading.value = true;
        selectedRows.value = [];
        const params = {
            ...queryParams,
            documentId: route.query.id,
            parent: model.value === 'hierarchical_model'
        };
        try {
            let response = await requestSegments(params);
            if (current !== listVersion) return;
            const lastPage = Math.max(1, Math.ceil(response.data.total / queryParams.pageSize));
            if (queryParams.pageNum > lastPage) {
                queryParams.pageNum = lastPage;
                response = await requestSegments({ ...params, pageNum: lastPage });
                if (current !== listVersion) return;
            }
            segmentList.value = response.data.rows;
            total.value = response.data.total;
        } catch {
            if (current === listVersion) {
                segmentList.value = [];
                total.value = 0;
            }
        } finally {
            if (current === listVersion) loading.value = false;
        }
    }
    async function loadParents() {
        const documentId = route.query.id;
        const current = contextVersion;
        if (model.value !== 'hierarchical_model' || !documentId) return;
        const response = await getAllLevelNodes({ documentId });
        if (current === contextVersion && String(documentId) === String(route.query.id))
            parentOptions.value = response.data;
    }
    const { deleting, removeRows } = useRecordDelete({
        proxy,
        permission: 'kmc:knowledgeSegment:knowledgesegment:remove',
        noun: '文件分段',
        loadRecords: async () => {
            const response = await requestSegments({
                ...queryParams,
                documentId: route.query.id,
                parent: model.value === 'hierarchical_model'
            });
            return flatten(response.data.rows);
        },
        canDelete: (row) =>
            document.value.id != null &&
            String(document.value.knowledgeBaseId) === String(route.params.kbId) &&
            String(document.value.id) === String(row.documentId) &&
            String(row.documentId) === String(route.query.id),
        // 接口只接收一个 Long，逐条提交已确认的 ID，并按实际成功数反馈。
        remove: async (ids) => {
            let count = 0;
            for (const id of ids) {
                try {
                    const response = await delKnowledgeSegment(id);
                    if (Number(response.data) > 0) count++;
                } catch {
                    break;
                }
            }
            return { data: count };
        },
        getDeletedCount: (response) => response.data,
        refresh: async () => {
            selectedRows.value = [];
            await Promise.all([getList(), loadParents(), refreshDocumentCount()]);
        }
    });
    function rowActions(row) {
        return [
            {
                key: 'detail',
                label: '详情',
                icon: 'View',
                permission: 'kmc:knowledgeSegment:knowledgesegment:query',
                run: () => handleDetail(row)
            },
            {
                key: 'edit',
                label: '修改',
                icon: 'Edit',
                permission: 'kmc:knowledgeSegment:knowledgesegment:edit',
                run: () => handleUpdate(row)
            },
            ...(model.value === 'hierarchical_model' &&
            !row.parentId &&
            checkPermi(['kmc:knowledgeSegment:knowledgesegment:query'])
                ? [
                      {
                          key: 'addChild',
                          label: '新增子级',
                          icon: 'Plus',
                          permission: ['kmc:knowledgeSegment:knowledgesegment:add'],
                          run: () => handleAdd(row)
                      }
                  ]
                : []),
            {
                key: 'remove',
                label: '删除',
                icon: 'Delete',
                permission: 'kmc:knowledgeSegment:knowledgesegment:remove',
                disabled: deleting.value,
                run: () => handleDelete(row)
            }
        ];
    }
    function handleQuery() {
        queryParams.pageNum = 1;
        return getList();
    }
    function resetQuery() {
        queryParams.content = null;
        queryParams.answer = null;
        return handleQuery();
    }
    function handleSortChange({ prop, order }) {
        const tree = model.value === 'hierarchical_model';
        queryParams.orderByColumn = order ? prop : tree ? undefined : 'createTime';
        queryParams.isAsc = order || (tree ? undefined : 'descending');
        handleQuery();
    }
    function handleSelectionChange(rows) {
        selectedRows.value = [...rows];
    }
    function closeForm() {
        formVersion++;
        formLoading.value = false;
    }
    function handleAdd(row) {
        if (row && !checkPermi(['kmc:knowledgeSegment:knowledgesegment:query'])) return;
        if (
            submitting.value ||
            !document.value.id ||
            !checkPermi(['kmc:knowledgeSegment:knowledgesegment:add'])
        )
            return;
        formVersion++;
        formLoading.value = false;
        form.value = {
            documentId: document.value.id,
            content: '',
            answer: '',
            parentId: row?.qmSegmentId ?? null
        };
        title.value = '新增文件分段';
        open.value = true;
        nextTick(() => proxy.$refs.knowledgeSegmentRef?.clearValidate());
    }
    async function handleUpdate(row) {
        if (submitting.value || !checkPermi(['kmc:knowledgeSegment:knowledgesegment:edit'])) return;
        const current = ++formVersion;
        form.value = {};
        title.value = '修改文件分段';
        open.value = true;
        formLoading.value = true;
        try {
            const response = await getKnowledgeSegment(row.id);
            if (current !== formVersion || !open.value) return;
            if (String(response.data?.documentId) !== String(route.query.id)) {
                open.value = false;
                return;
            }
            form.value = { ...response.data };
            nextTick(() => proxy.$refs.knowledgeSegmentRef?.clearValidate());
        } catch {
            if (current === formVersion) open.value = false;
        } finally {
            if (current === formVersion) formLoading.value = false;
        }
    }
    /** 仅展示当前知识文件下的分段。 */
    async function fetchSegmentDetail(id) {
        const current = contextVersion;
        const response = await getKnowledgeSegment(id);
        if (current !== contextVersion) throw new Error('知识文件已切换');
        if (String(response.data?.documentId) !== String(document.value.id)) {
            proxy.$modal.msgWarning('分段不属于当前文件或已不存在');
            throw new Error('分段所属文件不匹配');
        }
        return response;
    }
    function handleDetail(row) {
        segmentDetailRef.value?.show(row, fetchSegmentDetail);
    }
    async function submitForm() {
        const permission = form.value.id != null ? 'edit' : 'add';
        if (
            submitting.value ||
            formLoading.value ||
            !checkPermi(['kmc:knowledgeSegment:knowledgesegment:' + permission])
        )
            return;
        submitting.value = true;
        const current = formVersion;
        try {
            const valid = await proxy.$refs.knowledgeSegmentRef.validate().catch(() => false);
            if (!valid || current !== formVersion || !open.value) return;
            const payload = { ...form.value, documentId: document.value.id };
            const update = payload.id != null;
            await (update ? updateKnowledgeSegment(payload) : addKnowledgeSegment(payload));
            if (current !== formVersion) return;
            proxy.$modal.msgSuccess(update ? '修改成功' : '新增成功');
            open.value = false;
            await Promise.all([getList(), loadParents(), refreshDocumentCount()]);
        } catch {
            // 请求失败时保留输入。
        } finally {
            submitting.value = false;
        }
    }
    function handleDelete(row) {
        return removeRows([row]);
    }
    function handleBatchDelete() {
        return removeRows(selectedRows.value);
    }
    function handleSegmentExport() {
        if (selectedRows.value.length) segmentExportDialogRef.value?.open();
    }
    function back() {
        proxy.$tab.closeOpenPage({ path: '/kmc/' + route.params.kbId + '/kmcDocument' });
    }
    watch(
        () => [route.params.kbId, route.query.id, route.query.mode],
        async ([kbId, documentId]) => {
            const current = ++contextVersion;
            listVersion++;
            closeForm();
            open.value = false;
            document.value = {};
            segmentList.value = [];
            selectedRows.value = [];
            parentOptions.value = [];
            total.value = 0;
            queryParams.content = null;
            queryParams.answer = null;
            queryParams.pageNum = 1;
            if (!kbId || !documentId) return;
            documentLoading.value = true;
            try {
                const matched = await fetchDocument(kbId, documentId);
                if (current !== contextVersion) return;
                if (!matched) {
                    proxy.$modal.msgWarning('文件不存在或不属于当前知识库');
                    return;
                }
                document.value = { ...matched };
                const tree = model.value === 'hierarchical_model';
                queryParams.orderByColumn = tree ? undefined : 'createTime';
                queryParams.isAsc = tree ? undefined : 'descending';
                setColumns();
                await nextTick();
                await Promise.all([getList(), loadParents()]);
            } catch {
                // 请求层统一提示异常。
            } finally {
                if (current === contextVersion) documentLoading.value = false;
            }
        },
        { immediate: true }
    );
</script>
