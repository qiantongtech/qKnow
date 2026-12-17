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
  @file src/views/ext/extStructTask/index.vue
  @description Implements the ext extStructTask index view and its page interactions.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
  <div ref="app-container" class="app-container">
    <qt-guide-tip tip-id="kg/ext/structTask.list" />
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
          v-hasPermi="['ext:extStructTask:struct:add']"
          type="primary"
          plain
          @click="routeTo(`/kg/ext/addStructTask`)"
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
          v-hasPermi="['ext:extStructTask:struct:remove']"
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
                  v-if="checkPermi(['ext:extStructTask:struct:list'])"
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
              v-if="getColumnVisibility(18)"
              label="描述"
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
              v-if="getColumnVisibility(3)"
              label="更新类型"
              width="120"
              align="center"
              prop="updateType"
            >
              <template #default="scope">
                <div>
                  <qt-dict-tag :options="ext_update_type" :value="scope.row.updateType" />
                </div>
              </template>
            </el-table-column>
            <el-table-column
              v-if="getColumnVisibility(4)"
              label="更新频率"
              align="center"
              width="100"
              prop="updateFrequency"
            >
              <template #default="scope">
                {{ scope.row.updateFrequency || "-" }}
              </template>
            </el-table-column>
            <el-table-column
              v-if="getColumnVisibility(5)"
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
              v-if="getColumnVisibility(6)"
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
              label="更新状态"
              align="center"
              width="80"
              prop="updateStatus"
            >
              <template #default="scope">
                <el-switch
                  v-model="scope.row.updateStatus"
                  :active-value="0"
                  :inactive-value="1"
                  @change="handleStatusChange(scope.row)"
                ></el-switch>
              </template>
            </el-table-column>
            <el-table-column
              v-if="getColumnVisibility(8)"
              label="发布人"
              prop="publishBy"
              width="80"
              align="center"
            >
              <template #default="scope">{{ scope.row.publishBy || "-" }}</template>
            </el-table-column>
            <el-table-column
              v-if="getColumnVisibility(9)"
              label="发布时间"
              prop="publishTime"
              min-width="150"
              align="center"
              sortable="custom"
            >
              <template #default="scope">
                {{
                  scope.row.publishTime
                    ? parseTime(scope.row.publishTime, "{y}-{m}-{d} {h}:{i}")
                    : "-"
                }}
              </template>
            </el-table-column>

            <el-table-column
              v-if="getColumnVisibility(12)"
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
              v-if="getColumnVisibility(14)"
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
    <!-- 引入子组件 -->
    <struct-task ref="extStructRef" @ok="struckOk" class="custom-struck" />
    <QtRecordDetail
      ref="recordDetailRef"
      title="结构化抽取任务详情"
      :fields="detailFields"
      permission="ext:extStructTask:struct:list"
    />
  </div>
</template>

<script setup name="ExtStruct">
import { useRecordDelete } from "@/composables/useRecordDelete";
import QtRecordDetail from "@/components/QtRecordDetail/index.vue";
import QtRowActions from "@/components/QtRowActions/index.vue";
import { checkPermi } from "@/utils/permission";
import { useQtTableParams } from "@/composables/useQtTableParams";

import { ref, watch } from "vue";

import {
  listExtStruct,
  getExtStruct,
  delExtStruct,
  addExtStruct,
  updateExtStruct,
  extExecuteExtraction,
  runStructTask,
} from "@/api/ext/extStructTask/extStruct";
import { getToken } from "@/utils/auth.js";
//新增和修改任务页面
import StructTask from "./structTask.vue";
const { proxy } = getCurrentInstance();

const { ext_task_status, publish_status, ext_update_type } = proxy.useDict(
  "ext_task_status",
  "publish_status",
  "ext_update_type"
);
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
const structTaskShow = ref(true);
const taskVisible = ref(true);

