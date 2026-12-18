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
  @file src/views/kmc/kmcDocument/index.vue
  @description Implements the kmc kmcDocument index view and its page interactions.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
  <div ref="app-container" class="app-container">
    <qt-guide-tip tip-id="kmc/kmcDocument.list" />
    <el-container>
      <qt-tree
        ref="deptTreeRef"
        :deptOptions="categoryTree"
        :leftWidth="300"
        placeholder="请输入分类名称"
        @node-click="handleNodeClick"
      />
      <el-main>
        <qt-wrap :columns="columns" :table-ref="tableRef">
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
              v-hasPermi="['kmcDocument:kmcDocument:document:add']"
              type="primary"
              plain
              @click="handleAdd"
            >
              <i class="iconfont-mini icon-xinzeng mr5"></i>
              新增
            </el-button>
            <el-button
              v-hasPermi="['kmcDocument:kmcDocument:document:remove']"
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
              v-hasPermi="['kmcDocument:kmcDocument:document:export']"
              type="warning"
              plain
              :disabled="!selectedRows.length"
              @click="handleSegmentExport"
            >
              <i class="iconfont-mini icon-daochu mr5"></i>
              导出
            </el-button>
            <el-button
              v-hasPermi="['kmcDocument:kmcDocument:document:export']"
              type="primary"
              plain
              icon="Refresh"
              @click="showStorageSync"
            >
              数据同步
            </el-button>
          </template>
          <qt-table
            ref="tableRef"
            :columns="columns"
            :data="documentList"
            :loading="loading"
            :total="total"
            :refresh="getList"
            v-model:page="queryParams.pageNum"
            v-model:limit="queryParams.pageSize"
            stripe
            row-key="id"
            :default-sort="{ prop: 'createTime', order: 'descending' }"
            @selection-change="handleSelectionChange"
            @sort-change="handleSortChange"
            @pagination="getList"
          >
            <template #name="{ row }">
              <div class="file-name-cell">
                <img :src="getFileType(row.name)" class="file-type-icon" alt="" />
                <el-button
                  v-if="checkPermi(['kmcDocument:kmcDocument:document:query'])"
                  link
                  type="primary"
                  class="file-name-text"
                  @click="handleDetail(row)"
                >
                  {{ row.name || "-" }}
                </el-button>
                <span v-else class="file-name-text">{{ row.name || "-" }}</span>
              </div>
            </template>
            <template #operation="{ row }">
              <el-button
                v-track="{ type: 'preview', documentId: row.id }"
                link
                type="primary"
                icon="Document"
                :disabled="Number(row.syncStatus) !== 2"
                @click="handleSegment(row)"
              >
                解析结果
              </el-button>
              <el-button
                v-track="{ type: 'preview', documentId: row.id }"
                link
                type="primary"
                icon="view"
                @click="previewRefactoring(row)"
              >
                预览
              </el-button>

              <el-popover placement="bottom" :width="150" trigger="click">
                <template #reference>
                  <el-button type="primary" icon="ArrowDown" link @click.stop>更多</el-button>
                </template>
                <div class="card-button-group">
                  <el-button
                    v-hasPermi="['kmcDocument:kmcDocument:document:query']"
                    link
                    type="primary"
                    icon="View"
                    @click="handleDetail(row)"
                  >
                    详情
                  </el-button>
                  <el-button
                    v-track="{ type: 'download', documentId: row.id }"
                    link
                    type="primary"
                    icon="download"
                    @click="handleDownload(row)"
                  >
                    下载
                  </el-button>
                  <el-button
                    v-hasPermi="['kmcDocument:kmcDocument:document:edit']"
                    link
                    type="primary"
                    icon="Edit"
                    @click="handleUpdate(row)"
                  >
                    修改
                  </el-button>
                  <el-button
                    v-hasPermi="['kmcDocument:kmcDocument:document:remove']"
                    link
                    type="danger"
                    icon="Delete"
                    :disabled="deleting"
                    @click="handleDelete(row)"
                  >
                    删除
                  </el-button>
                </div>
              </el-popover>
            </template>
          </qt-table>
        </qt-wrap>
      </el-main>
    </el-container>
    <qt-record-detail
      :key="route.params.kbId"
      ref="detailRef"
      title="知识文件详情"
      permission="kmcDocument:kmcDocument:document:query"
      :fields="detailFields"
    />
    <segment-export-dialog ref="segmentExportDialogRef" idType="document" :documentIdList="ids" />
  </div>
</template>

