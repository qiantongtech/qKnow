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
  <div ref="appContainer" class="app-container extraction-task-list">
    <qt-guide-tip tip-id="kg/ext/unstructTask.list" />

    <qt-wrap :columns="tableStore.columns" :table-ref="tableRef">
      <template #search>
        <qt-search-bar
          :items="searchStore.items"
          :params="tableStore.params"
          :table-ref="tableRef"
          :config="{ collapsedCount: 4 }"
        />
      </template>

      <template #actions-data>
        <el-button
          v-hasPermi="['ext:extUnstructTask:unstructtask:add']"
          plain
          type="primary"
          @click="handleAdd"
          @mousedown="(event) => event.preventDefault()"
          ><i class="iconfont-mini icon-xinzeng mr5" />新增</el-button><el-button
          :disabled="multiple || deleting"
          v-hasPermi="['ext:extUnstructTask:unstructtask:remove']"
          plain
          type="danger"
          @click="handleDelete()"
          @mousedown="(event) => event.preventDefault()"
          ><i class="iconfont-mini icon-shanchu-huise mr5" />批量删除</el-button>
          <div v-if="isDemo" class="hint-style">
          <el-icon class="icon">
            <info-filled />
          </el-icon>
          <span class="text">
            当前模型资源紧张，该功能暂不可用。建议您进行本地部署并自行配置模型密钥（API
            Key）来开启使用。
          </span>
        </div>
      </template>

      <qt-table v-bind="tableStore" ref="tableRef">
        <template #taskIcon>
          <img :src="unstructuredTaskIcon" alt="" class="info-icon" />
        </template>
        <template #lastExecute="{ row }">
          <div class="flex-column">
            <qt-dict-tag
              class="execute-tag"
              :options="ext_task_status"
              :value="row.status"
              @click="showLogs(row)"
            />
            <div class="last-execute-info">
              <div class="last-execute-info__row unstruct-task-execution">
                <span class="last-execute-info__value">{{
                  row.lastExecuteTime
                    ? formatDetailTime(row.lastExecuteTime)
                    : "-"
                }}</span>
                <span class="last-execute-info__value">耗时：{{ formatDuration(row.executeDuration) }}</span>
              </div>
            </div>
          </div>
        </template>

        <template #taskStatus="{ row }">
          <div class="flex-center task-status">
            <el-switch
              v-model="row.publishStatus"
              :loading="publishingIds.has(String(row.id))"
              :disabled="!checkPermi(['ext:extUnstructTask:unstructtask:edit'])"
              :active-value="1"
              :inactive-value="0"
              @change="(value) => handleValidFlagChange(row, value)"
            />
          </div>
        </template>

        <template #action="{ row }">
          <el-button
            :disabled="row.status !== 2"
            v-hasPermi="['ext:extUnstructTask:unstructtask:extractResults']"
            icon="View"
            link
            type="primary"
            @click="handleResult(row)"
            >抽取结果</el-button>
          <el-button icon="View" link type="primary" v-hasPermi="['ext:extUnstructTask:unstructtask:query']"
            @click="handleDetail(row)"
            >详情</el-button>

          <el-popover
            v-if="checkPermi(['ext:extUnstructTask:unstructtask:edit', 'ext:extUnstructTask:unstructtask:remove'])"
            placement="bottom"
            :width="150"
            popper-class="unstruct-task-action-popover"
            trigger="click"
          >
            <template #reference>
              <el-button icon="ArrowDown" link type="primary" @click.stop>更多</el-button>
            </template>
            <div class="task-action-list">
              <el-button
                :disabled="row.publishStatus === 1 || isRunning(row) || executingIds.has(String(row.id)) || deleting"
                icon="VideoPlay"
                link
                type="primary"
                v-hasPermi="['ext:extUnstructTask:unstructtask:edit']"
                @click="handleExecute(row)"
                >执行一次</el-button>
              <el-button
                :disabled="row.publishStatus === 1 || isRunning(row) || executingIds.has(String(row.id)) || deleting"
                icon="Edit"
                link
                type="primary"
                v-hasPermi="['ext:extUnstructTask:unstructtask:edit']"
                @click="handleEdit(row)"
              >
                修改任务
              </el-button>
              <el-button
                :disabled="row.publishStatus === 1 || isRunning(row) || executingIds.has(String(row.id)) || deleting"
                icon="Delete"
                link
                type="danger"
                v-hasPermi="['ext:extUnstructTask:unstructtask:remove']"
                @click="handleDelete(row)"
              >
                删除任务</el-button>
            </div>
          </el-popover>
        </template>
        <template #publishBy="{ row }">
          <div class="flex-column overflow-hidden">
            <span class="text-ellipsis" :title="row.publishBy || ''">{{
              row.publishBy || "-"
            }}</span>
            <span v-if="creatorPhones[row.publisherId]" class="desc-text">{{
              creatorPhones[row.publisherId]
            }}</span>
          </div>
        </template>
        <template #responsibleUser="{ row }">
          <div class="flex-column overflow-hidden">
            <span
              class="text-ellipsis"
              :title="row.responsiblePersonName || ''"
              >{{ row.responsiblePersonName || "-" }}</span>
            <span
              v-if="creatorPhones[row.responsibleUserId]"
              class="desc-text"
              >{{ creatorPhones[row.responsibleUserId] }}</span>
          </div>
        </template>
      </qt-table>
    </qt-wrap>

    <el-dialog
      v-model="open"
      :title="title"
      :append-to="appContainer"
      draggable
      width="900px"
      :close-on-click-modal="!submitting"
      :close-on-press-escape="!submitting"
      :show-close="!submitting"
      top="5vh"
      class="unstruct-task-dialog"
      @closed="resetTaskForm"
    >
      <template #header>
        <span class="el-dialog__title">{{ title }}</span>
      </template>
      <el-form
        ref="taskRef"
        :model="form"
        :rules="rules"
        label-width="110px"
        class="unstruct-task-form"
        v-loading="formLoading"
        :disabled="submitting || formLoading || !formReady"
        @submit.prevent
      >
        <div class="unstruct-task-dialog__content">
          <section class="unstruct-task-dialog__section">
            <div class="h2-titles mb15">基础信息</div>
            <qt-form-item label="任务名称" prop="name">
              <el-input
                v-model="form.name"
                maxlength="256"
                placeholder="请输入任务名称"
              />
            </qt-form-item>
            <qt-form-item label="责任人" prop="responsibleUserId">
              <el-select
                v-model="form.responsibleUserId"
                placeholder="请选择责任人"
                clearable
                filterable
                @change="handleResponsibleUserChange"
              >
                <el-option
                  v-for="user in userOptions"
                  :key="user.value"
                  :label="user.label"
                  :value="user.value"
                />
              </el-select>
            </qt-form-item>
            <qt-form-item label="联系电话" prop="responsiblePhone">
              <el-input
                :model-value="form.responsiblePhone"
                disabled
                placeholder="请输入联系电话"
              />
            </qt-form-item>
            <qt-form-item label="描述" prop="remark">
              <el-input
                v-model="form.remark"
                :maxlength="256"
                :rows="3"
                show-word-limit
                type="textarea"
                placeholder="请输入描述"
              />
            </qt-form-item>
          </section>
          <section class="unstruct-task-dialog__section">
            <div class="h2-titles mb15">导入文件</div>
            <div class="toolbar-with-tip">
              <el-button
                :disabled="form.status && form.status !== 0"
                plain
                type="primary"
                @click="selectFiles"
                class="unstruct-task__source-files-btn"
              >
                <i class="iconfont icon-upload-cloud-line mr5" />导入文件
              </el-button>
              <qt-guide-tip-panel
                type="plain"
                title="点击导入文件，选中结果将在下方列表中回显。"
              />
            </div>

            <qt-form-item prop="sourceFiles" label-width="0" class="unstruct-task__source-file-field"><div class="unstruct-task__source-files">
              <qt-table v-bind="sourceFileTableStore" ref="sourceFileTableRef">
                <template #fileName="{ row }">
                  {{ row.fileName || "-" }}
                </template>
                <template #description="{ row }">
                  {{ row.description || "-" }}
                </template>
                <template #fileSize="{ row }">
                  {{ formatSize(row.fileSize) }}
                </template>
                <template #action="{ $index }">
                  <el-button
                    :disabled="form.status && form.status !== 0"
                    icon="Delete"
                    link
                    type="danger"
                    @click="removeSourceFile($index)"
                    >删除
                  </el-button>
                </template>
              </qt-table>
            </div></qt-form-item>
          </section>
          <section class="unstruct-task-dialog__section">
            <div class="h2-titles mb15">三元组</div>
            <div class="toolbar-with-tip">
              <el-button
                :disabled="form.status && form.status !== 0"
                plain
                type="primary"
                @click="relationMultipleRef.open(form.relations)"
              >
                <i class="iconfont icon-upload-cloud-line mr5" />导入三元组
              </el-button>
              <qt-guide-tip-panel
                type="plain"
                title="点击导入三元组，选中结果将在下方列表中回显。"
              />
            </div>
            <qt-form-item prop="relations" label-width="0" class="unstruct-task__source-file-field">
              <div class="unstruct-task__source-files">
                <qt-table ref="relationTableRef" v-bind="relationTableStore">
                  <template #startSchemaId="{ row }">
                    {{ relationMultipleRef?.getLabelByValue(row.startSchemaId) || '-' }}
                  </template>
                  <template #endSchemaId="{ row }">
                    {{ relationMultipleRef?.getLabelByValue(row.endSchemaId) || '-' }}
                  </template>
                  <template #action="{ row }">
                    <el-button
                      :disabled="form.status && form.status !== 0"
                      icon="Delete"
                      link
                      type="danger"
                      @click="removeRelation(row)"
                    >删除</el-button>
                  </template>
                </qt-table>
              </div>
            </qt-form-item>
          </section>
        </div>
      </el-form>
      <template #footer><div class="dialog-footer">
          <el-button @click="open = false" :disabled="submitting">取 消</el-button><el-button :loading="submitting" :disabled="formLoading || !formReady" type="primary" @click="submitForm">确 定</el-button>
        </div></template>
    </el-dialog>

    <FileMultiple
      ref="fileMultipleRef"
      :append-to="appContainer"
      @confirm="confirmFiles"
    />
    <RelationMultiple
      ref="relationMultipleRef"
      :append-to="appContainer"
      @confirm="confirmRelations"
    />
    <TaskLogDialog ref="taskLogDialogRef" :append-to="appContainer" />
  </div>
