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
  @file src/views/system/system/dept/index.vue
  @description Implements the system system dept index view and its page interactions.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
  <div class="app-container" ref="app-container">
    <!-- 部门树沿用统一搜索及表格组件；不分页，避免父子部门被拆到不同页。 -->
    <qt-wrap :columns="tableStore.columns" :table-ref="tableRef">
      <template #search>
        <qt-search-bar
            :items="searchStore.items"
            :params="tableStore.params"
            :table-ref="tableRef"
            :visible-count="4"
            @query="applyFilters"
            @reset="applyFilters"
        />
      </template>
      <template #actions-data>
        <el-button v-hasPermi="['system:dept:add']" type="primary" plain @click="handleAdd()"
                   @mousedown="(e) => e.preventDefault()"
        >
          <i class="iconfont-mini icon-xinzeng mr5"></i>新增
        </el-button>
        <el-button
            class="toggle-expand-all"
            type="primary"
            plain
            @click="toggleExpandAll"
        >
          <qt-svg-icon :icon-class="isExpandAll ? 'toggle' : 'expand'"/>
          <span>{{ isExpandAll ? ' 折叠' : ' 展开' }}</span>
        </el-button>
      </template>
      <qt-table v-bind="tableStore" ref="tableRef">
        <template #text="{row, column_data}">{{ row[column_data.prop] }}</template>
        <template #status="{row}">
          <el-switch
              v-model="row.status"
              :disabled="!$auth.hasPermi('system:dept:edit')"
              active-value="0"
              inactive-value="1"
              @change="handleStatusChange(row)"
          />
        </template>
        <template #handle="{row}">
          <el-button
              v-hasPermi="['system:dept:add']"
              link
              type="primary"
              icon="Plus"
              @click="handleAdd(row)"
          >新增子级
          </el-button>
          <el-button
              v-hasPermi="['system:dept:query']"
              link
              type="primary"
              icon="View"
              @click="handleDetail(row)"
          >详情
          </el-button>
          <el-popover
              v-if="$auth.hasPermiOr(['system:dept:edit', 'system:dept:remove'])"
              placement="bottom"
              :width="100"
              popper-class="handle-popover"
              trigger="click"
          >
            <template #reference>
              <el-button link type="primary" icon="ArrowDown">更多</el-button>
            </template>
            <div class="task-action-list">
              <el-button
                  v-hasPermi="['system:dept:edit']"
                  link
                  type="primary"
                  icon="Edit"
                  @click="handleUpdate(row)"
              >修改
              </el-button>
              <el-button
                  v-if="row.parentId != 0"
                  v-hasPermi="['system:dept:remove']"
                  link
                  type="danger"
                  icon="Delete"
                  :disabled="deleting"
                  @click="handleDelete(row)"
              >删除
              </el-button>
            </div>
          </el-popover>
        </template>
      </qt-table>
    </qt-wrap>

    <!-- 新增、修改共用独立组件，保存成功后刷新当前部门树。 -->
    <DeptFormDialog ref="deptDialogRef" @success="getList"/>

    <!-- 部门详情对话框 -->
    <el-dialog
        title="部门详情"
        v-model="openDetail"
        width="900px"
        :append-to="$refs['app-container']"
        draggable
    >
      <template #header>
        <span role="heading" aria-level="2" class="el-dialog__title">部门详情</span>
      </template>
      <el-form :model="detailForm" label-width="110px" class="column-form">
        <!-- 与新增表单一致：公司顶级部门无上级，不展示上级部门。 -->
        <qt-form-item v-if="detailForm.parentId !== 0" label="上级部门" class="row-full">
          <div class="form-readonly">{{ parentDeptName }}</div>
        </qt-form-item>
        <qt-form-item label="部门名称">
          <div class="form-readonly">{{ detailForm.deptName || "-" }}</div>
        </qt-form-item>
        <qt-form-item label="显示排序">
          <div class="form-readonly">{{ detailForm.orderNum ?? "-" }}</div>
        </qt-form-item>
        <qt-form-item label="负责人">
          <div class="form-readonly">{{ detailForm.leader || "-" }}</div>
        </qt-form-item>
        <qt-form-item label="联系电话">
          <div class="form-readonly">{{ detailForm.phone || "-" }}</div>
        </qt-form-item>
        <qt-form-item label="邮箱">
          <div class="form-readonly">{{ detailForm.email || "-" }}</div>
        </qt-form-item>
        <qt-form-item label="部门状态">
          <qt-dict-tag
              :options="sys_normal_disable"
              :value="detailForm.status"
              class="con-value access-tag"
          />
        </qt-form-item>
        <qt-form-item label="创建时间">
          <div class="form-readonly">
            {{ parseTime(detailForm.createTime, "{y}-{m}-{d} {h}:{i}") || "-" }}
          </div>
        </qt-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancelDetail">关 闭</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Dept">
