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
  <div ref="appContainer" class="app-container extraction-task-list">
    <qt-guide-tip tip-id="kg/ext/structTask.list" />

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
          type="primary"
          plain
          @click="routeTo(`/kg/ext/addStructTask`)"
          v-hasPermi="['ext:extStructTask:struct:add']"
          @mousedown="(e) => e.preventDefault()"
        >
          <i class="iconfont-mini icon-xinzeng mr5"></i>新增
        </el-button>
        <el-button
          type="danger"
          plain
          :disabled="multiple || deleting"
          @click="handleDelete()"
          v-hasPermi="['ext:extStructTask:struct:remove']"
          @mousedown="(e) => e.preventDefault()"
        >
          <i class="iconfont-mini icon-shanchu-huise mr5"></i>批量删除
        </el-button>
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
          <img :src="structuredTaskIcon" alt="" class="info-icon" />
        </template>
        <!-- 负责人沿用姓名、灰色电话的双行样式，联系电话复用公共用户关联方法。 -->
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
        <!--     运行控制   -->
        <template #runControl="{ row }">
          <div class="flex-column run-control">
            <div class="flex-center mb2">
              <span class="black-label mr5">发布状态:</span>
              <el-switch
                v-model="row.publishStatus"
              :loading="publishingIds.has(String(row.id))"
              :disabled="!checkPermi(['ext:extStructTask:struct:edit'])"
                :active-value="1"
                :inactive-value="0"
                @change="(value) => handleEnableChange(row, value)"
              />
            </div>
            <div class="flex-center">
              <span class="black-label mr5">调度状态:</span>
              <el-switch
                v-model="row.schedulingStatus"
                :loading="schedulingIds.has(String(row.id))"
                :disabled="!checkPermi(['ext:extStructTask:struct:edit'])"
                :active-value="0"
                :inactive-value="1"
                @change="(value) => handleStatusChange(row, value)"
              />
            </div>
          </div>
        </template>
        <!--最近执行信息-->
        <template #lastExecute="{ row }">
          <div class="flex-column">
            <qt-dict-tag
              class="execute-tag"
              :options="ext_task_status"
              :value="row.status"
              @click="showLogs(row)"
            />
            <div class="last-execute-info">
              <div class="last-execute-info__row struct-task-execution">
                <span class="last-execute-info__value">{{
                  row.lastExecuteTime
                    ? proxy.parseTime(
                        row.lastExecuteTime,
                        "{y}-{m}-{d} {h}:{i}"
                      )
                    : "-"
                }}</span>
                <span class="last-execute-info__value">耗时：{{ formatDuration(row.executeDuration) }}</span>
              </div>
            </div>
          </div>
        </template>

        <template #updateStrategy="{ row }">
          <div class="flex-column fz14">
            <div class="flex-center">
              <qt-dict-tag :options="ext_update_type" :value="row.updateType" />
            </div>
            <div class="flex-center mt7">
              <el-icon class="mr5 struct-task__clock"><Clock /></el-icon>
              <span
                class="text-ellipsis cron-text"
                :title="cronToZh(row.updateFrequency)"
                >{{ cronToZh(row.updateFrequency) || "-" }}</span>
            </div>
          </div>
        </template>

        <template #action="{ row }">
          <el-button
            link
            type="primary"
            icon="View"
            :disabled="row.status != 2"
            @click="handleResult(row)"
            >抽取结果</el-button>
          <el-button link type="primary" icon="View" v-hasPermi="['ext:extStructTask:struct:list']"
            @click="handleDetail(row)"
            >详情</el-button>
          <el-popover
            v-if="checkPermi(['ext:extStructTask:struct:edit', 'ext:extStructTask:struct:remove'])"
            placement="bottom"
            :width="150"
            popper-class="struct-task-action-popover"
            trigger="click"
          >
            <template #reference>
              <el-button link type="primary" icon="ArrowDown">更多</el-button>
            </template>
            <div class="task-action-list">
              <el-button
                link
                type="primary"
                icon="VideoPlay"
                :disabled="row.publishStatus === 1 || isRunning(row) || executingIds.has(String(row.id)) || deleting"
                v-hasPermi="['ext:extStructTask:struct:edit']"
                @click="handleRun(row)"
                >执行一次</el-button>
              <el-button
                link
                type="primary"
                icon="Edit"
                :disabled="row.publishStatus === 1 || isRunning(row) || executingIds.has(String(row.id)) || deleting"
                @click="handleUpdate(row)"
                v-hasPermi="['ext:extStructTask:struct:edit']"
                >修改任务</el-button>
              <el-button
                link
                type="danger"
                icon="Delete"
                :disabled="row.publishStatus === 1 || isRunning(row) || executingIds.has(String(row.id)) || deleting"
                @click="handleDelete(row)"
                v-hasPermi="['ext:extStructTask:struct:remove']"
                >删除任务</el-button>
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
      </qt-table>
    </qt-wrap>

    <TaskLogDialog ref="taskLogDialogRef" :append-to="appContainer" />
  </div>
