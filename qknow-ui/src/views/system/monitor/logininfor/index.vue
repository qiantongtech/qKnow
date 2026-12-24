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
  @file src/views/system/monitor/logininfor/index.vue
  @description Implements the system monitor logininfor index view and its page interactions.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
  <div class="app-container" ref="app-container">
    <qt-wrap :columns="tableStore.columns" :table-ref="tableRef">
      <!-- 查询条件区域 -->
      <template #search>
        <qt-search-bar
          :items="searchStore.items"
          :params="tableStore.params"
          :table-ref="tableRef"
          :visible-count="4"
        />
      </template>

      <!-- 表格上方左侧按钮区 -->
      <template #actions-data>
        <el-button
          type="danger"
          plain
          :disabled="multiple || deleting"
          @click="handleDelete()"
          v-hasPermi="['monitor:logininfor:remove']"
        >
          <i class="iconfont-mini icon-a-shanchuxianxing mr5"></i>批量删除
        </el-button>
        <el-button
          type="danger"
          plain
          @click="handleClean"
          v-hasPermi="['monitor:logininfor:remove']"
        >
          <i class="iconfont-mini icon-a-shanchuxianxing mr5"></i>清空
        </el-button>
        <el-button
          type="primary"
          plain
          :disabled="single"
          @click="handleUnlock"
          v-hasPermi="['monitor:logininfor:unlock']"
        >
          <i class="iconfont-mini icon-lock-unlock-line mr5"></i>解锁
        </el-button>
        <el-button
          type="warning"
          plain
          @click="handleExport"
          v-hasPermi="['monitor:logininfor:export']"
        >
          <i class="iconfont-mini icon-daochu mr5"></i>导出
        </el-button>
      </template>

      <qt-table v-bind="tableStore" ref="tableRef">
        <template #handle="{ row }">
          <el-button
            link
            type="primary"
            icon="View"
            @click="handleDetail(row)"
            v-hasPermi="['monitor:logininfor:query']"
            >详情</el-button>
        </template>
      </qt-table>
    </qt-wrap>

    <!-- 登录日志详情对话框 -->
    <el-dialog
      :title="title"
      v-model="openDetail"
      width="900px"
      :append-to="$refs['app-container']"
      draggable
    >
      <template #header>
        <span role="heading" aria-level="2" class="el-dialog__title">
          {{ title }}
        </span>
      </template>
      <el-form
        ref="logininforDetailRef"
        :model="form"
        label-width="110px"
        class="column-form"
      >
        <qt-form-item label="登录账号" prop="userName" class="row-full">
          <div class="form-readonly">{{ form.userName || "-" }}</div>
        </qt-form-item>
        <qt-form-item label="登录IP地址" prop="ipaddr" class="row-full">
          <div class="form-readonly">{{ form.ipaddr || "-" }}</div>
        </qt-form-item>
        <qt-form-item label="登录地点" prop="loginLocation" class="row-full">
          <div class="form-readonly">{{ form.loginLocation || "-" }}</div>
        </qt-form-item>
        <qt-form-item label="浏览器" prop="browser" class="row-full">
          <div class="form-readonly">{{ form.browser || "-" }}</div>
        </qt-form-item>
        <qt-form-item label="操作系统" prop="os" class="row-full">
          <div class="form-readonly">{{ form.os || "-" }}</div>
        </qt-form-item>
        <qt-form-item label="登录状态" prop="status" class="row-full">
          <qt-dict-tag
            :options="sys_common_status"
            :value="form.status"
            class="con-value access-tag"
          />
        </qt-form-item>
        <qt-form-item label="登录时间" prop="loginTime" class="row-full">
          <div class="form-readonly">
            {{ parseTime(form.loginTime, "{y}-{m}-{d} {h}:{i}") || "-" }}
          </div>
        </qt-form-item>
        <!-- 提示信息可能较长，与基准描述字段一致使用 textarea 修饰类整行展示。 -->
        <qt-form-item label="提示信息" prop="msg" class="row-full">
          <div class="form-readonly textarea">{{ form.msg || "-" }}</div>
        </qt-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancel">关 闭</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Logininfor">
