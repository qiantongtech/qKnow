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
  @file src/views/ext/extSchema/index.vue
  @description Implements the ext extSchema index view and its page interactions.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
    <div ref="app-container" class="app-container">
        <qt-guide-tip tip-id="kg/schema.list" />
        <qt-wrap :columns="tableStore.columns" :table-ref="tableRef">
            <template #search>
                <qt-search-bar
                    v-bind="searchStore"
                    v-model:params="queryParams"
                    :config="{ form: { class: 'btn-style' } }"
                    @query="handleQuery"
                    @reset="resetQuery"
                    :visible-count="4"
                />
            </template>
            <template #actions-data>
                <el-button
                    v-hasPermi="['ext:extSchema:schema:add']"
                    type="primary"
                    plain
                    @click="handleAdd"
                    @mousedown="(e) => e.preventDefault()"
                >
                    <i class="iconfont-mini icon-xinzeng mr5"></i>
                    新增
                </el-button>
                <el-button
                    type="danger"
                    plain
                    @mousedown="(e) => e.preventDefault()"
                    @click="handleBatchDelete"
                    :disabled="!selectedRows.length || deleting"
                    :loading="deleting"
                    v-hasPermi="['ext:extSchema:schema:remove']"
                >
                    <i class="iconfont-mini icon-shanchu-huise mr5"></i>
                    批量删除
                </el-button>
            </template>
            <template #default>
                <qt-table ref="tableRef" v-bind="tableStore" :columns="tableSortColumns">
                    <template #columns>
                        <el-table-column type="selection" width="55" align="center" />
                        <el-table-column
                            v-if="getColumnVisibility(4)"
                            label="编号"
                            sortable="custom"
                            :sort-orders="['descending', 'ascending']"
                            prop="id"
                            width="60"
                            align="center"
                        ></el-table-column>
                        <el-table-column
                            v-if="getColumnVisibility(2)"
                            label="概念名称"
                            prop="name"
                            :show-overflow-tooltip="{ effect: 'light' }"
                            min-width="250"
                            align="left"
                        >
                            <template #default="scope">
                                <el-link
                                    v-if="checkPermi(['ext:extSchema:schema:query'])"
                                    type="primary"
                                    :underline="false"
                                    @click="handleDetail(scope.row)"
                                >
                                    {{ scope.row.name ?? '-' }}
                                </el-link>
                                <span v-else>{{ scope.row.name ?? '-' }}</span>
                            </template>
                        </el-table-column>
                        <el-table-column
                            v-if="getColumnVisibility(3)"
                            label="概念描述"
                            prop="description"
                            :show-overflow-tooltip="{ effect: 'light' }"
                            min-width="250"
                            align="left"
                        >
                            <template #default="scope">
                                {{ scope.row.description || '-' }}
                            </template>
                        </el-table-column>
                        <el-table-column
                            v-if="getColumnVisibility(1)"
                            width="80"
                            label="概念颜色"
                            align="center"
                            prop="color"
                        >
                            <template #default="scope">
                                <svg aria-hidden="true" viewBox="0 0 25 25" class="color-box">
                                    <circle
                                        cx="12.5"
                                        cy="12.5"
                                        r="12"
                                        :fill="scope.row.color || '#000000'"
                                    />
                                </svg>
                            </template>
                        </el-table-column>

                        <el-table-column
                            v-if="getColumnVisibility(6)"
                            label="创建人"
                            prop="createBy"
                            width="80"
                            align="center"
                        >
                            <template #default="scope">
                                {{ scope.row.createBy || '-' }}
                            </template>
                        </el-table-column>

                        <el-table-column
                            v-if="getColumnVisibility(8)"
                            label="创建时间"
                            prop="createTime"
                            sortable="custom"
                            :sort-orders="['descending', 'ascending']"
                            min-width="150"
                            align="center"
                        >
                            <template #default="scope">
                                <span>
                                    {{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}') }}
                                </span>
                            </template>
                        </el-table-column>
                        <el-table-column
                            v-if="getColumnVisibility(9)"
                            label="操作"
                            align="center"
                            class-name="small-padding fixed-width"
                            fixed="right"
                            width="240"
                        >
                            <template #default="scope">
                                <QtRowActions :actions="rowActions(scope.row)" />
                            </template>
                        </el-table-column>
                    </template>
                    <template #empty>
                        <div class="empty-bg">
                            <img src="@/assets/common/images/empty-state/no-data.png" alt="" />
                            <p>暂无记录</p>
                        </div>
                    </template>
                </qt-table>
            </template>
        </qt-wrap>

        <!-- 添加或修改概念配置对话框 -->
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
                ref="schemaRef"
                :model="form"
                :rules="rules"
                label-width="80px"
                @submit.prevent
                v-loading="formLoading"
                :disabled="saving || formLoading"
            >
                <el-row :gutter="20">
                    <el-col :span="24">
                        <el-form-item label="概念名称" prop="name">
                            <el-input v-model="form.name" placeholder="请输入概念名称" />
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col :span="24">
                        <el-form-item label="概念颜色" prop="color">
                            <!--              <el-color-picker v-model="form.color"></el-color-picker>-->
                            <el-color-picker
                                v-model="form.color"
                                class="color-picker-circle"
                            ></el-color-picker>
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col :span="24">
                        <el-form-item label="概念描述" prop="description">
                            <el-input
                                v-model="form.description"
                                type="textarea"
                                placeholder="请输入概念描述"
                                :rows="4"
                                maxlength="256"
                                show-word-limit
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

        <!-- 概念配置详情对话框 -->

        <!-- 用户导入对话框 -->
        <el-dialog
            :title="upload.title"
            v-model="upload.open"
            width="800px"
            :append-to="$refs['app-container']"
            draggable
            destroy-on-close
        >
            <el-upload
                ref="uploadRef"
                :limit="1"
                accept=".xlsx, .xls"
                :headers="upload.headers"
                :action="upload.url + '?updateSupport=' + upload.updateSupport"
                :disabled="upload.isUploading"
                :on-progress="handleFileUploadProgress"
                :on-success="handleFileSuccess"
                :auto-upload="false"
                drag
            >
                <el-icon class="el-icon--upload"><upload-filled /></el-icon>
                <div class="el-upload__text">
                    将文件拖到此处，或
                    <em>点击上传</em>
                </div>
                <template #tip>
                    <div class="el-upload__tip text-center">
                        <div class="el-upload__tip">
                            <el-checkbox v-model="upload.updateSupport" />
                            是否更新已经存在的概念配置数据
                        </div>
                        <span>仅允许导入xls、xlsx格式文件。</span>
                        <el-link
                            type="primary"
                            :underline="false"
                            @click="importTemplate"
                            class="link-text"
                        >
                            下载模板
                        </el-link>
                    </div>
                </template>
            </el-upload>
            <template #footer>
                <div class="dialog-footer">
                    <el-button @click="upload.open = false">取 消</el-button>
                    <el-button type="primary" @click="submitFileForm">确 定</el-button>
                </div>
            </template>
        </el-dialog>
    </div>
</template>

<script setup name="Schema">
    import { useRecordDelete } from '@/composables/useRecordDelete';
    import QtRowActions from '@/components/QtRowActions/index.vue';
    import { checkPermi } from '@/utils/permission';
    import { useQtTableParams } from '@/composables/useQtTableParams';

    import { onMounted } from 'vue';

    import { useRoute, useRouter } from 'vue-router';

    import {
        listSchema,
        getSchema,
        delSchema,
        addSchema,
        updateSchema
    } from '@/api/ext/extSchema/schema';
    import { getToken } from '@/utils/auth.js';
    import {
        listAttribute,
        getAllExtSchemaAttributeList,
        delAttribute
    } from '@/api/ext/extSchemaAttribute/attribute.js';
    import { listRelation } from '@/api/ext/extSchemaRelation/relation.js';

    const { proxy } = getCurrentInstance();

    const tableRef = ref(null);

    // 列显隐信息
    const columns = ref([
        {
            key: 4,
            prop: 'id',
            label: '编号',
            hide: false,
            sortable: true,
            width: 60,
            minWidth: 60,
            align: 'center'
        },
        { key: 2, prop: 'name', label: '概念名称', hide: false, minWidth: 250, align: 'left' },
        {
            key: 3,
            prop: 'description',
            label: '概念描述',
            hide: false,
            minWidth: 250,
            align: 'left'
        },
        {
            key: 1,
            prop: 'color',
            label: '概念颜色',
            hide: false,
            width: 80,
            minWidth: 80,
            align: 'center'
        },
        {
            key: 6,
            prop: 'createBy',
            label: '创建人',
            hide: false,
            width: 80,
            minWidth: 80,
            align: 'center'
        },
        {
            key: 8,
            prop: 'createTime',
            label: '创建时间',
            hide: false,
            sortable: true,
            minWidth: 150,
            align: 'center'
        },
        {
            key: 9,
            prop: 'actions',
            label: '操作',
            hide: false,
            width: 240,
            minWidth: 240,
            fixed: 'right'
        }
    ]);

    const getColumnVisibility = (key) => {
        const column = columns.value.find((item) => item.key === key);
        // 如果没有找到对应列配置，默认显示
        if (!column) return true;
        return !column.hide;
    };

    const open = ref(false);
    const openDetail = ref(false);

    const ids = ref([]);
    const single = ref(true);
    const multiple = ref(true);
    const title = ref('');
    const router = useRouter();
    const route = useRoute();

    // 获取查询参数
    const pageNum = route.query.pageNum;

    /*** 用户导入参数 */
    const upload = reactive({
        // 是否显示弹出层（用户导入）
        open: false,
        // 弹出层标题（用户导入）
        title: '',
        // 是否禁用上传
        isUploading: false,
        // 是否更新已经存在的用户数据
        updateSupport: 0,
        // 设置上传的请求头部
        headers: { Authorization: 'Bearer ' + getToken() },
        // 上传的地址
        url: import.meta.env.VITE_APP_BASE_API + '/ext/schema/importData'
    });

    const data = reactive({
        form: {},
        queryParams: {
            pageNum: 1,
            pageSize: 10,
            workspaceId: null,
            name: null,
            description: null,
            createTime: null,
            orderByColumn: 'createTime',
            isAsc: 'descending'
        },
        rules: {
            // workspaceId: [{ required: true, message: "工作区id不能为空", trigger: "blur" }],
            name: [{ required: true, message: '概念名称不能为空', trigger: 'blur' }],
            color: [{ required: true, message: '概念颜色不能为空', trigger: 'blur' }],
            validFlag: [{ required: true, message: '是否有效不能为空', trigger: 'blur' }],
            delFlag: [{ required: true, message: '删除标志不能为空', trigger: 'blur' }],
            createTime: [{ required: true, message: '创建时间不能为空', trigger: 'blur' }],
            updateTime: [{ required: true, message: '更新时间不能为空', trigger: 'blur' }]
        }
    });

    const { queryParams, form, rules } = toRefs(data);
    const searchStore = reactive({
        items: [
            { label: '概念名称', prop: 'name', component: { is: 'input' } },
            {
                label: '创建人',
                prop: 'createBy',
                component: { is: 'input', placeholder: '请输入创建人名称' }
            }
        ]
    });

    /** 查询概念配置列表 */

    const tableStore = reactive({
        config: {
            sort: { prop: 'orderByColumn', order: 'isAsc' },
            pagination: { params: { pageNum: pageNum ? Number(pageNum) : 1, pageSize: 10 } },
            table: {
                stripe: true,
                defaultSort: { prop: 'createTime', order: 'descending' },
                onSelectionChange: handleSelectionChange
            }
        },
        columns,
        func: (params) =>
            listSchema(params).then((response) => ({
                data: { rows: response.data.rows, total: response.data.total }
            })),
        params: useQtTableParams(() => queryParams, true),
        events: {
            onPageCurrentChange: syncPaginationParams,
            onPageSizeChange: syncPaginationParams,
            onSortChange: syncPaginationParams
        }
    });

    function syncPaginationParams(params) {
        queryParams.value.pageNum = params.pageNum;
        queryParams.value.pageSize = params.pageSize;
        queryParams.value.orderByColumn = params.orderByColumn;
        queryParams.value.isAsc = params.isAsc;
    }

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
            name: null,
            description: null,
            validFlag: null,
            delFlag: null,
            createBy: null,
            creatorId: null,
            createTime: null,
            updateBy: null,
            updaterId: null,
            updateTime: null,
            remark: null
        };
        proxy.resetForm('schemaRef');
    }

    /** 搜索按钮操作 */
    function handleQuery() {
        queryParams.value.pageNum = 1;
        tableStore.config.pagination = {
            ...tableStore.config.pagination,
            params: { pageNum: 1, pageSize: queryParams.value.pageSize || 10 }
        };
        tableRef.value?.resetQuery();
    }

    /** 重置按钮操作 */
    function resetQuery() {
        queryParams.value.name = null;
        queryParams.value.createBy = null;
        handleQuery();
    }

    // 多选框选中数据
    function handleSelectionChange(selection) {
        selectedRows.value = selection;
        ids.value = selection.map((item) => item.id);
        single.value = selection.length != 1;
        multiple.value = !selection.length;
    }

    /** 新增按钮操作 */
    function handleAdd() {
        if (!checkPermi(['ext:extSchema:schema:add'])) return;
        formVersion++;
        formLoading.value = false;
        reset();
        form.value.color = '#409EFF';
        open.value = true;
        title.value = '新增概念配置';
    }

    /** 修改按钮操作 */
    async function handleUpdate(row) {
        if (!checkPermi(['ext:extSchema:schema:edit'])) return;
        reset();
        const version = ++formVersion;
        open.value = true;
        title.value = '修改概念配置';
        formLoading.value = true;
        try {
            const response = await getSchema(row.id);
            if (version !== formVersion) return;
            form.value = { ...response.data };
        } catch {
            if (version === formVersion) open.value = false;
        } finally {
            if (version === formVersion) formLoading.value = false;
        }
    }

    /** 详情按钮操作 */
    function handleDetail(row) {
        if (checkPermi(['ext:extSchema:schema:query']))
            routeTo('/kg/ext/extSchemaDetail/schemaDetail', row);
    }

    /** 提交按钮 */
    async function submitForm() {
        if (saving.value || formLoading.value || !open.value) return;
        if (!checkPermi(['ext:extSchema:schema:' + (form.value.id != null ? 'edit' : 'add')]))
            return;
        saving.value = true;
        try {
            if (!(await proxy.$refs['schemaRef'].validate().catch(() => false))) return;

            const payload = { ...form.value };
            const editing = payload.id != null;
            await (editing ? updateSchema(payload) : addSchema(payload));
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

    /** 批量删除按钮操作 */
    function handleBatchDelete() {
        return removeRows(selectedRows.value);
    }

    /** 导出按钮操作 */
    function handleExport() {
        proxy.download(
            'ext/schema/export',
            {
                ...queryParams.value
            },
            `schema_${new Date().getTime()}.xlsx`
        );
    }

    /** ---------------- 导入相关操作 -----------------**/
    /** 导入按钮操作 */
    function handleImport() {
        upload.title = '概念配置导入';
        upload.open = true;
    }

    /** 下载模板操作 */
    function importTemplate() {
        proxy.download(
            'system/user/importTemplate',
            {},
            `schema_template_${new Date().getTime()}.xlsx`
        );
    }

    /** 提交上传文件 */
    function submitFileForm() {
        proxy.$refs['uploadRef'].submit();
    }

    /**文件上传中处理 */
    const handleFileUploadProgress = (event, file, fileList) => {
        upload.isUploading = true;
    };

    /** 文件上传成功处理 */
    const handleFileSuccess = (response, file, fileList) => {
        upload.open = false;
        upload.isUploading = false;
        proxy.$refs['uploadRef'].handleRemove(file);
        proxy.$alert(
            "<div style='overflow: auto;overflow-x: hidden;max-height: 70vh;padding: 10px 20px 0;'>" +
                response.msg +
                '</div>',
            '导入结果',
            { dangerouslyUseHTMLString: true }
        );
        tableRef.value?.getList();
    };
    /** ---------------------------------**/

    function routeTo(link, row) {
        if (link !== '' && link.indexOf('http') !== -1) {
            window.location.href = link;
            return;
        }
        if (link !== '') {
            if (link === router.currentRoute.value.path) {
                window.location.reload();
            } else {
                router.push({
                    path: link,
                    query: {
                        id: row.id,
                        name: row.name,
                        pageNum: queryParams.value.pageNum
                    }
                });
            }
        }
    }

    //接收属性页面返回的参数进行查询
    if (pageNum) {
        queryParams.value.pageNum = Number(pageNum);
    }

    // 排序列顺序与实际显示的自定义列一致。
    const tableSortColumns = computed(() => [
        {},
        ...(getColumnVisibility(4) ? [{ prop: 'id' }] : []),
        ...(getColumnVisibility(2) ? [{ prop: 'name' }] : []),
        ...(getColumnVisibility(3) ? [{ prop: 'description' }] : []),
        ...(getColumnVisibility(1) ? [{ prop: 'color' }] : []),
        ...(getColumnVisibility(6) ? [{ prop: 'createBy' }] : []),
        ...(getColumnVisibility(8) ? [{ prop: 'createTime' }] : []),
        ...(getColumnVisibility(9) ? [{}] : [])
    ]);

    const selectedRows = ref([]);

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

    function rowActions(row) {
        return [
            {
                key: 'detail',
                label: '详情',
                icon: 'View',
                permission: 'ext:extSchema:schema:query',
                run: () => handleDetail(row)
            },
            {
                key: 'edit',
                label: '修改',
                icon: 'Edit',
                permission: 'ext:extSchema:schema:edit',
                run: () => handleUpdate(row)
            },
            {
                key: 'remove',
                label: '删除',
                icon: 'Delete',
                permission: 'ext:extSchema:schema:remove',
                disabled: deleting.value,
                run: () => handleDelete(row)
            }
        ];
    }

    const { deleting, removeRows } = useRecordDelete({
        proxy,
        permission: 'ext:extSchema:schema:remove',
        noun: '概念配置',
        remove: async (ids, rows) => {
            await delSchema(ids);
            const attributes = rows.flatMap((row) => row.attributeIds);
            if (attributes.length) {
                try {
                    await delAttribute(attributes);
                } catch (error) {
                    tableRef.value?.getList();
                    proxy.$modal.msgWarning('概念已删除，关联属性删除失败，请刷新后核对');
                    throw error;
                }
            }
        },
        loadRecord: async (row) => {
            const [relations, attributes] = await Promise.all([
                listRelation({ startEndId: row.id, pageNum: 1, pageSize: 1 }),
                getAllExtSchemaAttributeList({ schemaId: row.id })
            ]);
            return {
                ...row,
                relationCount: Number(relations.data.total),
                attributeIds: attributes.data.map((item) => item.id)
            };
        },
        canDelete: (row) => row.relationCount === 0,
        isSameDeleteScope: (confirmed, latest) =>
            JSON.stringify(confirmed.attributeIds.map(String).sort()) ===
            JSON.stringify(latest.attributeIds.map(String).sort()),
        extraWarning: (rows) =>
            rows.some((row) => row.attributeIds.length)
                ? ' 将同时删除这些概念对应的属性配置。'
                : '',
        refresh: () => {
            selectedRows.value = [];
            ids.value = [];
            handleQuery();
        }
    });
</script>

<style scoped>
    .color-box {
        display: flex;
        justify-content: center;
        align-items: center;
        width: 25px;
        height: 25px;
        margin: 0 auto; /* Center horizontally */
        border-radius: 50%; /* 使其成为圆形 */
    }
    :deep(.el-color-picker .el-color-picker__trigger) {
        width: 30px; /* 设置宽度 */
        height: 30px; /* 设置高度 */
        border-radius: 50%; /* 设置为圆形 */
        overflow: hidden; /* 确保内容不会超出圆形 */
    }
    :deep(.el-color-picker__color) {
        border-radius: 50%; /* 设置为圆形 */
        overflow: hidden; /* 确保内容不会超出圆形 */
    }
</style>

<style scoped>
    .link-text {
        font-size: 12px;
        vertical-align: baseline;
    }
</style>
