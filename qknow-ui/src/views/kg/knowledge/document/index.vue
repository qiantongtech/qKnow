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
  @file src/views/kg/knowledge/document/index.vue
  @description Implements the kg knowledge document index view and its page interactions.
  @author chuhongen
  @created 2026-05-07
-->

<template>
  <div ref="app-container" class="app-container">
    <qt-guide-tip tip-id="kg/knowledge/document.list" />
    <el-container>
      <!-- 左侧可调整的部分 -->
      <qt-tree
        :deptOptions="KcOptions"
        :leftWidth="leftWidth"
        :placeholder="'请输入分类名称'"
        ref="deptTreeRef"
        @node-click="handleNodeClick"
      />
      <el-main>
        <qt-wrap :columns="columns" :table-ref="tableRef">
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
              v-hasPermi="['kg:knowledge:document:add']"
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
              icon="Delete"
              @mousedown="(e) => e.preventDefault()"
              @click="handleBatchDelete"
              :disabled="!selectedRows.length || deleting"
              :loading="deleting"
              v-hasPermi="['kg:knowledge:document:remove']"
            >
              批量删除
            </el-button>
            <el-button
              v-hasPermi="['kg:knowledge:document:add']"
              type="primary"
              plain
              icon="Refresh"
              @click="showStorageSync"
              @mousedown="(e) => e.preventDefault()"
            >
              数据同步
            </el-button>
          </template>
          <qt-table ref="tableRef" v-bind="tableStore" :columns="tableSortColumns">
            <template #columns>
              <el-table-column type="selection" width="55" align="center" />
              <el-table-column
                v-if="getColumnVisibility(1)"
                label="编号"
                prop="id"
                sortable="custom"
                width="60"
                align="center"
              />
              <el-table-column
                v-if="getColumnVisibility(2)"
                label="文件名称"
                prop="name"
                :show-overflow-tooltip="{ effect: 'light' }"
                min-width="250"
                align="left"
              >
                <template #default="scope">
                  <div class="file-name-cell">
                    <img
                      v-if="getFileType(scope.row.name)"
                      :src="getFileType(scope.row.name)"
                      class="file-type-icon"
                    />
                    <el-link
                      v-if="checkPermi(['kg:knowledge:document:query'])"
                      type="primary"
                      :underline="false"
                      class="file-name-text"
                      @click="handleDetail(scope.row)"
                    >
                      {{ scope.row.name || "-" }}
                    </el-link>
                    <span v-else class="file-name-text">{{ scope.row.name || "-" }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column
                v-if="getColumnVisibility(3)"
                label="文件描述"
                prop="description"
                :show-overflow-tooltip="{ effect: 'light' }"
                min-width="250"
                align="left"
              >
                <template #default="scope">
                  {{ scope.row.description || "-" }}
                </template>
              </el-table-column>
              <el-table-column
                v-if="getColumnVisibility(4)"
                label="分类"
                align="left"
                prop="categoryName"
                width="120px"
                :show-overflow-tooltip="{ effect: 'light' }"
              >
                <template #default="scope">
                  {{ scope.row.categoryName || "-" }}
                </template>
              </el-table-column>
              <el-table-column
                v-if="getColumnVisibility(10)"
                label="文件类型"
                align="center"
                prop="fileType"
                width="140px"
              >
                <template #default="scope">
                  <qt-dict-tag :options="kmc_file_type" :value="scope.row.fileType || 'text'" />
                </template>
              </el-table-column>
              <el-table-column
                v-if="getColumnVisibility(5)"
                label="文件大小"
                align="center"
                prop="fileSize"
                width="100"
              >
                <template #default="scope">
                  {{ scope.row.fileSize == null ? "-" : scope.row.fileSize + " MB" }}
                </template>
              </el-table-column>
              <el-table-column
                v-if="getColumnVisibility(6)"
                label="备注"
                prop="remark"
                :show-overflow-tooltip="{ effect: 'light' }"
                min-width="250"
                align="left"
              >
                <template #default="scope">
                  {{ scope.row.remark || "-" }}
                </template>
              </el-table-column>
              <el-table-column
                v-if="getColumnVisibility(7)"
                label="创建人"
                prop="createBy"
                width="80"
                align="center"
              >
                <template #default="scope">
                  {{ scope.row.createBy || "-" }}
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
                  <span>{{ parseTime(scope.row.createTime, "{y}-{m}-{d} {h}:{i}") }}</span>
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
                  <el-button
                    v-track="{
                      type: 'preview',
                      documentId: scope.row.id,
                      module: 'kg',
                    }"
                    link
                    type="primary"
                    icon="view"
                    @click="previewRefactoring(scope.row)"
                  >
                    预览
                  </el-button>
                  <el-button
                    v-track="{
                      type: 'download',
                      documentId: scope.row.id,
                      module: 'kg',
                    }"
                    link
                    type="primary"
                    icon="download"
                    @click="handleDownload(scope.row)"
                  >
                    下载
                  </el-button>
                  <QtRowActions :actions="rowActions(scope.row)" menu-only />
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
      </el-main>
    </el-container>

    <!-- 添加或修改知识文件对话框 -->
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
        ref="documentRef"
        :model="form"
        :rules="rules"
        label-width="80px"
        @submit.prevent
        v-loading="formLoading"
        :disabled="saving || formLoading"
      >
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="知识分类" prop="categoryId">
              <el-tree-select
                v-model="form.categoryId"
                :data="KcOptions"
                :props="{ value: 'id', label: 'name', children: 'children' }"
                value-key="id"
                placeholder="请选择知识分类"
                check-strictly
                @change="handleTypeChange"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="文件类型" prop="fileType">
              <el-radio-group v-model="form.fileType">
                <el-radio v-for="item in kmc_file_type" :key="item.value" :value="item.value">
                  {{ item.label }}
                </el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <!--            <el-col :span="12">-->
          <!--              <el-form-item label="文件名称" prop="name">-->
          <!--                <el-input v-model="form.name" placeholder="请输入文件名称" />-->
          <!--              </el-form-item>-->
          <!--            </el-col>-->
          <el-col :span="24">
            <el-form-item label="文件路径" prop="path">
              <qt-file-drag-upload
                v-model="form.path"
                :fileName="form.name"
                :fileSize="15"
                :fileType="
                  form.fileType === 'json'
                    ? ['json', 'jsonl']
                    : [
                        'txt',
                        'pdf',
                        'html',
                        'xlsx',
                        'xls',
                        'docx',
                        'csv',
                        'md',
                        'mdx',
                        'htm',
                        'markdown',
                      ]
                "
                @update:fileName="updateFormFileName"
                @delete:index="handleDeleteFile"
              ></qt-file-drag-upload>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="文件描述" prop="description">
              <el-input
                v-model="form.description"
                type="textarea"
                placeholder="请输入文件描述"
                maxlength="1024"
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
          <el-button type="primary" @click="submitForm" :loading="saving" :disabled="formLoading">
            确 定
          </el-button>
        </div>
      </template>
    </el-dialog>
    <QtRecordDetail
      ref="recordDetailRef"
      title="知识文件详情"
      :fields="detailFields"
      permission="kg:knowledge:document:query"
    />
  </div>
