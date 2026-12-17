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
  @file src/views/kb/bot/index.vue
  @description Implements the kb bot index view and its page interactions.
  @author chuhongen
  @created 2026-05-07
-->

<template>
  <div ref="app-container" class="app-container">
    <qt-wrap
      :columns="columns"
      :table-ref="tableRef"
      :config="listLayoutConfig"
    >
      <template #search>
        <qt-search-bar
          v-bind="searchStore"
          :params="queryParams"
          :config="{ form: { class: 'btn-style' } }"
          @query="handleQuery"
          @reset="resetQuery"
        />
      </template>
      <template #actions-data>
        <el-button
 v-hasPermi="['kb:bot:bot:add']"
          type="primary"
          plain
          @click="handleAdd"
          @mousedown="(e) => e.preventDefault()"
        >
          <i class="iconfont-mini icon-xinzeng mr5"></i>新增
        </el-button>
        <el-button
 v-hasPermi="['kb:bot:bot:remove']"
          type="danger"
          plain
          :disabled="multiple || deleting"
          @click="handleDelete()"
          @mousedown="(e) => e.preventDefault()"
        >
          <i class="iconfont-mini icon-shanchu-huise mr5"></i>批量删除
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
        :hide-empty-pagination="false"
       :columns="tableSortColumns"