<script setup name="KmcDocument">
import { computed, getCurrentInstance, nextTick, reactive, ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import QtTree from "@/components/QtTree";
import QtRecordDetail from "@/components/QtRecordDetail/index.vue";
import { useRecordDelete } from "@/composables/useRecordDelete";
import { checkPermi } from "@/utils/permission";
import {
  listDocument,
  getDocument,
  delDocument,
  getFileTypes,
} from "@/api/kmc/kmcDocument/kmcDocument";
import { filePreview } from "@/utils/kkFileView";
import { getFileFormat } from "@/utils/app/chat/chat";
import word from "@/assets/modules/ai/images/office/word-document.png";
import excel from "@/assets/modules/ai/images/office/excel-document.png";
import pdf from "@/assets/modules/ai/images/office/pdf-document.png";
import ppt from "@/assets/modules/ai/images/office/powerpoint-document.png";
import tet from "@/assets/modules/ai/images/office/text-document.png";
import defaultOffice from "@/assets/modules/ai/images/office/default-document.png";
import json from "@/assets/modules/ai/images/office/json-document.png";
import jsonl from "@/assets/modules/ai/images/office/jsonl-document.png";
import SegmentExportDialog from "@/views/kmc/knowledgeSegment/selection/segmentExportDialog.vue";

const { proxy } = getCurrentInstance();
const { document_sync_status, kmc_file_type } = proxy.useDict(
  "document_sync_status",
  "kmc_file_type"
);
const route = useRoute();
const router = useRouter();
const deptTreeRef = ref(null);
const tableRef = ref(null);
const detailRef = ref(null);
const segmentExportDialogRef = ref(null);
const documentList = ref([]);
const selectedRows = ref([]);
const ids = computed(() => selectedRows.value.map((row) => row.id));
const categoryTree = ref([]);
const selectedCategoryId = ref(null);
const loading = ref(false);
const total = ref(0);
let listVersion = 0;
let treeVersion = 0;
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  name: null,
  fileType: null,
  syncStatus: null,
  ids: undefined,
  knowledgeBaseId: null,
  orderByColumn: "createTime",
  isAsc: "descending",
});
const searchItems = reactive([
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
  {
    label: "解析状态",
    prop: "syncStatus",
    component: {
      is: "select",
      options: document_sync_status,
      placeholder: "请选择解析状态",
      class: "el-form-input-width",
    },
  },
]);
const columns = ref([
  { type: "selection", width: 55, minWidth: 55, align: "center" },
  { label: "编号", prop: "id", width: 60, minWidth: 60, align: "center", sortable: "custom" },
  {
    label: "文件名称",
    prop: "name",
    slot: "name",
    minWidth: 250,
    align: "left",
    showOverflowTooltip: true,
  },
  {
    label: "文件描述",
    prop: "description",
    minWidth: 250,
    align: "left",
    showOverflowTooltip: true,
  },
  { label: "分类", prop: "categoryName", minWidth: 120, align: "left", showOverflowTooltip: true },
  {
    label: "文件类型",
    prop: "fileType",
    width: 140,
    minWidth: 140,
    dict: "kmc_file_type",
    align: "center",
  },
  { label: "分段数量", prop: "segmentNum", width: 90, minWidth: 90, align: "center" },
  {
    label: "解析状态",
    prop: "syncStatus",
    width: 100,
    minWidth: 100,
    dict: "document_sync_status",
    align: "center",
  },
  { label: "创建人", prop: "createBy", width: 80, minWidth: 80, align: "center" },
  {
    label: "创建时间",
    prop: "createTime",
    minWidth: 150,
    align: "center",
    date: "{y}-{m}-{d} {h}:{i}",
    sortable: "custom",
  },
  { label: "操作", slot: "operation", width: 260, minWidth: 260, fixed: "right", align: "center" },
]);
const detailFields = computed(() => [
  { key: "id", label: "编号" },
  { key: "name", label: "文件名称" },
  { key: "description", label: "文件描述", multiline: true },
  { key: "categoryName", label: "分类" },
  { key: "fileType", label: "文件类型", options: kmc_file_type.value },
  { key: "segmentNum", label: "分段数量" },
  { key: "syncStatus", label: "解析状态", options: document_sync_status.value },
]);
const fileImg = {
  doc: word,
  docx: word,
  xlsx: excel,
  xls: excel,
  ppt,
  pptx: ppt,
  pdf,
  txt: tet,
  json,
  jsonl,
};
const getFileType = (name) => fileImg[getFileFormat(name || "")] || defaultOffice;

const { deleting, removeRows } = useRecordDelete({
  proxy,
  permission: "kmcDocument:kmcDocument:document:remove",
  noun: "知识文件",
  remove: (ids) => delDocument(ids.join(",")),
  loadRecords: async () => (await listDocument({ ...queryParams })).data.rows,
  canDelete: (row) => String(row.knowledgeBaseId) === String(route.params.kbId),
  refresh: async () => {
    selectedRows.value = [];
    await Promise.all([getList(), getCategoryTree()]);
  },
});

