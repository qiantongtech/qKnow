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
  @file src/views/dm/dmDatasource/index.vue
  @description Implements the dm dmDatasource index view and its page interactions.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
    <div ref="app-container" class="app-container">
        <qt-guide-tip tip-id="kg/dm/dmDatasource.list" />
        <qt-wrap :columns="columns" :table-ref="tableRef">
            <template #search>
                <qt-search-bar
                    ref="queryRef"
                    v-model:params="queryParams"
                    :config="{ form: { class: 'btn-style' } }"
                    :items="searchItems"
                    @query="handleQuery"
                    @reset="resetQuery"
                    :visible-count="4"
                />
            </template>
            <template #actions-data>
                <el-button
                    v-hasPermi="['dm:datasource:datasource:add']"
                    type="primary"
                    plain
                    @click="handleAdd"
                    @mousedown="(e) => e.preventDefault()"
                >
                    <i class="iconfont-mini icon-xinzeng mr5"></i>
                    新增
                </el-button>

                <!--           <el-button type="primary" plain :disabled="single" @click="handleUpdate" v-hasPermi="['dm:datasource:datasource:edit']"-->
                <!--                      @mousedown="(e) => e.preventDefault()">-->
                <!--             <i class="iconfont-mini icon-xiugai&#45;&#45;copy mr5"></i>修改-->
                <!--           </el-button>-->

                <!--           <el-button type="danger" plain :disabled="multiple" @click="handleDelete" v-hasPermi="['dm:datasource:datasource:remove']"-->
                <!--                      @mousedown="(e) => e.preventDefault()">-->
                <!--             <i class="iconfont-mini icon-shanchu-huise mr5"></i>删除-->
                <!--           </el-button>-->
            </template>
            <qt-table ref="tableRef" v-bind="tableStore" :columns="tableSortColumns">
                <template #columns>
                    <el-table-column
                        v-if="getColumnVisibility(1)"
                        label="编号"
                        prop="id"
                        sortable="custom"
                        :sort-orders="['descending', 'ascending']"
                        show-overflow-tooltip
                        width="60"
                        align="center"
                    >
                        <template #default="scope">
                            {{ scope.row.id || '-' }}
                        </template>
                    </el-table-column>
                    <el-table-column
                        v-if="getColumnVisibility(2)"
                        label="数据连接名称"
                        prop="datasourceName"
                        show-overflow-tooltip
                        min-width="250"
                        align="left"
                    >
                        <template #default="scope">
                            <el-link
                                v-if="checkPermi(['dm:datasource:datasource:query'])"
                                type="primary"
                                :underline="false"
                                @click="handleDetail(scope.row)"
                            >
                                {{ scope.row.datasourceName ?? '-' }}
                            </el-link>
                            <span v-else>{{ scope.row.datasourceName ?? '-' }}</span>
                        </template>
                    </el-table-column>
                    <el-table-column
                        v-if="getColumnVisibility(3)"
                        label="描述"
                        prop="description"
                        show-overflow-tooltip
                        min-width="250"
                        align="left"
                    >
                        <template #default="scope">
                            {{ scope.row.description || '-' }}
                        </template>
                    </el-table-column>
                    <el-table-column
                        v-if="getColumnVisibility(4)"
                        label="数据连接类型"
                        align="center"
                        prop="datasourceType"
                    >
                        <template #default="scope">
                            <qt-dict-tag
                                :options="datasource_type"
                                :value="scope.row.datasourceType"
                            />
                        </template>
                    </el-table-column>
                    <el-table-column
                        v-if="getColumnVisibility(5)"
                        label="状态"
                        align="center"
                        prop="validFlag"
                    >
                        <template #default="scope">
                            <el-switch
                                :disabled="
                                    !checkPermi(['dm:datasource:datasource:edit']) ||
                                    changingStatus.has(scope.row.id)
                                "
                                v-model="scope.row.validFlag"
                                :active-value="true"
                                :inactive-value="false"
                                @change="handleStatusChange(scope.row)"
                            />
                        </template>
                    </el-table-column>
                    <el-table-column
                        v-if="getColumnVisibility(6)"
                        label="备注"
                        prop="remark"
                        show-overflow-tooltip
                        min-width="250"
                        align="left"
                    >
                        <template #default="scope">
                            {{ scope.row.remark || '-' }}
                        </template>
                    </el-table-column>
                    <el-table-column
                        v-if="getColumnVisibility(7)"
                        label="创建人"
                        prop="createBy"
                        show-overflow-tooltip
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
        </qt-wrap>

        <!-- 新增或修改数据连接对话框 -->
        <el-dialog
            :title="title"
            v-model="open"
            :width="twoColumnForm ? '900px' : '800px'"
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
                ref="daDatasourceRef"
                :model="form"
                :rules="rules"
                label-width="110px"
                @submit.prevent
                v-loading="formLoading"
                :disabled="saving || formLoading"
            >
                <el-row :gutter="20">
                    <el-col :span="twoColumnForm ? 12 : 24" :xs="24">
                        <el-form-item label="数据连接名称" prop="datasourceName">
                            <el-input
                                v-model="form.datasourceName"
                                placeholder="请输入数据连接名称"
                            />
                        </el-form-item>
                    </el-col>

                    <el-col :span="twoColumnForm ? 12 : 24" :xs="24">
                        <el-form-item label="数据连接类型" prop="datasourceType">
                            <el-select
                                v-model="form.datasourceType"
                                placeholder="请选择数据连接类型"
                            >
                                <el-option
                                    v-for="dict in datasource_type"
                                    :key="dict.value"
                                    :label="dict.label"
                                    :value="dict.value"
                                ></el-option>
                            </el-select>
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col :span="twoColumnForm ? 12 : 24" :xs="24">
                        <el-form-item label="IP" prop="ip">
                            <el-input v-model="form.ip" placeholder="请输入IP" />
                        </el-form-item>
                    </el-col>
                    <el-col :span="twoColumnForm ? 12 : 24" :xs="24">
                        <el-form-item label="端口号" prop="port">
                            <el-input v-model="form.port" placeholder="请输入端口号" />
                        </el-form-item>
                    </el-col>
                </el-row>

                <el-row :gutter="20">
                    <el-col :span="twoColumnForm ? 12 : 24" :xs="24">
                        <el-form-item label="账号" prop="username">
                            <el-input v-model="form.username" placeholder="请输入账号" />
                        </el-form-item>
                    </el-col>
                    <el-col :span="twoColumnForm ? 12 : 24" :xs="24">
                        <el-form-item label="密码" prop="password">
                            <el-input
                                v-if="title === '新增数据连接'"
                                v-model="form.password"
                                placeholder="请输入密码"
                            />
                            <el-input
                                v-if="title !== '新增数据连接'"
                                type="password"
                                v-model="form.password"
                                placeholder="请输入密码"
                            />
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col
                        v-if="form.datasourceType !== null"
                        :span="twoColumnForm ? 12 : 24"
                        :xs="24"
                    >
                        <el-form-item label="数据库名称" prop="dbname">
                            <el-input v-model="form.dbname" placeholder="请输入数据库名称" />
                        </el-form-item>
                    </el-col>
                    <el-col
                        v-if="
                            form.datasourceType !== null &&
                            form.datasourceType !== 'DM8' &&
                            form.datasourceType !== 'MySql'
                        "
                        :span="twoColumnForm ? 12 : 24"
                        :xs="24"
                    >
                        <el-form-item label="模式" prop="sid">
                            <el-input v-model="form.sid" placeholder="请输入模式" />
                        </el-form-item>
                    </el-col>
                </el-row>

                <el-row :gutter="20">
                    <el-col :span="24">
                        <el-form-item label="状态" prop="validFlag">
                            <el-radio-group v-model="form.validFlag">
                                <el-radio :label="true">启用</el-radio>
                                <el-radio :label="false">禁用</el-radio>
                            </el-radio-group>
                        </el-form-item>
                    </el-col>
                </el-row>

                <el-row :gutter="20">
                    <el-col :span="24">
                        <el-form-item label="描述" prop="description">
                            <el-input
                                type="textarea"
                                :min-height="192"
                                v-model="form.description"
                                placeholder="请输入描述"
                                :maxlength="256"
                                show-word-limit
                                :rows="4"
                            />
                        </el-form-item>
                    </el-col>
                </el-row>

                <el-row :gutter="20">
                    <el-col :span="24">
                        <el-form-item label="备注">
                            <el-input
                                type="textarea"
                                v-model="form.remark"
                                placeholder="请输入备注"
                                :min-height="192"
                                :maxlength="256"
                                show-word-limit
                                :rows="4"
                            />
                        </el-form-item>
                    </el-col>
                </el-row>
            </el-form>
            <template #footer>
                <div class="dialog-footer">
                    <el-button type="primary" @click="handleTestConnection(form.value, 'dialog')">
                        测试连接
                    </el-button>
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

        <!-- 数据源详情对话框 -->
        <QtRecordDetail
            ref="recordDetailRef"
            title="数据连接详情"
            :fields="detailFields"
            permission="dm:datasource:datasource:query"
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
                            是否更新已经存在的数据源数据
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