>
        <template #columns>
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column
          v-if="getColumnVisibility('id')"
          label="编号"
          align="center"
          prop="id"
          width="85"
          sortable="custom"
          :sort-orders="['descending', 'ascending']"
        />
        <el-table-column
          v-if="getColumnVisibility('name')"
          label="名称"
          align="left"
          prop="name"
          min-width="250"
          :show-overflow-tooltip="{ effect: 'light' }"
        >
          <template #default="scope">
            <el-link v-if="checkPermi(['kb:bot:bot:query'])" type="primary" :underline="false" @click="handleDetail(scope.row)">{{ scope.row.name || '-' }}</el-link>
            <span v-else>{{ scope.row.name || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column min-width="250"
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
          v-if="getColumnVisibility('type')"
          label="类型"
          align="center"
          prop="type"
          width="100"
        >
          <template #default="scope">
            <div>
              <qt-dict-tag :options="kg_bot_type" :value="scope.row.type" />
            </div>
          </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility('builtinFlag')"
          label="是否内置"
          align="center"
          prop="type"
          width="80"
        >
          <template #default="scope">
            <div>
              <qt-dict-tag
                :options="sys_is_or_not"
                :value="scope.row.builtinFlag"
              />
            </div>
          </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility('nodeNum') && (botType === 1 || botType === 0)"
          label="节点数"
          align="center"
          prop="createBy"
          width="80"
        >
          <template #default="scope">
            {{ scope.row.nodeNum ?? "-" }}
          </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility('nodeNum') && botType === 2"
          label="工具数"
          align="center"
          prop="createBy"
          width="80"
        >
          <template #default="scope">
            {{ scope.row.nodeNum ?? "-" }}
          </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility('apiKeyNum')"
          label="密钥数"
          align="center"
          prop="createBy"
          width="80"
        >
          <template #default="scope">
            {{ scope.row.apiKeyNum ?? "-" }}
          </template>
        </el-table-column>

        <el-table-column
          v-if="getColumnVisibility('createBy')"
          label="创建人"
          align="left"
          prop="createBy"
          width="130"
        >
          <template #default="scope">
            {{ scope.row.createBy || "-" }}
          </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility('createTime')"
          label="创建时间"
          align="center"
          prop="createTime"
          width="170"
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
          v-if="getColumnVisibility('updateTime')"
          label="最后更新时间"
          align="center"
          prop="updateTime"
          width="150"
          sortable="custom"
          :sort-orders="['descending', 'ascending']"
        >
          <template #default="scope">
            <span>{{
              parseTime(scope.row.updateTime, "{y}-{m}-{d} {h}:{i}")
            }}</span>
          </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility(8)"
          label="操作"
          align="center"
          class-name="small-padding fixed-width"
          fixed="right"
          width="240"
        >
          <template #default="scope">
            <kb-row-actions :actions="rowActions(scope.row)" />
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

    <!-- 添加或修改bot 管理对话框 -->
    <el-dialog class="kb-standard-dialog"
      :title="title"
      v-model="open"
      width="800px"
      :append-to="$refs['app-container']"
      draggable
    >
      <template #header>
        <span role="heading" aria-level="2" class="el-dialog__title">
          {{ title }}
        </span>
      </template>
      <el-form
        ref="botRef"
        :model="form"
        :rules="rules"
        label-width="80px"
        @submit.prevent
      >
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入名称" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="描述" prop="description">
              <el-input
                v-model="form.description"
                type="textarea"
                :rows="4"
                placeholder="请输入描述"
                maxlength="256"
                show-word-limit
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
                :rows="4"
                placeholder="请输入备注"
                maxlength="512"
                show-word-limit
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancel">取 消</el-button>
          <el-button
 type="primary"
            @click="submitForm" :loading="saving"
          >确 定
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Bot">
import { useQtTableParams } from '@/composables/useQtTableParams';

const saving = ref(false);

import '@/views/kb/components/standard.scss';

const selectedRows = ref([]);
const deleting = ref(false);
const canEdit = row => (row.builtinFlag === 0 || (row.builtinFlag === 1 && checkRole(['admin'])));
const canDelete = row => checkPermi(['kb:bot:bot:remove']) && canEdit(row);
function rowActions(row) {
  return [
    { key: 'build', label: '构建', icon: 'Operation', permission: 'kb:bot:bot:query', run: () => handleBuild(row) },
    { key: 'detail', label: '详情', icon: 'View', permission: 'kb:bot:bot:query', run: () => handleDetail(row) },
    { key: 'edit', label: '修改', icon: 'Edit', permission: 'kb:bot:bot:edit', run: () => handleUpdate(row), disabled: !canEdit(row) },
    { key: 'remove', label: '删除', icon: 'Delete', permission: 'kb:bot:bot:remove', run: () => handleDelete(row), disabled: !canDelete(row) || deleting.value }
  ];
}

import KbRowActions from '@/views/kb/components/KbRowActions.vue';
import { deleteRecords } from '@/views/kb/components/deleteRecords';

import { useRoute, useRouter } from "vue-router";

import { listBot, getBot, delBot, addBot, updateBot } from "@/api/kb/bot/bot";
import { getToken } from "@/utils/auth.js";
import { checkRole, checkPermi } from "@/utils/permission";

const { proxy } = getCurrentInstance();
const { kg_bot_type, sys_is_or_not } = proxy.useDict(
  "kg_bot_type",
  "sys_is_or_not"
);
const router = useRouter();
const tableRef = ref(null);

// 列显隐信息
const columns = ref([
  { prop: 'id', label: "编号", hide: false },
  { prop: 'name', label: "名称", hide: false },
  { prop: 'description', label: "描述", hide: false },
  { prop: 'type', label: "类型", hide: false },
  { prop: 'builtinFlag', label: "是否内置", hide: false },
  { prop: 'nodeNum', label: "节点数", hide: false },
  { prop: 'apiKeyNum', label: "密钥数", hide: false },
  { prop: 'createBy', label: "创建人", hide: false },
  { prop: 'createTime', label: "创建时间", hide: false },
  { prop: 'updateTime', label: "最后更新时间", hide: false },
  { prop: 8, label: "操作", hide: false },
]);

const getColumnVisibility = (key) => {
  const column = columns.value.find((col) => col.prop === key);
  // 如果没有找到对应列配置，默认显示
  if (!column) return true;
  return !column.hide;
};
const listLayoutConfig = {
  fullContent: false,
};

const open = ref(false);
const openDetail = ref(false);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const title = ref("");
const botType = ref(0);
const botTypeName = ref("");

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
  url: import.meta.env.VITE_APP_BASE_API + "/kb/bot/importData",
});

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    workspaceId: null,
    name: null,
    type: null,
    description: null,
    builtinFlag: null,
    orderByColumn: "createTime",
    isAsc: "descending",
  },
  rules: {
    name: [{ required: true, message: "名称不能为空", trigger: "blur" }],
    type: [{ required: true, message: "类型不能为空", trigger: "change" }],
  },
});

const { queryParams, form, rules } = toRefs(data);
const searchStore = reactive({
  items: [
    { label: "名称", prop: "name", component: { is: "input", class: "el-form-input-width" } },
    { label: "是否内置", prop: "builtinFlag", component: { is: "select", options: sys_is_or_not, class: "el-form-input-width" } },
  ],
});
const route = useRoute();

watch(
  () => route.fullPath,
  () => {
    // 获取 id
    botType.value = Number(route.query.botType);
    let path = "";
    if (botType.value === 0) {
      botTypeName.value = "工作流";
      path = "/kb/bot/workflow";
    } else if (botType.value === 1) {
      botTypeName.value = "chatflow";
      path = "/kb/bot/chatflow";
    } else if (botType.value === 3) {
      botTypeName.value = "agent";
      path = "/kb/bot/agent";
    } else {
      return;
    }
    router.push({
      path: path,
      query: {
        botType: botType.value,
      },
    });
  },
  { immediate: true }
);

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
    listBot({ ...params, type: botType.value }).then((response) => ({
      data: { rows: response.data.rows, total: response.data.total },
    })),
  params: useQtTableParams(() => queryParams, true),
  events: {
    onPageCurrentChange: syncPaginationParams,
    onPageSizeChange: syncPaginationParams,
    onSortChange: syncPaginationParams,
  },
});