</template>

<script setup name="ExtStruct">
import "@/views/ext/components/taskList.scss";
import { useRecordDelete } from "@/composables/useRecordDelete";
import { createTimeSearchItem, formatCreateTimeRange } from "@/utils/createTimeRange";
import { checkPermi } from "@/utils/permission";
import {
  listExtStruct,
  delExtStruct,
  runStructTask,
  updateStructTaskSchedule,
  updateStructTaskPublishStatus,
} from "@/api/ext/extStructTask/extStruct";
import { useSystemUsers } from "@/composables/useSystemUsers";
import { cronToZh } from "@/utils/cronUtils";
import { Clock } from "@element-plus/icons-vue";
import TaskLogDialog from "@/views/ext/extTaskLog/taskLogDialog.vue";
import structuredTaskIcon from "@/assets/modules/ext/icons/structured-extraction.svg";
import useDemoMode from "@/composables/useDemoMode";

const { proxy } = getCurrentInstance();
const isDemo = useDemoMode();
const { creatorPhones } = useSystemUsers();
const { ext_task_status, publish_status, ext_update_type } = proxy.useDict(
  "ext_task_status",
  "publish_status",
  "ext_update_type"
);

const tableRef = ref();
const appContainer = ref();
const taskLogDialogRef = ref();
const selectedRows = ref([]);
const multiple = ref(true);
const executingIds = ref(new Set());
const publishingIds = ref(new Set());
const schedulingIds = ref(new Set());
const router = useRouter();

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
        desc: "description",
        click: checkPermi(['ext:extStructTask:struct:list']) ? handleDetail : undefined,
      },
    },
    {
      label: "最近执行信息",
      width: 170,
      slot: "lastExecute",
      align: "left",
    },
    {
      label: "更新策略",
      width: 140,
      slot: "updateStrategy",
      align: "left",
    },
    { label: "运行控制", slot: "runControl", width: 140 },
    {
      label: "负责人",
      slot: "responsibleUser",
      width: 120,
      align: "left",
      headerAlign: "left",
      showOverflowTooltip: { effect: "light" },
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
      sortOrders: ["descending", "ascending"],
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
    {
      label: "操作",
      slot: "action",
      width: 280,
      fixed: "right",
    },
  ],
  func: listExtStruct,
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

// 记录当前分页，供抽取结果页返回时还原列表位置

function rememberPage(params) {
  Object.assign(currentPage, {
    pageNum: params.pageNum,
    pageSize: params.pageSize,
  });
}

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

/** 将执行耗时转换为秒或分秒展示，缺少数据时使用占位符。 */
function formatDuration(value) {
  if (value === null || value === undefined || value === "") return "-";
  if (!Number.isFinite(Number(value))) return "-";
  const seconds = Math.max(Math.round(Number(value)), 0);
  if (seconds < 60) return `${seconds}秒`;
  return `${Math.floor(seconds / 60)}分${seconds % 60}秒`;
}

/** 发布状态以后端 publishStatus 为准并归一为数字，供 el-switch 按数字回显；调度沿用 0 开启、1 关闭的接口约定。 */
function formatData(rows) {
  return rows.map(row => ({
    ...row,
    status: row.status == null || row.status === '' ? row.status : Number(row.status),
    publishStatus: Number(row.publishStatus ?? 0),
    schedulingStatus: Number(row.schedulingStatus ?? row.updateStatus ?? 1),
    description: row.description ?? row.remark
  }));
}

// 多选框选中数据
function handleSelectionChange(selection) {
  selectedRows.value = selection;
  multiple.value = !selection.length;
}

/** 任务关闭时拦截调度操作，并恢复开关变更前的状态。 */
async function handleStatusChange(row, value) {
  const previous = value === 0 ? 1 : 0;
  const key = String(row.id);
  if (!checkPermi(['ext:extStructTask:struct:edit']) || schedulingIds.value.has(key)) {
    row.schedulingStatus = previous;
    return;
  }
  if (value === 0 && row.publishStatus !== 1) {
    row.schedulingStatus = previous;
    proxy.$modal.msgWarning('请先发布任务，再开启调度');
    return;
  }
  schedulingIds.value.add(key);
  try {
    await proxy.$modal.confirm(value === 0 ? '是否确认开启调度？' : '是否确认关闭调度？');
    await updateStructTaskSchedule(row.id, value);
    row.updateStatus = value;
    proxy.$modal.msgSuccess('操作成功');
    tableRef.value?.getList();
  } catch {
    row.schedulingStatus = previous;
  } finally {
    schedulingIds.value.delete(key);
  }
}

