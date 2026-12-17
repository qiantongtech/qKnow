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
  @file src/views/ext/extUnstructTask/index.vue
  @description Implements the ext extUnstructTask index view and its page interactions.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
  <div ref="app-container" class="app-container">
    <qt-guide-tip tip-id="kg/ext/unstructTask.list" />
    <qt-wrap :columns="columns" :table-ref="tableRef">
      <template #search>
        <qt-search-bar
          v-bind="searchStore"
          v-model:params="queryParams"
          :visible-count="4"
          @query="handleQuery"
          @reset="resetQuery"
        />
      </template>
      <template #actions-data>
        <el-button
          v-hasPermi="['ext:extUnstructTask:unstructtask:add']"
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
          v-hasPermi="['ext:extUnstructTask:unstructtask:remove']"
        >
          <i class="iconfont-mini icon-shanchu-huise mr5"></i>
          批量删除
        </el-button>
        <div class="hint-style">
          <el-icon class="icon">
            <info-filled />
          </el-icon>
          <span class="text">
            当前模型资源紧张，该功能暂不可用。建议您进行本地部署并自行配置模型密钥（API
            Key）来开启使用。
          </span>
        </div>
      </template>
      <template #default>
        <qt-table ref="tableRef" v-bind="tableStore" :columns="tableSortColumns">
          <template #columns>
            <el-table-column type="selection" width="55" align="center" />
            <el-table-column
              v-if="getColumnVisibility(1)"
              label="编号"
              prop="id"
              sortable="custom"
              :sort-orders="['descending', 'ascending']"
              width="60"
              align="center"
            />
            <el-table-column
              v-if="getColumnVisibility(2)"
              label="任务名称"
              prop="name"
              :show-overflow-tooltip="{ effect: 'light' }"
              min-width="250"
              align="left"
            >
              <template #default="scope">
                <el-link
                  v-if="checkPermi(['ext:extUnstructTask:unstructtask:query'])"
                  type="primary"
                  :underline="false"
                  @click="handleDetail(scope.row)"
                >
                  {{ scope.row.name ?? "-" }}
                </el-link>
                <span v-else>{{ scope.row.name ?? "-" }}</span>
              </template>
            </el-table-column>
            <el-table-column
              v-if="getColumnVisibility(16)"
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
              v-if="getColumnVisibility(3)"
              label="任务状态"
              align="center"
              prop="status"
            >
              <template #default="scope">
                <div>
                  <qt-dict-tag :options="ext_task_status" :value="scope.row.status" />
                </div>
              </template>
            </el-table-column>
            <el-table-column
              v-if="getColumnVisibility(4)"
              label="发布状态"
              align="center"
              prop="publishStatus"
            >
              <template #default="scope">
                <div>
                  <qt-dict-tag :options="publish_status" :value="scope.row.publishStatus" />
                </div>
              </template>
            </el-table-column>
            <el-table-column
              v-if="getColumnVisibility(7)"
              label="发布人"
              prop="publishBy"
              width="80"
              align="center"
            >
              <template #default="scope">
                {{ scope.row.publishBy || "-" }}
              </template>
            </el-table-column>
            <el-table-column
              v-if="getColumnVisibility(5)"
              label="发布时间"
              prop="publishTime"
              sortable="custom"
              :sort-orders="['descending', 'ascending']"
              min-width="150"
              align="center"
            >
              <template #default="scope">
                <span>
                  {{
                    scope.row.publishTime == null
                      ? "-"
                      : parseTime(scope.row.publishTime, "{y}-{m}-{d} {h}:{i}")
                  }}
                </span>
              </template>
            </el-table-column>
            <el-table-column
              v-if="getColumnVisibility(10)"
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
              v-if="getColumnVisibility(12)"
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
              v-if="getColumnVisibility(17)"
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

    <!-- 添加或修改非结构化抽取任务对话框 -->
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
        ref="unstructTaskRef"
        :model="form"
        :rules="rules"
        label-width="80px"
        @submit.prevent
        v-loading="formLoading"
        :disabled="saving || formLoading"
      >
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="任务名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入任务名称" />
            </el-form-item>
          </el-col>
          <!--              v-if="title != '修改非结构化抽取任务'"-->
          <el-col :span="24">
            <el-form-item label="添加文件" prop="docIds">
              <div>
                <el-button
                  :disabled="form.status && form.status != 0"
                  type="primary"
                  plain
                  @click="openDocumentSelection"
                >
                  <i class="iconfont icon-upload-cloud-line mr5"></i>
                  导入知识中心文件
                </el-button>
              </div>
            </el-form-item>
            <div class="div-spacing">
              <el-table v-loading="loading" stripe height="300px" :data="docTitles">
                <el-table-column
                  label="文件名称"
                  prop="status"
                  :show-overflow-tooltip="{ effect: 'light' }"
                  min-width="250"
                  align="left"
                >
                  <template #default="scope">
                    {{ scope.row.name || "-" }}
                  </template>
                </el-table-column>
                <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
                  <template #default="scope">
                    <el-button
                      link
                      type="danger"
                      icon="Delete"
                      :disabled="form.status && form.status != 0"
                      @click="removeSelectDoc(scope.row)"
                    >
                      删除
                    </el-button>
                  </template>
                </el-table-column>

                <template #empty>
                  <div class="empty-bg">
                    <img
                      src="@/assets/common/images/empty-state/no-data.png"
                      alt=""
                      class="img-size"
                    />
                    <p>暂无记录</p>
                  </div>
                </template>
              </el-table>
            </div>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="三元组" prop="relationIds">
              <el-button type="primary" plain @click="addItem">导入三元组</el-button>
            </el-form-item>
            <div class="div-spacing">
              <el-table :data="form.tableData" class="table-size">
                <el-table-column label="起点" min-width="180">
                  <template #default="scope">
                    {{ getLabelByValue(scope.row.startSchemaId) || "-" }}
                  </template>
                </el-table-column>
                <el-table-column label="关系" min-width="250" align="left">
                  <template #default="scope">
                    {{ scope.row.relation || "-" }}
                  </template>
                </el-table-column>
                <el-table-column label="终点" min-width="180">
                  <template #default="scope">
                    {{ getLabelByValue(scope.row.endSchemaId) || "-" }}
                  </template>
                </el-table-column>
                <!-- 操作列 -->
                <el-table-column label="操作" min-width="70">
                  <template #default="scope">
                    <el-button
                      size="mini"
                      type="danger"
                      plain
                      @click="deleteItem(scope.$index, scope.row)"
                    >
                      删除
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="备注" prop="remark">
              <el-input
                v-model="form.remark"
                type="textarea"
                placeholder="请输入内容"
                maxlength="500"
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

    <select-doc
      v-model:visible="visible"
      @close-dialog="handleChildClose"
      @confirm="selectConfirmData"
    ></select-doc>
    <relation-multiple ref="relationMultiple" @confirm="relationConfirm"></relation-multiple>
    <task-log-dialog ref="logDialog"></task-log-dialog>
    <QtRecordDetail
      ref="recordDetailRef"
      title="非结构化抽取任务详情"
      :fields="detailFields"
      permission="ext:extUnstructTask:unstructtask:query"
    />
  </div>
