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
  @file src/views/kb/skills/index.vue
  @description Implements the kb skills index view and its page interactions.
  @author chenjinyao
  @created 2026-07-27
-->

<template>
  <div ref="app-container" class="app-container">
    <qt-wrap :columns="columns" :table-ref="tableRef">
      <template #search>
        <qt-search-bar
          :visible-count="4"
          v-bind="searchStore"
          :params="queryParams"
          :config="{ form: { class: 'btn-style' } }"
          @query="handleQuery"
          @reset="resetQuery"
        />
      </template>
      <template #actions-data>
        <el-button
          v-hasPermi="['kb:skills:skills:add']"
          type="primary"
          plain
          @click="handleAdd"
          @mousedown="(e) => e.preventDefault()"
        >
          <i class="iconfont-mini icon-xinzeng mr5"></i>
          新增
        </el-button>
        <el-button
          v-hasPermi="['kb:skills:skills:remove']"
          type="danger"
          icon="Delete"
          plain
          :disabled="multiple || deleting"
          :loading="deleting"
          @click="handleBatchDelete"
          @mousedown="(e) => e.preventDefault()"
        >
          批量删除
        </el-button>
        <el-button
          v-hasPermi="['kb:skills:skills:add']"
          type="info"
          plain
          @click="handleBatchImport"
          @mousedown="(e) => e.preventDefault()"
        >
          <i class="iconfont-mini icon-upload-cloud-line mr5"></i>
          导入
        </el-button>
      </template>
      <template #default>
        <qt-table ref="tableRef" v-bind="tableStore" :columns="tableSortColumns">
          <template #columns>
            <el-table-column type="selection" width="55" align="center" />
            <el-table-column
              v-if="getColumnVisibility('id')"
              label="编号"
              align="center"
              prop="id"
              width="60"
              sortable="custom"
              :sort-orders="['descending', 'ascending']"
            >
              <template #default="scope">
                {{ scope.row.id ?? "-" }}
              </template>
            </el-table-column>
            <el-table-column
              v-if="getColumnVisibility('name')"
              label="技能名称"
              align="left"
              prop="name"
              min-width="250"
            >
              <template #default="scope">
                <el-link
                  v-if="checkPermi(['kb:skills:skills:query'])"
                  type="primary"
                  :underline="false"
                  @click="detailRef?.show(scope.row, getSkills)"
                >
                  {{ scope.row.name || "-" }}
                </el-link>
                <span v-else>{{ scope.row.name || "-" }}</span>
              </template>
            </el-table-column>
            <el-table-column
              min-width="250"
              v-if="getColumnVisibility('description')"
              label="描述"
              align="left"
              prop="description"
              :show-overflow-tooltip="{ effect: 'light' }"
            >
              <template #default="scope">
                {{ scope.row.description || "-" }}
              </template>
            </el-table-column>
            <el-table-column
              v-if="getColumnVisibility('status')"
              label="状态"
              align="center"
              prop="status"
              width="100"
            >
              <template #default="scope">
                <el-switch
                  v-model="scope.row.status"
                  :disabled="
                    !checkPermi(['kb:skills:skills:edit']) || changingIds.has(scope.row.id)
                  "
                  :loading="changingIds.has(scope.row.id)"
                  :active-value="0"
                  :inactive-value="1"
                  @change="handleStatusChange(scope.row)"
                ></el-switch>
              </template>
            </el-table-column>
            <el-table-column
              width="80"
              min-width="80"
              align="center"
              v-if="getColumnVisibility('createBy')"
              label="创建人"
              prop="createBy"
            >
              <template #default="scope">
                {{ scope.row.createBy || "-" }}
              </template>
            </el-table-column>
            <el-table-column
              min-width="150"
              align="center"
              v-if="getColumnVisibility('createTime')"
              label="创建时间"
              prop="createTime"
              sortable="custom"
              :sort-orders="['descending', 'ascending']"
            >
              <template #default="scope">
                <span>{{ parseTime(scope.row.createTime, "{y}-{m}-{d} {h}:{i}") }}</span>
              </template>
            </el-table-column>
            <el-table-column
              v-if="getColumnVisibility(6)"
              label="操作"
              align="center"
              class-name="small-padding fixed-width"
              fixed="right"
              width="240"
            >
              <template #default="scope">
                <qt-row-actions :actions="rowActions(scope.row)" />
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

    <!-- 添加或修改skills对话框 -->
    <el-dialog
      :close-on-click-modal="!saving"
      :close-on-press-escape="!saving"
      :show-close="!saving"
      :title="title"
      v-model="open"
      width="800px"
      max-height="700px"
      :append-to="$refs['app-container']"
      draggable
      class="skills-dialog"
    >
      <template #header>
        <span role="heading" aria-level="2" class="el-dialog__title">
          {{ title }}
        </span>
      </template>
      <el-scrollbar max-height="600px" :noresize="true" class="only-y-scroll">
        <el-form
          ref="skillsRef"
          v-loading="formLoading"
          :disabled="saving || formLoading"
          :model="form"
          :rules="rules"
          label-width="80px"
          @submit.prevent
        >
          <el-row :gutter="20">
            <el-col :span="24">
              <el-form-item label="技能名称" prop="name">
                <div class="default-wrap">
                  <el-input
                    maxlength="128"
                    v-model="form.name"
                    placeholder="请输入技能名称"
                    @input="form.name = form.name.toLowerCase().replace(/[^a-z-]/g, '')"
                  />
                  <div class="tip-content">
                    <el-icon>
                      <info-filled />
                    </el-icon>
                    <span>只能包含小写英文和连字符，这是技能的唯一代码标识。</span>
                  </div>
                </div>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="24">
              <el-form-item label="描述" prop="description">
                <div class="default-wrap">
                  <el-input
                    v-model="form.description"
                    type="textarea"
                    placeholder="请输入描述"
                    :rows="4"
                    maxlength="512"
                    show-word-limit
                  />
                  <div class="tip-content">
                    <el-icon>
                      <info-filled />
                    </el-icon>
                    <span>用一句话说明该技能的用途和触发场景，这决定了 AI 能否准确调用它。</span>
                  </div>
                </div>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="24" class="cu-html-text">
              <el-form-item label="指令" prop="prompt">
                <el-input
                  v-model="form.prompt"
                  type="textarea"
                  :rows="8"
                  :placeholder="promptPlaceholder"
                  show-word-limit
                />
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </el-scrollbar>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancel" :disabled="saving">取 消</el-button>
          <el-button type="primary" @click="submitForm" :loading="saving" :disabled="formLoading">
            确 定
          </el-button>
        </div>
      </template>
    </el-dialog>

    <qt-record-detail
      ref="detailRef"
      title="技能详情"
      permission="kb:skills:skills:query"
      :fields="[
        { key: 'name', label: '技能名称' },
        { key: 'description', label: '描述', multiline: true },
        { key: 'prompt', label: '指令', multiline: true },
        { key: 'status', label: '状态', options: sys_normal_disable },
      ]"
    />

    <!-- 导入 skills 对话框 -->
    <el-dialog
      :close-on-click-modal="!batchImportLoading"
      :close-on-press-escape="!batchImportLoading"
      :show-close="!batchImportLoading"
      :title="batchImportTitle"
      v-model="batchImportOpen"
      width="800px"
      :append-to="$refs['app-container']"
      draggable
      destroy-on-close
    >
      <el-form
        ref="batchImportRef"
        :model="batchImportForm"
        :rules="batchImportRules"
        @submit.prevent
      >
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item prop="filePath">
              <qt-file-upload-skills
                v-model="batchImportForm.filePath"
                :fileName="batchImportFileName"
                :fileSize="200"
                :limit="1"
                :fileType="['zip']"
                :platForm="platForm"
                @update:fileName="updateBatchFileName"
              ></qt-file-upload-skills>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button :disabled="batchImportLoading" @click="cancelBatchImport">取 消</el-button>
          <el-button type="primary" :loading="batchImportLoading" @click="submitBatchImport">
            确 定
          </el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 预览 SKILL.md 对话框 -->
    <el-dialog
      :title="previewTitle"
      v-model="previewOpen"
      width="1200px"
      :append-to="$refs['app-container']"
      draggable
      destroy-on-close
    >
      <div v-loading="previewLoading" class="skill-preview-content">
        <pre>{{ previewContent }}</pre>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="previewOpen = false">关 闭</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Skills">