/** 调度上线期间禁止关闭任务，需先下线调度后再关闭。 */
async function handleEnableChange(row, value) {
  const previous = value === 1 ? 0 : 1;
  const key = String(row.id);
  if (!checkPermi(['ext:extStructTask:struct:edit']) || publishingIds.value.has(key)) {
    row.publishStatus = previous;
    return;
  }
  if (value === 0 && row.updateStatus === 0) {
    row.publishStatus = previous;
    proxy.$modal.msgWarning('请先关闭调度，再取消发布');
    return;
  }
  publishingIds.value.add(key);
  try {
    await proxy.$modal.confirm(value === 1 ? '是否确认发布？' : '是否确认取消发布？');
    await updateStructTaskPublishStatus({ id: row.id, publishStatus: value });
    proxy.$modal.msgSuccess(value === 1 ? '发布成功' : '取消发布成功');
    tableRef.value?.getList();
  } catch {
    row.publishStatus = previous;
  } finally {
    publishingIds.value.delete(key);
  }
}

/** 点击执行状态标签查看任务日志，结构化任务 taskType 为 0 */
function showLogs(row) {
  taskLogDialogRef.value.show(row.id, 0);
}

/** 判断任务是否执行中或队列中（不可执行/修改/删除） */
function isRunning(row) {
  return [1, 4].includes(Number(row.status));
}

/* 立即执行一次 */
async function handleRun(row) {
  const key = String(row.id);
  if (!checkPermi(['ext:extStructTask:struct:edit']) || isRunning(row) || Number(row.publishStatus) === 1 || executingIds.value.has(key)) return;
  executingIds.value.add(key);
  try {
    await proxy.$modal.confirm('确认要立即执行一次“' + row.name + '”任务吗？');
    await runStructTask(row.id, row.updateType);
    proxy.$modal.msgWarning('任务执行中');
    tableRef.value?.getList();
  } catch {
    // 取消确认时不提交，接口异常由请求拦截器提示。
  } finally {
    executingIds.value.delete(key);
  }
}

/** 修改按钮操作 */
function handleUpdate(row) {
  if (!checkPermi(['ext:extStructTask:struct:edit']) || isRunning(row) || Number(row.publishStatus) === 1) return;
  routeTo('/kg/ext/editStructTask', row);
}

function handleDetail(row) {
  routeTo("/kg/ext/extStructTask/detail", row);
}

/** 删除按钮操作 */

function handleDelete(row) {
  const rows = row ? [row] : selectedRows.value;
  if (!rows.some(item => item.status != null && item.status !== '' && !isRunning(item) && Number(item.publishStatus) === 0)) {
    proxy.$modal.msgWarning('无可删除的数据');
    return;
  }
  return removeRows(rows);
}

// 抽取结果
function handleResult(row) {
  router.push({
    path: `/kg/ext/structuredResult`,
    query: {
      id: row.id,
      name: row.name,
      pageType: "1",
      pageNum: currentPage.pageNum,
      pageSize: currentPage.pageSize,
    },
  });
}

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
        query: row ? { taskId: row.id } : {},
      });
    }
  }
}

const { deleting, removeRows } = useRecordDelete({
  proxy, permission: 'ext:extStructTask:struct:remove', noun: '任务',
  canDelete: row => row.status != null && row.status !== '' && !isRunning(row) && Number(row.publishStatus) === 0,
  remove: ids => delExtStruct(ids.join(',')),
  refresh: () => { selectedRows.value = []; multiple.value = true; tableRef.value?.elTableRef?.clearSelection(); tableRef.value?.getList(); }
});
</script>

<style scoped lang="scss">
.struct-task__clock {
  color: var(--el-color-primary);
}

// 由可交互的外层承接禁用开关的悬浮提示，同时保持行内对齐。
.schedule-switch-wrapper {
  display: inline-flex;
  align-items: center;
}

.run-control {
  align-items: center;
}

.execute-tag {
  align-self: flex-start;
  cursor: pointer;
}

.struct-task-execution {
  flex-direction: column;
  align-items: flex-start;
  margin-top: var(--qt-space-1);
}

:global(.struct-task-action-popover .el-popover__content) {
  text-align: center;
}

:global(.struct-task-action-popover .task-action-list) {
  display: flex;
  flex-direction: column;
  align-items: center;
}

:global(.struct-task-action-popover .el-button) {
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
