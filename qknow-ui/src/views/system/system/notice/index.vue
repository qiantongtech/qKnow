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
  @file src/views/system/system/notice/index.vue
  @description Implements the system system notice index view and its page interactions.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
  <div ref="app-container" class="app-container">
    <qt-wrap
      :columns="tableStore.columns"
      :table-ref="tableRef"
    >
      <template #search>
        <qt-search-bar
          ref="searchRef"
          :config="{ form: { class: 'btn-style' } }"
          :params="queryParams"
          @query="handleQuery"
          @reset="resetQuery"
        >
          <template #fields>
        <el-form-item label="公告标题" prop="noticeTitle">
          <el-input
            v-model="queryParams.noticeTitle"
            placeholder="请输入公告标题"
            clearable
            @keyup.enter="handleQuery"
            class="el-form-input-width"
          />
        </el-form-item>
        <el-form-item label="操作人员" prop="createBy">
          <el-input
            v-model="queryParams.createBy"
            placeholder="请输入操作人员"
            clearable
            @keyup.enter="handleQuery"
            class="el-form-input-width"
          />
        </el-form-item>
        <el-form-item label="公告类型" prop="noticeType">
          <el-select
            v-model="queryParams.noticeType"
            placeholder="请选择公告类型"
            clearable
            class="el-form-input-width"
          >
            <el-option
              v-for="dict in sys_notice_type"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            />
          </el-select>
        </el-form-item>
          </template>
        </qt-search-bar>
      </template>
      <template #actions-data>
        <el-button
          v-hasPermi="['system:notice:add']"
          type="primary"
          plain
          @click="handleAdd"
        >
          <i class="iconfont-mini icon-xinzeng"></i>
          新增</el-button>
          <!--
            <el-button
              type="primary"
              plain
              :disabled="single"
              @click="handleUpdate"
              v-hasPermi="['system:notice:edit']"
            >
              <i class="iconfont-mini icon-a-xiugaixianxing"></i>
              修改</el-button
            >
           -->
        <el-button
          v-hasPermi="['system:notice:remove']"
          type="danger"
          plain
          :disabled="multiple"
          icon="Delete"
          @click="handleDelete"
        >
          删除</el-button>
      </template>
      <qt-table v-bind="tableStore" ref="tableRef" :columns="tableSortColumns">
        <template #columns="{ isColumnVisible }">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column
          v-if="isColumnVisible(tableStore.columns, 'noticeId')"
          label="编号"
          align="center"
          prop="noticeId"
          width="100"
          sortable="custom"
          :sort-orders="['descending', 'ascending']"
        />
        <el-table-column
          v-if="isColumnVisible(tableStore.columns, 'noticeTitle')"
          label="公告标题"
          align="left"
          prop="noticeTitle"
          width="250"
          :show-overflow-tooltip="{ effect: 'light' }"
        />
        <el-table-column
          label="公告类型"
          align="center"
          prop="noticeType"
          v-if="isColumnVisible(tableStore.columns, 'noticeType')"
        >
          <template #default="scope">
            <qt-dict-tag
              :options="sys_notice_type"
              :value="scope.row.noticeType"
            />
          </template>
        </el-table-column>
        <el-table-column
          label="状态"
          align="center"
          prop="status"
          v-if="isColumnVisible(tableStore.columns, 'status')"
        >
          <template #default="scope">
            <qt-dict-tag :options="sys_notice_status" :value="scope.row.status" />
          </template>
        </el-table-column>
        <qt-creator-column v-if="isColumnVisible(tableStore.columns, 'createBy')" />
        <el-table-column
          v-if="isColumnVisible(tableStore.columns, 'createTime')"
          label="创建时间"
          align="center"
          prop="createTime"
          sortable="custom"
          :sort-orders="['descending', 'ascending']"
          width="180"
        >
          <template #default="scope">
            <span>{{
              parseTime(scope.row.createTime, "{y}-{m}-{d} {h}:{i}")
            }}</span>
          </template>
        </el-table-column>
        <el-table-column
          v-if="isColumnVisible(tableStore.columns, '操作')"
          label="操作"
          align="center"
          class-name="small-padding fixed-width"
          fixed="right"
          width="240"
        >
          <template #default="scope">
            <el-button
              v-hasPermi="['system:notice:edit']"
              link
              type="primary"
              @click="handleUpdate(scope.row)"
            >
              <i class="iconfont-mini icon-a-xiugaixianxing"></i>
              修改</el-button>
            <el-button
              v-hasPermi="['system:notice:remove']"
              link
              type="danger"
              icon="Delete"
              @click="handleDelete(scope.row)"
            >
              删除</el-button>
            <el-button
              v-hasPermi="['system:notice:query']"
              link
              type="primary"
              icon="view"
              @click="handleView(scope.row)"
            >
              详情</el-button>
          </template>
        </el-table-column>
        </template>
      </qt-table>
    </qt-wrap>

    <!-- 添加或修改公告对话框 -->
    <el-dialog
      :title="title"
      v-model="open"
      width="800px"
      :append-to="$refs['app-container']"
      draggable
      destroy-on-close
    >
      <el-form
        ref="noticeRef"
        :model="form"
        :rules="rules"
        label-width="80px"
      >
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="公告标题" prop="noticeTitle">
              <el-input
                v-model="form.noticeTitle"
                placeholder="请输入公告标题"
              />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="公告类型" prop="noticeType">
              <el-select v-model="form.noticeType" placeholder="请选择公告类型">
                <el-option
                  v-for="dict in sys_notice_type"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="状态">
              <el-radio-group v-model="form.status">
                <el-radio
                  v-for="dict in sys_notice_status"
                  :key="dict.value"
                  :value="dict.value"
                >{{ dict.label }}</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="内容">
              <qt-rich-text-editor v-model="form.noticeContent" :min-height="192" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancel">取 消</el-button>
          <el-button type="primary" @click="submitForm">确 定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Notice">