</template>

<script setup name="UnstructTask">
import { useRecordDelete } from "@/composables/useRecordDelete";
import QtRecordDetail from "@/components/QtRecordDetail/index.vue";
import QtRowActions from "@/components/QtRowActions/index.vue";
import { checkPermi } from "@/utils/permission";
import { useQtTableParams } from "@/composables/useQtTableParams";

import { ref } from "vue";

import moment from "moment";

import {
  listUnstructTask,
  getUnstructTask,
  delUnstructTask,
  addUnstructTask,
  updateUnstructTask,
  executeExtraction,
} from "@/api/ext/extUnstructTask/unstructTask";
import { getExtSchemaAllList } from "@/api/ext/extSchema/schema";
import { getToken } from "@/utils/auth.js";
import TaskLogDialog from "@/views/ext/extTaskLog/taskLogDialog.vue";
//选择文件 多选
import SelectDoc from "@/views/kg/knowledge/document/selection/documentMultiple.vue";
import RelationMultiple from "@/views/ext/extSchemaRelation/selection/relationMultiple.vue";
import { listByIds } from "../../../api/ext/extSchemaRelation/relation.js";

const { proxy } = getCurrentInstance();
const { ext_task_status, publish_status } = proxy.useDict("ext_task_status", "publish_status");

const tableRef = ref(null);
const searchStore = computed(() => ({
  items: [
    { label: "任务名称", prop: "name", component: { is: "input" } },
    {
      label: "任务状态",
      prop: "status",
      component: {
        is: "select",
        options: ext_task_status.value.map((item) => ({ ...item, value: Number(item.value) })),
      },
    },
    {
      label: "发布状态",
      prop: "publishStatus",
      component: {
        is: "select",
        options: publish_status.value.map((item) => ({ ...item, value: Number(item.value) })),
      },
    },
    {
      label: "创建时间",
      prop: "createTimeRange",
      component: {
        is: "date-picker",
        type: "daterange",
        startPlaceholder: "开始日期",
        endPlaceholder: "结束日期",
      },
    },
  ],
}));
const visible = ref(false);
const selectOptions = ref([]);