<script setup name="DaDatasource">
    import { useRecordDelete } from '@/composables/useRecordDelete';
    import QtRecordDetail from '@/components/QtRecordDetail/index.vue';
    import QtRowActions from '@/components/QtRowActions/index.vue';
    import { checkPermi } from '@/utils/permission';
    import { useQtTableParams } from '@/composables/useQtTableParams';

    import {
        listDaDatasource,
        getDaDatasource,
        clientsTest,
        clientsTestWithForm,
        delDaDatasource,
        addDaDatasource,
        updateDaDatasource
    } from '@/api/da/datasource/daDatasource';
    import { getToken } from '@/utils/auth.js';

    const { proxy } = getCurrentInstance();
    const { datasource_type } = proxy.useDict('datasource_type');
    const tableRef = ref(null);
    const queryRef = ref(null);
    const searchItems = computed(() => [
        {
            label: '数据连接名称',
            prop: 'datasourceName',
            component: { is: 'input', class: 'el-form-input-width' }
        },
        {
            label: '数据连接类型',
            prop: 'datasourceType',
            component: {
                is: 'select',
                options: datasource_type.value,
                class: 'el-form-input-width'
            }
        }
    ]);

    // 列显隐信息
    const columns = ref([
        { prop: 1, label: '编号', hide: false },
        { prop: 2, label: '数据连接名称', hide: false },
        { prop: 3, label: '描述', hide: false },
        { prop: 4, label: '数据连接类型', hide: false },
        { prop: 5, label: '状态', hide: false },
        { prop: 6, label: '备注', hide: false },
        { prop: 7, label: '创建人', hide: false },
        { prop: 8, label: '创建时间', hide: false },
        { prop: 9, label: '操作', hide: false }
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
        url: import.meta.env.VITE_APP_BASE_API + '/da/daDatasource/importData'
    });

    const data = reactive({
        form: {},
        queryParams: {
            pageNum: 1,
            pageSize: 10,
            datasourceName: null,
            datasourceType: null,
            datasourceConfig: null,
            ip: null,
            port: null,
            listCount: null,
            syncCount: null,
            dataSize: null,
            description: null,
            createTime: null,
            orderByColumn: 'createTime',
            isAsc: 'descending'
        },
        rules: {
            datasourceName: [{ required: true, message: '数据连接名称不能为空', trigger: 'blur' }],
            datasourceType: [
                { required: true, message: '数据连接类型不能为空', trigger: 'change' }
            ],
            datasourceConfig: [
                { required: true, message: '数据源配置(json字符串)不能为空', trigger: 'blur' }
            ],
            ip: [{ required: true, message: 'IP不能为空', trigger: 'blur' }],
            port: [{ required: true, message: '端口号不能为空', trigger: 'blur' }],
            username: [{ required: true, message: '账号不能为空', trigger: 'blur' }],
            password: [{ required: true, message: '密码不能为空', trigger: 'blur' }],
            dbname: [{ required: true, message: '数据库名称不能为空', trigger: 'blur' }],
            validFlag: [{ required: true, message: '模式不能为空', trigger: 'blur' }]
        }
    });

    const { queryParams, form, rules } = toRefs(data);

    /** 查询数据源列表 */
    const tableStore = reactive({
        config: {
            sort: { prop: 'orderByColumn', order: 'isAsc' },
            table: {
                stripe: true,
                defaultSort: { prop: 'createTime', order: 'descending' },
                onSelectionChange: handleSelectionChange
            },
            pagination: { pageSizes: [10, 20, 30, 50] }
        },
        columns,
        func: (params) =>
            listDaDatasource(params).then((response) => ({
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
            datasourceName: null,
            datasourceType: null,
            datasourceConfig: null,
            ip: null,
            port: null,
            listCount: null,
            syncCount: null,
            dataSize: null,
            description: null,
            validFlag: false,
            createBy: null,
            creatorId: null,
            createTime: null,
            updateBy: null,
            updaterId: null,
            updateTime: null,
            remark: null
        };
        proxy.resetForm('daDatasourceRef');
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
        queryRef.value?.resetFields();
        handleQuery();
    }

    // 多选框选中数据
    function handleSelectionChange(selection) {
        ids.value = selection.map((item) => item.id);
        single.value = selection.length != 1;
        multiple.value = !selection.length;
    }

    /** 新增按钮操作 */
    function handleAdd() {
        if (!checkPermi(['dm:datasource:datasource:add'])) return;
        formVersion++;
        formLoading.value = false;
        reset();

        open.value = true;
        title.value = '新增数据连接';
    }

    /** 修改按钮操作 */
    async function handleUpdate(row) {
        if (row.validFlag !== false) return;
        if (!checkPermi(['dm:datasource:datasource:edit'])) return;
        reset();
        const version = ++formVersion;
        open.value = true;
        title.value = '修改数据连接';
        formLoading.value = true;
        try {
            const response = await getDaDatasource(row.id);
            if (version !== formVersion) return;
            form.value = { ...response.data };
            const config = form.value.datasourceConfig
                ? JSON.parse(form.value.datasourceConfig)
                : {};
            Object.assign(form.value, {
                username: config.username,
                password: config.password,
                dbname: config.dbname,
                sid: config.sid
            });
        } catch {
            if (version === formVersion) open.value = false;
        } finally {
            if (version === formVersion) formLoading.value = false;
        }
    }

    /** 详情按钮操作 */
    function handleDetail(row) {
        recordDetailRef.value?.show(row, async (id) => {
            const response = await getDaDatasource(id);
            const config = response.data.datasourceConfig
                ? JSON.parse(response.data.datasourceConfig)
                : {};
            return {
                ...response,
                data: {
                    ...response.data,
                    username: config.username,
                    dbname: config.dbname,
                    sid: config.sid
                }
            };
        });
    }

    /** 测试连接按钮操作 */
    function handleTestConnection(row, type) {
        if (type == 'dialog') {
            proxy.$refs['daDatasourceRef'].validate((valid) => {
                if (valid) {
                    form.value.datasourceConfig = JSON.stringify({
                        username: form.value.username,
                        password: form.value.password,
                        dbname: form.value.dbname,
                        sid: form.value.sid
                    });
                    clientsTestWithForm(form.value).then((response) => {
                        console.log(response);
                        proxy.$modal.msgSuccess(response.msg);
                    });
                }
            });
        } else {
            const _id = row.id;
            clientsTest(_id).then((response) => {
                console.log(response);
                proxy.$modal.msgSuccess(response.msg);
            });
        }
    }

    /** 提交按钮 */
    async function submitForm() {
        if (saving.value || formLoading.value || !open.value) return;
        if (!checkPermi(['dm:datasource:datasource:' + (form.value.id != null ? 'edit' : 'add')]))
            return;
        saving.value = true;
        try {
            if (!(await proxy.$refs['daDatasourceRef'].validate().catch(() => false))) return;

            const payload = {
                ...form.value,
                datasourceConfig: JSON.stringify({
                    username: form.value.username,
                    password: form.value.password,
                    dbname: form.value.dbname,
                    sid: form.value.sid
                })
            };
            const editing = payload.id != null;
            await (editing ? updateDaDatasource(payload) : addDaDatasource(payload));
            proxy.$modal.msgSuccess(editing ? '修改成功' : '新增成功');
            open.value = false;
            tableRef.value?.getList();
        } catch {
            /* 接口异常由统一拦截器提示，保留表单输入。 */
        } finally {
            saving.value = false;
        }
    }

    /** 状态切换操作 */
    async function handleStatusChange(row) {
        const target = row.validFlag,
            previous = !target;
        if (!checkPermi(['dm:datasource:datasource:edit']) || changingStatus.value.has(row.id)) {
            row.validFlag = previous;
            return;
        }
        changingStatus.value.add(row.id);
        try {
            await proxy.$modal.confirm(
                '确认要' + (target ? '启用' : '禁用') + '「' + row.datasourceName + '」数据连接吗？'
            );
            await updateDaDatasource({ ...row, validFlag: target });
            proxy.$modal.msgSuccess(target ? '启用成功' : '禁用成功');
        } catch {
            row.validFlag = previous;
        } finally {
            changingStatus.value.delete(row.id);
        }
    }

    /** 删除按钮操作 */
    function handleDelete(row) {
        return removeRows([row]);
    }

    /** 导出按钮操作 */
    function handleExport() {
        proxy.download(
            'da/daDatasource/export',
            {
                ...queryParams.value
            },
            `daDatasource_${new Date().getTime()}.xlsx`
        );
    }

    /** ---------------- 导入相关操作 -----------------**/
    /** 导入按钮操作 */
    function handleImport() {
        upload.title = '数据源导入';
        upload.open = true;
    }

    /** 下载模板操作 */
    function importTemplate() {
        proxy.download(
            'system/user/importTemplate',
            {},
            `daDatasource_template_${new Date().getTime()}.xlsx`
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

    // 排序列顺序与实际显示的自定义列一致。
    const tableSortColumns = computed(() => [
        ...(getColumnVisibility(1) ? [{ prop: 'id' }] : []),
        ...(getColumnVisibility(2) ? [{ prop: 'datasourceName' }] : []),
        ...(getColumnVisibility(3) ? [{ prop: 'description' }] : []),
        ...(getColumnVisibility(4) ? [{ prop: 'datasourceType' }] : []),
        ...(getColumnVisibility(5) ? [{ prop: 'validFlag' }] : []),
        ...(getColumnVisibility(6) ? [{ prop: 'remark' }] : []),
        ...(getColumnVisibility(7) ? [{ prop: 'createBy' }] : []),
        ...(getColumnVisibility(8) ? [{ prop: 'createTime' }] : []),
        ...(getColumnVisibility(9) ? [{}] : [])
    ]);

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
        permission: 'dm:datasource:datasource:remove',
        noun: '数据连接',
        remove: (ids) => delDaDatasource(ids),
        loadRecord: async (row) => {
            const result = await listDaDatasource({ ...queryParams.value });
            return result.data.rows.find((item) => String(item.id) === String(row.id));
        },
        canDelete: (row) => row.validFlag === false,

        refresh: () => handleQuery()
    });

    const detailFields = computed(() => [
        { key: 'id', label: '编号' },
        { key: 'datasourceName', label: '数据连接名称' },
        { key: 'datasourceType', label: '数据连接类型', options: datasource_type.value },
        { key: 'ip', label: 'IP' },
        { key: 'port', label: '端口号' },
        { key: 'username', label: '账号' },
        { key: 'dbname', label: '数据库名称' },
        { key: 'sid', label: '模式' },
        {
            key: 'validFlag',
            label: '状态',
            format: (value) => (value == null ? '-' : value ? '启用' : '禁用')
        },
        { key: 'description', label: '描述', multiline: true },
        { key: 'remark', label: '备注', multiline: true }
    ]);
    const changingStatus = ref(new Set());
    function rowActions(row) {
        return [
            {
                key: 'test',
                label: '测试连接',
                icon: 'Connection',
                permission: 'dm:datasource:datasource:edit',
                run: () => handleTestConnection(row, 'table')
            },
            {
                key: 'detail',
                label: '详情',
                icon: 'View',
                permission: 'dm:datasource:datasource:query',
                run: () => handleDetail(row)
            },
            {
                key: 'edit',
                label: '修改',
                icon: 'Edit',
                permission: 'dm:datasource:datasource:edit',
                disabled: row.validFlag !== false,
                run: () => handleUpdate(row)
            },
            {
                key: 'remove',
                label: '删除',
                icon: 'Delete',
                permission: 'dm:datasource:datasource:remove',
                disabled: deleting.value || row.validFlag !== false,
                reason: row.validFlag ? '启用的数据连接不可删除' : '',
                run: () => handleDelete(row)
            }
        ];
    }
    const twoColumnForm = computed(
        () => !!form.value.datasourceType && !['DM8', 'MySql'].includes(form.value.datasourceType)
    );
</script>

<style scoped lang="scss">
    .card-button-group {
        width: 100px;
        display: flex;
        flex-direction: column;
        align-items: flex-start;
    }

    :deep(.el-dialog__body) {
        height: auto !important;
    }

    :deep(.no-resize-textarea textarea) {
        resize: none !important;
    }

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
    .el-button.button-spacing {
        margin-left: 28px;
    }

    .div-layout {
        display: flex;
        align-items: center;
        border: 1px solid var(--el-input-border-color, #e4e7ed);
        border-radius: 2px;
        padding: 1px 11px;
        background-color: var(--el-fill-color-light, #f5f7fa);
        height: 32px;
        width: 100%;
    }

    .link-text {
        font-size: 12px;
        vertical-align: baseline;
    }
</style>