</template>

<script setup name="Document">
import { useRecordDelete } from "@/composables/useRecordDelete";
import QtRecordDetail from "@/components/QtRecordDetail/index.vue";
import QtRowActions from "@/components/QtRowActions/index.vue";
import { checkPermi } from "@/utils/permission";
import { useQtTableParams } from "@/composables/useQtTableParams";

import { ref } from "vue";

import { ElMessage } from "element-plus";

import QtTree from "@/components/QtTree";
import {
  getFileTypes,
  listDocument,
  getDocument,
  delDocument,
  addDocument,
  updateDocument,
} from "@/api/kg/knowledge/document";
import { filePreview } from "@/utils/kkFileView.js";
import { getFileFormat } from "@/utils/app/chat/chat.js";
import QtFileDragUpload from "@/components/QtFileDragUpload/index.vue";
import word from "@/assets/modules/ai/images/office/word-document.png";
import excel from "@/assets/modules/ai/images/office/excel-document.png";
import pdf from "@/assets/modules/ai/images/office/pdf-document.png";
import ppt from "@/assets/modules/ai/images/office/powerpoint-document.png";
import tet from "@/assets/modules/ai/images/office/text-document.png";
import defaultOffice from "@/assets/modules/ai/images/office/default-document.png";
import json from "@/assets/modules/ai/images/office/json-document.png";
import jsonl from "@/assets/modules/ai/images/office/jsonl-document.png";

const { proxy } = getCurrentInstance();
const { kmc_file_type } = proxy.useDict("kmc_file_type");

const deptTreeRef = ref(null);
const tableRef = ref(null);