// 列显隐信息
const columns = ref([
  { prop: 1, label: "编号", hide: false },
  { prop: 2, label: "任务名称", hide: false },
  { prop: 3, label: "任务状态", hide: false },
  { prop: 4, label: "发布状态", hide: false },
  { prop: 5, label: "发布时间", hide: false },
  { prop: 7, label: "发布人", hide: false },
  { prop: 10, label: "创建人", hide: false },
  { prop: 12, label: "创建时间", hide: false },
  { prop: 16, label: "备注", hide: false },
  { prop: 17, label: "操作", hide: false },
]);

const getColumnVisibility = (key) => {
  const column = columns.value.find((col) => col.prop === key);
  // 如果没有找到对应列配置，默认显示
  if (!column) return true;
  return !column.hide;
};
const open = ref(false);
const openDetail = ref(false);
const loading = ref(true);
const ids = ref([]);
const selectedRows = ref([]);
const single = ref(true);
const multiple = ref(true);
const title = ref("");
const router = useRouter();
const docList = ref(null);
const docTitles = ref(null);
const docIds = ref(null);
const logDialog = ref("");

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
  url: import.meta.env.VITE_APP_BASE_API + "/ext/unstructTask/importData",
});

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    workspaceId: null,
    name: null,
    status: null,
    publishStatus: null,
    publishTime: null,
    publisherId: null,
    publishBy: null,
    createTime: null,
    params: {
      beginCreateTime: null,
      endCreateTime: null,
    },
  },
  rules: {
    workspaceId: [{ required: true, message: "工作区id不能为空", trigger: "blur" }],
    name: [{ required: true, message: "任务名称不能为空", trigger: "blur" }],
    docIds: [{ required: true, message: "文件不能为空", trigger: "blur" }],
    relationIds: [{ required: true, message: "三元组不能为空", trigger: "blur" }],
    status: [{ required: true, message: "任务状态不能为空", trigger: "change" }],
    publishStatus: [{ required: true, message: "发布状态不能为空", trigger: "change" }],
    publishTime: [{ required: true, message: "发布时间不能为空", trigger: "blur" }],
    publisherId: [{ required: true, message: "发布人id不能为空", trigger: "blur" }],
    validFlag: [{ required: true, message: "是否有效不能为空", trigger: "blur" }],
    delFlag: [{ required: true, message: "删除标志不能为空", trigger: "blur" }],
    createTime: [{ required: true, message: "创建时间不能为空", trigger: "blur" }],
    updateTime: [{ required: true, message: "更新时间不能为空", trigger: "blur" }],
  },
});

const { queryParams, form, rules } = toRefs(data);
queryParams.value.pageNum = Number(router.currentRoute.value.query.pageNum) || 1;
queryParams.value.pageSize = Number(router.currentRoute.value.query.pageSize) || 10;

// 父组件接收子组件发出的事件
const handleChildClose = () => {
  visible.value = false;
};

//选择文件数据
const selectConfirmData = (data) => {
  console.log("----选择文件数据-------", data);
  // let titles = data.map(e => e.name).join(',');
  let ids = data.map((e) => e.id).join(",");
  docList.value = data;
  docTitles.value = data;
  form.value.docIds = ids;
  console.log("-----docTitles------", docTitles);
  console.log("-----docIds------", docIds);
};

watch(
  () => router.currentRoute.value,
  (val) => {
    if (val.query.pageNum) {
      queryParams.value = Object.assign(queryParams.value, {
        pageNum: Number(val.query.pageNum),
        pageSize: Number(val.query.pageSize) || 10,
      });
      tableStore.config.pagination.params.pageNum = queryParams.value.pageNum;
      tableStore.config.pagination.params.pageSize = queryParams.value.pageSize;
      tableRef.value?.resetQuery();
    }
  }
);

onMounted(() => {
  getAllList();
});

function addItem() {
  proxy.$refs["relationMultiple"].open(form.value.tableData);
}

function relationConfirm(val) {
  form.value.tableData = val;
  form.value.relationIds = val.map((e) => e.id).join(",");
}