// 列显隐信息
const columns = ref([
  { prop: 1, label: "编号", hide: false },
  { prop: 2, label: "任务名称", hide: false },
  { prop: 3, label: "更新类型", hide: false },
  { prop: 4, label: "更新频率", hide: false },
  { prop: 5, label: "任务状态", hide: false },
  { prop: 6, label: "发布状态", hide: false },
  { prop: 7, label: "定时更新状态", hide: false },
  { prop: 8, label: "发布人", hide: false },
  { prop: 9, label: "发布时间", hide: false },
  // {prop: 6, label: "发布人id", hide: false},
  // {prop: 8, label: "数据源id", hide: false},
  // {prop: 9, label: "数据源", hide: false},
  { prop: 12, label: "创建人", hide: false },
  { prop: 14, label: "创建时间", hide: false },
  { prop: 18, label: "描述", hide: false },
  { prop: 15, label: "操作", hide: false },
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
const selectedRows = ref([]);
const single = ref(true);
const multiple = ref(true);
const title = ref("");
const router = useRouter();
const route = useRoute();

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
  url: import.meta.env.VITE_APP_BASE_API + "/ext/extStruct/importData",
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
    updateType: null,
    updateFrequency: null,
    updateStatus: null,
    datasourceId: null,
    datasourceName: null,
    createTime: null,
    params: {
      beginCreateTime: null,
      endCreateTime: null,
    },
  },
  rules: {
    workspaceId: [{ required: true, message: "工作区id不能为空", trigger: "blur" }],
    name: [{ required: true, message: "任务名称不能为空", trigger: "blur" }],
    status: [{ required: true, message: "任务状态不能为空", trigger: "change" }],
    publishStatus: [{ required: true, message: "发布状态不能为空", trigger: "change" }],
    publishTime: [{ required: true, message: "发布时间不能为空", trigger: "blur" }],
    publisherId: [{ required: true, message: "发布人id不能为空", trigger: "blur" }],
    updateType: [{ required: true, message: "更新类型不能为空", trigger: "blur" }],
    updateFrequency: [{ required: true, message: "更新频率不能为空", trigger: "blur" }],
    datasourceId: [{ required: true, message: "数据源id不能为空", trigger: "blur" }],
    datasourceName: [{ required: true, message: "数据源不能为空", trigger: "blur" }],
    validFlag: [{ required: true, message: "是否有效不能为空", trigger: "blur" }],
    delFlag: [{ required: true, message: "删除标志不能为空", trigger: "blur" }],
    createTime: [{ required: true, message: "创建时间不能为空", trigger: "blur" }],
    updateTime: [{ required: true, message: "更新时间不能为空", trigger: "blur" }],
  },
});

const { queryParams, form, rules } = toRefs(data);

/** 查询结构化抽取任务列表 */

