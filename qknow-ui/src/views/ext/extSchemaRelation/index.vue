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
  @file src/views/ext/extSchemaRelation/index.vue
  @description Implements the ext extSchemaRelation index view and its page interactions.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
    <div ref="app-container" class="app-container">
        <qt-guide-tip tip-id="kg/relation.list" />
        <qt-wrap :columns="columns" :table-ref="tableRef">
            <template #search>
                <qt-search-bar
                    v-bind="searchStore"
                    v-model:params="queryParams"
                    :config="{ form: { class: 'btn-style' } }"
                    @query="handleQuery"
                    @reset="resetQuery"
                    :visible-count="4"
                >
                    <template #startSchemaId="{ params }">
                        <el-select
                            v-model="params.startSchemaId"
                            placeholder="请选择"
                            clearable
                            filterable
                            class="select-size"
                        >
                            <el-option
                                v-for="item in selectOptions"
                                :key="item.value"
                                :label="item.label"
                                :value="item.value"
                            ></el-option>
                        </el-select>
                    </template>
                    <template #endSchemaId="{ params }">
                        <el-select
                            v-model="params.endSchemaId"
                            placeholder="请选择"
                            clearable
                            filterable
                            class="select-size"
                        >
                            <el-option
                                v-for="item in selectOptions"
                                :key="item.value"
                                :label="item.label"
                                :value="item.value"
                            ></el-option>
                        </el-select>
                    </template>
                </qt-search-bar>
            </template>
            <template #actions-data>
                <el-button
                    v-hasPermi="['ext:extSchemaRelation:relation:add']"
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
                    v-hasPermi="['ext:extSchemaRelation:relation:remove']"
                >
                    <i class="iconfont-mini icon-shanchu-huise mr5"></i>
                    批量删除
                </el-button>

                <!--            <el-button type="primary" plain :disabled="single" @click="handleUpdate" v-hasPermi="['ext:extSchemaRelation:relation:edit']"-->
                <!--                       @mousedown="(e) => e.preventDefault()">-->
                <!--              <i class="iconfont-mini icon-xiugai&#45;&#45;copy mr5"></i>修改-->
                <!--            </el-button>-->

                <!--            <el-button type="danger" plain :disabled="multiple" @click="handleDelete" v-hasPermi="['ext:extSchemaRelation:relation:remove']"-->
                <!--                       @mousedown="(e) => e.preventDefault()">-->
                <!--              <i class="iconfont-mini icon-shanchu-huise mr5"></i>删除-->
                <!--            </el-button>-->

                <!--            <el-button type="info" plain  @click="handleImport" v-hasPermi="['ext:extSchemaRelation:relation:export']"-->
                <!--                       @mousedown="(e) => e.preventDefault()">-->
                <!--              <i class="iconfont-mini icon-upload-cloud-line mr5"></i>导入-->
                <!--            </el-button>-->

                <!--            <el-button type="warning" plain @click="handleExport" v-hasPermi="['ext:extSchemaRelation:relation:export']"-->
                <!--                       @mousedown="(e) => e.preventDefault()">-->
                <!--              <i class="iconfont-mini icon-download-line mr5"></i>导出-->
                <!--            </el-button>-->
            </template>
            <template #default>
                <qt-table ref="tableRef" v-bind="tableStore" :columns="tableSortColumns">
                    <template #columns>
                        <!--        <el-table-column type="selection" width="55" align="center" />-->
                        <el-table-column type="selection" width="55" align="center" />
                        <el-table-column
                            v-if="getColumnVisibility(0)"
                            label="编号"
                            sortable="custom"
                            :sort-orders="['descending', 'ascending']"
                            prop="id"
                            width="60"
                            align="center"
                        />
                        <!--        <el-table-column v-if="getColumnVisibility(1)" label="工作区id" align="center" prop="workspaceId">-->
                        <!--          <template #default="scope">-->
                        <!--            {{ scope.row.workspaceId || '-' }}-->
                        <!--          </template>-->
                        <!--        </el-table-column>-->

                        <el-table-column
                            v-if="getColumnVisibility(2)"
                            label="起点"
                            align="left"
                            prop="startSchemaId"
                        >
                            <template #default="scope">
                                {{ getLabelByValue(scope.row.startSchemaId) || '-' }}
                            </template>
                        </el-table-column>
                        <el-table-column
                            v-if="getColumnVisibility(3)"
                            label="关系"
                            prop="relation"
                            :show-overflow-tooltip="{ effect: 'light' }"
                            min-width="250"
                            align="left"
                        >
                            <template #default="scope">
                                <el-link
                                    v-if="checkPermi(['ext:extSchemaRelation:relation:query'])"
                                    type="primary"
                                    :underline="false"
                                    @click="handleDetail(scope.row)"
                                >
                                    {{ scope.row.relation ?? '-' }}
                                </el-link>
                                <span v-else>{{ scope.row.relation ?? '-' }}</span>
                            </template>
                        </el-table-column>
                        <el-table-column
                            v-if="getColumnVisibility(4)"
                            label="终点"
                            align="left"
                            prop="endSchemaId"
                        >
                            <template #default="scope">
                                {{ getLabelByValue(scope.row.endSchemaId) || '-' }}
                            </template>
                        </el-table-column>
                        <el-table-column
                            v-if="getColumnVisibility(8)"
                            label="描述"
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
                            v-if="getColumnVisibility(5)"
                            label="是否可逆"
                            align="center"
                            prop="inverseFlag"
                        >
                            <template #default="scope">
                                {{
                                    scope.row.inverseFlag === 1
                                        ? '是'
                                        : scope.row.inverseFlag === 0
                                          ? '否'
                                          : '-'
                                }}
                            </template>
                        </el-table-column>
                        <el-table-column
                            v-if="getColumnVisibility(14)"
                            label="备注"
                            prop="remark"
                            :show-overflow-tooltip="{ effect: 'light' }"
                            min-width="250"
                            align="left"
                        >
                            <template #default="scope">
                                {{ scope.row.remark || '-' }}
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
                            v-if="getColumnVisibility(7)"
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
                            v-if="getColumnVisibility(15)"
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

        <!-- 添加或修改关系配置对话框 -->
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
                ref="relationRef"
                :model="form"
                :rules="rules"
                label-width="80px"
                @submit.prevent
                v-loading="formLoading"
                :disabled="saving || formLoading"
            >
                <el-row :gutter="20">
                    <!--          <el-col :span="12">-->
                    <!--            <el-form-item label="工作区id" prop="workspaceId">-->
                    <!--              <el-input v-model="form.workspaceId" placeholder="请输入工作区id" />-->
                    <!--            </el-form-item>-->
                    <!--          </el-col>-->
                    <el-col :span="24">
                        <el-form-item label="起点" prop="startSchemaId">
                            <el-select
                                v-model="form.startSchemaId"
                                placeholder="请选择起点"
                                filterable
                            >
                                <el-option
                                    v-for="item in selectOptions"
                                    :key="item.value"
                                    :label="item.label"
                                    :value="item.value"
                                ></el-option>
                            </el-select>
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col :span="24">
                        <el-form-item label="关系" prop="relation">
                            <el-input v-model="form.relation" placeholder="请输入关系" />
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col :span="24">
                        <el-form-item label="终点" prop="endSchemaId">
                            <el-select
                                v-model="form.endSchemaId"
                                placeholder="请选择终点"
                                filterable
                            >
                                <el-option
                                    v-for="item in selectOptions"
                                    :key="item.value"
                                    :label="item.label"
                                    :value="item.value"
                                ></el-option>
                            </el-select>
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col :span="24">
                        <el-form-item label="是否可逆" prop="inverseFlag">
                            <el-radio-group v-model="form.inverseFlag">
                                <el-radio :label="1">是</el-radio>
                                <el-radio :label="0">否</el-radio>
                            </el-radio-group>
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
                                maxlength="500"
                                show-word-limit
                                :rows="4"
                            />
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col :span="24">
                        <el-form-item label="描述" prop="description">
                            <el-input
                                v-model="form.description"
                                type="textarea"
                                placeholder="请输入描述"
                                maxlength="1000"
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

        <!-- 关系配置详情对话框 -->
        <QtRecordDetail
            ref="recordDetailRef"
            title="关系配置详情"
            :fields="detailFields"
            permission="ext:extSchemaRelation:relation:query"
        />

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
                            是否更新已经存在的关系配置数据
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