</template>

<script setup name="AppUnstructTask">
import "@/views/ext/components/taskList.scss";
import { useRecordDelete } from "@/composables/useRecordDelete";
import { createTimeSearchItem, formatCreateTimeRange } from "@/utils/createTimeRange";
import { checkPermi } from "@/utils/permission";
import {
  addUnstructTask,
  strutCancelReleaseByTaskId,
  delUnstructTask,
  executeExtraction,
  getUnstructTask,
  listUnstructTask,
  strutReleaseByTaskId,
  updateUnstructTask,
} from "@/api/ext/extUnstructTask/unstructTask";
import FileMultiple from "./fileMultiple.vue";
import RelationMultiple from "@/views/ext/extSchemaRelation/selection/relationMultiple.vue";
import { listByIds } from "@/api/ext/extSchemaRelation/relation";
import { getDocument } from "@/api/kg/knowledge/document";
import { formatSize } from "@/views/ext/components/taskFormat";
import TaskLogDialog from "@/views/ext/extTaskLog/taskLogDialog.vue";
import unstructuredTaskIcon from "@/assets/modules/ext/icons/unstructured-extraction.svg";
import { useSystemUsers } from "@/composables/useSystemUsers.js";
import { useRouter } from "vue-router";
import { ref } from "vue";
import useDemoMode from "@/composables/useDemoMode";

