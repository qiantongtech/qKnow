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
          v-hasPermi="['ext:extUnstructTask:unstructtask:add']"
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
          width="250"
          align="left"
          :show-overflow-tooltip="{ effect: 'light' }"
        >
          <template #default="scope">
            {{ scope.row.name || "-" }}
          </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility(16)"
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
              <qt-dict-tag
                :options="publish_status"
                :value="scope.row.publishStatus"
              />
            </div>
          </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility(7)"
          label="发布人"
          align="center"
          prop="publishBy"
        >
          <template #default="scope">
            {{ scope.row.publishBy || "-" }}
          </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility(5)"
          label="发布时间"
          align="center"
          prop="publishTime"
          sortable="custom"
          :sort-orders="['descending', 'ascending']"
          width="180"
        >
          <template #default="scope">
            <span>{{
              scope.row.publishTime == null
                ? "-"
                : parseTime(scope.row.publishTime, "{y}-{m}-{d} {h}:{i}")
            }}</span>
          </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility(10)"
          label="创建人"
          align="center"
          prop="createBy"
        >
          <template #default="scope">
            {{ scope.row.createBy || "-" }}
          </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility(12)"
          label="创建时间"
          align="center"
          prop="createTime"
          width="180"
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
          v-if="getColumnVisibility(17)"
          label="操作"
          align="center"
          class-name="small-padding fixed-width"
          fixed="right"
          width="280"
        >
          <template #default="scope">
            <el-button
              v-hasPermi="['ext:extUnstructTask:unstructtask:edit']"
              link
              type="primary"
              :disabled="scope.row.publishStatus == 1"
              icon="VideoPlay"
              @click="extraction(scope.row)"
              class="button-spacing"
            >
              执行
            </el-button>
            <el-button
              v-hasPermi="['ext:extUnstructTask:unstructtask:extractResults']"
              link
              type="primary"
              :disabled="scope.row.status !== 2"
              icon="view"
              @click="handleResult(scope.row)"
            >抽取结果
            </el-button>

            <el-popover placement="bottom" :width="100" trigger="click">
              <template #reference>
                <el-button link type="primary" icon="ArrowDown">更多</el-button>
              </template>
              <div class="butgdlist div-size">
                <el-button
                  v-hasPermi="['ext:extUnstructTask:unstructtask:taskLog']"
                  link
                  type="primary"
                  icon="List"
                  @click="showLogDialog(scope.row)"
                  class="button-spacing-2"
                >执行日志
                </el-button>

                <el-button
                  v-hasPermi="['ext:extUnstructTask:unstructtask:edit']"
                  link
                  type="primary"
                  :disabled="scope.row.publishStatus == 1"
                  icon="Edit"
                  @click="handleUpdate(scope.row)"
                  class="button-spacing"
                >修改
                </el-button>

                <el-button
                  v-hasPermi="['ext:extUnstructTask:unstructtask:remove']"
                  link
                  type="danger"
                  :disabled="scope.row.publishStatus == 1"
                  icon="Delete"
                  @click="handleDelete(scope.row)"
                  class="button-spacing"
                >删除
                </el-button>
              </div>
            </el-popover>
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
    >
      <template #header="{ close, titleId, titleClass }">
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
                  <i class="iconfont icon-upload-cloud-line mr5"></i>导入知识中心文件
                </el-button>
              </div>
            </el-form-item>
            <div class="div-spacing">
              <el-table
                v-loading="loading"
                stripe
                height="300px"
                :data="docTitles"
              >
                <el-table-column
                  width="450"
                  label="文件名称"
                  prop="status"
                  :show-overflow-tooltip="{ effect: 'light' }"
                >
                  <template #default="scope">
                    {{ scope.row.name || "-" }}
                  </template>
                </el-table-column>
                <el-table-column
                  label="操作"
                  align="center"
                  class-name="small-padding fixed-width"
                >
                  <template #default="scope">
                    <el-button
                      link
                      type="danger"
                      icon="Delete"
                      :disabled="form.status && form.status != 0"
                      @click="removeSelectDoc(scope.row)"
                    >删除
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
              <el-button
                type="primary"
                plain
                @click="addItem"
              >导入三元组</el-button>
            </el-form-item>
            <div class="div-spacing">
              <el-table :data="form.tableData" class="table-size">
                <el-table-column label="起点" min-width="180">
                  <template #default="scope">
                    {{ getLabelByValue(scope.row.startSchemaId) || "-" }}
                  </template>
                </el-table-column>
                <el-table-column label="关系" min-width="180">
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
                    >删除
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
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button size="mini" @click="cancel">取 消</el-button>
          <el-button
            type="primary"
            size="mini"
            @click="submitForm"
          >确 定</el-button>
        </div>
      </template>
    </el-dialog>

    <select-doc
      v-model:visible="visible"
      @close-dialog="handleChildClose"
      @confirm="selectConfirmData"
    ></select-doc>
    <relation-multiple
      ref="relationMultiple"
      @confirm="relationConfirm"
    ></relation-multiple>
    <task-log-dialog ref="logDialog"></task-log-dialog>
  </div>