import {
  list,
  delLogininfor,
  cleanLogininfor,
  unlockLogininfor
} from "@/api/system/monitor/logininfor.js";
import { useRecordDelete } from '@/composables/useRecordDelete';

// 当前组件实例，用于字典、弹窗提示、日期参数处理、文件下载等全局方法
const { proxy } = getCurrentInstance();

// 字典：sys_common_status 登录状态
const { sys_common_status } = proxy.useDict("sys_common_status");

/**
 * 表格实例
 *
 * getList()    刷新当前页
 * resetQuery() 回第一页并重新查询
 */
const tableRef = ref(null);

/**
 * 查询参数
 *
 * QtSearchBar 负责修改条件，QtTable 负责补充分页与排序参数
 */
const tableParams = reactive({
  ipaddr: undefined,
  userName: undefined,
  status: undefined,

  // 日期范围临时字段，请求前经 addDateRange 转换
  dateRange: []
});

/**
 * 查询栏配置，prop 与 tableParams 字段一一对应
 */
const searchStore = reactive({
  items: [
    {
      label: "登录地址",
      prop: "ipaddr",
      component: {
        is: "input"
      }
    },
    {
      label: "用户名称",
      prop: "userName",
      component: {
        is: "input"
      }
    },
    {
      label: "状态",
      prop: "status",
      component: {
        is: "select",
        options: sys_common_status,
        placeholder: "登录状态"
      }
    },
    {
      label: "登录时间",
      prop: "dateRange",
      component: {
        is: "date-picker",
        type: "daterange",
        valueFormat: "YYYY-MM-DD",
        rangeSeparator: "-",
        startPlaceholder: "开始日期",
        endPlaceholder: "结束日期"
      }
    }
  ]
});

/**
 * QtTable 统一配置
 */
const tableStore = reactive({
  config: {
    // 启用组件排序机制，首次请求自动补 orderByColumn / isAsc 默认排序参数
    sort: true,
    table: {
      stripe: true,
      rowKey: "infoId",
      defaultSort: { prop: "loginTime", order: "descending" },
      onSelectionChange: handleSelectionChange
    }
  },
  columns: [
    {
      type: "selection",
      width: 55,
      minWidth: 55,
      align: "center"
    },
    {
      label: "编号",
      prop: "infoId",
      align: "center",
      width: 60, minWidth: 60,
      sortable: "custom"
    },
    {
      label: "用户名称",
      prop: "userName",
      width: 300,
      minWidth: 300,
      align: "left",
      showOverflowTooltip: {
        effect: "light"
      },
      sortable: true,
      sortOrders: ["descending", "ascending"]
    },
    {
      label: "地址",
      prop: "ipaddr",
      align: "center",
      showOverflowTooltip: {
        effect: "light"
      }
    },
    {
      label: "登录地点",
      prop: "loginLocation",
      align: "center",
      showOverflowTooltip: {
        effect: "light"
      }
    },
    {
      label: "操作系统",
      prop: "os",
      align: "center",
      showOverflowTooltip: {
        effect: "light"
      }
    },
    {
      label: "浏览器",
      prop: "browser",
      align: "center",
      showOverflowTooltip: {
        effect: "light"
      }
    },
    {
      label: "描述",
      prop: "msg",
      width: 300,
      minWidth: 300,
      align: "left",
      showOverflowTooltip: {
        effect: "light"
      }
    },
    {
      label: "登录状态",
      prop: "status",
      align: "center",
      dict: "sys_common_status",
      sortable: true
    },
    {
      label: "访问时间",
      prop: "loginTime",
      width: 160,
      minWidth: 160,
      align: "center",
      date: true,
      sortable: true,
      sortOrders: ["descending", "ascending"]
    },
    {
      label: "操作",
      fixed: "right",
      width: 100,
      minWidth: 100,
      align: "center",
      slot: "handle"
    }
  ],
  func: requestTableData,
  params: tableParams,
  events: {}
});