const { proxy } = getCurrentInstance();
const isDemo = useDemoMode();
const router = useRouter();
const { creatorPhones, userOptions, loadUsers } = useSystemUsers();
const { ext_task_status, publish_status } = proxy.useDict(
  "ext_task_status",
  "publish_status"
);
const appContainer = ref();
const tableRef = ref();
const sourceFileTableRef = ref();
const taskRef = ref();
const fileMultipleRef = ref();
const relationMultipleRef = ref();
const relationTableRef = ref();
const taskLogDialogRef = ref();
const submitting = ref(false);
const formLoading = ref(false);
const formReady = ref(true);
let formVersion = 0;
const open = ref(false);
watch(open, value => { if (!value) formVersion++; }, { flush: 'sync' });
onBeforeUnmount(() => { formVersion++; });
const title = ref("");
const selectedRows = ref([]);
const multiple = ref(true);
const executingIds = ref(new Set());
const publishingIds = ref(new Set());
const form = ref({});

const rules = {
  relations: [{ required: true, type: "array", min: 1, message: "请导入三元组", trigger: "change" }],
  name: [{ required: true, message: "请输入任务名称", trigger: "blur" }],
  responsibleUserId: [
    { required: true, message: "请选择责任人", trigger: "change" },
  ],
  responsiblePhone: [
    { required: true, message: "请输入联系电话", trigger: "blur" },
  ],
  sourceFiles: [
    {
      required: true,
      type: "array",
      min: 1,
      message: "请选择导入文件",
      trigger: "change",
    },
  ],
};

