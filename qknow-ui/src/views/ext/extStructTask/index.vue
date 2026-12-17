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
    <qt-wrap
      :columns="columns"
      :table-ref="tableRef"
      :config="{ fullContent: false }"
    >
      <template #search>
        <qt-search-bar
          v-bind="searchStore"
          :params="queryParams"
          :config="{ form: { class: 'btn-style' } }"
          @query="handleQuery"
          @reset="resetQuery"
        >
        <template #fields>
        <el-form-item label="任务名称" prop="name">
          <el-input
            v-model="queryParams.name"
            placeholder="请输入任务名称"
            clearable
            @keyup.enter="handleQuery"
            class="el-form-input-width"
          />
        </el-form-item>
        <el-form-item label="任务状态" prop="status">
          <el-select
            v-model="queryParams.status"
            placeholder="任务状态"
            clearable
            class="select-size"
          >
            <el-option
              v-for="dict in ext_task_status"
              :key="dict.value"
              :label="dict.label"
              :value="parseInt(dict.value)"
            ></el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="发布状态" prop="publishStatus">
          <el-select
            v-model="queryParams.publishStatus"
            placeholder="发布状态"
            clearable
            class="select-size"
          >
            <el-option
              v-for="dict in publish_status"
              :key="dict.value"
              :label="dict.label"
              :value="parseInt(dict.value)"
            ></el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="创建时间" prop="reportTime">
          <el-date-picker
            v-model="daterangeCreateTime"
            value-format="YYYY-MM-DD"
            type="daterange"
            range-separator="-"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            :clearable="false"
            class="el-form-input-width"
          ></el-date-picker>
        </el-form-item>

        </template>
        <template #actions>
          <el-form-item>
            <el-button
              plain
              type="primary"
              @click="handleQuery"
              @mousedown="(e) => e.preventDefault()"
            >
              <i class="iconfont-mini icon-a-zu22377 mr5"></i>查询
            </el-button>
            <el-button @click="resetQuery" @mousedown="(e) => e.preventDefault()">
              <i class="iconfont-mini icon-a-zu22378 mr5"></i>重置
            </el-button>
          </el-form-item>
        </template>
        </qt-search-bar>
      </template>
      <template #actions-data>
        <el-button
          v-hasPermi="['ext:extStructTask:struct:add']"
          type="primary"
          plain
          @click="routeTo(`/kg/ext/addStructTask`)"
          @mousedown="(e) => e.preventDefault()"
        >
          <i class="iconfont-mini icon-xinzeng mr5"></i>新增
        </el-button>
        <el-button
          type="danger"
          plain
          :disabled="ids.length == 0"
          @click="handleDelete()"
          @mousedown="(e) => e.preventDefault()"
        >
          <i class="iconfont-mini icon-shanchu-huise mr5"></i>删除
        </el-button>
        <div class="hint-style">
          <el-icon class="icon">
            <info-filled />
          </el-icon>
          <span
            class="text"
          >当前模型资源紧张，该功能暂不可用。建议您进行本地部署并自行配置模型密钥（API
            Key）来开启使用。</span>
        </div>
      </template>
      <template #default>
      <qt-table
        ref="tableRef"
        v-bind="tableStore"
       :columns="tableSortColumns"
