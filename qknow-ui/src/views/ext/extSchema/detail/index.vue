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
  @file src/views/ext/extSchema/detail/index.vue
  @description Implements the ext extSchema detail index view and its page interactions.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
    <div ref="app-container" class="app-container complex-detail-page">
        <qt-detail-info
            v-loading="schemaLoading"
            :data="schemaRecord"
            :header="{ idKey: 'id', nameKey: 'name', routerBack: false }"
            :items="schemaItems"
            mode="free"
            :default-span="8"
            @back="close"
        >
            <template #color="{ data }">
                <svg
                    :aria-label="data.color || '#000000'"
                    role="img"
                    width="25"
                    height="25"
                    viewBox="0 0 25 25"
                >
                    <circle :fill="data.color || '#000000'" cx="12.5" cy="12.5" r="12" />
                </svg>
            </template>
        </qt-detail-info>
        <div class="pagecont-bottom">
            <el-tabs v-model="activeTab">
                <el-tab-pane label="概念配置属性" name="attributes">
                    <qt-wrap
                        :columns="columns"
                        :table-ref="tableRef"
                    :config="{ fullContent: false, searchShadow: false, search: true }"
                    >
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
                            >
                                <i class="iconfont-mini icon-shanchu-huise mr5"></i>
                                批量删除
                            </el-button>

                            <!--            <el-button type="primary" plain :disabled="single" @click="handleUpdate" v-hasPermi="['ext:extSchemaAttribute:attribute:edit']"-->
                            <!--                       @mousedown="(e) => e.preventDefault()">-->
                            <!--              <i class="iconfont-mini icon-xiugai&#45;&#45;copy mr5"></i>修改-->
                            <!--            </el-button>-->

                            <!--            <el-button type="danger" plain :disabled="multiple" @click="handleDelete" v-hasPermi="['ext:extSchemaAttribute:attribute:remove']"-->
                            <!--                       @mousedown="(e) => e.preventDefault()">-->
                            <!--              <i class="iconfont-mini icon-shanchu-huise mr5"></i>删除-->
                            <!--            </el-button>-->

                            <!--            <el-button type="info" plain  @click="handleImport" v-hasPermi="['ext:extSchemaAttribute:attribute:export']"-->
                            <!--                       @mousedown="(e) => e.preventDefault()">-->
                            <!--              <i class="iconfont-mini icon-upload-cloud-line mr5"></i>导入-->
                            <!--            </el-button>-->

                            <!--            <el-button type="warning" plain @click="handleExport" v-hasPermi="['ext:extSchemaAttribute:attribute:export']"-->
                            <!--                       @mousedown="(e) => e.preventDefault()">-->
                            <!--              <i class="iconfont-mini icon-download-line mr5"></i>导出-->
                            <!--            </el-button>-->
                        </template>
                        <template #default>
                            <qt-table
                                ref="tableRef"
                                v-bind="tableStore"
                                :columns="tableSortColumns"
                                :key="receptionId"
                            >
                                <template #columns>
                                    <el-table-column type="selection" width="55" align="center" />
                                    <el-table-column
                                        v-if="getColumnVisibility(0)"
                                        label="编号"
                                        prop="id"
                                        width="60"
                                        align="center"
                                        sortable="custom"
                                        :sort-orders="['descending', 'ascending']"
                                    />
                                    <!--        <el-table-column v-if="getColumnVisibility(1)" label="工作区id" align="center" prop="workspaceId">-->
                                    <!--          <template #default="scope">-->
                                    <!--            {{ scope.row.workspaceId || '-' }}-->
                                    <!--          </template>-->
                                    <!--        </el-table-column>-->
                                    <!--        <el-table-column v-if="getColumnVisibility(2)" label="概念id" align="center" prop="schemaId">-->
                                    <!--          <template #default="scope">-->
                                    <!--            {{ scope.row.schemaId || '-' }}-->
                                    <!--          </template>-->
                                    <!--        </el-table-column>-->
                                    <!--        <el-table-column v-if="getColumnVisibility(3)" label="概念名称" align="center" prop="schemaName">-->
                                    <!--          <template #default="scope">-->
                                    <!--            {{ scope.row.schemaName || '-' }}-->
                                    <!--          </template>-->
                                    <!--        </el-table-column>-->
                                    <el-table-column
                                        v-if="getColumnVisibility(4)"
                                        label="属性名称"
                                        prop="name"
                                        :show-overflow-tooltip="false"
                                        min-width="400"
                                        align="left"
                                    >
                                        <template #default="scope">
                                            <div class="qt-table-info">
                                                <div class="qt-table-info__main">
                                                    <qt-table-name
                                                        :name="scope.row.name ?? '-'"
                                                        @click="handleDetail(scope.row)"
                                                    />
                                                </div>
                                                <qt-table-description :text="scope.row.description" />
                                            </div>
                                        </template>
                                    </el-table-column>
                                    <el-table-column
                                        v-if="getColumnVisibility(5)"
                                        label="属性代码"
                                        align="left"
                                        prop="nameCode"
                                        :show-overflow-tooltip="{ effect: 'light' }"
                                        min-width="150"
                                    >
                                        <template #default="scope">
                                            {{ scope.row.nameCode || '-' }}
                                        </template>
                                    </el-table-column>
                                    <el-table-column
                                        v-if="getColumnVisibility(6)"
                                        label="是否必填"
                                        align="center"
                                        prop="requireFlag"
                                    >
                                        <template #default="scope">
                                            <qt-dict-tag
                                                :options="requireOptions"
                                                :value="scope.row.requireFlag"
                                            />
                                        </template>
                                    </el-table-column>
                                    <el-table-column
                                        v-if="getColumnVisibility(7)"
                                        label="数据类型"
                                        align="center"
                                        prop="dataType"
                                        width="120"
                                    >
                                        <template #default="scope">
                                            <qt-dict-tag
                                                :options="dataTypeTagOptions"
                                                :value="scope.row.dataType"
                                            />
                                        </template>
                                    </el-table-column>
                                    <el-table-column
                                        v-if="getColumnVisibility(8)"
                                        label="单/多值"
                                        align="center"
                                        prop="multipleFlag"
                                    >
                                        <template #default="scope">
                                            <qt-dict-tag
                                                :options="ext_attribute_multiple"
                                                :value="scope.row.multipleFlag"
                                            />
                                        </template>
                                    </el-table-column>
                                    <el-table-column
                                        v-if="getColumnVisibility(9)"
                                        label="校验方式"
                                        align="center"
                                        prop="validateType"
                                        width="120"
                                    >
                                        <template #default="scope">
                                            <qt-dict-tag
                                                :options="validateTypeTagOptions"
                                                :value="scope.row.validateType"
                                            />
                                        </template>
                                    </el-table-column>
                                    <el-table-column
                                        v-if="getColumnVisibility(10)"
                                        label="校验规则"
                                        align="center"
                                        prop="id"
                                        :show-overflow-tooltip="{ effect: 'light' }"
                                        min-width="150"
                                    >
                                        <template #default="scope">
                                            <span v-if="scope.row.validateType === 0">不可重复</span>
                                            <span v-else-if="scope.row.validateType === 2">
                                                <template
                                                    v-if="
                                                        scope.row.minValue != null &&
                                                        scope.row.maxValue != null
                                                    "
                                                >
                                                    {{ scope.row.minValue }} &lt; value &lt;
                                                    {{ scope.row.maxValue }}
                                                </template>
                                                <template v-else-if="scope.row.minValue != null">
                                                    value > {{ scope.row.minValue }}
                                                </template>
                                                <template v-else-if="scope.row.maxValue != null">
                                                    value &lt; {{ scope.row.maxValue }}
                                                </template>
                                            </span>
                                            <span v-else-if="scope.row.validateType === 1">
                                                <template v-if="scope.row.maxValue != null">
                                                    长度 &lt; {{ scope.row.maxValue }}
                                                </template>
                                            </span>
                                            <span v-else>-</span>
                                        </template>
                                    </el-table-column>
                                    <el-table-column
                                        v-if="getColumnVisibility(20)"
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
                                    <qt-creator-column v-if="getColumnVisibility(22)" />
                                    <el-table-column
                                        v-if="getColumnVisibility(23)"
                                        label="创建时间"
                                        prop="createTime"
                                        min-width="150"
                                        align="center"
                                        sortable="custom"
                                        :sort-orders="['descending', 'ascending']"
                                    >
                                        <template #default="scope">
                                            {{
                                                parseTime(
                                                    scope.row.createTime,
                                                    '{y}-{m}-{d} {h}:{i}'
                                                ) || '-'
                                            }}
                                        </template>
                                    </el-table-column>
                                    <el-table-column
                                        v-if="getColumnVisibility(24)"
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
                                        <img
                                            src="@/assets/common/images/empty-state/no-data.png"
                                            alt=""
                                        />
                                        <p>暂无记录</p>
                                    </div>
                                </template>
                            </qt-table>
                        </template>
                    </qt-wrap>
                </el-tab-pane>
            </el-tabs>
        </div>

        <!-- 添加或修改概念属性对话框 -->
        <el-dialog
            :title="title"
            v-model="open"
            width="800px"
            class="qt-form-dialog"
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
                ref="attributeRef"
                :model="form"
                :rules="rules"
                label-width="80px"
                label-position="right"
                @submit.prevent
                v-loading="formLoading"
                :disabled="saving || formLoading"
            >
                <el-row :gutter="20">
                    <el-col :span="24">
                        <el-form-item label="属性名称" prop="name">
                            <el-input v-model="form.name" placeholder="请输入属性名" />
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col :span="24">
                        <el-form-item label="属性代码" prop="nameCode">
                            <el-input v-model="form.nameCode" placeholder="请输入属性代码" />
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col :span="24">
                        <el-form-item label="是否必填" prop="requireFlag">
                            <el-radio-group v-model="form.requireFlag">
                                <el-radio
                                    v-for="option in requireOptions"
                                    :key="option.value"
                                    :value="option.value"
                                >{{ option.label }}</el-radio>
                            </el-radio-group>
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col :span="24">
                        <el-form-item label="数据类型" prop="dataType">
                            <el-select
                                v-model="form.dataType"
                                placeholder="请选择数据类型"
                                clearable
                            >
                                <el-option
                                    v-for="dict in ext_data_type"
                                    :key="dict.value"
                                    :label="dict.label"
                                    :value="parseInt(dict.value)"
                                ></el-option>
                            </el-select>
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col :span="24">
                        <el-form-item label="单/多值" prop="multipleFlag">
                            <el-radio-group v-model="form.multipleFlag">
                                <el-radio
                                    v-for="option in ext_attribute_multiple"
                                    :key="option.value"
                                    :value="Number(option.value)"
                                >{{ option.label }}</el-radio>
                            </el-radio-group>
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col :span="24">
                        <el-form-item label="校验方式" prop="validateType">
                            <el-select
                                v-model="form.validateType"
                                placeholder="请选择校验方式"
                                clearable
                            >
                                <el-option
                                    v-for="dict in ext_data_check"
                                    :key="dict.value"
                                    :label="dict.label"
                                    :value="parseInt(dict.value)"
                                ></el-option>
                            </el-select>
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row v-if="form.validateType === 2" :gutter="20">
                    <el-col :span="24">
                        <el-form-item label="最小值" prop="minValue">
                            <el-input v-model="form.minValue" placeholder="请输入最小值" />
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row v-if="form.validateType === 2 || form.validateType === 1" :gutter="20">
                    <el-col :span="24">
                        <el-form-item label="最大值" prop="maxValue">
                            <el-input v-model="form.maxValue" placeholder="请输入最大值" />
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
                                :maxlength="256"
                                show-word-limit
                                :rows="4"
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

        <!-- 概念属性详情对话框 -->
        <QtRecordDetail
            ref="recordDetailRef"
            title="概念属性详情"
            :fields="detailFields"
            permission=""
        />

        <!-- 用户导入对话框 -->
        <el-dialog
            :title="upload.title"
            v-model="upload.open"
            width="800px"
            class="qt-form-dialog"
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
                            是否更新已经存在的概念属性数据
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