function refreshSourceFileTable() {
  nextTick(() => sourceFileTableRef.value?.getList());
}
// 记录当前分页，供抽取结果页返回时还原列表位置
const route = useRoute();
const currentPage = reactive({ pageNum: Math.max(1, Number(route.query.pageNum) || 1), pageSize: Math.max(1, Number(route.query.pageSize) || 10) });
const tableStore = reactive({
  config: {
    sort: { prop: "orderByColumn", order: "isAsc" },
    pagination: { params: { ...currentPage } },
    table: {
      stripe: true,
      rowKey: "id",
      defaultSort: { prop: "createTime", order: "descending" },
      onSelectionChange: handleSelectionChange,
    },
  },
  columns: [
    {
      type: "selection",
      width: 55,
      minWidth: 55,
    },
    {
      label: "编号",
      prop: "id",
      minWidth: 60,
      width: 60,
      sortable: "custom",
      sortableKey: "id",
      sortOrders: ["descending", "ascending"],
    },
    {
      label: "任务信息",
      minWidth: 400,
      align: "left",
      info: {
        iconSlot: "taskIcon",
        title: "name",
        desc: "remark",
        click: checkPermi(['ext:extUnstructTask:unstructtask:query']) ? handleDetail : undefined,
      },
    },
    {
      label: "最近执行信息",
      width: 190,
      slot: "lastExecute",
      align: "left",
    },
    { label: "发布状态", slot: "taskStatus", width: 90 },
    {
      label: "负责人",
      width: 120,
      slot: "responsibleUser",
      align: "left",
    },
    {
      label: "发布人",
      width: 120,
      align: "left",
      slot: "publishBy",
    },
    {
      label: "发布时间",
      prop: "publishTime",
      date: true,
      width: 150,
      sortable: "custom",
      sortableKey: "publish_time",
    },

    {
      label: "创建时间",
      prop: "createTime",
      date: true,
      width: 150,
      sortable: "custom",
      sortableKey: "create_time",
      sortOrders: ["descending", "ascending"],
    },
    { label: "操作", slot: "action", width: 240, fixed: "right" },
  ],
  func: listUnstructTask,
  params: {
    name: null,
    status: null,
    publishStatus: null,
    createTime: null,
  },
  events: {
    formatParams: formatCreateTimeRange,
    formatData,
    onPageCurrentChange: rememberPage,
    onPageSizeChange: rememberPage,
  },
});
const relationTableStore = reactive({
  config: {
    notPagination: true,
    initResquest: false,
    table: { stripe: true, rowKey: "id" },
  },
  columns: [
    { label: "起点", prop: "startSchemaId", slot: "startSchemaId", align: "left", minWidth: 180 },
    { label: "关系", prop: "relation", align: "left", minWidth: 220 },
    { label: "终点", prop: "endSchemaId", slot: "endSchemaId", align: "left", minWidth: 180 },
    { label: "操作", slot: "action", align: "center", width: 100, minWidth: 100 },
  ],
  func: () => Promise.resolve({ data: form.value.relations || [] }),
});
const sourceFileTableStore = reactive({
  config: {
    notPagination: true,
    initResquest: false,
    table: {
      stripe: true,
      rowKey: "id",
    },
  },
  columns: [
    {
      label: "文件名称",
      prop: "fileName",
      width: 300,
      slot: "fileName",
      minWidth: 300,
      align: 'left',
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "文件描述",
      prop: "description",
      slot: "description",
      minWidth: 300,
      align: 'left',
      showOverflowTooltip: { effect: "light" },
    },
    { label: "文件大小", prop: "fileSize", slot: "fileSize", width: 110 },
    { label: "操作", slot: "action", align: "center" },
  ],
  func: () => Promise.resolve({ data: form.value.sourceFiles || [] }),
});
const searchStore = reactive({
  items: [
    { label: "任务名称", prop: "name", component: { is: "input" } },
    {
      label: "执行状态",
      prop: "status",
      component: { is: "select", options: ext_task_status },
    },
    {
      label: "发布状态",
      prop: "publishStatus",
      component: { is: "select", options: publish_status },
    },
    createTimeSearchItem(),
  ],
});