>
        <template #columns>
        <el-table-column type="selection" :selectable="selectable" width="55" />
        <el-table-column
          v-if="getColumnVisibility(1)"
          label="编号"
          align="center"
          prop="id"
          sortable="custom"
          :sort-orders="['descending', 'ascending']"
        />
        <el-table-column
          v-if="getColumnVisibility(2)"
          label="任务名称"
          prop="name"
          width="200"
          align="left"
          :show-overflow-tooltip="{ effect: 'light' }"
        >
          <template #default="scope">
            {{ scope.row.name || "-" }}
          </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility(18)"
          label="描述"
          align="left"
          prop="description"
          min-width="260"
          :show-overflow-tooltip="{ effect: 'light' }"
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
              <qt-dict-tag
                :options="ext_update_type"
                :value="scope.row.updateType"
              />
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
              <qt-dict-tag
                :options="publish_status"
                :value="scope.row.publishStatus"
              />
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
          align="left"
          prop="publishBy"
          width="140"
        >
          <template #default="scope">
            <div class="user-time-cell">
              <div>{{ scope.row.publishBy || "-" }}</div>
              <div class="time-text">
                {{
                  scope.row.publishTime == null
                    ? "-"
                    : parseTime(scope.row.publishTime, "{y}-{m}-{d} {h}:{i}")
                }}
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column
          v-if="getColumnVisibility(12)"
          label="创建人"
          align="center"
          prop="createBy"
        >
          <template #default="scope">
            {{ scope.row.createBy || "-" }}
          </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility(14)"
          label="创建时间"
          align="center"
          prop="createTime"
          width="140"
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
          v-if="getColumnVisibility(15)"
          label="操作"
          align="center"
          class-name="small-padding fixed-width"
          fixed="right"
          width="220"
        >
          <template #default="scope">
            <el-button
              v-if="scope.row.publishStatus != 1"
              v-hasPermi="['ext:extStructTask:struct:edit']"
              link
              type="primary"
              icon="VideoPlay"
              @click="extraction(scope.row)"
            >执行
            </el-button>
            <el-button
              v-if="scope.row.status == 2"
              link
              type="primary"
              icon="view"
              @click="handleResult(scope.row)"
            >抽取结果
            </el-button>
            <template
              v-if="scope.row.publishStatus != 1 && scope.row.status == 2"
            >
              <el-popover
                v-if="scope.row.publishStatus != 1"
                placement="bottom"
                :width="150"
                trigger="click"
              >
                <template #reference>
                  <el-button
                    type="primary"
                    icon="ArrowDown"
                    link
                    @click.stop
                  >更多</el-button>
                </template>
                <div class="card-button-group">
                  <!-- <el-button
                    link
                    type="primary"
                    style="margin-left: 12px"
                    v-if="scope.row.status == 2"
                    icon="VideoPlay"
                    @click="handleRun(scope.row)"
                    >执行一次
                  </el-button> -->
                  <el-button
                    v-if="scope.row.publishStatus != 1"
                    v-hasPermi="['ext:extStructTask:struct:edit']"
                    link
                    type="primary"
                    icon="Edit"
                    @click="routeTo(`/kg/ext/editStructTask`, scope.row)"
                    class="button-spacing"
                  >修改
                  </el-button>
                  <el-button
                    v-if="scope.row.publishStatus != 1"
                    v-hasPermi="['ext:extStructTask:struct:remove']"
                    link
                    type="danger"
                    icon="Delete"
                    @click="handleDelete(scope.row)"
                    class="button-spacing-2"
                  >删除
                  </el-button>
                </div>
              </el-popover>
            </template>
            <template v-else>
              <el-button
                v-if="scope.row.status == 2"
                link
                type="primary"
                icon="VideoPlay"
                @click="handleRun(scope.row)"
                class="button-spacing-3"
              >执行一次
              </el-button>
              <el-button
                v-if="scope.row.publishStatus != 1"
                v-hasPermi="['ext:extStructTask:struct:edit']"
                link
                type="primary"
                icon="Edit"
                @click="handleUpdate(scope.row)"
              >编辑
              </el-button>
              <el-button
                v-if="scope.row.publishStatus != 1"
                v-hasPermi="['ext:extStructTask:struct:remove']"
                link
                type="danger"
                icon="Delete"
                @click="handleDelete(scope.row)"
              >删除
              </el-button>
            </template>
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
  </div>
</template>

