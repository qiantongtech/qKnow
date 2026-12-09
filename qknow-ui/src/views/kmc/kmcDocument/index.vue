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

<template>
  <div ref="app-container" class="app-container">
    <qt-guide-tip tip-id="kmc/kmcDocument.list" />
    <el-container>
      <!-- 左侧可调整的部分 -->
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
          :config="{ layout: 'qknow', fullContent: true, searchClass: 'pagecont-top', contentClass: 'pagecont-bottom' }"
        >
          <template #search>
            <qt-search-bar
              :items="searchStore.items"
              :params="queryParams"
              :config="{ layout: 'qknow', form: { class: 'btn-style', labelWidth: '75px' } }"
              @query="handleQuery"
              @reset="resetQuery"
            />
          </template>
          <template #actions-data>
            <el-row :gutter="15" class="btn-style">
              <el-col :span="1.5">
                <el-button
                  type="primary"
                  plain
                  v-hasPermi="['kmcDocument:kmcDocument:document:add']"
                  @click="handleAdd"
                  @mousedown="(e) => e.preventDefault()"
                >
                  <i class="iconfont-mini icon-xinzeng mr5"></i>新增
                </el-button>
              </el-col>
              <el-col :span="1.5">
                <el-button
                  type="danger"
                  plain
                  :disabled="multiple"
                  icon="Delete"
                  v-hasPermi="['kmcDocument:kmcDocument:document:remove']"
                  @click="handleDelete"
                  @mousedown="(e) => e.preventDefault()"
                >
                  删除
                </el-button>
              </el-col>
              <el-col :span="1.5">
                <el-button
                  type="warning"
                  plain
                  :disabled="multiple"
                  v-hasPermi="['kmcDocument:kmcDocument:document:export']"
                  @click="handleSegmentExport"
                >
                  <i class="iconfont-mini icon-daochu"></i>
                  导出
                </el-button>
              </el-col>
              <el-col :span="1.5">
                <el-button
                  type="primary"
                  plain
                  icon="Refresh"
                  v-hasPermi="['kmcDocument:kmcDocument:document:export']"
                  @click="showStorageSync"
                  @mousedown="(e) => e.preventDefault()"
                >
                  数据同步
                </el-button>
              </el-col>
            </el-row>
          </template>
          <qt-table
            ref="tableRef"
            :columns="columns"
            :data="documentList"
            :loading="loading"
            :total="total"
            :refresh="refreshDocuments"
            :params="queryParams"
            v-model:page="queryParams.pageNum"
            v-model:limit="queryParams.pageSize"
            stripe
            :default-sort="defaultSort"
            @selection-change="handleSelectionChange"
            @sort-change="handleSortChange"
            @pagination="getList"
          >
            <template #columns>
            <el-table-column type="selection" width="55" align="center" />
            <el-table-column
              v-if="getColumnVisibility(1)"
              label="编号"
              align="center"
              prop="id"
              width="80"
              sortable="custom"
            />
            <el-table-column
              v-if="getColumnVisibility(2)"
              label="文件名称"
              prop="name"
              align="left"
              width="200px"
              :show-overflow-tooltip="{ effect: 'light' }"
            >
              <template #default="scope">
                <div class="file-name-cell">
                  <img
                    v-if="getFileType(scope.row.name)"
                    :src="getFileType(scope.row.name)"
                    class="file-type-icon"
                  />
                  <span class="file-name-text">{{
                    scope.row.name || "-"
                  }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column
              v-if="getColumnVisibility(3)"
              label="文件描述"
              align="left"
              prop="description"
              width="300px"
              :show-overflow-tooltip="{ effect: 'light' }"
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
              width="150px"
              :show-overflow-tooltip="{ effect: 'light' }"
            >
              <template #default="scope">
                {{ scope.row.categoryName || "-" }}
              </template>
            </el-table-column>
            <el-table-column
              v-if="getColumnVisibility(6)"
              label="文件类型"
              align="center"
              prop="fileType"
              width="200px"
            >
              <template #default="scope">
                <qt-dict-tag
                  :options="kmc_file_type"
                  :value="scope.row.fileType"
                />
              </template>
            </el-table-column>
            <el-table-column
              v-if="getColumnVisibility(11)"
              label="文件分段数量"
              align="center"
              prop="segmentNum"
              width="120"
            >
              <template #default="scope">
                {{ scope.row.segmentNum || "-" }}
              </template>
            </el-table-column>
            <el-table-column
              v-if="getColumnVisibility(5)"
              label="解析状态"
              align="center"
              prop="syncStatus"
              width="100px"
            >
              <template #default="scope">
                <qt-dict-tag
                  :options="document_sync_status"
                  :value="scope.row.syncStatus"
                />
              </template>
            </el-table-column>
            <!-- <el-table-column
              v-if="getColumnVisibility(6)"
              label="备注"
              width="200"
              align="left"
              prop="remark"
              :show-overflow-tooltip="{ effect: 'light' }"
            >
              <template #default="scope">
                {{ scope.row.remark || "-" }}
              </template>
            </el-table-column> -->
            <el-table-column
              v-if="getColumnVisibility(7)"
              label="创建人"
              align="center"
              prop="createBy"
            >
              <template #default="scope">
                {{ scope.row.createBy || "-" }}
              </template>
            </el-table-column>
            <el-table-column
              v-if="getColumnVisibility(8)"
              label="创建时间"
              align="center"
              prop="createTime"
              width="160"
              sortable="custom"
              :sort-orders="['descending', 'ascending']"
            >
              <template #default="scope">
                <span>{{
                  parseTime(scope.row.createTime, "{y}-{m}-{d} {h}:{i}")
                }}</span>
              </template>
            </el-table-column>
            <el-table-column
              v-if="getColumnVisibility(9)"
              label="操作"
              align="center"
              class-name="small-padding fixed-width"
              fixed="right"
              width="250"
            >
              <template #default="scope">
                <el-button
                  v-track="{ type: 'preview', documentId: scope.row.id }"
                  link
                  type="primary"
                  icon="Document"
                  :disabled="scope.row.syncStatus !== 2"
                  @click="handleSegment(scope.row)"
                >解析结果</el-button>
                <el-button
                  v-track="{ type: 'preview', documentId: scope.row.id }"
                  link
                  type="primary"
                  icon="view"
                  @click="previewRefactoring(scope.row)"
                >预览</el-button>

                <el-popover placement="bottom" :width="150" trigger="click">
                  <template #reference>
                    <el-button
                      type="primary"
                      icon="ArrowDown"
                      link
                      @click.stop
                    >更多</el-button>
                  </template>
                  <div class="card-button-group">
                    <el-button
                      v-track="{ type: 'download', documentId: scope.row.id }"
                      link
                      type="primary"
                      icon="download"
                      @click="handleDownload(scope.row)"
                    >下载</el-button>
                    <el-button
                      link
                      type="primary"
                      icon="Edit"
                      v-hasPermi="['kmcDocument:kmcDocument:document:edit']"
                      @click="handleUpdate(scope.row)"
                    >修改</el-button>

                    <el-button
                      link
                      type="danger"
                      icon="Delete"
                      v-hasPermi="['kmcDocument:kmcDocument:document:remove']"
                      @click="handleDelete(scope.row)"
                    >删除</el-button>
                  </div>
                </el-popover>
              </template>
            </el-table-column>

            </template>
            <template #empty>
              <div class="empty-bg">
                <img src="@/assets/common/images/empty-state/noData.png" alt="" />
                <p>暂无记录</p>
              </div>
            </template>
          </qt-table>
        </qt-wrap>
      </el-main>
    </el-container>
    <segment-export-dialog
      ref="segmentExportDialogRef"
      idType="document"
      :documentIdList="ids"
    />
  </div>
</template>

<script setup name="kmcDocument">
import QtTree from "@/components/QtTree";
import {
  listDocument,
  delDocument,
  addDocument,
  updateDocument,
  getFileTypes,
} from "@/api/kmc/kmcDocument/kmcDocument.js";
import { getToken } from "@/utils/auth.js";
import { ref } from "vue";
import moment from "moment/moment.js";
import { getKmcKnowledgeBaseList } from "@/api/kmc/knowledgeBase/knowledgeBase.js";
import { filePreview } from "@/utils/kkFileView.js";
import { ElMessage } from "element-plus";
import { getFileFormat } from "@/utils/app/chat/chat.js";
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

const deptTreeRef = ref(null);
const documentList = ref([]);
const segmentExportDialogRef = ref(null);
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

const defaultSort = ref({ prop: "createTime", order: "descending" });

// 列显隐信息
const columns = ref([
  { key: 1, prop: "id", label: "编号", hide: false },
  { key: 2, prop: "name", label: "文件名称", hide: false },
  { key: 3, prop: "description", label: "文件描述", hide: false },
  { key: 11, prop: "segmentNum", label: "文件分段数量", hide: false },
  { key: 4, prop: "categoryName", label: "分类", hide: false },
  { key: 6, prop: "fileType", label: "文件类型", hide: false },
  { key: 5, prop: "syncStatus", label: "解析状态", hide: false },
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
const loading = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const route = useRoute();
const router = useRouter();

const leftWidth = ref(300); // 初始左侧宽度
const isResizing = ref(false); // 判断是否正在拖拽
let startX = 0; // 鼠标按下时的初始位置
const KcOptions = ref(undefined);
const selectedNodeId = ref(null);
const selectedNodeName = ref(null);
const selectNoteId = ref(null);
watch(
  () => route.params.kbId,
  (newKbId) => {
    if (newKbId) {
      getKnowledge(); // 调用 getKnowledge 方法
    }
  },
  { immediate: true } // 确保初始值也会触发
);
watch(
  () => route.fullPath,
  () => {
    if (route.params.kbId) {
      getKnowledge();
      // treeQuery();
    }
  },
  { immediate: true } // 确保初始值也会触发
);

/*** 用户导入参数 */
const upload = reactive({
  // 是否显示弹出层（用户导入）
  open: false,
  // 弹出层标题（用户导入）
  title: "",
  // 是否禁用上传
  isUploading: false,
  // 是否更新已经存在的用户数据
  updateSupport: 0,
  // 设置上传的请求头部
  headers: { Authorization: "Bearer " + getToken() },
  // 上传的地址
  url: import.meta.env.VITE_APP_BASE_API + "/kmcDocument/document/importData",
});

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    name: null,
    fileType: null,
    knowledgeBaseId: null,
    orderByColumn: "createTime",
    isAsc: "descending",
  },
  rules: {
    workspaceId: [
      { required: true, message: "工作区id不能为空", trigger: "blur" },
    ],
    categoryId: [
      { required: true, message: "知识分类不能为空", trigger: "blur" },
    ],
    name: [{ required: true, message: "文件名称不能为空", trigger: "blur" }],
    path: [{ required: true, message: "文件路径不能为空", trigger: "blur" }],
    validFlag: [
      { required: true, message: "是否有效不能为空", trigger: "blur" },
    ],
    delFlag: [{ required: true, message: "删除标志不能为空", trigger: "blur" }],
    updateTime: [
      { required: true, message: "更新时间不能为空", trigger: "blur" },
    ],
  },
});

