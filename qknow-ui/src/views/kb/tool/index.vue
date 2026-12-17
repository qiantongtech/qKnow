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
  @file src/views/kb/tool/index.vue
  @description Implements the kb tool index view and its page interactions.
  @author chuhongen
  @created 2026-05-07
-->

<template>
  <div ref="app-container" class="app-container">
    <el-container>
      <qt-tree
        ref="deptTreeRef"
        :deptOptions="KcOptions"
        :leftWidth="leftWidth"
        :placeholder="'请输入分类名称'"
        @node-click="handleNodeClick"
      />
      <el-main>
        <qt-wrap
          :columns="columns"
          :table-ref="tableRef"
          :config="listLayoutConfig"
        >
          <template #search>
            <qt-search-bar
              v-bind="searchStore"
              :params="queryParams"
              :config="{ form: { class: 'btn-style' } }"
              @query="handleQuery"
              @reset="resetQuery"
            />
          </template>
          <template #actions-data>
            <el-button
 v-hasPermi="['kb:tool:tool:add']"
              type="primary"
              plain
              @click="handleAdd"
              @mousedown="(e) => e.preventDefault()"
            >
              <i class="iconfont-mini icon-xinzeng mr5"></i>新增
            </el-button>
            <el-button
 v-hasPermi="['kb:tool:tool:remove']"
              type="danger"
              icon="Delete"
              plain
              :disabled="multiple || deleting"
              @click="handleDelete()"
              @mousedown="(e) => e.preventDefault()"
            >批量删除
            </el-button>
          </template>
          <template #default>
          <qt-table
            ref="tableRef"
            v-bind="tableStore"
           :columns="tableSortColumns"