<script setup name="Relation">
    import { useRecordDelete } from '@/composables/useRecordDelete';
    import QtRecordDetail from '@/components/QtRecordDetail/index.vue';
    import QtRowActions from '@/components/QtRowActions/index.vue';
    import { checkPermi } from '@/utils/permission';
    import { useQtTableParams } from '@/composables/useQtTableParams';

    import {
        listRelation,
        getRelation,
        delRelation,
        addRelation,
        updateRelation
    } from '@/api/ext/extSchemaRelation/relation';
    import { getExtSchemaAllList } from '@/api/ext/extSchema/schema';
    import { getToken } from '@/utils/auth.js';

    const { proxy } = getCurrentInstance();

    const tableRef = ref(null);

    // 列显隐信息
    const columns = ref([
        { prop: 0, label: '编号', hide: false },
        { prop: 2, label: '起点', hide: false },
        { prop: 3, label: '关系', hide: false },
        { prop: 4, label: '终点', hide: false },
        { prop: 8, label: '描述', hide: false },
        { prop: 5, label: '是否可逆', hide: false },
        { prop: 14, label: '备注', hide: false },
        { prop: 6, label: '创建人', hide: false },
        { prop: 7, label: '创建时间', hide: false },
        { prop: 15, label: '操作', hide: false }
    ]);

    const getColumnVisibility = (key) => {
        const column = columns.value.find((col) => col.prop === key);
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
    const selectOptions = ref([]);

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
        url: import.meta.env.VITE_APP_BASE_API + '/ext/relation/importData'
    });

    const data = reactive({
        form: {},
        queryParams: {
            pageNum: 1,
            pageSize: 10,
            workspaceId: null,
            startSchemaId: null,
            relation: null,
            endSchemaId: null,
            inverseFlag: null,
            createTime: null,
            orderByColumn: 'createTime',
            isAsc: 'descending'
        },
        rules: {
            workspaceId: [{ required: true, message: '工作区id不能为空', trigger: 'blur' }],
            startSchemaId: [{ required: true, message: '起点不能为空', trigger: 'blur' }],
            relation: [{ required: true, message: '关系不能为空', trigger: 'blur' }],
            endSchemaId: [{ required: true, message: '终点不能为空', trigger: 'blur' }],
            inverseFlag: [{ required: true, message: '是否可逆不能为空', trigger: 'blur' }],
            validFlag: [{ required: true, message: '是否有效不能为空', trigger: 'blur' }],
            delFlag: [{ required: true, message: '删除标志不能为空', trigger: 'blur' }],
            createTime: [{ required: true, message: '创建时间不能为空', trigger: 'blur' }],
            updateTime: [{ required: true, message: '更新时间不能为空', trigger: 'blur' }]
        }
    });

    const { queryParams, form, rules } = toRefs(data);
    const searchStore = reactive({
        items: [
            { label: '起点', prop: 'startSchemaId', component: { is: 'select' } },
            { label: '终点', prop: 'endSchemaId', component: { is: 'select' } }
        ]
    });

    /** 查询关系配置列表 */
    const tableStore = reactive({
        config: {
            sort: { prop: 'orderByColumn', order: 'isAsc' },
            table: {
                stripe: true,
                defaultSort: { prop: 'createTime', order: 'descending' },
                onSelectionChange: handleSelectionChange
            }
        },
        columns,
        func: (params) =>
            listRelation(params).then((response) => ({
                data: { rows: response.data.rows, total: response.data.total }
            })),
        params: useQtTableParams(() => queryParams, true),
        events: {
            onPageCurrentChange: syncTableParams,
            onPageSizeChange: syncTableParams,
            onSortChange: syncTableParams
        }
    });

    function syncTableParams(params) {
        queryParams.value.pageNum = params.pageNum;
        queryParams.value.pageSize = params.pageSize;
        queryParams.value.orderByColumn = params.orderByColumn;
        queryParams.value.isAsc = params.isAsc;
    }

    /** 查询概念全部数据 */
    function getAllList() {
        getExtSchemaAllList().then((response) => {
            console.log(response.data, 'response.data');
            selectOptions.value = response.data.map((item) => ({
                value: item.id,
                label: item.name
            }));
        });
    }

    const getLabelByValue = (value) =>
        selectOptions.value.find((item) => String(item.value) === String(value))?.label || value;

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
            startSchemaId: null,
            relation: null,
            endSchemaId: null,
            inverseFlag: 0,
            validFlag: null,
            delFlag: null,
            createBy: null,
            creatorId: null,
            createTime: null,
            updateBy: null,
            updaterId: null,
            updateTime: null,
            remark: null,
            description: null
        };
        proxy.resetForm('relationRef');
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
        queryParams.value.startSchemaId = null;
        queryParams.value.endSchemaId = null;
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
        if (!checkPermi(['ext:extSchemaRelation:relation:add'])) return;
        formVersion++;
        formLoading.value = false;
        reset();

        open.value = true;
        title.value = '新增关系配置';
    }

    /** 修改按钮操作 */
    async function handleUpdate(row) {
        if (!checkPermi(['ext:extSchemaRelation:relation:edit'])) return;
        reset();
        const version = ++formVersion;
        open.value = true;
        title.value = '修改关系配置';
        formLoading.value = true;
        try {
            const response = await getRelation(row.id);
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
        recordDetailRef.value?.show(row, getRelation);
    }

    /** 提交按钮 */
    async function submitForm() {
        if (saving.value || formLoading.value || !open.value) return;
        if (
            !checkPermi([
                'ext:extSchemaRelation:relation:' + (form.value.id != null ? 'edit' : 'add')
            ])
        )
            return;
        saving.value = true;
        try {
            if (!(await proxy.$refs['relationRef'].validate().catch(() => false))) return;

            const payload = { ...form.value };
            const editing = payload.id != null;
            await (editing ? updateRelation(payload) : addRelation(payload));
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
            'ext/relation/export',
            {
                ...queryParams.value
            },
            `relation_${new Date().getTime()}.xlsx`
        );
    }

    /** ---------------- 导入相关操作 -----------------**/
    /** 导入按钮操作 */
    function handleImport() {
        upload.title = '关系配置导入';
        upload.open = true;
    }

    /** 下载模板操作 */
    function importTemplate() {
        proxy.download(
            'system/user/importTemplate',
            {},
            `relation_template_${new Date().getTime()}.xlsx`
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
                        id: row.id
                    }
                });
            }
        }
    }

    getAllList();

    // 排序列顺序与实际显示的自定义列一致。
    const tableSortColumns = computed(() => [
        {},
        ...(getColumnVisibility(0) ? [{ prop: 'id' }] : []),
        ...(getColumnVisibility(2) ? [{ prop: 'startSchemaId' }] : []),
        ...(getColumnVisibility(3) ? [{ prop: 'relation' }] : []),
        ...(getColumnVisibility(4) ? [{ prop: 'endSchemaId' }] : []),
        ...(getColumnVisibility(8) ? [{ prop: 'description' }] : []),
        ...(getColumnVisibility(5) ? [{ prop: 'inverseFlag' }] : []),
        ...(getColumnVisibility(14) ? [{ prop: 'remark' }] : []),
        ...(getColumnVisibility(6) ? [{ prop: 'createBy' }] : []),
        ...(getColumnVisibility(7) ? [{ prop: 'createTime' }] : []),
        ...(getColumnVisibility(15) ? [{}] : [])
    ]);

    const selectedRows = ref([]);

    const recordDetailRef = ref(null);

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
        permission: 'ext:extSchemaRelation:relation:remove',
        noun: '关系配置',
        remove: (ids) => delRelation(ids),

        canDelete: () => true,

        refresh: () => {
            selectedRows.value = [];
            ids.value = [];
            handleQuery();
        }
    });

    const detailFields = [
        { key: 'id', label: '编号' },
        { key: 'startSchemaId', label: '起点', format: getLabelByValue },
        { key: 'relation', label: '关系' },
        { key: 'endSchemaId', label: '终点', format: getLabelByValue },
        { key: 'description', label: '描述', multiline: true },
        {
            key: 'inverseFlag',
            label: '是否可逆',
            format: (value) => (value == null ? '-' : Number(value) === 1 ? '是' : '否')
        },
        { key: 'remark', label: '备注', multiline: true }
    ];
    function rowActions(row) {
        return [
            {
                key: 'detail',
                label: '详情',
                icon: 'View',
                permission: 'ext:extSchemaRelation:relation:query',
                run: () => handleDetail(row)
            },
            {
                key: 'edit',
                label: '修改',
                icon: 'Edit',
                permission: 'ext:extSchemaRelation:relation:edit',
                run: () => handleUpdate(row)
            },
            {
                key: 'remove',
                label: '删除',
                icon: 'Delete',
                permission: 'ext:extSchemaRelation:relation:remove',
                disabled: deleting.value,
                run: () => handleDelete(row)
            }
        ];
    }
</script>

<style scoped>
    .select-size {
        width: 200px;
    }

    .link-text {
        font-size: 12px;
        vertical-align: baseline;
    }
</style>