<script setup name="ExtStruct">
import { useQtTableParams } from '@/composables/useQtTableParams';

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
const searchStore = reactive({ items: [] });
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
    workspaceId: [
      { required: true, message: "工作区id不能为空", trigger: "blur" },
    ],
    name: [{ required: true, message: "任务名称不能为空", trigger: "blur" }],
    status: [
      { required: true, message: "任务状态不能为空", trigger: "change" },
    ],
    publishStatus: [
      { required: true, message: "发布状态不能为空", trigger: "change" },
    ],
    publishTime: [
      { required: true, message: "发布时间不能为空", trigger: "blur" },
    ],
    publisherId: [
      { required: true, message: "发布人id不能为空", trigger: "blur" },
    ],
    updateType: [
      { required: true, message: "更新类型不能为空", trigger: "blur" },
    ],
    updateFrequency: [
      { required: true, message: "更新频率不能为空", trigger: "blur" },
    ],
    datasourceId: [
      { required: true, message: "数据源id不能为空", trigger: "blur" },
    ],
    datasourceName: [
      { required: true, message: "数据源不能为空", trigger: "blur" },
    ],
    validFlag: [
      { required: true, message: "是否有效不能为空", trigger: "blur" },
    ],
    delFlag: [{ required: true, message: "删除标志不能为空", trigger: "blur" }],
    createTime: [
      { required: true, message: "创建时间不能为空", trigger: "blur" },
    ],
    updateTime: [
      { required: true, message: "更新时间不能为空", trigger: "blur" },
    ],
  },
});

const { queryParams, form, rules } = toRefs(data);

const daterangeCreateTime = ref([]);

/** 查询结构化抽取任务列表 */
const taskDescriptionMap = {
  用户信息抽取:
    "从用户资料中抽取姓名、昵称、年龄、邮箱、标签、注册时间等基础属性信息。",
  医疗信息抽取:
    "面向医疗业务数据抽取疾病、诊断、检查、治疗、药物等核心医学信息。",
  医疗器械信息抽取:
    "抽取医疗器械名称、型号、类别、适用科室、生产企业及基础管理信息。",
  疾病治疗信息抽取:
    "围绕疾病治疗过程抽取治疗方式、用药方案、干预措施和疗效相关信息。",
  人物信息综合抽取:
    "从人物资料中综合抽取身份信息、角色标签、所属关系及个人属性数据。",
  疾病治疗综合抽取:
    "整合疾病、症状、诊断、治疗方案和康复建议，形成疾病治疗综合信息。",
  企业信息综合抽取:
    "抽取企业名称、行业类型、注册地址、经营范围、联系方式等企业基础信息。",
  企业人员信息抽取:
    "抽取企业人员姓名、岗位、部门、职责、联系方式及组织归属信息。",
  药物治疗信息抽取:
    "抽取药物名称、适应症、用法用量、不良反应和治疗场景等用药信息。",
  医疗器械使用信息抽取:
    "抽取医疗器械使用流程、操作规范、适用场景、维护要求及安全注意事项。",
  健康人员体检抽取:
    "抽取体检人员基础信息、检查项目、体检指标、异常结果和健康建议。",
};

const taskDescriptionIdMap = {
  1: taskDescriptionMap["用户信息抽取"],
  3: taskDescriptionMap["医疗信息抽取"],
  4: taskDescriptionMap["医疗器械信息抽取"],
  5: taskDescriptionMap["疾病治疗信息抽取"],
  6: taskDescriptionMap["人物信息综合抽取"],
  7: taskDescriptionMap["疾病治疗综合抽取"],
  8: taskDescriptionMap["企业信息综合抽取"],
  9: taskDescriptionMap["企业人员信息抽取"],
  10: taskDescriptionMap["药物治疗信息抽取"],
  11: taskDescriptionMap["医疗器械使用信息抽取"],
  12: taskDescriptionMap["健康人员体检抽取"],
};

const getTaskDescription = (row) => {
  const taskName = row.name ? row.name.trim() : "";
  return (
    taskDescriptionMap[taskName] ||
    taskDescriptionIdMap[row.id] ||
    row.remark ||
    "-"
  );
};