>
            <template #columns>
            <el-table-column type="selection" width="55" align="center" />
            <el-table-column
              v-if="getColumnVisibility('id')"
              label="编号"
              prop="id"
              align="center"
              width="60"
              sortable="custom"
              :sort-orders="['descending', 'ascending']"
            />
            <el-table-column
              v-if="getColumnVisibility('name')"
              label="名称"
              prop="name"
              align="left"
              min-width="250"
              :show-overflow-tooltip="{ effect: 'light' }"
            >
              <template #default="scope">
                <el-link v-if="checkPermi(['kb:tool:tool:query'])" type="primary" :underline="false" @click="routeTo('/kb/tool/toolDetail', scope.row)">{{ scope.row.name || '-' }}</el-link>
            <span v-else>{{ scope.row.name || '-' }}</span>
              </template>
            </el-table-column>
            <el-table-column
              v-if="getColumnVisibility('description')"
              label="描述"
              prop="description"
              min-width="250"
              align="left"
              :show-overflow-tooltip="{ effect: 'light' }"
            >
              <template #default="scope">
                {{ scope.row.description || '-' }}
              </template>
            </el-table-column>
            <el-table-column
              v-if="getColumnVisibility('categoryName')"
              label="分类"
              prop="categoryName"
              width="160"
              align="left"
              :show-overflow-tooltip="{ effect: 'light' }"
            >
              <template #default="scope">
                {{ scope.row.categoryName || '-' }}
              </template>
            </el-table-column>
            <el-table-column
              v-if="getColumnVisibility('tags')"
              label="标签"
              prop="tags"
              align="left"
              min-width="120"
            >
              <template #default="scope">
                <div class="multiline-ellipsis">
                  <el-tag
                    v-for="(tag, tagIndex) in getTags(scope.row)"
                    :key="tagIndex"
                    size="medium"
                    class="card-tag"
                  >
                    {{ tag.name }}
                  </el-tag>
                  <span v-if="getTags(scope.row).length <= 0">-</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column
              v-if="getColumnVisibility('status')"
              label="状态"
              prop="status"
              align="center"
              width="60"
            >
              <template #default="scope">
                <div>
                  <el-switch
                    v-model="scope.row.status"
                :disabled="!checkPermi(['kb:tool:tool:edit'])"
                    :active-value="1"
                    :inactive-value="0"
                    @change="handleValidFlagChange(scope.row)"
                  ></el-switch>
                </div>
              </template>
            </el-table-column>
            <el-table-column
              v-if="getColumnVisibility('createBy')"
              label="创建人"
              align="left"
              prop="createBy"
              width="130"
            >
              <template #default="scope">
                {{ scope.row.createBy || '-' }}
              </template>
            </el-table-column>
            <el-table-column
              v-if="getColumnVisibility('createTime')"
              label="创建时间"
              align="center"
              prop="createTime"
              width="170"
              sortable="custom"
              :sort-orders="['descending', 'ascending']"
            >
              <template #default="scope">
                <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}') }}</span>
              </template>
            </el-table-column>
            <el-table-column
              v-if="getColumnVisibility(8)"
              label="操作"
              align="center"
              width="240"
              class-name="small-padding fixed-width"
              fixed="right"
            >
              <template #default="scope">
            <kb-row-actions :actions="rowActions(scope.row)" />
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
      </el-main>
    </el-container>

    <!-- 添加或修改工具管理对话框 -->
    <el-dialog class="kb-standard-dialog"
      :title="title"
      v-model="open"
      width="1000px"
      height="700px"
      :append-to="$refs['app-container']"
      draggable
    >
      <template #header>
                <span role="heading" aria-level="2" class="el-dialog__title">
                    {{ title }}
                </span>
      </template>
      <el-scrollbar max-height="600px" :noresize="true" class="only-y-scroll">
        <el-form
          ref="toolRef"
          :model="form"
          :rules="rules"
          label-width="80px"
          @submit.prevent
        >
          <el-row :gutter="20">
            <el-col :span="24">
              <el-form-item label="名称" prop="name">
                <el-input v-model="form.name" placeholder="请输入名称" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="24">
              <el-form-item label="标签" prop="tags">
                <div class="flex gap-2">
                  <el-tag
                    v-for="tag in form.items.row"
                    :key="tag"
                    closable
                    :disable-transitions="false"
                    @close="handleClose(tag)"
                  >
                    {{ tag.name }}
                  </el-tag>
                  <el-input
                    v-if="inputVisible"
                    ref="InputRef"
                    v-model="inputValue"
                    size="small"
                    @keyup.enter="handleInputConfirm"
                    @blur="handleInputConfirm"
                    class="w-20"
                  />
                  <el-button
 v-else
                    size="small"
                    @click="showInput"
                    class="button-new-tag"
                  >
                    + 添加标签
                  </el-button>
                </div>
                <!--                <el-input v-model="form.tags" placeholder="请输入标签" />-->
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="24">
              <el-form-item label="分类" prop="categoryId">
                <el-tree-select
                  v-model="form.categoryId"
                  :data="categoryOptions"
                  :props="{ value: 'id', label: 'name', children: 'children' }"
                  value-key="id"
                  placeholder="选择分类"
                  check-strictly
                  clearable
                />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="24">
              <el-form-item label="描述" prop="description">
                <el-input
                  v-model="form.description"
                  placeholder="请输入描述"
                  type="textarea"
                :rows="4"
                  maxlength="512"
                  show-word-limit
                />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="24">
              <el-form-item label="输入参数" prop="url">
                <el-button
 type="primary"
                  plain
                  @click="addItem"
                  class="button-spacing"
                >
                  <i class="iconfont-mini icon-xinzeng mr5"></i>新增
                </el-button>
                <el-table :data="form.paramList" class="table-size">
                  <el-table-column
                    label="参数名"
                    width="150"
                    align="left"
                    prop="name"
                  >
                    <template #default="scope">
                      <el-input v-model="scope.row.name" type="text" placeholder="请输入参数名" />
                    </template>
                  </el-table-column>
                  <el-table-column
                    label="数据类型"
                    width="120"
                    align="center"
                    prop="type"
                  >
                    <template #default="scope">
                      <el-select
                        v-model="scope.row.type"
                        :filterable="true"
                        placeholder="请选择类型"
                        class="table-size"
                      >
                        <el-option
                          v-for="dict in param_data_type"
                          :key="dict.value"
                          :label="dict.label"
                          :value="dict.value"
                        />
                      </el-select>
                    </template>
                  </el-table-column>
                  <el-table-column min-width="300" label="描述" align="left" prop="description">
                    <template #default="scope">
                      <el-input v-model="scope.row.description" type="text" placeholder="请输入描述" />
                    </template>
                  </el-table-column>
                  <el-table-column
                    label="是否必填"
                    width="100"
                    align="center"
                    prop="isRequired"
                  >
                    <template #default="scope">
                      <el-switch
                        v-model="scope.row.isRequired"
                        :active-value="true"
                        :inactive-value="false"
                      ></el-switch>
                    </template>
                  </el-table-column>
                  <el-table-column fixed="right" align="center" width="240" label="操作">
                    <template #default="scope">
                      <el-button
 link
                        icon="Delete"
                        size="mini"
                        type="danger"
                        plain
                        @click="deleteItem(scope.$index, scope.row)"
                      >删除
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="24">
              <el-form-item label="工具内容" prop="description">
                <div class="div-layout">

                  <div
                    class="div-layout-2"
                  >
                    <div class="tip-content">
                      <el-icon>
                        <info-filled />
                      </el-icon>
                      <span>添加 Groovy 执行脚本，Groovy 语法可以参考</span>
                      <el-button
 link
                        type="primary"
                        plain
                        @click="showGtoovyDoc"
                      >
                        <p class="p-text">官方文档</p>
                      </el-button>
                    </div>

                    <el-button
 link
                      icon="MagicStick"
                      type="primary"
                      plain
                      @click="aiGenGroovy"
                    >AI 生成</el-button>
                  </div>

                  <monaco-editor :code="form.content" ref="monacoEditor" />
                </div>

              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </el-scrollbar>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancel">取 消</el-button>
          <el-button type="primary" @click="submitForm" :loading="saving">确 定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="KbTool">