const tableStore = reactive({
  config: {
    sort: { prop: "orderByColumn", order: "isAsc" },
    table: {
      stripe: true,
      defaultSort: { prop: "createTime", order: "descending" },
      onSelectionChange: handleSelectionChange,
    },
  },
  columns,
  func: (params) =>
    listExtStruct(formatTaskParams(params)).then((response) => ({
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
    updateType: 0,
    updateFrequency: null,
    updateStatus: null,
    datasourceId: null,
    datasourceName: null,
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
  proxy.resetForm("extStructRef");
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
  queryParams.value.pageNum = 1;
  handleQuery();
}

// 多选框选中数据
function handleSelectionChange(selection) {
  ids.value = selection.map((item) => item.id);
  selectedRows.value = selection;
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

// 任务状态修改
function handleStatusChange(row) {
  // 保存原始状态
  const original = row.updateStatus === 0 ? 1 : 0;
  proxy.$modal.msgWarning("当前可用资源不足，暂不支持操作");
  // 恢复原状态
  row.updateStatus = original;

  // let text = row.updateStatus === 0 ? "启用" : "停用";
  // proxy.$modal.confirm('确认要' + text + '"' + row.name + '"的定时更新任务吗?').then(function () {
  //     return updateExtStruct(row);
  // }).then(() => {
  //     proxy.$modal.msgSuccess(text + "成功");
  //     getList();
  // }).catch(function () {
  //     row.updateStatus = row.updateStatus === 0 ? 1 : 0;
  // });
}

/* 立即执行一次 */
function handleRun(row) {
  return executeTask(row, true);
}

/** 新增按钮操作 */
function handleAdd() {
  proxy.$refs["extStructRef"].show({
    title: "新增结构化抽取任务",
  });
}

/** 修改按钮操作 */

//执行抽取
const extraction = (row) => {
  return executeTask(row);
};

const executingIds = ref(new Set());

function canExecuteTask(row, once) {
  if (!checkPermi(["ext:extStructTask:struct:edit"])) return false;
  return once
    ? Number(row.publishStatus) === 1 && Number(row.status) === 2
    : Number(row.publishStatus) !== 1 && ![1, 4].includes(Number(row.status));
}

async function executeTask(row, once = false) {
  if (executingIds.value.has(row.id) || !canExecuteTask(row, once)) return;
  executingIds.value.add(row.id);
  try {
    await proxy.$modal.confirm(
      once
        ? '确认要立即执行一次"' + row.name + '"任务吗?'
        : '是否确认执行任务名称为"' + row.name + '"的数据项？'
    );
    if (!canExecuteTask(row, once)) return;
    await (once ? runStructTask(row.id, row.updateType) : extExecuteExtraction({ id: row.id }));
    proxy.$modal.msgSuccess("操作成功，任务执行中");
    tableRef.value?.getList();
  } catch {
    // 取消不提交；接口异常由统一拦截器提示。
  } finally {
    executingIds.value.delete(row.id);
  }
}

//新增或者编辑成功
const struckOk = (val) => {
  console.log("--------aval--", val);
  proxy.$modal.msgSuccess(val);
  tableRef.value?.getList();
};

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

// /** 详情按钮操作 */
// function handleDetail(row) {
//     reset();
//     const _id = row.id || ids.value
//     getExtStruct(_id).then(response => {
//         form.value = response.data;
//         openDetail.value = true;
//         title.value = "结构化抽取任务详情";
//     });
// }
//
// /** 提交按钮 */
// function submitForm() {
//     proxy.$refs["extStructRef"].validate(valid => {
//         if (valid) {
//             if (form.value.id != null) {
//                 updateExtStruct(form.value).then(response => {
//                     proxy.$modal.msgSuccess("修改成功");
//                     open.value = false;
//                     getList();
//                 }).catch(error => {
//                 });
//             } else {
//                 addExtStruct(form.value).then(response => {
//                     proxy.$modal.msgSuccess("新增成功");
//                     open.value = false;
//                     getList();
//                 }).catch(error => {
//                 });
//             }
//         }
//     });
// }
// /** 导出按钮操作 */
// function handleExport() {
//     proxy.download('ext/extStruct/export', {
//         ...queryParams.value
//     }, `extStruct_${new Date().getTime()}.xlsx`)
// }
//
// /** ---------------- 导入相关操作 -----------------**/
// /** 导入按钮操作 */
// function handleImport() {
//     upload.title = "结构化抽取任务导入";
//     upload.open = true;
// }
//
// /** 下载模板操作 */
// function importTemplate() {
//     proxy.download("system/user/importTemplate", {}, `extStruct_template_${new Date().getTime()}.xlsx`)
// }
//
// /** 提交上传文件 */
// function submitFileForm() {
//     proxy.$refs["uploadRef"].submit();
// };
//
// /**文件上传中处理 */
// const handleFileUploadProgress = (event, file, fileList) => {
//     upload.isUploading = true;
// };
//
// /** 文件上传成功处理 */
// const handleFileSuccess = (response, file, fileList) => {
//     upload.open = false;
//     upload.isUploading = false;
//     proxy.$refs["uploadRef"].handleRemove(file);
//     proxy.$alert("<div style='overflow: auto;overflow-x: hidden;max-height: 70vh;padding: 10px 20px 0;'>" + response.msg + "</div>", "导入结果", {dangerouslyUseHTMLString: true});
//     getList();
// };
//
// /** ---------------------------------**/
//
// function routeTo(link, row) {
//     if (link !== "" && link.indexOf("http") !== -1) {
//         window.location.href = link;
//         return
//     }
//     if (link !== "") {
//         if (link === router.currentRoute.value.path) {
//             window.location.reload();
//         } else {
//             router.push({
//                 path: link,
//                 query: {
//                     id: row.id
//                 }
//             });
//         }
//     }
// }

// 抽取结果
function handleResult(row) {
  router.push({
    path: `/kg/ext/structuredResult`,
    query: {
      id: row.id,
      name: row.name,
      pageType: "1",
      pageNum: queryParams.value.pageNum,
      pageSize: queryParams.value.pageSize,
    },
  });
}

function routeTo(link, row) {
  console.log("--------aval--", link);
  if (link !== "" && link.indexOf("http") !== -1) {
    window.location.href = link;
    return;
  }
  if (link !== "") {
    if (link === router.currentRoute.value.path) {
      window.location.reload();
    } else {
      if (row) {
        router.push({
          path: link,
          query: {
            taskId: row.id,
          },
        });
      } else {
        router.push({
          path: link,
          query: {},
        });
      }
    }
  }
}

// 排序列顺序与实际显示的自定义列一致。
const tableSortColumns = computed(() => [
  {},
  ...(getColumnVisibility(1) ? [{ prop: "id" }] : []),
  ...(getColumnVisibility(2) ? [{ prop: "name" }] : []),
  ...(getColumnVisibility(18) ? [{ prop: "description" }] : []),
  ...(getColumnVisibility(3) ? [{ prop: "updateType" }] : []),
  ...(getColumnVisibility(4) ? [{ prop: "updateFrequency" }] : []),
  ...(getColumnVisibility(5) ? [{ prop: "status" }] : []),
  ...(getColumnVisibility(6) ? [{ prop: "publishStatus" }] : []),
  ...(getColumnVisibility(7) ? [{ prop: "updateStatus" }] : []),
  ...(getColumnVisibility(8) ? [{ prop: "publishBy" }] : []),
  ...(getColumnVisibility(9) ? [{ prop: "publishTime" }] : []),
  ...(getColumnVisibility(12) ? [{ prop: "createBy" }] : []),
  ...(getColumnVisibility(14) ? [{ prop: "createTime" }] : []),
  ...(getColumnVisibility(15) ? [{}] : []),
]);

const recordDetailRef = ref(null);

function handleDetail(row) {
  recordDetailRef.value?.show(row, async (id) => {
    const result = await getExtStruct(id);
    return { ...result, data: result.data.structTask || result.data };
  });
}

const { deleting, removeRows } = useRecordDelete({
  proxy,
  permission: "ext:extStructTask:struct:remove",
  noun: "结构化抽取任务",
  remove: (ids) => delExtStruct(ids),
  loadRecord: async (row) => {
    const result = await getExtStruct(row.id);
    return result.data.structTask || result.data;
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
  { key: "datasourceName", label: "数据源" },
  { key: "updateType", label: "更新类型", options: ext_update_type.value },
  { key: "updateFrequency", label: "更新频率" },
  { key: "description", label: "描述", multiline: true },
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
      permission: "ext:extStructTask:struct:edit",
      disabled: busy || published || executingIds.value.has(row.id),
      reason: busy ? "任务执行中或排队中" : "",
      run: () => extraction(row),
    },
    {
      key: "result",
      label: "抽取结果",
      icon: "View",
      disabled: Number(row.status) !== 2,
      run: () => handleResult(row),
    },
    {
      key: "detail",
      label: "详情",
      icon: "View",
      permission: "ext:extStructTask:struct:list",
      run: () => handleDetail(row),
    },
    ...(published && Number(row.status) === 2
      ? [
          {
            key: "run",
            label: "执行一次",
            icon: "VideoPlay",
            permission: "ext:extStructTask:struct:edit",
            disabled: executingIds.value.has(row.id),
            run: () => handleRun(row),
          },
        ]
      : []),
    {
      key: "edit",
      label: "修改",
      icon: "Edit",
      permission: "ext:extStructTask:struct:edit",
      disabled: busy || published,
      run: () => routeTo("/kg/ext/editStructTask", row),
    },
    {
      key: "remove",
      label: "删除",
      icon: "Delete",
      permission: "ext:extStructTask:struct:remove",
      disabled: deleting.value || !canDeleteTask(row),
      reason: published ? "已发布任务不可删除" : busy ? "任务执行中或排队中，不可删除" : "",
      run: () => handleDelete(row),
    },
  ];
}
</script>

<style scoped lang="scss">
:deep(.custom-struck .el-dialog__body) {
  height: 700px;
}
.card-button-group {
  width: 100px;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

// .user-time-cell {
//   line-height: 20px;

//   .time-text {
//     color: #8c8c8c;
//     font-size: 12px;
//   }
// }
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

.el-button.button-spacing-2 {
  padding-left: 18px;
}

.button-spacing-3 {
  margin-left: 12px;
}
</style>
