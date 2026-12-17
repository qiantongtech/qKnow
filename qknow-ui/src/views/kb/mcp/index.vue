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
  @file src/views/kb/mcp/index.vue
  @description Implements the kb mcp index view and its page interactions.
  @author fangbiao
  @created 2026-07-30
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
 v-hasPermi="['kb:mcp:mcpconfig:add']"
          type="primary"
          plain
          @click="handleAdd"
          @mousedown="(e) => e.preventDefault()"
        >
          <i class="iconfont-mini icon-xinzeng mr5"></i>新增
        </el-button>
        <el-button
 v-hasPermi="['kb:mcp:mcpconfig:remove']"
          type="danger"
          plain
          :disabled="multiple || deleting"
          icon="Delete"
          @click="handleDelete()"
          @mousedown="(e) => e.preventDefault()"
        >批量删除
        </el-button>
      </template>
      <template #default>
      <qt-table
        ref="tableRef"
        v-bind="tableStore"
       :columns="tableSortColumns"
>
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
        />
        <el-table-column
          v-if="getColumnVisibility('name')"
          label="名称"
          min-width="250"
          align="left"
          prop="name"
        >
          <template #default="scope">
            <el-link v-if="checkPermi(['kb:mcp:mcpconfig:query'])" type="primary" :underline="false" @click="routeTo('/kb/mcp/mcpConfigDetail', scope.row)">{{ scope.row.name || '-' }}</el-link>
            <span v-else>{{ scope.row.name || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column min-width="250"
          v-if="getColumnVisibility('description')"
          label="描述"
          align="left"
          prop="description"
        >
          <template #default="scope">
            {{ scope.row.description || '-' }}
          </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility('type')"
          label="类型"
          width="80"
          align="center"
          prop="type"
        >
          <template #default="scope">
            <div>
              <qt-dict-tag :options="bot_mcp_type" :value="scope.row.type" />
            </div>
          </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility('toolNum')"
          label="工具数量"
          width="80"
          align="center"
          prop="toolNum"
        >
          <template #default="scope">
            {{ scope.row.toolNum ?? '-' }}
          </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility('status')"
          label="状态"
          width="100"
          align="center"
          prop="status"
        >
          <template #default="scope">
            <div>
              <el-switch
                v-model="scope.row.status"
                :disabled="!checkPermi(['kb:mcp:mcpconfig:edit'])"
                :active-value="1"
                :inactive-value="0"
                @change="handleValidFlagChange(scope.row)"
              ></el-switch>
            </div>
          </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility('createBy')"
          label="创建人"
          width="130"
          align="left"
          prop="createBy"
        >
          <template #default="scope">
            {{ scope.row.createBy || '-' }}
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
            <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}') }}</span>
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

    <!-- 添加或修改mcp 配置对话框 -->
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
      <el-scrollbar max-height="500px" :noresize="true" class="only-y-scroll">
      <el-form
        ref="mcpConfigRef"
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
          <el-col :span="24">
            <el-form-item label="描述" prop="description">
              <el-input
                v-model="form.description"
                type="textarea"
                :rows="4"
                placeholder="请输入描述"
                maxlength="500"
                show-word-limit
              />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="类型" prop="type">
              <el-select
                v-model="form.type"
                :filterable="true"
                placeholder="请选择类型"
                class="select-size"
              >
                <el-option
                  v-for="dict in bot_mcp_type"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                  :disabled="dict.value !== '1'"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="url" prop="url">
              <el-input v-model="form.url" placeholder="请输入 url" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="url 请求头" prop="url">
              <el-button
 type="primary"
                plain
                @click="addItem"
                class="button-spacing"
              >
                <i class="iconfont-mini icon-xinzeng mr5"></i>新增</el-button>
              <el-table :data="form.urlHeaderList" class="select-size">
                <el-table-column label="键" align="center" prop="name">
                  <template #default="scope">
                    <el-input v-model="scope.row.key" type="text" placeholder="请输入键" />
                  </template>
                </el-table-column>
                <el-table-column label="值" align="center" prop="url">
                  <template #default="scope">
                    <el-input v-model="scope.row.val" type="text" placeholder="请输入值" />
                  </template>
                </el-table-column>
                <!-- 操作列 -->
                <el-table-column fixed="right" align="center" width="110px" label="操作">
                  <template #default="scope">
                    <el-button
 link
                      icon="Delete"
                      size="mini"
                      type="danger"
                      plain
                      @click="deleteItem(scope.$index, scope.row)"
                    >删除
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20" class="row-layout">
          <el-col :span="24">
            <el-form-item label="命令" prop="command">
              <el-input v-model="form.command" type="textarea" placeholder="请输入内容" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      </el-scrollbar>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancel">取 消</el-button>
          <el-button type="primary" @click="submitForm" :loading="saving">确 定</el-button>
        </div>
      </template>
    </el-dialog>

  </div>
</template>

<script setup name="McpConfig">
import { useQtTableParams } from '@/composables/useQtTableParams';

const saving = ref(false);

import '@/views/kb/components/standard.scss';

const selectedRows = ref([]);
const deleting = ref(false);
const canEdit = row => row.status === 0;
const canDelete = row => checkPermi(['kb:mcp:mcpconfig:remove']) && canEdit(row);
function rowActions(row) {
  return [
    { key: 'sync', label: '同步', icon: 'Refresh', permission: 'kb:mcp:mcpconfig:edit', run: () => handleSync(row) },
    { key: 'detail', label: '详情', icon: 'View', permission: 'kb:mcp:mcpconfig:query', run: () => routeTo('/kb/mcp/mcpConfigDetail', row) },
    { key: 'edit', label: '修改', icon: 'Edit', permission: 'kb:mcp:mcpconfig:edit', run: () => handleUpdate(row), disabled: !canEdit(row) },
    { key: 'remove', label: '删除', icon: 'Delete', permission: 'kb:mcp:mcpconfig:remove', run: () => handleDelete(row), disabled: !canDelete(row) || deleting.value }
  ];
}

import KbRowActions from '@/views/kb/components/KbRowActions.vue';
import { deleteRecords } from '@/views/kb/components/deleteRecords';
import { checkPermi } from '@/utils/permission';

import {
  listMcpConfig,
  getMcpConfig,
  delMcpConfig,
  addMcpConfig,
  updateMcpConfig,
  updateMcpStatus,
  syncMcpTool
} from "@/api/kb/mcp/mcpConfig";

const {proxy} = getCurrentInstance();

const tableRef = ref(null);
const {bot_mcp_type, bot_mcp_status} = proxy.useDict("bot_mcp_type", "bot_mcp_status");

// 列显隐信息
const columns = ref([
  {prop: 'id', label: "编号", hide: false},
  {prop: 'name', label: "名称", hide: false},
  {prop: 'description', label: "描述", hide: false},
  {prop: 'type', label: "类型", hide: false},
  {prop: 'toolNum', label: "工具数量", hide: false},
  {prop: 'status', label: "状态", hide: false},
  {prop: 'createBy', label: "创建人", hide: false},
  {prop: 'createTime', label: "创建时间", hide: false},
  {prop: 8, label: "操作", hide: false}
]);

const getColumnVisibility = (key) => {
  const column = columns.value.find(col => col.prop === key);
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
const statusDict = [
  {
    "label": "正常",
    "value": "1",
  },
  {
    "remark": "停用状态",
    "label": "停用",
    "value": "0",
  }
]
const listLayoutConfig = {
};

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    name: null,
    description: null,
    type: null,
    toolNum: null,
    status: null,
    url: null,
    urlHeader: null,
    command: null,
    createTime: null,
    orderByColumn: 'createTime',
    isAsc: 'descending'
  },
  rules: {
    name: [{required: true, message: "名称不能为空", trigger: "blur"}],
    description: [{required: true, message: "描述不能为空", trigger: "blur"}],
    type: [{required: true, message: "类型不能为空", trigger: "change"}],
    status: [{required: true, message: "状态不能为空", trigger: "change"}],
  }
});