import { useQtTableParams } from "@/composables/useQtTableParams";
import QtRowActions from "@/components/QtRowActions/index.vue";
import { useRecordDelete } from "@/composables/useRecordDelete";
import { checkPermi } from "@/utils/permission";
import QtRecordDetail from "@/components/QtRecordDetail/index.vue";
import { ElMessageBox } from "element-plus";
import {
  listSkills,
  getSkills,
  delSkills,
  addSkills,
  updateSkills,
  batchImportSkills,
  previewSkillMd,
  downloadSkill,
} from "@/api/kb/skills/skills";
import { getToken } from "@/utils/auth.js";
import QtFileUploadSkills from "@/components/QtFileUploadSkills/index.vue";

let previewVersion = 0;

const saving = ref(false);

const selectedRows = ref([]);

const canEdit = (row) => row.status === 1;
const canDelete = (row) => checkPermi(["kb:skills:skills:remove"]) && canEdit(row);
function rowActions(row) {
  return [
    {
      key: "preview",
      label: "预览",
      icon: "View",
      permission: "kb:skills:skills:query",
      run: () => handlePreview(row),
    },
    {
      key: "download",
      label: "下载",
      icon: "Download",
      permission: "kb:skills:skills:query",
      run: () => handleDownload(row),
    },
    {
      key: "detail",
      label: "详情",
      icon: "View",
      permission: "kb:skills:skills:query",
      run: () => detailRef.value?.show(row, getSkills),
    },
    {
      key: "edit",
      label: "修改",
      icon: "Edit",
      permission: "kb:skills:skills:edit",
      run: () => handleUpdate(row),
      reason: !canEdit(row) ? "启用中的技能不可修改" : "",
      disabled: !canEdit(row),
    },
    {
      key: "remove",
      label: "删除",
      icon: "Delete",
      permission: "kb:skills:skills:remove",
      run: () => handleDelete(row),
      reason: !canEdit(row) ? "启用中的技能不可删除" : "",
      disabled: !canDelete(row) || deleting.value,
    },
  ];
}
const detailRef = ref(null);