import { sortTableRows } from '@/utils/tableSort';
import {computed, getCurrentInstance, onMounted, reactive, ref} from "vue";
import {delDept, getDept, listDept, listDeptExcludeChild, updateDept} from "@/api/system/system/dept.js";

import DeptFormDialog from "./components/deptFormDialog.vue";
import { useRecordDelete } from '@/composables/useRecordDelete';

const {proxy} = getCurrentInstance();
const {sys_normal_disable} = proxy.useDict("sys_normal_disable");

const deptList = ref([]);
const deptFlatList = ref([]);
const deptOptions = ref([]);
const deptDialogRef = ref();
const isExpandAll = ref(false);
const tableRef = ref();
const openDetail = ref(false);
const detailForm = ref({});

/** 详情中的上级部门名称：接口不返回父级名称，按 parentId 从平铺部门列表回查。 */
const parentDeptName = computed(() => {
  const parent = deptFlatList.value.find((item) => item.deptId === detailForm.value.parentId);
  return parent?.deptName || "-";
});

let appliedName = '';
let appliedStatus;

// 公共表格负责加载及列显隐，部门树全量请求后在页面内转换为父子层级。
const tableStore = reactive({
  config: {
    notPagination: true,
    sort: true,
    table: {
      defaultSort: { prop: 'orderNum', order: 'ascending' },
      rowKey: 'deptId',
      stripe: true,
      defaultExpandAll: false,
      treeProps: {children: 'children'}
    }
  },
  // 业务字段依次为部门名称、负责人、联系电话、邮箱、状态、排序、创建时间，操作固定在末尾。
  columns: [
    {
      label: '部门名称',
      prop: 'deptName',
      width: 300,
      slot: 'text',
      minWidth: 300,
      align: 'left',
      showOverflowTooltip: {effect: 'light'}
    },
    {label: '负责人', prop: 'leader', slot: 'text', minWidth: 120, align: 'left', showOverflowTooltip: {effect: 'light'}},
    {label: '联系电话', prop: 'phone', slot: 'text', minWidth: 130, align: 'left', showOverflowTooltip: {effect: 'light'}},
    {label: '邮箱', prop: 'email', slot: 'text', minWidth: 160, align: 'left', showOverflowTooltip: {effect: 'light'}},
    {label: '状态', prop: 'status', slot: 'status', width: 80, minWidth: 80, align: 'center'},
    {label: '排序', prop: 'orderNum', slot: 'text', width: 150, minWidth: 150, sortable: 'custom'},
    {label: '创建时间', prop: 'createTime', date: true, width: 160, minWidth: 160, sortable: 'custom'},
    {label: '操作', slot: 'handle', width: 240, minWidth: 240, align: 'center', fixed: 'right'}
  ],
  func: listDept,
  params: {deptName: '', status: undefined},
  events: {formatParams: formatListParams, formatData: formatListData}
});

// 查询草稿与已提交条件分离，刷新和排序不自动应用尚未提交的输入。
const searchStore = computed(() => ({
  items: [
    {label: '部门名称', prop: 'deptName', component: {is: 'input'}},
    {label: '状态', prop: 'status', component: {is: 'select', options: sys_normal_disable.value}}
  ]
}));

/** 提交名称及状态筛选，后续刷新和排序均沿用已提交条件。 */
function applyFilters() {
  appliedName = (tableStore.params.deptName || '').trim();
  // 状态 "0" 为合法取值，仅在清空时取消状态筛选。
  const status = tableStore.params.status;
  appliedStatus = status === '' || status == null ? undefined : status;
}

/** 部门树必须全量加载，不走分页。 */
function formatListParams(params) {
  return {
    ...params,
    orderByColumn: params.isAsc ? params.orderByColumn : 'orderNum',
    isAsc: params.isAsc || 'ascending',
    deptName: appliedName,
    status: appliedStatus,
    pageNum: 1,
    pageSize: -1
  };
}