import { useQtTableParams } from '@/composables/useQtTableParams';

const saving = ref(false);

import '@/views/kb/components/standard.scss';

const selectedRows = ref([]);
const deleting = ref(false);
const canEdit = row => row.status === 0;
const canDelete = row => checkPermi(['kb:tool:tool:remove']) && canEdit(row);
function rowActions(row) {
  return [
    { key: 'debug', label: '调试', icon: 'VideoPlay', run: () => handleDebug() },
    { key: 'detail', label: '详情', icon: 'View', permission: 'kb:tool:tool:query', run: () => routeTo('/kb/tool/toolDetail', row) },
    { key: 'edit', label: '修改', icon: 'Edit', permission: 'kb:tool:tool:edit', run: () => handleUpdate(row), disabled: !canEdit(row) },
    { key: 'remove', label: '删除', icon: 'Delete', permission: 'kb:tool:tool:remove', run: () => handleDelete(row), disabled: !canDelete(row) || deleting.value }
  ];
}

import KbRowActions from '@/views/kb/components/KbRowActions.vue';
import { deleteRecords } from '@/views/kb/components/deleteRecords';
import { checkPermi } from '@/utils/permission';

import {ref} from "vue";

import {ElMessage} from "element-plus";

import {listTool, getTool, delTool, addTool, updateTool, updateMcpStatus} from '@/api/kb/tool/tool';
import {getAllList} from '@/api/kb/tool/toolCategory';
import QtTree from '@/components/QtTree';
import {categoryTree} from "@/api/kb/tool/toolCategory.js";
import MonacoEditor from './toolEditor.vue'

const {proxy} = getCurrentInstance();
const tableRef = ref(null);