</template>

<script setup name="UnstructTask">
import { useQtTableParams } from '@/composables/useQtTableParams';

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
const { ext_task_status, publish_status } = proxy.useDict(
  "ext_task_status",
  "publish_status"
);

const tableRef = ref(null);
const searchStore = reactive({ items: [] });
const visible = ref(false);
const selectOptions = ref([]);

// 列显隐信息
const columns = ref([
  { prop: 1, label: "编号", hide: false },
  { prop: 2, label: "任务名称", hide: false },
  { prop: 3, label: "任务状态", hide: false },
  { prop: 4, label: "发布状态", hide: false },
  { prop: 5, label: "发布时间", hide: false },
  { prop: 6, label: "发布人id", hide: false },
  { prop: 7, label: "发布人", hide: false },
  { prop: 10, label: "创建人", hide: false },
  { prop: 12, label: "创建时间", hide: false },
  { prop: 16, label: "描述", hide: false },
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
    workspaceId: [
      { required: true, message: "工作区id不能为空", trigger: "blur" },
    ],
    name: [{ required: true, message: "任务名称不能为空", trigger: "blur" }],
    docIds: [{ required: true, message: "文件不能为空", trigger: "blur" }],
    relationIds: [
      { required: true, message: "三元组不能为空", trigger: "blur" },
    ],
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
queryParams.value.pageNum = Number(router.currentRoute.value.query.pageNum) || 1;
queryParams.value.pageSize = Number(router.currentRoute.value.query.pageSize) || 10;

// 父组件接收子组件发出的事件
const handleChildClose = () => {
  visible.value = false;
};

const daterangeCreateTime = ref([]);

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
function handleDel() {
  // 多选删除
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
  const selectedOption = selectOptions.value.find(
    (item) => item.value === value
  );
  return selectedOption ? selectedOption.label : "";
};

/** 查询非结构化抽取任务列表 */
const taskDescriptionMap = {
  疾病与诊断抽取任务:
    "从疾病与诊断类文档中识别疾病名称、症状表现、诊断依据、检查项目等核心医学知识。",
  治疗与干预综合抽取任务:
    "抽取治疗方案、干预措施、康复建议及随访要求，形成治疗与干预相关结构化信息。",
  人体结构学抽取:
    "识别人体器官、组织结构、解剖部位及其层级关系，支撑医学知识图谱构建。",
  疾病治疗方案抽取:
    "围绕具体疾病抽取用药方案、手术方式、护理措施和疗效评估等治疗方案信息。",
  药物机械知识抽取:
    "抽取药物名称、适应症、用法用量以及医疗器械用途、操作规范等知识内容。",
  治疗方法综合抽取:
    "汇总药物治疗、手术治疗、物理治疗和康复治疗等方法，抽取适用场景与注意事项。",
  疾病识别综合抽取:
    "从多格式文本中识别疾病实体、临床表现、检查结果与诊断结论等综合信息。",
  医疗人力资源组织抽取:
    "抽取医疗机构人员、岗位职责、组织架构和科室协作关系等管理类知识。",
  医学健康综合抽取:
    "面向医学健康资料抽取疾病、药物、检查、干预和健康管理等综合知识要素。",
  综合器械应用抽取:
    "识别医疗器械名称、应用场景、操作流程、维护要求及安全注意事项。",
  医学机械抽取任务:
    "抽取医学设备和医疗机械的名称、功能、适用科室、使用规范及维护信息。",
  医学器械抽取任务:
    "抽取医学设备和医疗器械的名称、功能、适用科室、使用规范及维护信息。",
  药物器械知识抽取:
    "抽取药物名称、适应症、用法用量以及医疗器械用途、操作规范等知识内容。",
  医学机构抽取任务:
    "抽取医院、科室、医疗机构类型、等级、地址及服务能力等机构相关信息。",
};

const taskDescriptionIdMap = {
  13: taskDescriptionMap["医学机械抽取任务"],
  14: taskDescriptionMap["疾病与诊断抽取任务"],
  15: taskDescriptionMap["治疗与干预综合抽取任务"],
  16: taskDescriptionMap["人体结构学抽取"],
  17: taskDescriptionMap["疾病治疗方案抽取"],
  18: taskDescriptionMap["药物机械知识抽取"],
  19: taskDescriptionMap["治疗方法综合抽取"],
  20: taskDescriptionMap["疾病识别综合抽取"],
  21: taskDescriptionMap["医疗人力资源组织抽取"],
  22: taskDescriptionMap["医学健康综合抽取"],
  23: taskDescriptionMap["综合器械应用抽取"],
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
    pagination: {
      params: {
        pageNum: queryParams.value.pageNum,
        pageSize: queryParams.value.pageSize,
      },
    },
    table: {
      stripe: true,
      defaultSort: { prop: "createTime", order: "desc" },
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
    formatData: (rows) => rows.map((item) => ({
      ...item,
      description: getTaskDescription(item),
    })),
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
  tableRef.value?.resetQuery();
}

/** 重置按钮操作 */
function resetQuery() {
  queryParams.value.name = null;
  queryParams.value.status = null;
  queryParams.value.publishStatus = null;
  daterangeCreateTime.value = [];
  queryParams.value.params = {};
  tableRef.value?.resetQuery();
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
  reset();
  open.value = true;
  docTitles.value = null;
  form.value.docIds = null;
  docList.value = null;
  title.value = "新增非结构化抽取任务";
}

/** 修改按钮操作 */
function handleUpdate(row) {
  if (row.status == 1) {
    proxy.$modal.msgError("任务执行中");
    return;
  }
  docTitles.value = null;
  form.value.docIds = null;
  form.value.relationIds = null;
  reset();
  const _id = row.id || ids.value;
  getUnstructTask(_id).then((response) => {
    form.value = response.data;
    let relPageReqVOS = response.data.relPageReqVOS;

    let ids = relPageReqVOS.map((e) => e.docId).join(",");
    let data = [];
    relPageReqVOS.forEach((e) => {
      data.push({
        id: e.docId,
        name: e.docName,
      });
    });
    docTitles.value = data;
    form.value.docIds = ids;
    if (form.value.relRelationDOList) {
      listByIds(form.value.relRelationDOList.map((e) => e.relationId)).then(
        (rel) => {
          form.value.tableData = rel.data;
        }
      );
    } else {
      form.value.tableData = [];
    }
    console.log("---------relPageReqVOS--------", relPageReqVOS);
    open.value = true;
    title.value = "修改非结构化抽取任务";
  });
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
  reset();
  const _id = row.id || ids.value;
  getUnstructTask(_id).then((response) => {
    form.value = response.data;
    openDetail.value = true;
    title.value = "非结构化抽取任务详情";
  });
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs["unstructTaskRef"].validate((valid) => {
    if (valid) {
      if (form.value.docIds == null || form.value.docIds == "") {
        proxy.$modal.msgWarning(`文件不能为空`);
        return;
      }
      let req = {
        ...form.value,
        params: {
          docIds: form.value.docIds,
          relationIds: form.value.tableData.map((e) => e.id).join(","),
        },
      };
      if (form.value.id != null) {
        req.createTime = formatDate(req.createTime);
        req.updateTime = formatDate(req.updateTime);
        req.publishTime = formatDate(req.publishTime);
        req.params.oldDocRelIds = req.relPageReqVOS.map((e) => e.id).join(",");
        req.relPageReqVOS = null;
        updateUnstructTask(req)
          .then((response) => {
            proxy.$modal.msgSuccess("修改成功");
            open.value = false;
            tableRef.value?.getList();
          })
          .catch((error) => {});
      } else {
        addUnstructTask(req)
          .then((response) => {
            proxy.$modal.msgSuccess("新增成功");
            open.value = false;
            tableRef.value?.getList();
          })
          .catch((error) => {});
      }
    }
  });
}

function formatDate(inputDate) {
  if (inputDate) {
    return moment(inputDate).format("YYYY-MM-DD HH:mm:ss");
  }
  return inputDate;
}

//执行抽取
function extraction(row) {
  if (row.status == 1) {
    proxy.$modal.msgError("任务执行中");
    return;
  }
  if (row.status == 4) {
    proxy.$modal.msgError("任务已在队列中");
    return;
  }
  proxy.$modal
    .confirm('是否确认执行任务名称为"' + row.name + '"的数据项？')
    .then(function () {})
    .then(() => {
      executeExtraction({ id: row.id })
        .then((response) => {
          console.log("---执行抽取-------", response);
          proxy.$modal.msgSuccess(response.msg);
          tableRef.value?.getList();
        })
        .catch((error) => {});
    })
    .catch(() => {});
}

/** 删除按钮操作 */
function canDeleteTask(row) {
  return ![1, 4].includes(Number(row.status));
}

function handleDelete(row) {
  if (row) {
    if (!canDeleteTask(row)) {
      proxy.$modal.msgError(row.status == 4 ? "任务已在队列中" : "任务执行中");
      return;
    }

    proxy.$modal
      .confirm('是否确认删除任务名称为"' + row.name + '"的数据项？')
      .then(function () {
        return delUnstructTask(row.id);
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
      return delUnstructTask(canDeleteIds);
    })
    .then(() => {
      tableRef.value?.getList();
      proxy.$modal.msgSuccess("删除成功");
    })
    .catch(() => {});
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
  ...(getColumnVisibility(16) ? [{ prop: "description" }] : []),
  ...(getColumnVisibility(3) ? [{ prop: "status" }] : []),
  ...(getColumnVisibility(4) ? [{ prop: "publishStatus" }] : []),
  ...(getColumnVisibility(7) ? [{ prop: "publishBy" }] : []),
  ...(getColumnVisibility(5) ? [{ prop: "publishTime" }] : []),
  ...(getColumnVisibility(10) ? [{ prop: "createBy" }] : []),
  ...(getColumnVisibility(12) ? [{ prop: "createTime" }] : []),
  ...(getColumnVisibility(17) ? [{}] : [])
]);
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