const { proxy } = getCurrentInstance();
const platForm = ref("aliyun-oss-qt");
const tableRef = ref(null);
const { sys_normal_disable } = proxy.useDict("sys_normal_disable");
// 列显隐信息
const columns = ref([
  { prop: "id", label: "编号", hide: false },
  { prop: "name", label: "技能名称", hide: false },
  { prop: "description", label: "描述", hide: false },
  { prop: "status", label: "状态", hide: false },
  { prop: "createBy", label: "创建人", hide: false, width: 80, minWidth: 80, align: "center" },
  { prop: "createTime", label: "创建时间", hide: false, minWidth: 150, align: "center" },
  { prop: 6, label: "操作", hide: false },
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
const title = ref("");
const router = useRouter();

// 预览相关状态
const previewOpen = ref(false);
const previewTitle = ref("预览 skills");
const previewContent = ref("");
const previewLoading = ref(false);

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
  url: import.meta.env.VITE_APP_BASE_API + "/kb/skills/importData",
});

// 批量导入相关状态
const batchImportOpen = ref(false);
const batchImportTitle = ref("导入 skills");
const batchImportLoading = ref(false);
const batchImportForm = reactive({
  filePath: "",
});
const batchImportFileName = ref("");
const batchImportRules = {
  filePath: [{ required: true, message: "请上传 skills 压缩包", trigger: "change" }],
};