<script setup name="Attribute">
    import { useRecordDelete } from '@/composables/useRecordDelete';
    import QtRecordDetail from '@/components/QtRecordDetail/index.vue';
    import { getSchema } from '@/api/ext/extSchema/schema';
    import QtRowActions from '@/components/QtRowActions/index.vue';

    import { useQtTableParams } from '@/composables/useQtTableParams';

    import { useRoute, useRouter } from 'vue-router';

    import {
        listAttribute,
        getAttribute,
        delAttribute,
        addAttribute,
        updateAttribute
    } from '@/api/ext/extSchemaAttribute/attribute';
    import { getToken } from '@/utils/auth.js';

    const { proxy } = getCurrentInstance();
    const { sys_yes_no, ext_data_type, ext_data_check, ext_attribute_multiple } = proxy.useDict(
        'sys_yes_no', 'ext_data_type', 'ext_data_check', 'ext_attribute_multiple'
    );
    // 概念属性以标签展示，为尚未配置样式的字典项使用主题色。
    function withDefaultTagColor(options) {
        return options.map((option) => {
            const { elTagType, elTagClass } = option;
            if (elTagClass || (elTagType && elTagType !== 'default')) {
                return option;
            }
            return { ...option, elTagType: 'primary' };
        });
    }

    const dataTypeTagOptions = computed(() => withDefaultTagColor(ext_data_type.value));
    const validateTypeTagOptions = computed(() => withDefaultTagColor(ext_data_check.value));

    // 属性接口使用 1/0，系统是否字典使用 Y/N。
    const requireOptions = computed(() =>
        sys_yes_no.value
            .filter(({ value }) => value === 'Y' || value === 'N')
            .map((option) => ({ ...option, value: option.value === 'Y' ? 1 : 0 }))
    );
    const tableRef = ref(null);
    const searchStore = reactive({
        items: [
            {
                label: '属性名称',
                prop: 'name',
                component: { is: 'input', placeholder: '请输入属性名称' }
            },
            {
                label: '属性代码',
                prop: 'nameCode',
                component: { is: 'input', placeholder: '请输入属性代码' }
            }
        ]
    });

    // 列显隐信息
    const columns = ref([
        { prop: 0, label: '编号', hide: false },
        { prop: 4, label: '属性名称', hide: false },
        { prop: 5, label: '属性代码', hide: false },
        { prop: 6, label: '是否必填', hide: false },
        { prop: 7, label: '数据类型', hide: false },
        { prop: 8, label: '单/多值', hide: false },
        { prop: 9, label: '校验方式', hide: false },
        { prop: 10, label: '校验规则', hide: false },
        { prop: 20, label: '备注', hide: false },
        { prop: 22, label: '创建人', hide: false },
        { prop: 23, label: '创建时间', hide: false },
        { prop: 24, label: '操作', hide: false }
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
    const receptionId = computed(() => route.query.id);
    const receptionName = computed(() => schemaRecord.value.name || route.query.name || '');
    const receptionPageNum = computed(() => Number(route.query.pageNum) || 1);

    const route = useRoute();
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
        url: import.meta.env.VITE_APP_BASE_API + '/ext/attribute/importData'
    });

    const data = reactive({
        form: {},
        queryParams: {
            pageNum: 1,
            pageSize: 10,
            workspaceId: null,
            schemaId: null,
            schemaName: null,
            name: null,
            nameCode: null,
            requireFlag: null,
            dataType: null,
            multipleFlag: null,
            validateType: null,
            minValue: null,
            maxValue: null,
            createTime: null
        },
        rules: {
            workspaceId: [{ required: true, message: '工作区id不能为空', trigger: 'blur' }],
            schemaId: [{ required: true, message: '概念id不能为空', trigger: 'blur' }],
            schemaName: [{ required: true, message: '概念名称不能为空', trigger: 'blur' }],
            name: [{ required: true, message: '属性名称不能为空', trigger: 'blur' }],
            nameCode: [{ required: true, message: '属性名称不能为空', trigger: 'blur' }],
            requireFlag: [{ required: true, message: '是否必填不能为空', trigger: 'blur' }],
            dataType: [{ required: true, message: '数据类型不能为空', trigger: 'change' }],
            multipleFlag: [{ required: true, message: '单/多值不能为空', trigger: 'blur' }],
            validFlag: [{ required: true, message: '是否有效不能为空', trigger: 'blur' }],
            // delFlag: [{ required: true, message: "删除标志不能为空", trigger: "blur" }],
            // createTime: [{ required: true, message: "创建时间不能为空", trigger: "blur" }],
            // updateTime: [{ required: true, message: "更新时间不能为空", trigger: "blur" }],
            maxValue: [
                {
                    validator: (rule, value, callback) => {
                        if (
                            form.value.minValue !== null &&
                            value !== null &&
                            value <= form.value.minValue
                        ) {
                            callback(new Error('最大值必须大于最小值'));
                        } else {
                            callback();
                        }
                    },
                    trigger: 'blur'
                }
            ]
        }
    });

    const { queryParams, form, rules } = toRefs(data);

    /** 查询概念属性列表 */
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
            (receptionId.value
                ? listAttribute({ ...params, schemaId: receptionId.value })
                : Promise.resolve({ data: { rows: [], total: 0 } })
            ).then((response) => ({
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
            workspaceId: null,
            schemaId: null,
            schemaName: null,
            name: null,
            nameCode: null,
            requireFlag: 0,
            dataType: null,
            multipleFlag: 0,
            validateType: null,
            minValue: null,
            maxValue: null,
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
        proxy.resetForm('attributeRef');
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
        queryParams.value.nameCode = null;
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
        formVersion++;
        formLoading.value = false;
        reset();

        open.value = true;
        title.value = '新增概念属性';
    }

    /** 修改按钮操作 */
    async function handleUpdate(row) {
        reset();
        const version = ++formVersion;
        open.value = true;
        title.value = '修改概念属性';
        formLoading.value = true;
        try {
            const response = await getAttribute(row.id);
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
        recordDetailRef.value?.show(row, getAttribute);
    }

    /** 提交按钮 */
    async function submitForm() {
        if (saving.value || formLoading.value || !open.value) return;
        const parentId = receptionId.value;
        const parentName = receptionName.value;
        const draft = form.value;
        saving.value = true;
        try {
            if (!(await proxy.$refs['attributeRef'].validate().catch(() => false))) return;
            if (!open.value || parentId !== receptionId.value || draft !== form.value) return;
            const payload = {
                ...form.value,
                schemaId: parentId,
                schemaName: parentName,
                minValue: form.value.validateType === 2 ? form.value.minValue : null,
                maxValue: [1, 2].includes(form.value.validateType) ? form.value.maxValue : null
            };
            const editing = payload.id != null;
            await (editing ? updateAttribute(payload) : addAttribute(payload));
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
            'ext/attribute/export',
            {
                ...queryParams.value
            },
            `attribute_${new Date().getTime()}.xlsx`
        );
    }

    /** ---------------- 导入相关操作 -----------------**/
    /** 导入按钮操作 */
    function handleImport() {
        upload.title = '概念属性导入';
        upload.open = true;
    }

    /** 下载模板操作 */
    function importTemplate() {
        proxy.download(
            'system/user/importTemplate',
            {},
            `attribute_template_${new Date().getTime()}.xlsx`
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

    function close() {
        proxy.$tab.closeOpenPage({
            path: '/kg/ext/schema',
            query: { pageNum: receptionPageNum.value }
        });
    }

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
        noun: '概念属性',
        remove: (ids) => delAttribute(ids),
        loadRecord: async (row) => (await getAttribute(row.id)).data,
        canDelete: (row) => String(row.schemaId) === String(receptionId.value),

        refresh: () => {
            selectedRows.value = [];
            ids.value = [];
            handleQuery();
        }
    });

    const schemaRecord = ref({});
    const schemaLoading = ref(false);
    const activeTab = ref('attributes');
    let schemaVersion = 0;
    const schemaItems = [
        { key: 'color', label: '概念颜色', slot: 'color', span: 8, className: 'mb2' },
        { key: 'description', label: '概念描述', span: 16, className: 'mb2' },
        { key: 'createBy', label: '创建人', span: 8 },
        { key: 'createTime', label: '创建时间', type: 'time', span: 8 },
        { key: 'updateTime', label: '更新时间', type: 'time', span: 8 }
    ];
    watch(
        () => route.query.id,
        async (id) => {
            const version = ++schemaVersion;
            open.value = false;
            selectedRows.value = [];
            schemaRecord.value = {};
            schemaLoading.value = false;
            if (!id) return;
            schemaLoading.value = true;
            try {
                const response = await getSchema(id);
                if (version === schemaVersion) schemaRecord.value = response.data;
            } catch {
                // 接口异常由统一拦截器提示，切换父记录后不保留旧详情。
            } finally {
                if (version === schemaVersion) schemaLoading.value = false;
            }
        },
        { immediate: true }
    );
    const detailFields = computed(() => [
        { key: 'name', label: '属性名称' },
        { key: 'nameCode', label: '属性代码' },
        { key: 'requireFlag', label: '是否必填', options: requireOptions.value },
        { key: 'dataType', label: '数据类型', options: dataTypeTagOptions.value },
        { key: 'multipleFlag', label: '单/多值', options: ext_attribute_multiple.value },
        { key: 'validateType', label: '校验方式', options: validateTypeTagOptions.value },
        { key: 'minValue', label: '最小值' },
        { key: 'maxValue', label: '最大值' },
        { key: 'description', label: '描述', multiline: true },
        { key: 'remark', label: '备注', multiline: true }
    ]);
    function rowActions(row) {
        return [
            { key: 'detail', label: '详情', icon: 'View', run: () => handleDetail(row) },
            { key: 'edit', label: '修改', icon: 'Edit', run: () => handleUpdate(row) },
            {
                key: 'remove',
                label: '删除',
                icon: 'Delete',
                disabled: deleting.value,
                run: () => handleDelete(row)
            }
        ];
    }

    const tableSortColumns = computed(() => [
        {},
        ...(getColumnVisibility(0) ? [{ prop: 'id' }] : []),
        ...(getColumnVisibility(4) ? [{ prop: 'name' }] : []),
        ...(getColumnVisibility(5) ? [{ prop: 'nameCode' }] : []),
        ...(getColumnVisibility(6) ? [{ prop: 'requireFlag' }] : []),
        ...(getColumnVisibility(7) ? [{ prop: 'dataType' }] : []),
        ...(getColumnVisibility(8) ? [{ prop: 'multipleFlag' }] : []),
        ...(getColumnVisibility(9) ? [{ prop: 'validateType' }] : []),
        ...(getColumnVisibility(10) ? [{ prop: 'id' }] : []),
        ...(getColumnVisibility(20) ? [{ prop: 'remark' }] : []),
        ...(getColumnVisibility(22) ? [{ prop: 'createBy' }] : []),
        ...(getColumnVisibility(23) ? [{ prop: 'createTime' }] : []),
        ...(getColumnVisibility(24) ? [{}] : [])
    ]);
</script>

<style scoped>
    .link-text {
        font-size: 12px;
        vertical-align: baseline;
    }
</style>