import { useQtTableParams } from '@/composables/useQtTableParams';

import {
  listNotice,
  getNotice,
  delNotice,
  addNotice,
  updateNotice,
} from "@/api/system/system/notice.js";

const { proxy } = getCurrentInstance();
const { sys_notice_status, sys_notice_type } = proxy.useDict(
  "sys_notice_status",
  "sys_notice_type"
);

const open = ref(false);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const title = ref("");
const defaultSort = ref({ prop: "loginTime", order: "descending" });
const tableRef = ref(null);
const searchRef = ref(null);

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    noticeTitle: undefined,
    createBy: undefined,
    status: undefined,
    orderByColumn: "createTime",
    isAsc: "descending",
  },
  rules: {
    noticeTitle: [
      { required: true, message: "公告标题不能为空", trigger: "blur" },
    ],
    noticeType: [
      { required: true, message: "公告类型不能为空", trigger: "change" },
    ],
  },
});

const { queryParams, form, rules } = toRefs(data);

const tableStore = reactive({
  config: {
    sort: {
      prop: "orderByColumn",
      order: "isAsc",
    },
    table: {
      stripe: true,
      height: "60vh",
      defaultSort: defaultSort.value,
      onSelectionChange: handleSelectionChange,
    },
  },
  columns: [
    { type: "selection" },
    { label: "编号", prop: "noticeId", sortable: "custom", sortOrders: ["descending", "ascending"] },
    { label: "公告标题", prop: "noticeTitle" },
    { label: "公告类型", prop: "noticeType" },
    { label: "状态", prop: "status" },
    { label: "创建人", prop: "createBy" },
    { label: "创建时间", prop: "createTime", sortable: "custom", sortOrders: ["descending", "ascending"] },
    { label: "操作" },
  ],
  func: requestNoticeList,
  params: useQtTableParams(() => queryParams, true),
  events: {
    onPageCurrentChange: syncPaginationParams,
    onPageSizeChange: syncPaginationParams,
  },
});

function requestNoticeList(params) {
  return listNotice(params).then((response) => ({
    data: { rows: response.rows, total: response.total },
  }));
}

function getList() {
  tableRef.value?.getList();
}

function syncPaginationParams(params) {
  queryParams.value.pageNum = params.pageNum;
  queryParams.value.pageSize = params.pageSize;
}

/** 取消按钮 */
function cancel() {
  open.value = false;
  reset();
}

/** 表单重置 */
function reset() {
  form.value = {
    noticeId: undefined,
    noticeTitle: undefined,
    noticeType: undefined,
    noticeContent: undefined,
    status: "0",
  };
  proxy.resetForm("noticeRef");
}

/** 搜索按钮操作 */
function handleQuery() {
  tableRef.value?.resetQuery();
}

/** 重置按钮操作 */
function resetQuery() {
  searchRef.value?.resetFields();
  handleQuery();
  tableRef.value?.elTableRef?.sort(
    defaultSort.value.prop,
    defaultSort.value.order
  );
}

/** 多选框选中数据 */
function handleSelectionChange(selection) {
  ids.value = selection.map((item) => item.noticeId);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
function handleAdd() {
  reset();
  open.value = true;
  title.value = "新增公告";
}

/**修改按钮操作 */
function handleUpdate(row) {
  reset();
  const noticeId = row.noticeId || ids.value;
  getNotice(noticeId).then((response) => {
    form.value = response.data;
    open.value = true;
    title.value = "修改公告";
  });
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs["noticeRef"].validate((valid) => {
    if (valid) {
      if (form.value.noticeId != undefined) {
        updateNotice(form.value).then(() => {
          proxy.$modal.msgSuccess("修改成功");
          open.value = false;
          getList();
        });
      } else {
        addNotice(form.value).then(() => {
          proxy.$modal.msgSuccess("新增成功");
          open.value = false;
          getList();
        });
      }
    }
  });
}

/** 删除按钮操作 */
function handleDelete(row) {
  const noticeIds = row.noticeId || ids.value;
  proxy.$modal
    .confirm('是否确认删除公告编号为"' + noticeIds + '"的数据项？')
    .then(function () {
      return delNotice(noticeIds);
    })
    .then(() => {
      getList();
      proxy.$modal.msgSuccess("删除成功");
    })
    .catch(() => {});
}

function handleView(row) {
  proxy.$router.push({
    path: "/system/notice/detail",
    query: { id: row.noticeId },
  });
}

// 排序列顺序与实际显示的自定义列一致。
const tableSortColumns = computed(() => [
  {},
  { prop: "noticeId" },
  { prop: "noticeTitle" },
  { prop: "noticeType" },
  { prop: "status" },
  { prop: "createBy" },
  { prop: "createTime" },
  {}
]);
</script>