function syncPaginationParams(params) {
  queryParams.value.pageNum = params.pageNum;
  queryParams.value.pageSize = params.pageSize;
  queryParams.value.orderByColumn = params.orderByColumn;
  queryParams.value.isAsc = params.isAsc;
}

/** 详情按钮操作 */
function handleDetail(row) {
  reset();
  router.push({
    path: route.path + "/detail",
    query: {
      botId: row.id,
      name: row.name,
    },
  });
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
    type: null,
    description: null,
    builtinFlag: null,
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
  proxy.resetForm("botRef");
}

/** 搜索按钮操作 */
function handleQuery() {
  tableRef.value?.resetQuery();
}

/** 重置按钮操作 */
function resetQuery() {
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
  reset();
  open.value = true;
  title.value = "新增" + botTypeName.value;
}

/** 修改按钮操作 */
function handleUpdate(row) {
  if (!checkPermi(['kb:bot:bot:edit']) || !canEdit(row)) return;
  reset();
  const _id = row.id || ids.value;
  getBot(_id).then((response) => {
    form.value = response.data;
    form.value.type = String(form.value.type);
    open.value = true;
    title.value = "修改" + botTypeName.value;
  });
}

/** 详情按钮操作 */
function handleBuild(row) {
  let path = "";
  let title = "";
  let activeMenu = "";

  if (row.type === 0) {
    path = "/kb/bot/processflow";
    title = "构建工作流";
    activeMenu = "/kb/bot/workflow";
  } else if (row.type === 1) {
    path = "/kb/bot/processflow";
    title = "构建chatFlow";
    activeMenu = "/kb/bot/chatflow";
  } else {
    path = "/kb/bot/agent/build";
  }

  router.push({
    path: path,
    query: {
      id: row.id,
    },
  });

  router.afterEach((to) => {
    if (to.path === "/kb/bot/processflow") {
      to.meta.title = title;
      to.meta.activeMenu = activeMenu;
    }
  });
}

/** 提交按钮 */
async function submitForm() {
  if (saving.value) return;
  saving.value = true;
  try {
    await proxy.$refs['botRef'].validate();
    form.value.type = botType.value;
    const updating = form.value.id != null;
    await (updating ? updateBot(form.value) : addBot(form.value));
    proxy.$modal.msgSuccess(updating ? '修改成功' : '新增成功');
    open.value = false;
    tableRef.value?.getList();
  } catch { /* Keep the current form after validation or API errors. */ }
  finally { saving.value = false; }
}

/** 删除按钮操作 */
async function handleDelete(row) {
  if (deleting.value) return;
  deleting.value = true;
  try {
    await deleteRecords({
      rows: row ? [row] : [...selectedRows.value], canDelete,
      confirm: message => proxy.$modal.confirm(message),
      remove: ids => delBot(ids.join(',')),
      notify: message => proxy.$modal.msgWarning(message),
      noun: '工作流',
      refresh: () => {
        proxy.$modal.msgSuccess('删除成功');
        tableRef.value?.elTableRef?.clearSelection();
        tableRef.value?.resetQuery();
      }
    });
  } catch {
    // The shared request interceptor displays API errors; retain the selection.
  } finally { deleting.value = false; }
}

// 排序列顺序与实际显示的自定义列一致。
const tableSortColumns = computed(() => [
  {},
  ...(getColumnVisibility('id') ? [{ prop: "id" }] : []),
  ...(getColumnVisibility('name') ? [{ prop: "name" }] : []),
  ...(getColumnVisibility('description') ? [{ prop: "description" }] : []),
  ...(getColumnVisibility('type') ? [{ prop: "type" }] : []),
  ...(getColumnVisibility('builtinFlag') ? [{ prop: "type" }] : []),
  ...(getColumnVisibility('nodeNum') && (botType.value === 1 || botType.value === 0) ? [{ prop: "createBy" }] : []),
  ...(getColumnVisibility('nodeNum') && botType.value === 2 ? [{ prop: "createBy" }] : []),
  ...(getColumnVisibility('apiKeyNum') ? [{ prop: "createBy" }] : []),
  ...(getColumnVisibility('createBy') ? [{ prop: "createBy" }] : []),
  ...(getColumnVisibility('createTime') ? [{ prop: "createTime" }] : []),
  ...(getColumnVisibility('updateTime') ? [{ prop: "updateTime" }] : []),
  ...(getColumnVisibility(8) ? [{}] : [])
]);
</script>

<style lang="scss" scoped>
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

.label-wrap {
  display: flex;
  align-items: center;
  gap: 2px;

  .el-icon {
    color: #888;
  }
}

:deep(.el-form-item__error) {
  padding-top: 6px;
}

.el-form-item.is-error {
  padding-bottom: var(--qt-space-4);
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