/** 平铺部门列表转换为父子树结构，供表格树形展示；保留平铺副本用于详情回查上级名称。 */
function formatListData(rows, params) {
  deptFlatList.value = rows;
  deptList.value = sortTableRows(proxy.handleTree(rows, 'deptId'), params);
  return deptList.value;
}

/** 新增、修改和删除后刷新当前部门树，保留已提交筛选和展开状态。 */
function getList() {
  tableRef.value?.getList();
  // 部门增删改后同步刷新上级部门选项，避免选项名称或层级停留在旧状态。
  loadDeptOptions();
}

/** 新增弹窗的上级部门选项始终加载完整部门树，避免当前筛选导致可选父级缺失。 */
async function loadDeptOptions() {
  const response = await listDept();
  deptOptions.value = proxy.handleTree(response.data, 'deptId');
}

/** 修改弹窗排除自身及子部门，避免把上级设置为自己的下级。 */
async function loadDeptExcludeOptions(deptId) {
  const response = await listDeptExcludeChild(deptId);
  deptOptions.value = proxy.handleTree(response.data, 'deptId');
}

/** 新增部门；从行内进入时预选该行作为父级（新增子部门），否则由弹窗内选择。 */
async function handleAdd(row) {
  await loadDeptOptions();
  deptDialogRef.value.openDialog({
    title: '新增部门',
    parentId: row?.deptId,
    deptOptions: deptOptions.value
  });
}

/** 修改时刷新可选上级并打开弹窗，详情由弹窗请求最新数据。 */
async function handleUpdate(row) {
  await loadDeptExcludeOptions(row.deptId);
  deptDialogRef.value.openDialog({title: '修改部门', deptId: row.deptId, deptOptions: deptOptions.value});
}

/** 详情按钮操作：请求最新部门数据后打开只读详情弹窗。 */
function handleDetail(row) {
  getDept(row.deptId).then((response) => {
    detailForm.value = response.data || {};
    openDetail.value = true;
  });
}

/** 关闭详情弹窗并清空详情数据。 */
function cancelDetail() {
  openDetail.value = false;
  detailForm.value = {};
}

/** 统一删除确认、资格筛选及成功后的列表刷新。 */
const { deleting, removeRows } = useRecordDelete({
  proxy,
  permission: 'system:dept:remove',
  noun: '部门',
  idKey: 'deptId',
  formatConfirmMessage: ({ deletableCount, blockedCount }) =>
    `可删除${deletableCount}个，不可删除${blockedCount}个，是否删除可删除部分？`,
  canDelete: (row) => String(row.status) === '1' && row.parentId != null && String(row.parentId) !== '0',
  remove: (ids) => delDept(ids[0]),
  refresh: () => getList()
});

/** 按删除资格统计并确认，只提交本次确认的记录。 */
function handleDelete(row) {
  return removeRows(row ? [row] : []);
}

/** 部门状态修改：二次确认后提交，取消或失败时回滚开关状态。 */
function handleStatusChange(row) {
  const text = row.status === '0' ? '启用' : '停用';
  proxy.$modal
      .confirm('确认要"' + text + '""' + row.deptName + '"吗?')
      .then(function () {
        return updateDept(row);
      })
      .then(() => {
        proxy.$modal.msgSuccess(text + '成功');
      })
      .catch(function () {
        row.status = row.status === '0' ? '1' : '0';
      });
}

/** 遍历当前部门树切换展开状态，不重新请求接口，后续刷新沿用同一默认展开值。 */
function toggleExpandAll() {
  isExpandAll.value = !isExpandAll.value;
  tableStore.config.table.defaultExpandAll = isExpandAll.value;
  const toggleRows = rows => {
    rows.forEach(row => {
      tableRef.value?.elTableRef?.toggleRowExpansion(row, isExpandAll.value);
      if (row.children?.length) toggleRows(row.children);
    });
  };
  toggleRows(deptList.value);
}

// 首次进入加载完整上级部门选项，列表查询仍由公共表格负责。
onMounted(loadDeptOptions);
</script>

<style scoped lang="scss">
.toggle-expand-all {
  .svg-icon {
    font-size: 12px;
    margin-right: 6px;
  }
}

.mr5 {
  margin-right: 5px;
}

.mb15 {
  margin-bottom: 15px;
}
</style>