/** 查询概念全部数据 */
function getAllList() {
  getExtSchemaAllList().then((response) => {
    selectOptions.value = response.data.map((item) => ({
      value: item.id,
      label: item.name,
    }));
  });
}

const getLabelByValue = (value) => {
  const selectedOption = selectOptions.value.find((item) => item.value === value);
  return selectedOption ? selectedOption.label : "";
};

/** 查询非结构化抽取任务列表 */

const tableStore = reactive({
  config: {
    sort: { prop: "orderByColumn", order: "isAsc" },
    pagination: {
      params: {
        pageNum: queryParams.value.pageNum,
        pageSize: queryParams.value.pageSize,
      },
    },
    table: {
      stripe: true,
      defaultSort: { prop: "createTime", order: "descending" },
      onSelectionChange: handleSelectionChange,
    },
  },
  columns,
  func: (params) =>
    listUnstructTask(formatTaskParams(params)).then((response) => ({
      data: { rows: response.data.rows, total: response.data.total },
    })),
  params: useQtTableParams(() => queryParams, true),
  events: {
    onPageCurrentChange: syncTableParams,
    onPageSizeChange: syncTableParams,
    onSortChange: syncTableParams,
  },
});

function formatTaskParams(params) {
  const { createTimeRange, ...filters } = params;
  const request = { ...filters, params: { ...filters.params } };
  if (createTimeRange?.length === 2) {
    request.params.beginCreateTime = createTimeRange[0] + " 00:00:00";
    request.params.endCreateTime = createTimeRange[1] + " 23:59:59";
  } else {
    delete request.params.beginCreateTime;
    delete request.params.endCreateTime;
  }
  return request;
}

function syncTableParams(params) {
  queryParams.value.pageNum = params.pageNum;
  queryParams.value.pageSize = params.pageSize;
  queryParams.value.orderByColumn = params.orderByColumn;
  queryParams.value.isAsc = params.isAsc;
}

//删除选中的文件
function removeSelectDoc(item) {
  let data = docTitles.value.filter((doc) => doc.id !== item.id);
  docTitles.value = data;
  form.value.docIds = data.map((e) => e.id).join(",");
}

function openDocumentSelection() {
  console.log("------------选择文件---------------");
  visible.value = !visible.value;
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
    status: null,
    publishStatus: null,
    publishTime: null,
    publisherId: null,
    publishBy: null,
    validFlag: null,
    delFlag: null,
    createBy: null,
    creatorId: null,
    createTime: null,
    updateBy: null,
    updaterId: null,
    updateTime: null,
    remark: null,
    docIds: null,
    relationIds: null,
    tableData: [],
  };
  proxy.resetForm("unstructTaskRef");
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
  queryParams.value.name = null;
  queryParams.value.status = null;
  queryParams.value.publishStatus = null;
  queryParams.value.createTimeRange = [];
  queryParams.value.params = {};
  handleQuery();
}