const tableStore = reactive({
  config: {
    sort: { prop: "orderByColumn", order: "isAsc" },
    table: {
      stripe: true,
      defaultSort: { prop: "createTime", order: "desc" },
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
  const requestParams = { ...params, params: { ...params.params } };
  if (daterangeCreateTime.value?.length === 2) {
    const [startDate, endDate] = daterangeCreateTime.value;
    const nextDay = new Date(endDate);
    nextDay.setDate(nextDay.getDate() + 1);
    requestParams.params.beginCreateTime = startDate;
    requestParams.params.endCreateTime = nextDay.toISOString().split("T")[0];
  }
  return requestParams;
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
  tableRef.value?.resetQuery();
}

/** 重置按钮操作 */
function resetQuery() {
  queryParams.value.name = null;
  queryParams.value.status = null;
  queryParams.value.publishStatus = null;
  daterangeCreateTime.value = [];
  queryParams.value.params = {};
  queryParams.value.pageNum = 1;
  tableRef.value?.resetQuery();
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
  proxy.$modal
    .confirm('确认要立即执行一次"' + row.name + '"任务吗?')
    .then(function () {
      return runStructTask(row.id, row.updateType);
    })
    .then(() => {
      proxy.$modal.msgWarning("任务执行中");
      tableRef.value?.getList();
    })
    .catch(() => {});
}

/** 新增按钮操作 */
function handleAdd() {
  proxy.$refs["extStructRef"].show({
    title: "新增结构化抽取任务",
  });
}

/** 修改按钮操作 */
function handleUpdate(row) {
  if (row.status == 1) {
    proxy.$modal.msgWarning("任务执行中");
    return;
  }
  proxy.$refs["extStructRef"].show({
    id: row.id,
    title: "编辑结构化抽取任务",
  });
  // router.push({
  //     path: '/ext/editStructTask',
  //     query: {
  //         id: row.id
  //     }
  // });
}

//执行抽取
const extraction = (row) => {
  if (row.status == 1) {
    proxy.$modal.msgWarning("任务执行中");
    return;
  }
  proxy.$modal
    .confirm('是否确认执行任务名称为"' + row.name + '"的数据项？')
    .then(function () {})
    .then(() => {
      extExecuteExtraction({ id: row.id }).then((res) => {
        if (res && res.code == 200) {
          proxy.$modal.msgSuccess("操作成功,执行中");
          tableRef.value?.getList();
        }
      });
    })
    .catch(() => {});
};

//新增或者编辑成功
const struckOk = (val) => {
  console.log("--------aval--", val);
  proxy.$modal.msgSuccess(val);
  tableRef.value?.getList();
};

/** 删除按钮操作 */
function canDeleteTask(row) {
  return ![1, 4].includes(Number(row.status));
}

function handleDelete(row) {
  if (row) {
    if (!canDeleteTask(row)) {
      proxy.$modal.msgWarning(
        row.status == 4 ? "任务已在队列中" : "任务执行中"
      );
      return;
    }

    proxy.$modal
      .confirm('是否确认删除任务名称为"' + row.name + '"的数据项？')
      .then(function () {
        return delExtStruct(row.id);
      })
      .then(() => {
        tableRef.value?.getList();
        proxy.$modal.msgSuccess("删除成功");
      })
      .catch(() => {});
    return;
  }

  const canDeleteRows = selectedRows.value.filter(canDeleteTask);
  const canDeleteIds = canDeleteRows.map((item) => item.id);
  const canDeleteCount = canDeleteRows.length;
  const cannotDeleteCount = selectedRows.value.length - canDeleteCount;

  if (!canDeleteCount) {
    proxy.$modal.msgWarning("选中的任务为进行中或队列中，无法删除");
    return;
  }

  const confirmText = cannotDeleteCount
    ? `可删除${canDeleteCount}个，不可删除${cannotDeleteCount}个，是否删除可删部分？`
    : `是否确认删除选中的${canDeleteCount}个任务？`;

  proxy.$modal
    .confirm(confirmText)
    .then(function () {
      return delExtStruct(canDeleteIds);
    })
    .then(() => {
      tableRef.value?.getList();
      proxy.$modal.msgSuccess("删除成功");
    })
    .catch(() => {});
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
  ...(getColumnVisibility(12) ? [{ prop: "createBy" }] : []),
  ...(getColumnVisibility(14) ? [{ prop: "createTime" }] : []),
  ...(getColumnVisibility(15) ? [{}] : [])
]);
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