function rememberPage(params) {
  Object.assign(currentPage, {
    pageNum: params.pageNum,
    pageSize: params.pageSize,
  });
}

// 负责人选择变化时更新电话（按字符串比对，兼容数字/字符串类型）
function handleResponsibleUserChange(value) {
  const user = userOptions.value.find(
    (user) => String(user.value) === String(value)
  );
  form.value.responsiblePhone = user?.phone || "";
  form.value.responsiblePersonName = user?.label || "";
}

/** 加载系统用户选项，电话取自用户资料；只采纳当前弹窗的最新请求。 */

/** 将后端返回的执行秒数转换为列表展示文案。 */
function formatDuration(value) {
  if (value === null || value === undefined || value === "") return "-";
  if (!Number.isFinite(Number(value))) return "-";
  const seconds = Math.max(Math.round(Number(value)), 0);
  if (seconds < 60) return `${seconds}秒`;
  return `${Math.floor(seconds / 60)}分${seconds % 60}秒`;
}

/** 详情时间统一展示到秒，兼容接口返回的 ISO 时间字符串。 */
function formatDetailTime(value) {
  return value ? proxy.parseTime(value, "{y}-{m}-{d} {h}:{i}") || "-" : "-";
}

/** 任务状态开关：接口未返回 validFlag 时按启用展示，publishStatus 为空时归一为未发布(0)。 */
function formatData(rows) {
  return rows.map(row => ({
    ...row,
    status: row.status == null || row.status === '' ? row.status : Number(row.status),
    publishStatus: Number(row.publishStatus ?? 0),
    description: row.description ?? row.remark
  }));
}

/** 切换任务发布状态。 */
async function handleValidFlagChange(row, value) {
  const previous = value === 1 ? 0 : 1;
  const key = String(row.id);
  if (!checkPermi(['ext:extUnstructTask:unstructtask:edit']) || publishingIds.value.has(key)) {
    row.publishStatus = previous;
    return;
  }
  publishingIds.value.add(key);
  try {
    await proxy.$modal.confirm(value === 1 ? '是否确认发布？' : '是否确认取消发布？');
    await (value === 1
      ? strutReleaseByTaskId({ taskId: row.id })
      : strutCancelReleaseByTaskId({ taskId: row.id }));
    proxy.$modal.msgSuccess(value === 1 ? '发布成功' : '取消发布成功');
    tableRef.value?.getList();
  } catch {
    row.publishStatus = previous;
  } finally {
    publishingIds.value.delete(key);
  }
}