/**
 * QtTable 数据请求适配器
 *
 * @param {Object} params 查询条件 + pageNum + pageSize + 排序参数
 * @returns {Promise<{ data: { rows: Array, total: number } }>}
 */
async function requestTableData(params) {
  // dateRange 是前端临时字段，不能直接传给后端
  const {
    dateRange,
    ...requestParams
  } = params;

  // addDateRange 会转成后端参数 params.beginTime、params.endTime
  const response = await list(
    proxy.addDateRange(requestParams, dateRange)
  );

  return {
    data: {
      rows: response.rows ?? [],
      total: response.total ?? 0
    }
  };
}

/**
 * 刷新表格当前页，删除/清空成功后调用
 */
function getList() {
  tableRef.value?.getList();
}

const selectedRows = ref([]);

// true 表示未选择或选择了多条，不能执行解锁
const single = ref(true);

// true 表示没有选择数据，不能执行批量删除
const multiple = ref(true);

// 选中行的用户名称，解锁接口按用户名处理
const selectName = ref([]);

/**
 * 表格多选事件
 *
 * @param {Array} selection 当前选中行
 */
function handleSelectionChange(selection) {
  selectedRows.value = [...selection];

  multiple.value = !selection.length;
  single.value = selection.length !== 1;
  selectName.value = selection.map((item) => item.userName);
}

const openDetail = ref(false);
const form = ref({});
const title = ref("");

/**
 * 详情按钮操作，使用行数据打开登录日志详情弹窗
 *
 * @param {Object} row 行数据
 */
function handleDetail(row) {
  form.value = row;
  title.value = "登录日志详细";
  openDetail.value = true;
}

/**
 * 关闭详情弹窗并清空已展示的日志数据
 */
function cancel() {
  openDetail.value = false;
  form.value = {};
}

/** 统一删除确认、资格筛选及成功后的列表刷新。 */
const { deleting, removeRows } = useRecordDelete({
  proxy,
  permission: 'monitor:logininfor:remove',
  noun: '登录日志',
  idKey: 'infoId',
  formatConfirmMessage: ({ deletableCount, blockedCount }) =>
    `可删除${deletableCount}个，不可删除${blockedCount}个，是否删除可删除部分？`,
  remove: (ids) => delLogininfor(ids.join(',')),
  refresh: () => {
    handleSelectionChange([]);
    tableRef.value?.elTableRef?.clearSelection();
    return getList();
  }
});

/** 按删除资格统计并确认，只提交本次确认的记录。 */
function handleDelete(row) {
  return removeRows(row?.infoId != null ? [row] : selectedRows.value);
}

/**
 * 清空按钮操作
 */
function handleClean() {
  proxy.$modal
    .confirm("是否确认清空所有登录日志数据项?")
    .then(function () {
      return cleanLogininfor();
    })
    .then(() => {
      getList();
      proxy.$modal.msgSuccess("清空成功");
    })
    .catch(() => {});
}

/**
 * 解锁按钮操作，解锁选中用户的登录锁定状态
 */
function handleUnlock() {
  const username = selectName.value;
  proxy.$modal
    .confirm("是否确认解锁用户\"" + username + "\"数据项?")
    .then(function () {
      return unlockLogininfor(username);
    })
    .then(() => {
      proxy.$modal.msgSuccess("用户" + username + "解锁成功");
    })
    .catch(() => {});
}

/**
 * 导出按钮操作，沿用原逻辑不携带日期范围
 */
function handleExport() {
  const {
    dateRange,
    ...requestParams
  } = tableParams;
  proxy.download(
    "monitor/logininfor/export",
    proxy.addDateRange(requestParams, dateRange),
    `config_${new Date().getTime()}.xlsx`
  );
}
</script>

<style scoped lang="scss">
/* 详情弹窗复用全局 column-form / form-readonly 样式，无页面级私有样式。 */
</style>