const searchStore = reactive({
  items: [
    {
      label: "文件名称",
      prop: "name",
      component: { is: "input", placeholder: "请输入文件名称", class: "el-form-input-width" },
    },
    {
      label: "文件类型",
      prop: "fileType",
      component: {
        is: "select",
        options: kmc_file_type,
        filterable: true,
        placeholder: "请选择文件类型",
        class: "el-form-input-width",
      },
    },
  ],
});

// 列显隐信息
const columns = ref([
  { key: 1, prop: "id", label: "编号", hide: false },
  { key: 2, prop: "name", label: "文件名称", hide: false },
  { key: 3, prop: "description", label: "文件描述", hide: false },
  { key: 4, prop: "categoryName", label: "分类", hide: false },
  { key: 10, prop: "fileType", label: "文件类型", hide: false },
  { key: 5, prop: "fileSize", label: "文件大小", hide: false },
  { key: 6, prop: "remark", label: "备注", hide: false },
  { key: 7, prop: "createBy", label: "创建人", hide: false },
  { key: 8, prop: "createTime", label: "创建时间", hide: false },
  { key: 9, prop: "actions", label: "操作", hide: false },
]);

const getColumnVisibility = (key) => {
  const column = columns.value.find((col) => col.key === key);
  if (!column) return true;
  return !column.hide;
};

const open = ref(false);
const openDetail = ref(false);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const title = ref("");
const router = useRouter();

const leftWidth = ref(300); // 初始左侧宽度
const isResizing = ref(false); // 判断是否正在拖拽
let startX = 0; // 鼠标按下时的初始位置
const kcName = ref("");
const KcOptions = ref(undefined);
const selectedNodeId = ref(null);
const selectedNodeName = ref(null);

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    categoryId: null,
    categoryName: null,
    id: null,
    name: null,
    fileType: null,
    orderByColumn: "createTime",
    isAsc: "descending",
  },
  rules: {
    categoryId: [{ required: true, message: "知识分类不能为空", trigger: "blur" }],
    name: [{ required: true, message: "文件名称不能为空", trigger: "blur" }],
    path: [{ required: true, message: "文件路径不能为空", trigger: "blur" }],
    fileType: [{ required: true, message: "文件类型不能为空", trigger: "blur" }],
  },
});

const { queryParams, form, rules } = toRefs(data);

const tableStore = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      rowKey: "id",
      defaultSort: { prop: "createTime", order: "descending" },
      onSelectionChange: handleSelectionChange,
    },
  },
  columns,
  func: listDocument,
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

/** 查询部门下拉树结构 */
function getCategoryTree() {
  getFileTypes().then((response) => {
    KcOptions.value = [
      {
        id: 0,
        name: "知识分类",
        children: response.data,
        count: response.data.length,
        totalCount: response.data.reduce((sum, item) => sum + item.totalCount, 0),
      },
    ];
  });
}

/** 递归查找选中的节点 */
const findNodeById = (nodes, id) => {
  for (let node of nodes) {
    if (node.id === id) {
      return node;
    }
    if (node.children) {
      const found = findNodeById(node.children, id);
      if (found) return found;
    }
  }
  return null;
};

/** 节点单击事件 */
function handleNodeClick(data) {
  let ids = [];
  collectIds(data, ids);
  queryParams.value.ids = ids;
  handleQuery();
}

function collectIds(node, ids) {
  ids.push(node.id);
  if (node.children && Array.isArray(node.children)) {
    node.children.forEach((child) => collectIds(child, ids));
  }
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
    categoryId: null,
    categoryName: null,
    name: [],
    // name: null,
    path: null,
    description: null,
    fileType: "text",
    validFlag: null,
    delFlag: null,
    createBy: null,
    creatorId: null,
    createTime: null,
    updateBy: null,
    updaterId: null,
    updateTime: null,
    remark: null,
  };
  proxy.resetForm("documentRef");
}

/** 搜索按钮操作 */
function handleQuery() {
  queryParams.value.pageNum = 1;
  tableStore.config.pagination = {
    ...tableStore.config.pagination,
    params: { pageNum: 1, pageSize: queryParams.value.pageSize || 10 },
  };
  tableRef.value?.resetQuery();
}

/** 重置按钮操作 */
function resetQuery() {
  console.log("1-----", deptTreeRef.value);
  if (deptTreeRef.value) {
    deptTreeRef.value?.resetTree();
  }
  //不重置知识库id
  selectedNodeId.value = null;
  selectedNodeName.value = null;
  form.value.categoryId = null;
  queryParams.value.categoryId = undefined;
  queryParams.value.ids = undefined;
  kcName.value = "";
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
  if (!checkPermi(["kg:knowledge:document:add"])) return;
  formVersion++;
  formLoading.value = false;
  reset();

  open.value = true;
  title.value = "新增知识文件";
}