// 多选框选中数据
function handleSelectionChange(selection) {
  ids.value = selection.map((item) => item.id);
  selectedRows.value = selection;
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
function handleAdd() {
  if (!checkPermi(["ext:extUnstructTask:unstructtask:add"])) return;
  formVersion++;
  formLoading.value = false;
  reset();
  docTitles.value = [];
  docList.value = [];
  open.value = true;
  title.value = "新增非结构化抽取任务";
}

/** 修改按钮操作 */
async function handleUpdate(row) {
  if (!canDeleteTask(row)) return;
  if (!checkPermi(["ext:extUnstructTask:unstructtask:edit"])) return;
  reset();
  const version = ++formVersion;
  open.value = true;
  title.value = "修改非结构化抽取任务";
  formLoading.value = true;
  try {
    const response = await getUnstructTask(row.id);
    if (version !== formVersion) return;
    form.value = { ...response.data };
    const rels = response.data.relPageReqVOS || [];
    docTitles.value = rels.map((item) => ({ id: item.docId, name: item.docName }));
    form.value.docIds = rels.map((item) => item.docId).join(",");
    const relationIds = (response.data.relRelationDOList || []).map((item) => item.relationId);
    const relations = relationIds.length ? await listByIds(relationIds) : { data: [] };
    if (version !== formVersion) return;
    form.value.tableData = relations.data || [];
  } catch {
    if (version === formVersion) open.value = false;
  } finally {
    if (version === formVersion) formLoading.value = false;
  }
}

// 抽取结果
function handleResult(row) {
  router.push({
    path: "/kg/ext/extractResults",
    query: {
      id: row.id,
      name: row.name,
      pageType: "2",
      pageNum: queryParams.value.pageNum,
      pageSize: queryParams.value.pageSize,
    },
  });
}

/** 详情按钮操作 */
function handleDetail(row) {
  recordDetailRef.value?.show(row, getUnstructTask);
}

/** 提交按钮 */
async function submitForm() {
  if (saving.value || formLoading.value || !open.value) return;
  if (!checkPermi(["ext:extUnstructTask:unstructtask:" + (form.value.id != null ? "edit" : "add")]))
    return;
  saving.value = true;
  try {
    if (!(await proxy.$refs["unstructTaskRef"].validate().catch(() => false))) return;
    if (!form.value.docIds) {
      proxy.$modal.msgWarning("文件不能为空");
      return;
    }
    const payload = {
      ...form.value,
      createTime: formatDate(form.value.createTime),
      updateTime: formatDate(form.value.updateTime),
      publishTime: formatDate(form.value.publishTime),
      relPageReqVOS: undefined,
      params: {
        docIds: form.value.docIds,
        relationIds: (form.value.tableData || []).map((row) => row.id).join(","),
        oldDocRelIds: (form.value.relPageReqVOS || []).map((row) => row.id).join(","),
      },
    };
    const editing = payload.id != null;
    await (editing ? updateUnstructTask(payload) : addUnstructTask(payload));
    proxy.$modal.msgSuccess(editing ? "修改成功" : "新增成功");
    open.value = false;
    tableRef.value?.getList();
  } catch {
    /* 接口异常由统一拦截器提示，保留表单输入。 */
  } finally {
    saving.value = false;
  }
}

function formatDate(inputDate) {
  if (inputDate) {
    return moment(inputDate).format("YYYY-MM-DD HH:mm:ss");
  }
  return inputDate;
}

//执行抽取
const executingIds = ref(new Set());

function canExecuteTask(row) {
  return (
    checkPermi(["ext:extUnstructTask:unstructtask:edit"]) &&
    ![1, 4].includes(Number(row.status)) &&
    Number(row.publishStatus) !== 1
  );
}

async function extraction(row) {
  if (executingIds.value.has(row.id) || !canExecuteTask(row)) return;
  executingIds.value.add(row.id);
  try {
    await proxy.$modal.confirm('是否确认执行任务名称为"' + row.name + '"的数据项？');
    if (!canExecuteTask(row)) return;
    const response = await executeExtraction({ id: row.id });
    proxy.$modal.msgSuccess(response.msg);
    tableRef.value?.getList();
  } catch {
    // 取消不提交；接口异常由统一拦截器提示。
  } finally {
    executingIds.value.delete(row.id);
  }
}

/** 删除按钮操作 */
function canDeleteTask(row) {
  return (
    row.status != null &&
    row.status !== "" &&
    ext_task_status.value.some((item) => Number(item.value) === Number(row.status)) &&
    ![1, 4].includes(Number(row.status)) &&
    row.publishStatus != null &&
    Number(row.publishStatus) === 0
  );
}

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
    "ext/unstructTask/export",
    {
      ...queryParams.value,
    },
    `unstructTask_${new Date().getTime()}.xlsx`
  );
}

/** ---------------- 导入相关操作 -----------------**/
/** 导入按钮操作 */
function handleImport() {
  upload.title = "非结构化抽取任务导入";
  upload.open = true;
}

/** 下载模板操作 */
function importTemplate() {
  proxy.download(
    "system/user/importTemplate",
    {},
    `unstructTask_template_${new Date().getTime()}.xlsx`
  );
}

/** 提交上传文件 */
function submitFileForm() {
  proxy.$refs["uploadRef"].submit();
}

/**文件上传中处理 */
const handleFileUploadProgress = (event, file, fileList) => {
  upload.isUploading = true;
};

/** 文件上传成功处理 */
const handleFileSuccess = (response, file, fileList) => {
  upload.open = false;
  upload.isUploading = false;
  proxy.$refs["uploadRef"].handleRemove(file);
  proxy.$alert(
    "<div style='overflow: auto;overflow-x: hidden;max-height: 70vh;padding: 10px 20px 0;'>" +
      response.msg +
      "</div>",
    "导入结果",
    { dangerouslyUseHTMLString: true }
  );
  tableRef.value?.getList();
};

/** ---------------------------------**/

function routeTo(link, row) {
  if (link !== "" && link.indexOf("http") !== -1) {
    window.location.href = link;
    return;
  }
  if (link !== "") {
    if (link === router.currentRoute.value.path) {
      window.location.reload();
    } else {
      router.push({
        path: link,
        query: {
          id: row.id,
        },
      });
    }
  }
}