async function getList() {
  const current = ++listVersion;
  if (!queryParams.knowledgeBaseId) return;
  loading.value = true;
  selectedRows.value = [];
  try {
    let response = await listDocument({ ...queryParams });
    if (current !== listVersion) return;
    // 末页删除后回到实际最后一页，再加载该页。
    const lastPage = Math.max(1, Math.ceil(response.data.total / queryParams.pageSize));
    if (queryParams.pageNum > lastPage) {
      queryParams.pageNum = lastPage;
      response = await listDocument({ ...queryParams });
      if (current !== listVersion) return;
    }
    documentList.value = response.data.rows;
    total.value = response.data.total;
  } catch {
    if (current === listVersion) {
      documentList.value = [];
      total.value = 0;
    }
  } finally {
    if (current === listVersion) loading.value = false;
  }
}
async function getCategoryTree() {
  const current = ++treeVersion;
  const kbId = route.params.kbId;
  if (!kbId) return;
  try {
    const response = await getFileTypes(kbId);
    if (current !== treeVersion || String(kbId) !== String(route.params.kbId)) return;
    const children = response.data || [];
    categoryTree.value = [
      {
        id: 0,
        name: "知识分类",
        children,
        count: children.length,
        totalCount: children.reduce((sum, item) => sum + (item.totalCount || 0), 0),
      },
    ];
  } catch {
    if (current === treeVersion) categoryTree.value = [];
  }
}
function handleQuery() {
  queryParams.pageNum = 1;
  return getList();
}
function resetQuery() {
  queryParams.name = null;
  queryParams.fileType = null;
  queryParams.syncStatus = null;
  queryParams.ids = undefined;
  selectedCategoryId.value = null;
  deptTreeRef.value?.resetTree();
  return handleQuery();
}
function handleSortChange({ prop, order }) {
  queryParams.orderByColumn = order ? prop : "createTime";
  queryParams.isAsc = order || "descending";
  return handleQuery();
}
function handleNodeClick(node) {
  const categoryIds = [];
  function collect(item) {
    categoryIds.push(item.id);
    item.children?.forEach(collect);
  }
  if (String(node.id) !== "0") collect(node);
  queryParams.ids = categoryIds.length ? categoryIds : undefined;
  selectedCategoryId.value = String(node.id) === "0" ? null : node.id;
  handleQuery();
}
function handleSelectionChange(rows) {
  selectedRows.value = [...rows];
}
function handleAdd() {
  proxy.$tab.openPage({
    path: "/kmc/" + route.params.kbId + "/kmcDocument/add",
    query: { categoryId: selectedCategoryId.value },
  });
}
function handleUpdate(row) {
  if (!checkPermi(["kmcDocument:kmcDocument:document:edit"])) return;
  proxy.$tab.openPage({
    path: "/kmc/" + route.params.kbId + "/kmcDocument/edit",
    query: { id: row.id },
  });
}
function handleDetail(row) {
  detailRef.value?.show(row, getDocument);
}
function handleSegment(row) {
  if (Number(row.syncStatus) !== 2) return;
  proxy.$tab.openPage({
    path: "/kmc/" + route.params.kbId + "/knowledgeSegment/index",
    query: { id: row.id, mode: row.docForm },
  });
}
function showStorageSync() {
  router.push("/kmc/" + route.params.kbId + "/kmcDocument/storageSync");
}
function handleSegmentExport() {
  if (selectedRows.value.length) segmentExportDialogRef.value?.open();
}
function handleDelete(row) {
  return removeRows([row]);
}
function handleBatchDelete() {
  return removeRows(selectedRows.value);
}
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
watch(
  () => route.params.kbId,
  async (kbId) => {
    listVersion++;
    treeVersion++;
    documentList.value = [];
    selectedRows.value = [];
    categoryTree.value = [];
    queryParams.knowledgeBaseId = kbId;
    queryParams.ids = undefined;
    queryParams.name = null;
    queryParams.fileType = null;
    queryParams.syncStatus = null;
    selectedCategoryId.value = null;
    queryParams.pageNum = 1;
    total.value = 0;
    await nextTick();
    await Promise.all([getList(), getCategoryTree()]);
  },
  { immediate: true }
);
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

.zjsx {
  display: inline-block;
  width: 5px;
  height: 50px;
  border-left: 1px solid #ccc;
  border-right: 1px solid #ccc;
}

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

.hint-style {
  display: flex;
  align-items: center;
  .icon {
    color: #efbd47;
    cursor: pointer;
  }
  .text {
    color: #efbd47;
    cursor: pointer;
    font-size: 12px;
  }
}
</style>