/** 打开第三方存储数据同步页面 */
function showStorageSync() {
  router.push("/kg/knowledge/document/storageSync");
}

/** 修改按钮操作 */
async function handleUpdate(row) {
  if (!checkPermi(["kg:knowledge:document:edit"])) return;
  reset();
  const version = ++formVersion;
  open.value = true;
  title.value = "修改知识文件";
  formLoading.value = true;
  try {
    const response = await getDocument(row.id);
    if (version !== formVersion) return;
    form.value = { ...response.data };
    form.value.fileType = response.data.fileType || "text";
    form.value.name = String(response.data.name || "").split(",");
  } catch {
    if (version === formVersion) open.value = false;
  } finally {
    if (version === formVersion) formLoading.value = false;
  }
}

// 处理文件删除
const handleDeleteFile = (index) => {
  // 从form.name数组中删除对应索引的文件名
  if (Array.isArray(form.value.name)) {
    form.value.name.splice(index, 1);
  }
};

/** 提交按钮 */
async function submitForm() {
  if (saving.value || formLoading.value || !open.value) return;
  if (!checkPermi(["kg:knowledge:document:" + (form.value.id != null ? "edit" : "add")])) return;
  saving.value = true;
  try {
    if (!(await proxy.$refs["documentRef"].validate().catch(() => false))) return;

    const payload = {
      ...form.value,
      name: Array.isArray(form.value.name) ? form.value.name.join(",") : form.value.name,
    };
    const editing = payload.id != null;
    await (editing ? updateDocument(payload) : addDocument(payload));
    proxy.$modal.msgSuccess(editing ? "修改成功" : "新增成功");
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

const handleTypeChange = (value) => {
  const selectedNode = findNodeById(KcOptions.value, value);
  if (selectedNode) {
    form.value.categoryName = selectedNode.name;
  }
};

const updateFormFileName = (newValue) => {
  form.value.name.push(newValue);
};

const startResize = (event) => {
  isResizing.value = true;
  startX = event.clientX;
  // 使用 requestAnimationFrame 减少重绘频率
  document.addEventListener("mousemove", updateResize);
  document.addEventListener("mouseup", stopResize);
};

const updateResize = (event) => {
  if (isResizing.value) {
    const delta = event.clientX - startX; // 计算鼠标移动距离
    leftWidth.value += delta; // 修改左侧宽度
    startX = event.clientX; // 更新起始位置
    // 使用 requestAnimationFrame 来减少页面重绘频率
    requestAnimationFrame(() => {});
  }
};

const stopResize = () => {
  isResizing.value = false;
  document.removeEventListener("mousemove", updateResize);
  document.removeEventListener("mouseup", stopResize);
};

// 文件类型图标映射
const fileImg = {
  doc: word,
  docx: word,
  xlsx: excel,
  xls: excel,
  ppt: ppt,
  pptx: ppt,
  pdf: pdf,
  txt: tet,
  json: json,
  jsonl: jsonl,
};

// 获取文件图标
const getFileType = (name) => {
  return fileImg[getFileFormat(name)] || defaultOffice;
};

function handleDownload(row) {
  if (row.path === "") {
    proxy.$modal.msgError("没有文件");
  } else {
    let path = import.meta.env.VITE_APP_BASE_API + "/profile" + row.path;
    fetch(path) // 使用 fetch 获取文件数据
      .then((response) => response.blob()) // 将文件数据转换为 Blob
      .then((blob) => {
        const link = document.createElement("a");
        const url = URL.createObjectURL(blob); // 创建 Blob URL
        link.href = url;
        link.setAttribute("download", row.name || "下载文件"); // 设置文件名
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
        URL.revokeObjectURL(url); // 释放 Blob URL
      })
      .catch(() => {
        proxy.$modal.msgError("文件下载失败");
      });
  }
}

function previewRefactoring(row) {
  let path = import.meta.env.VITE_APP_BASE_API + "/profile" + row.path;
  filePreview(path);
}

onMounted(() => {
  getCategoryTree();
});

// 排序列顺序与实际显示的自定义列一致。
const tableSortColumns = computed(() => [
  {},
  ...(getColumnVisibility(1) ? [{ prop: "id" }] : []),
  ...(getColumnVisibility(2) ? [{ prop: "name" }] : []),
  ...(getColumnVisibility(3) ? [{ prop: "description" }] : []),
  ...(getColumnVisibility(4) ? [{ prop: "categoryName" }] : []),
  ...(getColumnVisibility(10) ? [{ prop: "fileType" }] : []),
  ...(getColumnVisibility(5) ? [{ prop: "fileSize" }] : []),
  ...(getColumnVisibility(6) ? [{ prop: "remark" }] : []),
  ...(getColumnVisibility(7) ? [{ prop: "createBy" }] : []),
  ...(getColumnVisibility(8) ? [{ prop: "createTime" }] : []),
  ...(getColumnVisibility(9) ? [{}] : []),
]);

const selectedRows = ref([]);

const recordDetailRef = ref(null);

const detailFields = computed(() => [
  { key: "id", label: "编号" },
  { key: "name", label: "文件名称" },
  { key: "description", label: "文件描述", multiline: true },
  { key: "categoryName", label: "知识分类" },
  { key: "fileType", label: "文件类型", options: kmc_file_type.value },
  { key: "path", label: "文件路径", multiline: true },
  { key: "remark", label: "备注", multiline: true },
]);
function handleDetail(row) {
  recordDetailRef.value?.show(row, getDocument);
}
function rowActions(row) {
  return [
    {
      key: "detail",
      label: "详情",
      icon: "View",
      permission: "kg:knowledge:document:query",
      run: () => handleDetail(row),
    },
    {
      key: "edit",
      label: "修改",
      icon: "Edit",
      permission: "kg:knowledge:document:edit",
      run: () => handleUpdate(row),
    },
    {
      key: "remove",
      label: "删除",
      icon: "Delete",
      permission: "kg:knowledge:document:remove",
      disabled: deleting.value,
      run: () => handleDelete(row),
    },
  ];
}

const saving = ref(false);
const formLoading = ref(false);
let formVersion = 0;
watch(
  open,
  (value) => {
    if (!value) formVersion++;
  },
  { flush: "sync" }
);

const { deleting, removeRows } = useRecordDelete({
  proxy,
  permission: "kg:knowledge:document:remove",
  noun: "知识文件",
  remove: (ids) => delDocument(ids),

  canDelete: () => true,

  refresh: () => {
    selectedRows.value = [];
    ids.value = [];
    getCategoryTree();
    handleQuery();
  },
});
</script>

<style scoped lang="scss">
:deep(.selectlist .el-tag.el-tag--info) {
  background: #f3f8ff !important;
  border: 0px solid #6ba7ff !important;
  color: var(--qt-element-fixed-tag-text) !important;
}

.left-pane {
  background-color: var(--qt-surface-background);
  overflow: hidden;
  transition: width 0s; /* 可以根据需要调整过渡时间 */
}

.resize-bar {
  cursor: ew-resize;
  background-color: var(--qt-page-background);
  height: 86vh;
  display: flex;
  align-items: center;
  justify-content: center;
}

.resize-handle-sx {
  width: 15px;
  text-align: center;
  //   cursor:pointer
}

//.zjsx {
//  display: inline-block;
//  width: 5px;
//  height: 50px;
//  border-left: 1px solid #ccc;
//  border-right: 1px solid #ccc;
//}

.el-main {
  padding: 2px 0px;
  // box-shadow: 1px 1px 3px rgba(0, 0, 0, .2);
}

.el-aside {
  padding: 2px 0px;
  margin-bottom: 0px;
  background-color: var(--qt-page-background);
}

.custom-tree-node {
  display: flex;
  align-items: center;
}

.treelable {
  margin-left: 5px;
}

.zjiconimg {
  font-size: 12px;
}

.colorxz {
  color: #358cf3;
}

.colorwxz {
  color: #afd1fa;
}

.iconimg {
  font-size: 15px;
}

//上传附件样式调整
// .el-upload-list{
//    display: flex;
// }
:deep(.el-upload-list__item) {
  width: 100%;
  height: 25px;
}

.filecont {
  height: 100%;
}
:deep(.el-dialog .el-dialog__body) {
  height: 100% !important;
  //padding: 10px !important;
}
.mr0 {
  margin-right: 0px !important;
}
.card-button-group {
  display: flex;
  flex-direction: column;
  button {
    margin-left: 0;
  }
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

.file-name-cell {
  display: flex;
  align-items: center;
  gap: var(--qt-space-2);

  .file-type-icon {
    width: 20px;
    height: 20px;
    flex-shrink: 0;
  }

  .file-name-text {
    overflow: hidden;
    text-overflow: ellipsis;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    word-break: break-all;
    line-height: 1.5em;
    max-height: 3em;
  }
}
</style>
