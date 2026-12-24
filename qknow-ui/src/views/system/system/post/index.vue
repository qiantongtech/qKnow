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
  @file src/views/system/system/post/index.vue
  @description Implements the system system post index view and its page interactions.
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
          type="primary"
          plain
          @click="handleAdd"
          v-hasPermi="['system:post:add']"
        >
          <i class="iconfont-mini icon-xinzeng mr5"></i>新增
        </el-button>
        <el-button
          type="danger"
          plain
          :disabled="multiple || deleting"
          @click="handleDelete()"
          v-hasPermi="['system:post:remove']"
        >
          <i class="iconfont-mini icon-a-shanchuxianxing mr5"></i>批量删除
        </el-button>
        <el-button
          type="warning"
          plain
          @click="handleExport"
          v-hasPermi="['system:post:export']"
        >
          <i class="iconfont-mini icon-daochu mr5"></i>导出
        </el-button>
      </template>

      <qt-table v-bind="tableStore" ref="tableRef">
        <template #status="{ row }">
          <el-switch
            v-model="row.status"
            :disabled="!$auth.hasPermi('system:post:edit')"
            active-value="0"
            inactive-value="1"
            @change="handleStatusChange(row)"
          />
        </template>
        <template #handle="{ row }">
          <el-button
            v-hasPermi="['system:post:query']"
            link
            type="primary"
            icon="View"
            @click="handleDetail(row)"
            >详情
          </el-button>
          <el-button
            link
            type="primary"
            @click="handleUpdate(row)"
            v-hasPermi="['system:post:edit']"
          >
            <i class="iconfont-mini icon-a-xiugaixianxing"></i>修改
          </el-button>
          <el-button
            link
            type="danger"
            :disabled="deleting"
            @click="handleDelete(row)"
            v-hasPermi="['system:post:remove']"
          >
            <i class="iconfont-mini icon-a-shanchuxianxing"></i>删除
          </el-button>
        </template>
      </qt-table>
    </qt-wrap>

    <!-- 新增或修改岗位对话框 -->
    <el-dialog
      :title="title"
      v-model="open"
      width="900px"
      :append-to="$refs['app-container']"
      draggable
      destroy-on-close
    >
      <el-form
        ref="postRef"
        :model="form"
        :rules="rules"
        label-width="80px"
      >
        <qt-form-item label="岗位名称" prop="postName">
          <el-input v-model="form.postName" placeholder="请输入岗位名称" />
        </qt-form-item>
        <qt-form-item label="岗位代号" prop="postCode">
          <el-input v-model="form.postCode" placeholder="请输入岗位代号" />
        </qt-form-item>
        <qt-form-item label="岗位顺序" prop="postSort">
          <el-input-number
            class="post-sort-input"
            v-model="form.postSort"
            controls-position="right"
            :min="0"
          />
        </qt-form-item>
        <qt-form-item label="岗位状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio
              v-for="dict in sys_normal_disable"
              :key="dict.value"
              :value="dict.value"
              >{{ dict.label }}</el-radio>
          </el-radio-group>
        </qt-form-item>
        <qt-form-item label="备注" prop="remark">
          <el-input
            v-model="form.remark"
            type="textarea"
            placeholder="请输入备注"
            :maxlength="256"
            show-word-limit
          />
        </qt-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancel">取 消</el-button>
          <el-button type="primary" @click="submitForm">确 定</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 岗位详情对话框 -->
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
        ref="postDetailRef"
        :model="form"
        label-width="80px"
        class="column-form"
      >
        <qt-form-item label="岗位名称" prop="postName">
          <div class="form-readonly">{{ form.postName || "-" }}</div>
        </qt-form-item>
        <qt-form-item label="岗位代号" prop="postCode">
          <div class="form-readonly">{{ form.postCode || "-" }}</div>
        </qt-form-item>
        <qt-form-item label="岗位顺序" prop="postSort">
          <div class="form-readonly">{{ form.postSort ?? "-" }}</div>
        </qt-form-item>
        <qt-form-item label="岗位状态" prop="status">
          <qt-dict-tag
            :options="sys_normal_disable"
            :value="form.status"
            class="con-value access-tag"
          />
        </qt-form-item>
        <qt-form-item label="备注" prop="remark" class="row-full">
          <div class="form-readonly textarea">{{ form.remark || "-" }}</div>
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

<script setup name="Post">
import {
  listPost,
  addPost,
  delPost,
  getPost,
  updatePost
} from "@/api/system/system/post.js";
import { useRecordDelete } from '@/composables/useRecordDelete';

// 当前组件实例，用于字典、弹窗提示、日期参数处理、文件下载等全局方法
const { proxy } = getCurrentInstance();

// 字典：sys_normal_disable 用于岗位状态
const { sys_normal_disable } = proxy.useDict("sys_normal_disable");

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
 * QtSearchBar 负责修改条件，QtTable 负责补充分页参数
 */
const tableParams = reactive({
  postCode: undefined,
  postName: undefined,
  status: undefined
});

/**
 * 查询栏配置，prop 与 tableParams 字段一一对应
 */
const searchStore = reactive({
  items: [
    {
      label: "岗位代号",
      prop: "postCode",
      component: {
        is: "input"
      }
    },
    {
      label: "岗位名称",
      prop: "postName",
      component: {
        is: "input"
      }
    },
    {
      label: "状态",
      prop: "status",
      component: {
        is: "select",
        options: sys_normal_disable
      }
    }
  ]
});

/**
 * QtTable 统一配置
 */