// 列显隐信息
const columns = ref([
  {prop: 'id', label: '编号', hide: false},
  {prop: 'name', label: '名称', hide: false},
  {prop: 'description', label: '描述', hide: false},
  {prop: 'categoryName', label: '分类', hide: false},
  {prop: 'tags', label: '标签', hide: false},
  {prop: 'status', label: '状态', hide: false},
  {prop: 'createBy', label: '创建人', hide: false},
  {prop: 'createTime', label: '创建时间', hide: false},
  {prop: 8, label: '操作', hide: false}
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
const leftWidth = ref(300); // 初始左侧宽度
let startX = 0; // 鼠标按下时的初始位置
const KcOptions = ref(undefined);
const deptTreeRef = ref(null);
const categoryOptions = ref([]);
const monacoEditor = ref(null);

const inputValue = ref('');
const inputVisible = ref(false);
const InputRef = ref(null);
const statusDict = [
  {
    "label": "正常",
    "value": "1",
  },
  {
    "remark": "停用状态",
    "label": "停用",
    "value": "0",
  }
]

const param_data_type = [
  {
    label: '字符串',
    value: 'string'
  },
  {
    label: '整数',
    value: 'int'
  },
  {
    label: '小数',
    value: 'float'
  }
];

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    workspaceId: null,
    name: null,
    description: null,
    tags: null,
    type: null,
    source: null,
    createTime: null,
    orderByColumn: 'createTime',
    isAsc: 'descending'
  },
  rules: {
    name: [{required: true, message: '名称不能为空', trigger: 'blur'}],
    categoryId: [{required: true, message: '分类不能为空', trigger: 'blur'}]
  }
});

const {queryParams, form, rules} = toRefs(data);
const listLayoutConfig = {
  fullContent: false,
};
const searchStore = reactive({
  items: [
    { label: "名称", prop: "name", component: { is: "input", class: "el-form-input-width" } },
    { label: "状态", prop: "status", component: { is: "select", options: statusDict, class: "el-form-input-width" } },
  ],
});

function getTags(row) {
  if (!row.tags) {
    return [];
  }
  return JSON.parse(row.tags);
}

function getCategoryOptions() {
  getAllList(queryParams.value).then((response) => {
    categoryOptions.value = proxy.handleTree(response.data, 'id');
  });
}

// 删除指定的 tag
const handleClose = (tag) => {
  const index = form.value.items.row.findIndex((t) => t.name === tag.name);
  if (index !== -1) {
    form.value.items.row.splice(index, 1);
  }
};

// 显示输入框并自动聚焦
const showInput = () => {
  inputVisible.value = true;
  nextTick(() => {
    if (InputRef.value && InputRef.value.input) {
      InputRef.value.input.focus();
    }
  });
};

// 处理输入确认（回车或失去焦点）
const handleInputConfirm = () => {
  const value = inputValue.value.trim();
  if (value) {
    form.value.items.row.push({name: value});
  }
  inputVisible.value = false;
  inputValue.value = '';
};

const tableStore = reactive({
  config: {
    sort: { prop: 'orderByColumn', order: 'isAsc' },
    table: {
      stripe: true,
      defaultSort: { prop: 'createTime', order: 'descending' },
      onSelectionChange: handleSelectionChange,
    },
  },
  columns,
  func: (params) =>
    listTool(params).then((response) => ({
      data: { rows: response.data.rows, total: response.data.total },
    })),
  params: useQtTableParams(() => queryParams, true),
  events: {
    onPageCurrentChange: syncTableParams,
    onPageSizeChange: syncTableParams,
    onSortChange: syncTableParams,
  },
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
    name: null,
    description: null,
    tags: null,
    items: {
      row: []
    },
    type: null,
    source: null,
    validFlag: null,
    delFlag: null,
    createBy: null,
    creatorId: null,
    createTime: null,
    updateBy: null,
    updaterId: null,
    updateTime: null,
    remark: null,
    paramList: [],
    content:' '
  };
  proxy.resetForm('toolRef');
}

/** 搜索按钮操作 */
function handleQuery() {
  tableRef.value?.resetQuery();
}