/** 记录列表多选结果。 */
function handleSelectionChange(rows) {
  selectedRows.value = rows;
  multiple.value = !rows.length;
}

/** 重置任务表单。 */
function resetTaskForm() {
  formVersion++;
  formLoading.value = false;
  formReady.value = true;
  form.value = { id: null, name: '', relations: [], remark: '', status: 0,
    responsibleUserId: null, responsiblePersonName: '', responsiblePhone: '', sourceFiles: [] };
  nextTick(() => taskRef.value?.clearValidate());
}

/** 打开新增任务弹框。 */
function handleAdd() {
  resetTaskForm();
  title.value = "新增非结构化抽取任务";
  open.value = true;
  nextTick(() => relationTableRef.value?.getList());
  refreshSourceFileTable();
}

/** 打开修改任务弹框。 */
async function handleEdit(row) {
  if (!checkPermi(['ext:extUnstructTask:unstructtask:edit']) || isRunning(row) || Number(row.publishStatus) === 1) return;
  resetTaskForm();
  const version = formVersion;
  title.value = '修改非结构化抽取任务';
  open.value = true;
  formLoading.value = true;
  formReady.value = false;
  try {
    const [{ data }, users] = await Promise.all([getUnstructTask(row.id), userOptions.value.length ? userOptions.value : loadUsers()]);
    if (version !== formVersion || !open.value) return;
    const user = users.find(item => String(item.value) === String(data.responsibleUserId));
    const relationIds = (data.relRelationDOList || []).map(item => item.relationId);
    let relations = [];
    if (relationIds.length) {
      const [result] = await Promise.all([
        listByIds(relationIds),
        relationMultipleRef.value.getAllList(),
      ]);
      if (version !== formVersion || !open.value) return;
      relations = result.data || [];
    }
    const sourceFiles = await Promise.all((data.relPageReqVOS || []).map(async item => {
      const detail = await getDocument(item.docId).then(response => response.data || {}).catch(() => ({}));
      return { id: item.docId, fileName: item.docName || detail.fileName || detail.name,
        description: detail.description || item.description, fileSize: detail.fileSize ?? detail.size ?? item.fileSize };
    }));
    if (version !== formVersion || !open.value) return;
    form.value = { ...data, relations, status: Number(data.status ?? 0),
      responsibleUserId: user?.value ?? data.responsibleUserId ?? null,
      responsiblePersonName: data.responsiblePersonName || user?.label || '',
      responsiblePhone: data.responsiblePhone || user?.phone || '', sourceFiles };
    formReady.value = true;
    refreshSourceFileTable();
    nextTick(() => relationTableRef.value?.getList());
  } catch {
    // 请求层提示错误，加载失败时禁止提交空的修改草稿。
  } finally {
    if (version === formVersion) formLoading.value = false;
  }
}

/** 打开文件选择弹框。 */
function selectFiles() {
  fileMultipleRef.value.open(form.value.sourceFiles);
}

/** 同步关系多选结果和三元组校验状态。 */
function confirmRelations(rows) {
  form.value.relations = rows;
  taskRef.value?.validateField("relations").catch(() => {});
  relationTableRef.value?.getList();
}

/** 仅从当前任务移除关系。 */
function removeRelation(row) {
  confirmRelations(form.value.relations.filter(item => item.id !== row.id));
}

/** 接收文件选择结果。 */
function confirmFiles(rows) {
  form.value.sourceFiles = rows.map((item) => ({
    id: item.id,
    fileName: item.fileName,
    description: item.description,
    fileSize: item.fileSize,
  }));
  taskRef.value?.validateField("sourceFiles").catch(() => {});
  refreshSourceFileTable();
}

/** 删除已选文件。 */
function removeSourceFile(index) {
  form.value.sourceFiles.splice(index, 1);
  taskRef.value?.validateField("sourceFiles").catch(() => {});
  refreshSourceFileTable();
}