const tableStore = reactive({
  config: {
    // 启用表头排序，首次请求默认按创建时间倒序
    sort: true,
    table: {
      stripe: true,
      rowKey: "postId",
      defaultSort: { prop: "createTime", order: "descending" },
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
      prop: "postId",
      align: "center",
      width: 60, minWidth: 60,
      sortable: "custom"
    },
    {
      label: "岗位名称",
      prop: "postName",
      width: 300,
      minWidth: 300,
      align: 'left',
      showOverflowTooltip: {
        effect: "light"
      }
    },
    {
      label: "岗位代号",
      prop: "postCode",
      align: "left",
      showOverflowTooltip: {
        effect: "light"
      }
    },
    {
      label: "岗位排序",
      prop: "postSort",
      align: "left",
      hide: true
    },
    { label: "状态", prop: "status", slot: "status", width: 80, minWidth: 80, align: "center" },
    {
      label: "创建时间",
      prop: "createTime",
      width: 180,
      minWidth: 180,
      align: "center",
      date: true,
      sortable: "custom"
    },
    {
      label: "操作",
      fixed: "right",
      width: 240,
      minWidth: 240,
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
 * @param {Object} params 查询条件 + pageNum + pageSize
 * @returns {Promise<{ data: { rows: Array, total: number } }>}
 */
async function requestTableData(params) {
  // dateRange 是前端临时字段，不能直接传给后端
  const {
    dateRange,
    ...requestParams
  } = params;

  const response = await listPost(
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
 * 刷新表格当前页，新增/修改/删除成功后调用
 */
function getList() {
  tableRef.value?.getList();
}

const open = ref(false);
const openDetail = ref(false);
const ids = ref([]);
const selectedRows = ref([]);

// true 表示没有选择数据，不能执行批量删除
const multiple = ref(true);
const title = ref("");

const data = reactive({
  form: {},
  rules: {
    postName: [{ required: true, message: "岗位名称不能为空", trigger: "blur" }],
    postCode: [{ required: true, message: "岗位代号不能为空", trigger: "blur" }],
    postSort: [{ required: true, message: "岗位顺序不能为空", trigger: "blur" }]
  }
});

const { form, rules } = toRefs(data);

/**
 * 表格多选事件
 *
 * @param {Array} selection 当前选中行
 */
function handleSelectionChange(selection) {
  selectedRows.value = [...selection];
  ids.value = selection.map((item) => item.postId);
  multiple.value = !selection.length;
}

/**
 * 取消按钮
 */
function cancel() {
  open.value = false;
  openDetail.value = false;
  reset();
}

/**
 * 表单重置
 */
function reset() {
  form.value = {
    postId: undefined,
    postCode: undefined,
    postName: undefined,
    postSort: 0,
    status: '0',
    remark: undefined
  };
  proxy.resetForm('postRef');
}

/**
 * 新增按钮操作
 */
function handleAdd() {
  reset();
  open.value = true;
  title.value = '新增岗位';
}

/**
 * 修改按钮操作
 *
 * @param {Object} row 当前行数据
 */
function handleUpdate(row) {
  reset();
  const postId = row.postId || ids.value;
  getPost(postId).then((response) => {
    form.value = response.data;
    open.value = true;
    title.value = '修改岗位';
  });
}

/**
 * 详情按钮操作：复用 getPost 回显岗位只读信息
 * @param {Object} [row] 行数据；无值时取多选框第一条
 */
function handleDetail(row) {
  reset();
  const postId = row?.postId ?? ids.value[0];
  getPost(postId).then((response) => {
    form.value = response.data;
    openDetail.value = true;
    title.value = "岗位详情";
  });
}

/**
 * 提交按钮
 */
function submitForm() {
  proxy.$refs['postRef'].validate((valid) => {
    if (valid) {
      if (form.value.postId != undefined) {
        updatePost(form.value).then(() => {
          proxy.$modal.msgSuccess('修改成功');
          open.value = false;
          getList();
        });
      } else {
        addPost(form.value).then(() => {
          proxy.$modal.msgSuccess('新增成功');
          open.value = false;
          getList();
        });
      }
    }
  });
}

/** 统一删除确认、资格筛选及成功后的列表刷新。 */
const { deleting, removeRows } = useRecordDelete({
  proxy,
  permission: 'system:post:remove',
  noun: '岗位',
  idKey: 'postId',
  formatConfirmMessage: ({ deletableCount, blockedCount }) =>
    `可删除${deletableCount}个，不可删除${blockedCount}个，是否删除可删除部分？`,
  canDelete: (row) => String(row.status) === '1',
  remove: (ids) => delPost(ids.join(',')),
  refresh: () => {
    handleSelectionChange([]);
    tableRef.value?.elTableRef?.clearSelection();
    return getList();
  }
});

/** 按删除资格统计并确认，只提交本次确认的记录。 */
function handleDelete(row) {
  return removeRows(row?.postId != null ? [row] : selectedRows.value);
}

/**
 * 岗位状态修改
 *
 * @param {Object} row 行数据
 */
function handleStatusChange(row) {
  let text = row.status === "0" ? "启用" : "停用";
  proxy.$modal
    .confirm("确认要\"" + text + "\"\"" + row.postName + "\"岗位吗?")
    .then(function () {
      return updatePost(row);
    })
    .then(() => {
      proxy.$modal.msgSuccess(text + "成功");
    })
    .catch(function () {
      row.status = row.status === "0" ? "1" : "0";
    });
}

/**
 * 导出按钮操作，使用当前查询条件
 */
function handleExport() {
  proxy.download(
    "system/post/export",
    {
      ...tableParams
    },
    `post_${new Date().getTime()}.xlsx`
  );
}
</script>

<style scoped lang="scss">
// 岗位顺序输入框占满表单项宽度
.post-sort-input {
  width: 100%;
}
</style>