const {queryParams, form, rules} = toRefs(data);
const searchStore = reactive({
  items: [
    { label: "名称", prop: "name", component: { is: "input", class: "el-form-input-width" } },
    { label: "状态", prop: "status", component: { is: "select", options: statusDict, class: "el-form-input-width" } },
  ],
});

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
    listMcpConfig(params).then((response) => ({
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
    name: null,
    description: null,
    type: null,
    toolNum: null,
    status: null,
    url: null,
    urlHeader: null,
    urlHeaderList: [],
    command: null,
    validFlag: null,
    delFlag: null,
    createBy: null,
    creatorId: null,
    createTime: null,
    updateBy: null,
    updaterId: null,
    updateTime: null,
    remark: null
  };
  proxy.resetForm("mcpConfigRef");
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
  ids.value = selection.map(item => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
function handleAdd() {
  reset();
  open.value = true;
  title.value = "新增 MCP";
}

/** 修改按钮操作 */
function handleUpdate(row) {
  if (!checkPermi(['kb:mcp:mcpconfig:edit']) || !canEdit(row)) return;
  reset();
  const _id = row.id || ids.value
  getMcpConfig(_id).then(response => {
    form.value = response.data;
    form.value.type = form.value.type.toString();
    mapStr2list(form.value);
    open.value = true;
    title.value = "修改 MCP";
  });
}

/** 提交按钮 */
async function submitForm() {
  if (saving.value) return;
  saving.value = true;
  try {
    await proxy.$refs['mcpConfigRef'].validate();
    list2mapStr(form.value);
    const updating = form.value.id != null;
    await (updating ? updateMcpConfig(form.value) : addMcpConfig(form.value));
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
      remove: ids => delMcpConfig(ids.join(',')),
      notify: message => proxy.$modal.msgWarning(message),
      noun: 'MCP',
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

/** 同步按钮操作 */
function handleSync(row) {
  const _ids = row.id || ids.value;
  const mcpId = row.id
  proxy.$modal.confirm('是否确认重新同步"' + mcpId + '"工具列表？')
      .then(function () {
        return syncMcpTool(_ids);
      }).then(() => {
    tableRef.value?.getList();
    proxy.$modal.msgSuccess("同步成功");
  }).catch(() => {
  });
}

function handleValidFlagChange(row) {
  if (!checkPermi(['kb:mcp:mcpconfig:edit'])) return;
  let newStatus = row.status;
  let text = newStatus === 0 ? "停用" : "启用";
  const mcpId = row.id
  proxy.$modal.confirm('确认要' + text + '"' + row.name + '" MCP 吗?')
      .then(function () {
        return updateMcpStatus(mcpId, newStatus);
      })
      .then(() => {
        proxy.$modal.msgSuccess(text + "成功");
        handleQuery();
      })
      .catch(function () {
        row.status = newStatus === 0 ? 1 : 0;
      });
}

function addItem() {
  form.value.urlHeaderList.push(itemData());
}

const itemData = () => {
  return {
    key: "",
    val: ""
  };
};

// 删除操作
function deleteItem(index, row) {
  if (row.id) {
    proxy.$modal
        .confirm(`是否确认删除该条数据？`)
        .then(() => {
          // 根据索引删除数据
          form.value.urlHeaderList.splice(index, 1);
          ids.value.push(row.id);
          // 最后一条清空不删掉
          form.value.urlHeaderList.length === 0 && form.value.urlHeaderList.push(itemData());
        })
        .catch(() => {
        });
  } else {
    // 根据索引删除数据
    form.value.urlHeaderList.splice(index, 1);
    // 最后一条清空不删掉
    form.value.urlHeaderList.length === 0 && form.value.urlHeaderList.push(itemData());
  }
}

function routeTo(link, row) {
  if (link !== "" && link.indexOf("http") !== -1) {
    window.location.href = link;
    return
  }
  if (link !== "") {
    if (link === router.currentRoute.value.path) {
      window.location.reload();
    } else {
      router.push({
        path: link,
        query: {
          id: row.id
        }
      });
    }
  }
}

function mapStr2list(form) {
  if (!form.urlHeader || form.urlHeader === "") {
    form.urlHeaderList = [];
    return;
  }
  let mapStr = form.urlHeader;
  const obj = JSON.parse(mapStr);
  form.urlHeaderList = Object.entries(obj).map(([key, val]) => {
    return {key, val};
  });
}

function list2mapStr(form) {
  if (!form.urlHeaderList || form.urlHeaderList.length === 0) {
    form.urlHeader = '';
    return;
  }
  try {
    const obj = {};
    const arr = form.urlHeaderList;
    arr.forEach(item => {
      const {key, val} = item;
      obj[key] = val;
    });
    form.urlHeader = JSON.stringify(obj);
  } catch (err) {
    form.urlHeader = '';
  }
}

// 排序列顺序与实际显示的自定义列一致。
const tableSortColumns = computed(() => [
  {},
  ...(getColumnVisibility('id') ? [{ prop: "id" }] : []),
  ...(getColumnVisibility('name') ? [{ prop: "name" }] : []),
  ...(getColumnVisibility('description') ? [{ prop: "description" }] : []),
  ...(getColumnVisibility('type') ? [{ prop: "type" }] : []),
  ...(getColumnVisibility('toolNum') ? [{ prop: "toolNum" }] : []),
  ...(getColumnVisibility('status') ? [{ prop: "status" }] : []),
  ...(getColumnVisibility('createBy') ? [{ prop: "createBy" }] : []),
  ...(getColumnVisibility('createTime') ? [{ prop: "createTime" }] : []),
  ...(getColumnVisibility(8) ? [{}] : [])
]);
</script>

<style lang="scss" scoped>
.card-button-group {
  display: flex;
  flex-direction: column;

  button {
    margin-left: 0;
  }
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
  background: rgba(0,0,0,0.05);
}
</style>

<style scoped>
.select-size {
  width: 100%;
}

.button-spacing {
  margin-bottom: 15px;
}

.row-layout {
  display: none;
}
</style>