/** 提交新增或修改任务。 */
async function submitForm() {
  if (submitting.value || formLoading.value || !formReady.value) return;
  submitting.value = true;
  try {
    const valid = await taskRef.value?.validate().catch(() => false);
    if (!valid) return;
    const data = { id: form.value.id, name: form.value.name, remark: form.value.remark,
      responsiblePersonName: form.value.responsiblePersonName,
      responsibleUserId: form.value.responsibleUserId,
      params: {
        docIds: form.value.sourceFiles.map(item => item.id).join(','),
        relationIds: form.value.relations.map(item => item.id).join(','),
      },
    };
    await (data.id != null ? updateUnstructTask(data) : addUnstructTask(data));
    proxy.$modal.msgSuccess(data.id != null ? '修改成功' : '新增成功');
    open.value = false;
    tableRef.value?.getList();
  } catch {
    // 请求层提示错误，失败时保留草稿。
  } finally {
    submitting.value = false;
  }
}

/** 判断任务是否执行中或队列中（不可执行/修改/删除）。 */
function isRunning(row) {
  return [1, 4].includes(Number(row.status));
}

/** 执行抽取任务。 */
async function handleExecute(row) {
  const key = String(row.id);
  if (!checkPermi(['ext:extUnstructTask:unstructtask:edit']) || isRunning(row) || Number(row.publishStatus) === 1 || executingIds.value.has(key)) return;
  executingIds.value.add(key);
  try {
    await proxy.$modal.confirm('是否确认执行任务“' + row.name + '”？');
    await executeExtraction({ id: row.id });
    proxy.$modal.msgSuccess('任务已进入抽取队列');
    tableRef.value?.getList();
  } catch {
    // 取消确认时不提交，接口异常由请求拦截器提示。
  } finally {
    executingIds.value.delete(key);
  }
}

/** 打开任务执行日志。 */
function showLogs(row) {
  if (checkPermi(['ext:extUnstructTask:unstructtask:taskLog'])) taskLogDialogRef.value?.show(row.id, 1);
}

/** 打开当前任务的独立详情页。 */
function handleDetail(row) {
  if (!checkPermi(['ext:extUnstructTask:unstructtask:query'])) return;
  router.push({ path: "/kg/ext/unstructTask/detail", query: { taskId: row.id } });
}

/** 查看非结构化抽取结果。 */
function handleResult(row) {
  router.push({
    path: "/kg/ext/extractResults",
    query: {
      id: row.id,
      name: row.name,
      pageType: "2",
      pageNum: currentPage.pageNum,
      pageSize: currentPage.pageSize,
    },
  });
}

/** 删除任务。 */
function handleDelete(row) {
  const rows = row ? [row] : selectedRows.value;
  if (!rows.some(item => item.status != null && item.status !== '' && !isRunning(item) && Number(item.publishStatus) === 0)) {
    proxy.$modal.msgWarning('无可删除的数据');
    return;
  }
  return removeRows(rows);
}

const { deleting, removeRows } = useRecordDelete({
  proxy, permission: 'ext:extUnstructTask:unstructtask:remove', noun: '任务',
  canDelete: row => row.status != null && row.status !== '' && !isRunning(row) && Number(row.publishStatus) === 0,
  remove: ids => delUnstructTask(ids.join(',')),
  refresh: () => { selectedRows.value = []; multiple.value = true; tableRef.value?.elTableRef?.clearSelection(); tableRef.value?.getList(); }
});
</script>

<style scoped lang="scss">
.unstruct-task__source-files {
  width: 100%;
}

.unstruct-task__source-file-field :deep(.el-form-item__label) {
  display: none;
}

.toolbar-with-tip {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
  gap: 12px;
}

.task-status {
  justify-content: center;
}

.execute-tag {
  align-self: flex-start;
  cursor: pointer;
}

.unstruct-task-execution {
  flex-direction: column;
  align-items: flex-start;
  margin-top: var(--qt-space-1);
}

:global(.unstruct-task-action-popover .el-popover__content) {
  text-align: center;
}

:global(.unstruct-task-action-popover .task-action-list) {
  display: flex;
  flex-direction: column;
  align-items: center;
}

:global(.unstruct-task-action-popover .el-button) {
  width: 100%;
  margin-left: 0;
  justify-content: center;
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
