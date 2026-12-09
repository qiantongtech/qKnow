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

<template>
  <el-table
    stripe
    v-loading="loading"
    :data="mcpConfigList"
    :default-sort="defaultSort"
    @selection-change="handleSelectionChange"
    @sort-change="handleSortChange"
  >
    <el-table-column
      label="编号"
      align="center"
      prop="id"
      width="60"
    />
    <el-table-column
      label="名称"
      align="left"
      prop="name"
      width="300"
    >
      <template #default="scope">
        {{ scope.row.name || '-' }}
      </template>
    </el-table-column>
    <el-table-column label="描述" align="left" prop="description">
      <template #default="scope">
        {{ scope.row.description || '-' }}
      </template>
    </el-table-column>
    <template #empty>
      <div class="empty-bg">
        <img src="@/assets/system/images/noData/noData.png" alt=""/>
        <p>暂无记录</p>
      </div>
    </template>
  </el-table>

  <qt-pagination
    v-show="total>0"
    :total="total"
    v-model:page="queryParams.pageNum"
    v-model:limit="queryParams.pageSize"
    @pagination="queryMcpToolPage"
  />
</template>

<script setup name="McpToolList">
import {mcpToolPage} from "@/api/kb/mcp/mcpTool";

const {proxy} = getCurrentInstance();

const mcpConfigList = ref([]);
const loading = ref(true);
const total = ref(0);
const defaultSort = ref({prop: "createTime", order: "desc"});

const data = reactive({
  mcpConfigDetail: {},
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10
  },
});

const {queryParams, form} = toRefs(data);

const props = defineProps({
  mcpId: {
    type: Number,
    required: true
  },
})

// 监听父组件传递的Bot列表变化
watch(
    () => props.mcpId,
    (newVal) => {
      if (newVal) {
        queryMcpToolPage();
      }
    },
    {immediate: true}
);

/** 查询mcp 配置列表 */
function queryMcpToolPage() {
  loading.value = true;
  queryParams.value.mcpId = props.mcpId;
  mcpToolPage(queryParams.value).then(response => {
    mcpConfigList.value = response.data.rows;
    total.value = response.data.total;
    loading.value = false;
  });
}

/** 排序触发事件 */
function handleSortChange(column, prop, order) {
  queryParams.value.orderByColumn = column.prop;
  queryParams.value.isAsc = column.order;
  queryMcpToolPage();
}

queryMcpToolPage();

</script>