const { queryParams, form, rules } = toRefs(data);

async function treeQuery() {
  await getKmcCategoryTree();
}

/** 查询部门下拉树结构 */
function getKmcCategoryTree() {
  getFileTypes(queryParams.value.knowledgeBaseId).then((response) => {
    const children = response.data || [];
    KcOptions.value = [
      {
        id: 0,
        name: "知识分类",
        children,
        count: children.length,
        totalCount: children.reduce(
          (sum, item) => sum + (item.totalCount || 0),
          0
        ),
      },
    ];
  });
}
/** 查询知识文件列表 */
function refreshDocuments() {
  loading.value = true;
  return listDocument(queryParams.value).then((response) => {
    documentList.value = response.data.rows;
    total.value = response.data.total;
    loading.value = false;
  });
}

function getList() {
  tableRef.value?.getList();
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

function getKnowledge() {
  // TODO：后续改为校验id是否合法即可，无需查询所有
  getKmcKnowledgeBaseList().then((res) => {
    if (res.data.length > 0) {
      const kbId = route.params.kbId || "";
      if (kbId) {
        const matchedItem = res.data.find((item) => item.id == kbId);
        if (matchedItem) {
          queryParams.value.knowledgeBaseId = matchedItem.id;
          form.value.knowledgeBaseId = matchedItem.id;
          getList();
          treeQuery();
        } else {
          ElMessage.error("未匹配到知识库列表中的任何项");
        }
      } else {
        ElMessage.error("非法路径！");
      }
    } else {
      ElMessage.error("请先创建知识库！");
      loading.value = false;
    }
  });
}

// 表单重置
function reset() {
  form.value = {
    id: null,
    workspaceId: null,
    categoryId: null,
    categoryName: null,
    name: null,
    path: null,
    description: null,
    validFlag: null,
    delFlag: null,
    createBy: null,
    creatorId: null,
    createTime: null,
    updateBy: null,
    updaterId: null,
    updateTime: null,
    remark: null,
    previewCount: null,
    downloadCount: null,
  };
  proxy.resetForm("documentRef");
}

/** 搜索按钮操作 */
function handleQuery() {
  queryParams.value.pageNum = 1;
  tableRef.value?.resetQuery();
  //请求树形数据
  // getKmcCategoryTree();
}

/** 重置按钮操作 */
function resetQuery() {
  if (deptTreeRef.value) {
    deptTreeRef.value.resetTree();
  }
  const preservedKnowledgeBaseId = queryParams.value.knowledgeBaseId;
  //不重置知识库id
  queryParams.value.knowledgeBaseId = preservedKnowledgeBaseId;
  selectedNodeId.value = null;
  selectedNodeName.value = null;
  form.value.categoryId = null;
  queryParams.value.categoryId = undefined;
  queryParams.value.ids = undefined;
  handleQuery();
}

// 多选框选中数据
function handleSelectionChange(selection) {
  ids.value = selection.map((item) => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 排序触发事件 */
function handleSortChange(column, prop, order) {
  queryParams.value.orderByColumn = column.prop;
  queryParams.value.isAsc = column.order;
  getList();
}

/** 新增按钮操作 */
function handleAdd() {
  reset();
  const obj = {
    path: `/kmc/${route.params.kbId}/kmcDocument/add`,
    query: {
      categoryId: selectNoteId.value,
    },
  };
  proxy.$tab.openPage(obj);
}

/** 打开第三方存储数据同步页面 */
function showStorageSync() {
  router.push(`/kmc/${route.params.kbId}/kmcDocument/storageSync`);
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset();
  const obj = {
    path: `/kmc/${route.params.kbId}/kmcDocument/edit`,
    query: {
      id: row.id,
    },
  };
  proxy.$tab.openPage(obj);
}

//跳转分段详情页面
function handleSegment(row) {
  const obj = {
    path: `/kmc/${route.params.kbId}/knowledgeSegment/index`,
    query: {
      id: row.id,
      mode: row.docForm,
    },
  };
  proxy.$tab.openPage(obj);
}

/** 导出分段按钮操作 */
function handleSegmentExport() {
  segmentExportDialogRef.value.open();
}

/** 删除按钮操作 */
function handleDelete(row = {}) {
  const _ids = row.id || ids.value;
  proxy.$modal
    .confirm('是否确认删除知识文件编号为"' + _ids + '"的数据项？')
    .then(function () {
      return delDocument(_ids);
    })
    .then(() => {
      treeQuery();
      getList();
      proxy.$modal.msgSuccess("删除成功");
    })
    .catch(() => {});
}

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
</script>

<style scoped lang="scss">
:deep(.selectlist .el-tag.el-tag--info) {
  background: #f3f8ff !important;
  border: 0px solid #6ba7ff !important;
  color: #2666fb !important;
}

.left-pane {
  background-color: #ffffff;
  overflow: hidden;
  transition: width 0s; /* 可以根据需要调整过渡时间 */
}

.resize-bar {
  cursor: ew-resize;
  background-color: #f0f2f5;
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
  background-color: #f0f2f5;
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
  gap: 8px;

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
