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
        <qt-wrap
          :columns="columns"
          :table-ref="tableRef"
          :config="{ fullContent: false, search: true, }"
        >
        <template #search>
        <div v-show="showSearch" class="pagecont-top">
            <qt-search-bar
              v-bind="searchStore"
              v-model:params="queryParams"
              :config="{ form: { class: 'btn-style' } }"
              @query="handleQuery"
              @reset="resetQuery"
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
        </div>
        </template>
        <template #actions-data>
            <el-button
              v-hasPermi="['ext:extSchemaRelation:relation:add']"
              type="primary"
              plain
              @click="handleAdd"
              @mousedown="(e) => e.preventDefault()"
            >
                <i class="iconfont-mini icon-xinzeng mr5"></i>新增
            </el-button>
            <el-button
              type="danger"
              plain
              :disabled="ids.length == 0"
              @click="handleDel"
              @mousedown="(e) => e.preventDefault()"
            >
                <i class="iconfont-mini icon-shanchu-huise mr5"></i>删除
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
            <qt-table
              ref="tableRef"
              v-bind="tableStore"
             :columns="tableSortColumns"
>
                <template #columns>
                <!--        <el-table-column type="selection" width="55" align="center" />-->
                <el-table-column type="selection" :selectable="selectable" width="55" />
                <el-table-column
                  v-if="getColumnVisibility(0)"
                  width="80"
                  label="编号"
                  sortable="custom"
                  :sort-orders="['descending', 'ascending']"
                  align="center"
                  prop="id"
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
                  align="left"
                  prop="relation"
                  :show-overflow-tooltip="{ effect: 'light' }"
                >
                    <template #default="scope">
                        {{ scope.row.relation || '-' }}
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
                  width="250"
                  align="left"
                  prop="description"
                  :show-overflow-tooltip="{ effect: 'light' }"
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
                  v-if="getColumnVisibility(6)"
                  label="创建人"
                  align="center"
                  prop="createBy"
                >
                    <template #default="scope">
                        {{ scope.row.createBy || '-' }}
                    </template>
                </el-table-column>
                <el-table-column
                  v-if="getColumnVisibility(7)"
                  label="创建时间"
                  align="center"
                  prop="createTime"
                  width="180"
                  sortable="custom"
                  :sort-orders="['descending', 'ascending']"
                >
                    <template #default="scope">
                        <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}') }}</span>
                    </template>
                </el-table-column>
                <el-table-column
                  v-if="getColumnVisibility(14)"
                  label="备注"
                  width="200"
                  align="left"
                  prop="remark"
                  :show-overflow-tooltip="{ effect: 'light' }"
                >
                    <template #default="scope">
                        {{ scope.row.remark || '-' }}
                    </template>
                </el-table-column>
                <el-table-column
                  v-if="getColumnVisibility(15)"
                  label="操作"
                  align="center"
                  class-name="small-padding fixed-width"
                  fixed="right"
                  width="200"
                >
                    <template #default="scope">
                        <el-button
                          v-hasPermi="['ext:extSchemaRelation:relation:edit']"
                          link
                          type="primary"
                          icon="Edit"
                          @click="handleUpdate(scope.row)"
                        >修改</el-button>
                        <el-button
                          v-hasPermi="['ext:extSchemaRelation:relation:remove']"
                          link
                          type="danger"
                          icon="Delete"
                          @click="handleDelete(scope.row)"
                        >删除</el-button>
                        <!--            <el-button link type="primary" icon="view" @click="handleDetail(scope.row)"-->
                        <!--                       v-hasPermi="['ext:extSchemaRelation:relation:edit']">详情</el-button>-->
                        <!--            <el-button link type="primary" icon="view" @click="routeTo('/ext/extSchemaRelation/relationDetail',scope.row)"-->
                        <!--                       v-hasPermi="['ext:extSchemaRelation:relation:edit']">复杂详情</el-button>-->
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
        >
            <template #header="{ close, titleId, titleClass }">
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

        <!-- 关系配置详情对话框 -->
        <el-dialog
          :title="title"
          v-model="openDetail"
          width="800px"
          :append-to="$refs['app-container']"
          draggable
        >
            <template #header="{ close, titleId, titleClass }">
                <span role="heading" aria-level="2" class="el-dialog__title">
                    {{ title }}
                </span>
            </template>
            <el-form ref="relationRef" :model="form" label-width="80px">
                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item label="工作区id" prop="workspaceId">
                            <div>
                                {{ form.workspaceId }}
                            </div>
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="起点概念id" prop="startSchemaId">
                            <div>
                                {{ form.startSchemaId }}
                            </div>
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item label="关系" prop="relation">
                            <div>
                                {{ form.relation }}
                            </div>
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="终点概念id" prop="endSchemaId">
                            <div>
                                {{ form.endSchemaId }}
                            </div>
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item label="是否可逆" prop="inverseFlag">
                            <div>
                                {{ form.inverseFlag }}
                            </div>
                        </el-form-item>
                    </el-col>
                    <el-col :span="24">
                        <el-form-item label="备注" prop="remark">
                            <div>
                                {{ form.remark }}
                            </div>
                        </el-form-item>
                    </el-col>
                </el-row>
            </el-form>
            <template #footer>
                <div class="dialog-footer">
                    <el-button size="mini" @click="cancel">关 闭</el-button>
                </div>
            </template>
        </el-dialog>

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
                <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
                <template #tip>
                    <div class="el-upload__tip text-center">
                        <div class="el-upload__tip">
                            <el-checkbox
                              v-model="upload.updateSupport"
                            />是否更新已经存在的关系配置数据
                        </div>
                        <span>仅允许导入xls、xlsx格式文件。</span>
                        <el-link
                          type="primary"
                          :underline="false"
                          @click="importTemplate"
                          class="link-text"
                        >下载模板</el-link>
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
import { useQtTableParams } from '@/composables/useQtTableParams';

    import moment from 'moment';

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
        { prop: 6, label: '创建人', hide: false },
        { prop: 7, label: '创建时间', hide: false },
        { prop: 14, label: '备注', hide: false },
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
    const showSearch = ref(true);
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
        func: (params) => listRelation(params).then((response) => ({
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
    function handleDel() {
        // 多选删除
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

    const getLabelByValue = (value) => {
        const selectedOption = selectOptions.value.find((item) => item.value === value);
        return selectedOption ? selectedOption.label : '';
    };

    const relationDescriptionMap = {
        '人物|创作|歌曲': '表示人物创作歌曲，用于记录创作者与音乐作品之间的创作关系。',
        '人物|所属|国家': '表示人物所属国家，用于描述人物与国家之间的归属关系。',
        '城市|所属|国家': '表示城市所属国家，用于建立城市与国家之间的行政归属关系。',
        '企业|所属|城市': '表示企业所属城市，用于说明企业注册、办公或经营所在地。',
        '器械|使用|材料': '表示器械使用材料，用于描述器械制造或组成所依赖的材料。',
        '器械|具有|功能': '表示器械具有功能，用于说明器械具备的能力或用途。',
        '器械|属于|器械类别': '表示器械属于某一器械类别，用于对器械进行分类管理。',
        '歌曲|所属|人物': '表示歌曲所属人物，用于关联歌曲与演唱者、作者或相关人物。',
        '功能|使用|器械': '表示功能使用器械，用于描述实现某项功能所依赖的器械。',
        '角色|所属|人物': '表示角色所属人物，用于关联角色与对应人物主体。',
        '企业|所属|用户': '表示企业所属用户，用于描述企业与平台用户之间的归属关系。'
    };

    function getRelationDescription(row) {
        const startName = getLabelByValue(row.startSchemaId);
        const endName = getLabelByValue(row.endSchemaId);
        const key = [startName, String(row.relation || '').trim(), endName].join('|');
        return relationDescriptionMap[key] || '-';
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
        tableRef.value?.resetQuery();
    }

    /** 重置按钮操作 */
    function resetQuery() {
        queryParams.value.startSchemaId = null;
        queryParams.value.endSchemaId = null;
        tableRef.value?.resetQuery();
    }

    // 多选框选中数据
    function handleSelectionChange(selection) {
        ids.value = selection.map((item) => item.id);
        single.value = selection.length != 1;
        multiple.value = !selection.length;
    }

    /** 新增按钮操作 */
    function handleAdd() {
        reset();
        open.value = true;
        title.value = '新增关系配置';
    }

    /** 修改按钮操作 */
    function handleUpdate(row) {
        reset();
        const _id = row.id || ids.value;
        getRelation(_id).then((response) => {
            form.value = response.data;
            open.value = true;
            title.value = '修改关系配置';
        });
    }

    /** 详情按钮操作 */
    function handleDetail(row) {
        reset();
        const _id = row.id || ids.value;
        getRelation(_id).then((response) => {
            form.value = response.data;
            openDetail.value = true;
            title.value = '关系配置详情';
        });
    }

    /** 提交按钮 */
    function submitForm() {
        proxy.$refs['relationRef'].validate((valid) => {
            if (valid) {
                if (form.value.createTime != null) {
                    form.value.createTime = moment(form.value.createTime).format(
                        'YYYY-MM-DD HH:mm:ss'
                    );
                }
                if (form.value.updateTime != null) {
                    form.value.updateTime = moment(form.value.updateTime).format(
                        'YYYY-MM-DD HH:mm:ss'
                    );
                }
                if (form.value.id != null) {
                    updateRelation(form.value)
                        .then((response) => {
                            proxy.$modal.msgSuccess('修改成功');
                            open.value = false;
                            tableRef.value?.getList();
                        })
                        .catch((error) => {});
                } else {
                    addRelation(form.value)
                        .then((response) => {
                            proxy.$modal.msgSuccess('新增成功');
                            open.value = false;
                            tableRef.value?.getList();
                        })
                        .catch((error) => {});
                }
            }
        });
    }

    /** 删除按钮操作 */
    function handleDelete(row) {
        const _ids = row.id || ids.value;
        proxy.$modal
            .confirm('是否确认删除关系配置编号为"' + _ids + '"的数据项？')
            .then(function () {
                return delRelation(_ids);
            })
            .then(() => {
                tableRef.value?.getList();
                proxy.$modal.msgSuccess('删除成功');
            })
            .catch(() => {});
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
  ...(getColumnVisibility(0) ? [{ prop: "id" }] : []),
  ...(getColumnVisibility(2) ? [{ prop: "startSchemaId" }] : []),
  ...(getColumnVisibility(3) ? [{ prop: "relation" }] : []),
  ...(getColumnVisibility(4) ? [{ prop: "endSchemaId" }] : []),
  ...(getColumnVisibility(8) ? [{ prop: "description" }] : []),
  ...(getColumnVisibility(5) ? [{ prop: "inverseFlag" }] : []),
  ...(getColumnVisibility(6) ? [{ prop: "createBy" }] : []),
  ...(getColumnVisibility(7) ? [{ prop: "createTime" }] : []),
  ...(getColumnVisibility(14) ? [{ prop: "remark" }] : []),
  ...(getColumnVisibility(15) ? [{}] : [])
]);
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