/** 重置按钮操作 */
function resetQuery() {
  if (deptTreeRef.value) {
    deptTreeRef.value.resetTree();
  }
  queryParams.value.categoryIdList = [];
  handleQuery();
}

// 多选框选中数据
function handleSelectionChange(selection) {
  selectedRows.value = selection;
  ids.value = selection.map((item) => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

async function treeQuery() {
  await getKmcCategoryTree();
}

/** 查询部门下拉树结构 */
function getKmcCategoryTree() {
  categoryTree(queryParams.value.knowledgeBaseId).then((response) => {
    const children = response.data || [];
    KcOptions.value = [
      {
        id: 0,
        name: '工具分类',
        children,
        count: children.length,
        totalCount: children.reduce((sum, item) => sum + (item.totalCount || 0), 0)
      }
    ];
  });
}

/** 节点单击事件 */
function handleNodeClick(data) {
  let ids = [];
  collectIds(data, ids);
  queryParams.value.categoryIdList = ids;
  handleQuery();
}

function collectIds(node, ids) {
  ids.push(node.id);
  if (node.children && Array.isArray(node.children)) {
    node.children.forEach((child) => collectIds(child, ids));
  }
}

/** 新增按钮操作 */
function handleAdd() {
  reset();
  open.value = true;
  title.value = '新增工具';
}

/** 修改按钮操作 */
function handleUpdate(row) {
  if (!checkPermi(['kb:tool:tool:edit']) || !canEdit(row)) return;
  reset();
  const _id = row.id || ids.value;
  getTool(_id).then((response) => {
    form.value = response.data;
    open.value = true;
    title.value = '修改工具';

    if (form.value.tags) {
      form.value.items = {
        row: JSON.parse(form.value.tags)
      };
    } else {
      form.value.items = {
        row: []
      };
    }
    if (form.value.paramSchema) {
      form.value.paramList = JSON.parse(form.value.paramSchema);
    } else {
      form.value.paramList = [];
    }
  });
}

/** 提交按钮 */
async function submitForm() {
  if (saving.value) return;
  saving.value = true;
  try {
    await proxy.$refs['toolRef'].validate();
    form.value.content = monacoEditor.value?.getCurrentCode() ?? form.value.content;
    form.value.tags = JSON.stringify(form.value.items.row || []);
    form.value.paramSchema = JSON.stringify(form.value.paramList || []);
    const updating = form.value.id != null;
    await (updating ? updateTool(form.value) : addTool(form.value));
    proxy.$modal.msgSuccess(updating ? '修改成功' : '新增成功');
    open.value = false;
    tableRef.value?.getList();
  } catch { /* Keep the current form after validation or API errors. */ }
  finally { saving.value = false; }
}

/** 删除按钮操作 */
async function handleDelete(row) {
  if (deleting.value) return;
  deleting.value = true;
  try {
    await deleteRecords({
      rows: row ? [row] : [...selectedRows.value], canDelete,
      confirm: message => proxy.$modal.confirm(message),
      remove: ids => delTool(ids.join(',')),
      notify: message => proxy.$modal.msgWarning(message),
      noun: '工具',
      refresh: () => {
        proxy.$modal.msgSuccess('删除成功');
        tableRef.value?.elTableRef?.clearSelection();
        tableRef.value?.resetQuery();
      }
    });
  } catch {
    // The shared request interceptor displays API errors; retain the selection.
  } finally { deleting.value = false; }
}

function addItem() {
  form.value.paramList.push(itemData());
}

const itemData = () => {
  return {
    name: "",
    type: "",
    description: "",
    isRequired: false
  };
};

// 删除操作
function deleteItem(index, row) {
  if (row.id) {
    proxy.$modal
        .confirm(`是否确认删除名称为【${row.name}】的密钥？`)
        .then(() => {
          // 根据索引删除数据
          form.value.paramList.splice(index, 1);
          ids.value.push(row.id);
          // 最后一条清空不删掉
          form.value.paramList.length === 0 && form.value.paramList.push(itemData());
        })
        .catch(() => {
        });
  } else {
    // 根据索引删除数据
    form.value.paramList.splice(index, 1);
    // 最后一条清空不删掉
    form.value.tableData.length === 0 && form.value.tableData.push(itemData());
  }
}

/** 状态修改 */
function handleValidFlagChange(row) {
  if (!checkPermi(['kb:tool:tool:edit'])) return;
  let newStatus = row.status;
  let text = newStatus === 0 ? "停用" : "启用";
  const mcpId = row.id
  proxy.$modal.confirm('确认要' + text + '"' + row.name + '"工具吗?')
      .then(function () {
        return updateMcpStatus(mcpId, newStatus);
      })
      .then(() => {
        proxy.$modal.msgSuccess(text + "成功");
        handleQuery();
      })
      .catch(function () {
        row.status = newStatus === 0 ? 1 : 0;
      });
}

function showGtoovyDoc(){
  const url = "https://www.groovy-lang.org/syntax.html"
  if (!url) {
    return { code: -1, msg: "缺少url跳转地址参数" }
  }
  window.open(url, "_blank")
  return { code: 0, msg: "新标签页打开地址成功", targetUrl: url }
}

function handleDebug(){
  ElMessage({
    message: '功能正在开发中',
    type: 'warning'
  });
}

function aiGenGroovy(){
  ElMessage({
    message: '功能正在开发中',
    type: 'warning'
  });
}

/** ---------------------------------**/

function routeTo(link, row) {
  if (!checkPermi(['kb:tool:tool:query'])) return;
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

treeQuery();
getCategoryOptions();

// 排序列顺序与实际显示的自定义列一致。
const tableSortColumns = computed(() => [
  {},
  ...(getColumnVisibility('id') ? [{ prop: "id" }] : []),
  ...(getColumnVisibility('name') ? [{ prop: "name" }] : []),
  ...(getColumnVisibility('description') ? [{ prop: "description" }] : []),
  ...(getColumnVisibility('categoryName') ? [{ prop: "categoryName" }] : []),
  ...(getColumnVisibility('tags') ? [{ prop: "tags" }] : []),
  ...(getColumnVisibility('status') ? [{ prop: "status" }] : []),
  ...(getColumnVisibility('createBy') ? [{ prop: "createBy" }] : []),
  ...(getColumnVisibility('createTime') ? [{ prop: "createTime" }] : []),
  ...(getColumnVisibility(8) ? [{}] : [])
]);
</script>

<style lang="scss" scoped>
.gap-2 {
  gap: 0.5rem;
}

.flex {
  display: flex;
}

.card-tag {
  margin: 2px;
}

.multiline-ellipsis {
  display: -webkit-box;
  -webkit-line-clamp: 2; /* 限制为2行 */
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.el-main {
  padding: 2px 0px;
}
.tip-content {
  display: flex;
  gap: 2px;
  color: #888;
  font-size: 12px;
  line-height: 1.5;
  align-items: center;
}
/* 外层容器限制横向溢出隐藏 */
.only-y-scroll :deep(.el-scrollbar__wrap) {
  overflow-x: hidden !important;
  overflow-y: auto;
}
/* 隐藏横向滚动条DOM节点 */
.only-y-scroll :deep(.el-scrollbar__bar.is-horizontal) {
  display: none !important;
}
.only-y-scroll :deep(.el-scrollbar__bar.is-vertical) {
  right: -6px !important;
  border-radius: 3px;
  background: rgba(0,0,0,0.05);
}
</style>

<style scoped>
.button-spacing {
  margin-bottom: 15px;
}

.table-size {
  width: 100%;
}

.div-layout {
  height: 400px;
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 100%;
}

.div-layout-2 {
  height: 3vh;
  display: flex;
  width: 100%;
  flex-direction: row;
  align-items: center;
  justify-content: space-between;
}

.p-text {
  font-size: 12px;
}
</style>