const promptPlaceholder = [
  "定义该技能激活时，AI 应该如何行为。参考示例：",
  "",
  "【英文翻译与润色助手】",
  "",
  "角色设定：",
  "你是一位精通中英双语的资深翻译家，擅长将中式英语转化为地道的母语表达。",
  "",
  "执行指令：",
  "1. 检查用户输入的英文，指出语法错误和中式英语表达。",
  "2. 提供 2-3 种不同语境（正式/非正式）的地道改写版本。",
  "3. 解释为什么这样修改更好。",
  "",
  "输出要求：",
  "请保持排版清晰，分段输出，重点修改的部分用【】或引号标出。",
].join("\n");

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    workspaceId: null,
    name: null,
    description: null,
    filePath: null,
    createTime: null,
    status: null,
    orderByColumn: "createTime",
    isAsc: "desc",
  },
  rules: {
    name: [
      { required: true, message: "技能名称不能为空", trigger: "blur" },
      { pattern: /^[a-z-]+$/, message: "只能包含小写英文和连字符", trigger: ["blur", "change"] },
    ],
    description: [{ required: true, message: "描述不能为空", trigger: "blur" }],
    prompt: [{ required: true, message: "指令不能为空", trigger: "blur" }],
  },
});

const { queryParams, form, rules } = toRefs(data);
const searchStore = reactive({
  items: [
    { label: "名称", prop: "name", component: { is: "input", class: "el-form-input-width" } },
    {
      label: "状态",
      prop: "status",
      component: { is: "select", options: sys_normal_disable, class: "el-form-input-width" },
    },
  ],
});
const formFileName = ref("");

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
    listSkills(params).then((response) => ({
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
    prompt: null,
    status: null,
    delFlag: null,
    createBy: null,
    creatorId: null,
    createTime: null,
    updateBy: null,
    updaterId: null,
    updateTime: null,
    remark: null,
  };
  formFileName.value = "";
  proxy.resetForm("skillsRef");
}

/** 搜索按钮操作 */
function handleQuery() {
  queryParams.value.pageNum = 1;
  tableStore.config.pagination = {
    params: { pageNum: 1, pageSize: queryParams.value.pageSize || 10 },
  };
  tableRef.value?.resetQuery();
}

/** 重置按钮操作 */
function resetQuery() {
  queryParams.value.name = null;
  queryParams.value.status = null;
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
  if (saving.value || !checkPermi(["kb:skills:skills:add"])) return;
  formVersion++;
  formLoading.value = false;
  reset();
  open.value = true;
  title.value = "新增 skills";
}

/** 修改按钮操作 */
async function handleUpdate(row) {
  if (saving.value || !checkPermi(["kb:skills:skills:edit"]) || !canEdit(row)) return;
  reset();
  const version = ++formVersion;
  open.value = true;
  title.value = "修改 skills";
  formLoading.value = true;
  try {
    const response = await getSkills(row.id);
    if (version !== formVersion) return;
    form.value = JSON.parse(JSON.stringify(response.data));
  } catch {
    if (version === formVersion) open.value = false;
  } finally {
    if (version === formVersion) formLoading.value = false;
  }
}

async function handleStatusChange(row) {
  const target = row.status;
  const previous = target === 0 ? 1 : 0;
  if (changingIds.value.has(row.id)) return;
  if (!checkPermi(["kb:skills:skills:edit"])) {
    row.status = previous;
    return;
  }
  changingIds.value.add(row.id);
  const text = target === 0 ? "启用" : "停用";
  try {
    await proxy.$modal.confirm("确认要" + text + "「" + row.name + "」skills吗？");
    if (!checkPermi(["kb:skills:skills:edit"])) {
      row.status = previous;
      return;
    }
    await updateSkills({ ...row, status: target });
    proxy.$modal.msgSuccess(text + "成功");
    handleQuery();
  } catch {
    row.status = previous;
  } finally {
    changingIds.value.delete(row.id);
  }
}

/** 预览按钮操作 */
async function handlePreview(row) {
  if (!checkPermi(["kb:skills:skills:query"])) return;
  const version = ++previewVersion;
  previewContent.value = "";
  previewLoading.value = true;
  previewOpen.value = true;
  previewTitle.value = "预览：" + row.name;
  try {
    const response = await previewSkillMd(row.id);
    if (version === previewVersion) previewContent.value = response.data || "";
  } catch {
    /* Keep API error handling in the shared interceptor. */
  } finally {
    if (version === previewVersion) previewLoading.value = false;
  }
}

/** 下载按钮操作 */
function handleDownload(row) {
  if (!checkPermi(["kb:skills:skills:query"])) return;
  proxy.$modal.loading("正在下载 skill，请稍候...");
  downloadSkill(row.id)
    .then((blob) => {
      const url = window.URL.createObjectURL(blob);
      const link = document.createElement("a");
      link.href = url;
      link.download = `${row.name}.zip`;
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
      window.URL.revokeObjectURL(url);
      proxy.$modal.closeLoading();
    })
    .catch((error) => {
      proxy.$modal.closeLoading();
      proxy.$modal.msgError(error.message || "下载失败");
    });
}

/** 提交按钮 */
async function submitForm() {
  if (saving.value || formLoading.value || !open.value) return;
  const draft = form.value;
  const version = formVersion;
  const updating = draft.id != null;
  if (
    !checkPermi(["kb:skills:skills:" + (updating ? "edit" : "add")]) ||
    (updating && !canEdit(draft))
  )
    return;
  saving.value = true;
  try {
    if (!(await proxy.$refs["skillsRef"].validate().catch(() => false))) return;
    if (version !== formVersion || draft !== form.value || !open.value) return;
    const payload = { ...draft };
    await (updating ? updateSkills(payload) : addSkills(payload));
    proxy.$modal.msgSuccess(updating ? "修改成功" : "新增成功");
    open.value = false;
    tableRef.value?.getList();
  } catch {
    // 校验失败和接口异常保留当前输入，接口异常由统一拦截器提示。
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

/** 下载模板操作 */
function importTemplate() {
  proxy.download("system/user/importTemplate", {}, `skills_template_${new Date().getTime()}.xlsx`);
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

/** 导入按钮操作 */
function handleBatchImport() {
  batchImportOpen.value = true;
  batchImportTitle.value = "导入 skills";
  batchImportForm.filePath = "";
  batchImportFileName.value = "";
}

/** 批量导入文件名回显 */
function updateBatchFileName(newValue) {
  batchImportFileName.value = newValue;
}

/** 取消批量导入 */
function cancelBatchImport() {
  batchImportOpen.value = false;
  batchImportFileName.value = "";
}

/** 提交批量导入 */
async function submitBatchImport() {
  if (batchImportLoading.value || !checkPermi(["kb:skills:skills:add"])) return;
  batchImportLoading.value = true;
  try {
    if (!(await proxy.$refs.batchImportRef.validate().catch(() => false))) return;

    const res = await batchImportSkills({
      fileUrl: batchImportForm.filePath,
      originalFilename: batchImportFileName.value,
      platForm: platForm.value,
    });
    const result = res.data || {};
    const successCount = result.successCount || 0;
    const skipCount = result.skipCount || 0;
    const totalCount = result.totalCount || 0;
    const skipInfos = result.skipInfos || [];
    const groupedSkips = {};
    skipInfos.forEach((info) => {
      const reason = info.reason || "未知原因";
      if (!groupedSkips[reason]) {
        groupedSkips[reason] = [];
      }
      groupedSkips[reason].push(info.name);
    });
    tableRef.value?.getList();
    batchImportOpen.value = false;
    const successNames = result.successNames || [];
    let innerContent = `<div style="padding: 10px 20px 0;">导入完成：成功 <b>${successCount}</b> 个，跳过 <b>${skipCount}</b> 个（共 <b>${totalCount}</b> 个）</div>`;
    if (successNames.length > 0) {
      innerContent += `
          <div style="margin-top: 12px; margin-left: 20px;">
            <div style="font-weight: bold;">成功导入：</div>
            <ul style="margin: 4px 0 0; padding-left: 20px; color: #606266;">
              ${successNames.map((name) => `<li>${name}</li>`).join("")}
            </ul>
          </div>`;
    }
    const skipReasonKeys = Object.keys(groupedSkips);
    if (skipReasonKeys.length > 0) {
      innerContent += `<div style="margin-top: 12px; font-weight: bold; padding-left: 20px;">跳过原因：</div>`;
      skipReasonKeys.forEach((reason) => {
        innerContent += `
            <div style="margin-top: 8px; padding-left: 20px;">
              <div style="font-weight: bold;">${reason}</div>
              <ul style="margin: 4px 0 0; padding-left: 20px; color: #606266;">
                ${groupedSkips[reason].map((name) => `<li>${name}</li>`).join("")}
              </ul>
            </div>`;
      });
    }
    const finalMessage = `<div style="overflow: auto; overflow-x: hidden; max-height: 70vh; padding-right: 5px;">${innerContent}</div>`;
    ElMessageBox.alert(finalMessage, "导入结果", {
      dangerouslyUseHTMLString: true,
      confirmButtonText: "确定",
      customClass: "batch-import-result-box",
      customStyle: {
        width: "500px",
        "max-width": "90vw",
      },
    });
  } catch {
    /* 保留上传文件，接口异常由统一拦截器提示。 */
  } finally {
    batchImportLoading.value = false;
  }
}

// 排序列顺序与实际显示的自定义列一致。
const tableSortColumns = computed(() => [
  {},
  ...(getColumnVisibility("id") ? [{ prop: "id" }] : []),
  ...(getColumnVisibility("name") ? [{ prop: "name" }] : []),
  ...(getColumnVisibility("description") ? [{ prop: "description" }] : []),
  ...(getColumnVisibility("status") ? [{ prop: "status" }] : []),
  ...(getColumnVisibility("createBy") ? [{ prop: "createBy" }] : []),
  ...(getColumnVisibility("createTime") ? [{ prop: "createTime" }] : []),
  ...(getColumnVisibility(6) ? [{}] : []),
]);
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
  getDeletedCount: (response) => response.data,
  proxy,
  permission: "kb:skills:skills:remove",
  noun: "技能",
  canDelete,
  loadRecords: async () => (await listSkills({ ...queryParams.value })).data.rows,
  remove: (ids) => delSkills(ids.join(",")),
  refresh: () => {
    selectedRows.value = [];
    ids.value = [];
    tableRef.value?.elTableRef?.clearSelection();
    handleQuery();
  },
});
const changingIds = ref(new Set());
watch(
  previewOpen,
  (value) => {
    if (!value) previewVersion++;
  },
  { flush: "sync" }
);
</script>

<style lang="scss" scoped>
.card-button-group {
  display: flex;
  flex-direction: column;
  button {
    margin-left: 0;
  }
}
:deep(.cu-html-text .el-textarea__inner) {
  height: 35vh;
  resize: vertical;
}

.skill-preview-content {
  max-height: 70vh;
  overflow-y: auto;
  background-color: #1e1e1e;
  border-radius: var(--qt-radius-medium);
  padding: var(--qt-space-4);

  pre {
    margin: 0;
    color: #e0e0e0;
    font-family: "Consolas", "Monaco", "Courier New", monospace;
    font-size: var(--qt-font-size-base);
    line-height: 1.7;
    white-space: pre-wrap;
    word-wrap: break-word;
  }
}
.default-wrap {
  width: 100%;
  position: relative;

  .tip-content {
    display: flex;
    gap: 2px;
    color: #888;
    font-size: 12px;
    line-height: 1.5;
    padding-top: var(--qt-space-1);
  }

  .el-icon {
    margin-top: 3px;
  }
}

.skills-dialog :deep(.el-dialog) {
  overflow: auto;
}

:global(.batch-import-result-box .el-message-box__container) {
  display: block !important;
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
  background: rgba(0, 0, 0, 0.05);
}
</style>

<style scoped>
.div-appearance {
  white-space: pre-wrap;
}
</style>