function showLogDialog(row) {
  // 1,代表非结构化抽取
  logDialog.value.show(row.id, 1);
}

// 排序列顺序与实际显示的自定义列一致。
const tableSortColumns = computed(() => [
  {},
  ...(getColumnVisibility(1) ? [{ prop: "id" }] : []),
  ...(getColumnVisibility(2) ? [{ prop: "name" }] : []),
  ...(getColumnVisibility(16) ? [{ prop: "remark" }] : []),
  ...(getColumnVisibility(3) ? [{ prop: "status" }] : []),
  ...(getColumnVisibility(4) ? [{ prop: "publishStatus" }] : []),
  ...(getColumnVisibility(7) ? [{ prop: "publishBy" }] : []),
  ...(getColumnVisibility(5) ? [{ prop: "publishTime" }] : []),
  ...(getColumnVisibility(10) ? [{ prop: "createBy" }] : []),
  ...(getColumnVisibility(12) ? [{ prop: "createTime" }] : []),
  ...(getColumnVisibility(17) ? [{}] : []),
]);

const recordDetailRef = ref(null);

const { deleting, removeRows } = useRecordDelete({
  proxy,
  permission: "ext:extUnstructTask:unstructtask:remove",
  noun: "非结构化抽取任务",
  remove: (ids) => delUnstructTask(ids),
  loadRecord: async (row) => {
    const result = await listUnstructTask({ id: row.id, pageNum: 1, pageSize: 1 });
    return result.data.rows.find((item) => String(item.id) === String(row.id));
  },
  canDelete: canDeleteTask,

  refresh: () => {
    selectedRows.value = [];
    ids.value = [];
    handleQuery();
  },
});

const detailFields = computed(() => [
  { key: "id", label: "编号" },
  { key: "name", label: "任务名称" },
  { key: "status", label: "任务状态", options: ext_task_status.value },
  { key: "publishStatus", label: "发布状态", options: publish_status.value },
  {
    key: "relPageReqVOS",
    label: "文件名称",
    multiline: true,
    format: (rows) => (rows || []).map((row) => row.docName).join("、"),
  },
  { key: "publishBy", label: "发布人" },
  {
    key: "publishTime",
    label: "发布时间",
    format: (value) => (value ? proxy.parseTime(value, "{y}-{m}-{d} {h}:{i}") : "-"),
  },
  { key: "remark", label: "备注", multiline: true },
]);
function rowActions(row) {
  const busy = [1, 4].includes(Number(row.status));
  const published = Number(row.publishStatus) === 1;
  return [
    {
      key: "execute",
      label: "执行",
      icon: "VideoPlay",
      permission: "ext:extUnstructTask:unstructtask:edit",
      disabled: busy || published || executingIds.value.has(row.id),
      reason: busy ? "任务执行中或排队中" : "",
      run: () => extraction(row),
    },
    {
      key: "result",
      label: "抽取结果",
      icon: "View",
      permission: "ext:extUnstructTask:unstructtask:extractResults",
      disabled: Number(row.status) !== 2,
      run: () => handleResult(row),
    },
    {
      key: "detail",
      label: "详情",
      icon: "View",
      permission: "ext:extUnstructTask:unstructtask:query",
      run: () => handleDetail(row),
    },
    {
      key: "log",
      label: "执行日志",
      icon: "List",
      permission: "ext:extUnstructTask:unstructtask:taskLog",
      run: () => showLogDialog(row),
    },
    {
      key: "edit",
      label: "修改",
      icon: "Edit",
      permission: "ext:extUnstructTask:unstructtask:edit",
      disabled: busy || published,
      run: () => handleUpdate(row),
    },
    {
      key: "remove",
      label: "删除",
      icon: "Delete",
      permission: "ext:extUnstructTask:unstructtask:remove",
      disabled: deleting.value || !canDeleteTask(row),
      reason: published ? "已发布任务不可删除" : busy ? "任务执行中或排队中，不可删除" : "",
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
</script>

<style lang="scss" scoped>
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

<style scoped>
.select-size {
  width: 200px;
}

.el-button.button-spacing {
  padding-left: 30px;
}

.div-size {
  width: 90px;
}

.el-button.button-spacing-2 {
  padding-left: 25px;
}

.div-spacing {
  margin: 0px 0 10px 80px;
}

.img-size {
  width: 100px;
  height: 100px;
}

.table-size {
  width: 100%;
}
</style>
