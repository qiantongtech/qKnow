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
  @file src/views/kb/bot/detail/botApiKeyTable.vue
  @description Implements the kb bot detail botApiKeyTable view and its page interactions.
  @author fangbiao
  @created 2026-05-15
-->

<template>
    <qt-wrap :columns="columns" :table-ref="tableRef" :config="{ fullContent: false, searchShadow: false }">
      <template #search><qt-search-bar :items="searchItems" :params="queryParams" @query="handleQuery" @reset="handleQuery" /></template>
      <template #actions-data><el-button type="primary" plain icon="Plus" :loading="generating" @click="genApiKey">新增密钥</el-button></template>
    <qt-table
      ref="tableRef"
      stripe
      :default-sort="{ prop: 'createTime', order: 'descending' }"
      height="58vh"
      :data="botApiKeyList"
      :loading="loading"
      :total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      :refresh="queryApiKeyPage"
      @sort-change="handleSortChange"
      @pagination="queryApiKeyPage"
    >
        <template #columns>
        <el-table-column
          v-if="visibleColumn('id')" label="编号"
          prop="id"
          align="center"
          width="60"
          sortable="custom"
          :sort-orders="sortOrders"
        >
            <template #default="scope">
                <span>{{ scope.row.id }}</span>
            </template>
        </el-table-column>
        <el-table-column v-if="visibleColumn('origin')" label="访问地址" align="left" prop="origin">
            <template #default>
                {{ origin + '/v1' }}
            </template>
        </el-table-column>
        <el-table-column
          v-if="visibleColumn('apiKey')" label="访问密钥"
          align="center"
          prop="apiKey"
          min-width="170" :show-overflow-tooltip="true"
        >
            <template #default="scope">
                {{ scope.row.apiKey || '-' }}
            </template>
        </el-table-column>
        <el-table-column width="80" min-width="80" align="center"
          v-if="visibleColumn('createBy')" label="创建人"
          prop="createBy"
          sortable="custom"
          :sort-orders="sortOrders"
        >
            <template #default="scope">
                {{ scope.row.createBy || '-' }}
            </template>
        </el-table-column>
        <el-table-column min-width="150" align="center"
          v-if="visibleColumn('createTime')" label="创建时间"
          prop="createTime"
          sortable="custom"
          :sort-orders="sortOrders"
        >
            <template #default="scope">
                {{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}') }}
            </template>
        </el-table-column>
        <el-table-column fixed="right"
          v-if="visibleColumn('handle')" label="操作"
          align="center"
          width="220"
          class-name="small-padding fixed-width"
        >
            <template #default="scope">
                <el-button
                  link
                  type="primary"
                  icon="CopyDocument"
                  @click="handleCopy(scope.row)"
                >复制密钥</el-button>
                <el-button
                  link
                  type="danger"
                  icon="Delete"
                  @click="handleDelete(scope.row)" :disabled="deleting"
                >
                    删除</el-button>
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
    </qt-wrap>
</template>

<script setup name="botLogTable">
const deleting = ref(false);
const generating = ref(false);
const searchItems = [{ label: '访问密钥', prop: 'apiKey', component: { is: 'input', placeholder: '请输入完整访问密钥' } }, { label: '创建时间', prop: 'createTime', component: { is: 'date-picker', type: 'datetime', format: 'YYYY-MM-DD HH:mm:ss', valueFormat: 'YYYY-MM-DD HH:mm:ss' }, minWidth: 150, align: 'center' }];
const columns = ref([{ prop: 'id', label: '编号' }, { prop: 'origin', label: '访问地址' }, { prop: 'apiKey', label: '访问密钥' }, { prop: 'createBy', label: '创建人' }, { prop: 'createTime', label: '创建时间' }, { prop: 'handle', label: '操作', width: 80, minWidth: 80, align: 'center' }]);
function visibleColumn(prop) { return !columns.value.find(column => column.prop === prop)?.hide; }

const tableRef = ref(null);

    import { apiKeyPage, delBotApiKey } from '@/api/kb/bot/botApikey.js';
import { genBotApiKey } from '@/api/kb/bot/botApikey.js';

    const { proxy } = getCurrentInstance();
    const { bot_run_status } = proxy.useDict('bot_run_status');

    const botApiKeyList = ref([]);
    const sortOrders = ['descending', 'ascending'];
    const origin = window.location.origin;

    const loading = ref(true);
    const total = ref(0);
    const open = ref(false);
    const openDetail = ref(false);
    const title = ref('');
    const queryParams = ref({
        pageNum: 1,
        pageSize: 10,
        workspaceId: null,
        apiKey: null,
        createTime: null,
        botId: null,
        orderByColumn: "createTime",
        isAsc: "descending"
    });

    const props = defineProps({
        botId: {
            type: Number,
            required: true
        }
    });

    // 监听父组件传递的Bot列表变化
    watch(
        () => props.botId,
        (newVal) => {
            if (newVal) {
                queryApiKeyPage();
            }
        },
        { immediate: true }
    );

    function queryApiKeyPage() {
        if (!props.botId) return;
        loading.value = true;
        queryParams.value.botId = props.botId;
        apiKeyPage(queryParams.value).then((response) => {
            botApiKeyList.value = response.data.rows;
            total.value = response.data.total;
            loading.value = false;
        }).catch(() => { loading.value = false; botApiKeyList.value = []; total.value = 0; });
    }

    /** 排序触发事件 */
    function handleSortChange(column) {
        queryParams.value.orderByColumn = column.prop;
        queryParams.value.isAsc = column.order;
        queryParams.value.pageNum = 1;
        queryApiKeyPage();
    }

    /** 删除按钮操作 */
    async function handleDelete(row) {
      if (deleting.value || row?.id == null) return;
      deleting.value = true;
      try {
        await proxy.$modal.confirm(`是否确认删除密钥编号为「${row.id}」的数据？`);
        await delBotApiKey(row.id);
        proxy.$modal.msgSuccess('删除成功');
        queryParams.value.pageNum = 1;
        queryApiKeyPage();
      } catch { /* Cancellation and API errors do not report success. */ }
      finally { deleting.value = false; }
    }

    /** 复制按钮操作 */
    function handleCopy(row) {
        copyText(row.apiKey);
    }

    /**
     * 复制文本
     */
    const copyText = async (copyContent) => {
        try {
            await navigator.clipboard.writeText(copyContent);
            proxy.$modal.msgSuccess('复制成功');
        } catch (err) {
            proxy.$modal.msgError('复制失败');
        }
    };

    /**
     * 生成访问密钥
     */
    async function genApiKey() {
      if (generating.value || !props.botId) return;
      generating.value = true;
      try {
        await proxy.$modal.confirm('确认生成新的访问密钥？');
        await genBotApiKey(props.botId);
        proxy.$modal.msgSuccess('生成成功');
        queryApiKeyPage();
      } catch { /* Cancellation and API errors do not report success. */ }
      finally { generating.value = false; }
    }

    defineExpose({
        queryApiKeyPage
    });
function handleQuery() { queryParams.value.pageNum = 1; queryApiKeyPage(); }
</script>
