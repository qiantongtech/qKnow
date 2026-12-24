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
  @file src/views/system/tool/gen/index.vue
  @description Implements the system tool gen index view and its page interactions.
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
                <el-form-item label="表名称" prop="tableName">
                    <el-input
                      v-model="queryParams.tableName"
                      placeholder="请输入表名称"
                      clearable
                      @keyup.enter="handleQuery"
                      class="el-form-input-width"
                    />
                </el-form-item>
                <el-form-item label="表描述" prop="tableComment">
                    <el-input
                      v-model="queryParams.tableComment"
                      placeholder="请输入表描述"
                      clearable
                      @keyup.enter="handleQuery"
                      class="el-form-input-width"
                    />
                </el-form-item>
                <el-form-item label="创建时间">
                    <el-date-picker
                      v-model="dateRange"
                      value-format="YYYY-MM-DD"
                      type="daterange"
                      range-separator="-"
                      start-placeholder="开始日期"
                      end-placeholder="结束日期"
                      class="el-form-input-width"
                    ></el-date-picker>
                </el-form-item>
                    </template>
                </qt-search-bar>
            </template>
            <template #actions-data>
                <el-button
                  v-hasPermi="['tool:gen:code']"
                  type="primary"
                  plain
                  :disabled="multiple"
                  @click="handleGenTable"
                >
                    <i class="iconfont-mini icon-daoru mr5"></i>
                    生成</el-button>
                <el-button
                  v-hasRole="['admin']"
                  type="primary"
                  plain
                  @click="openCreateTable"
                >
                    <i class="iconfont-mini icon-xinzeng mr5"></i>
                    创建</el-button>
                <el-button
                  v-hasPermi="['tool:gen:import']"
                  type="info"
                  plain
                  @click="openImportTable"
                >
                    <i class="iconfont-mini icon-daoru mr5"></i>
                    导入</el-button>
                <el-button
                  v-hasPermi="['tool:gen:edit']"
                  type="primary"
                  plain
                  :disabled="single"
                  @click="handleEditTable"
                >
                    <i class="iconfont-mini icon-a-xiugaixianxing mr5"></i>
                    修改</el-button>
                <el-button
                  v-hasPermi="['tool:gen:remove']"
                  type="danger"
                  plain
                  :disabled="multiple"
                  @click="handleDelete"
                >
                    <i class="iconfont-mini icon-a-shanchuxianxing mr5"></i>
                    删除</el-button>
            </template>
            <qt-table
              ref="tableRef"
              v-bind="tableStore"
            >
                <template #columns="{ isColumnVisible }">
                <el-table-column type="selection" align="center" width="55"></el-table-column>
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'index')"
                  label="序号"
                  type="index"
                  width="55"
                  align="center"
                >
                    <template #default="scope">
                        <span>{{
                            (queryParams.pageNum - 1) * queryParams.pageSize + scope.$index + 1
                        }}</span>
                    </template>
                </el-table-column>
                <el-table-column
                  width="300"
                  v-if="isColumnVisible(tableStore.columns, 'tableName')"
                  label="表名称"
                  align="left"
                  prop="tableName"
                  :show-overflow-tooltip="true"
                />
                <el-table-column
                  min-width="300"
                  v-if="isColumnVisible(tableStore.columns, 'tableComment')"
                  label="表描述"
                  align="left"
                  prop="tableComment"
                  :show-overflow-tooltip="{ effect: 'light' }"
                />
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'className')"
                  label="实体"
                  align="center"
                  prop="className"
                  :show-overflow-tooltip="true"
                />
                <el-table-column
                  sortable="custom"
                  v-if="isColumnVisible(tableStore.columns, 'createTime')"
                  label="创建时间"
                  align="center"
                  prop="createTime"
                  :formatter="row => parseTime(row.createTime, '{y}-{m}-{d} {h}:{i}') || '-'"
                  min-width="150"
                />
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'updateTime')"
                  label="更新时间"
                  align="center"
                  prop="updateTime"
                  width="160"
                />
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'actions')"
                  label="操作"
                  align="center"
                  class-name="small-padding fixed-width"
                  fixed="right"
                  width="240"
                >
                    <template #default="scope">
                        <el-tooltip content="预览" placement="top">
                            <el-button
                              v-hasPermi="['tool:gen:preview']"
                              link
                              type="primary"
                              @click="handlePreview(scope.row)"
                            >
                                <i class="iconfont-mini icon-a-yincangxianxing mr5"></i>
                            </el-button>
                        </el-tooltip>
                        <el-tooltip content="编辑" placement="top">
                            <el-button
                              v-hasPermi="['tool:gen:edit']"
                              link
                              type="primary"
                              @click="handleEditTable(scope.row)"
                            >
                                <i class="iconfont-mini icon-a-xiugaixianxing mr5"></i>
                            </el-button>
                        </el-tooltip>
                        <el-tooltip content="删除" placement="top">
                            <el-button
                              v-hasPermi="['tool:gen:remove']"
                              link
                              type="danger"
                              @click="handleDelete(scope.row)"
                            >
                                <i class="iconfont-mini icon-a-shanchuxianxing mr5"></i>
                            </el-button>
                        </el-tooltip>
                        <!--          <el-tooltip content="同步" placement="top">-->
                        <!--            <el-button link type="primary" icon="Refresh" @click="handleSynchDb(scope.row)" v-hasPermi="['tool:gen:edit']"></el-button>-->
                        <!--          </el-tooltip>-->
                        <el-tooltip content="生成代码" placement="top">
                            <el-button
                              v-hasPermi="['tool:gen:code']"
                              link
                              type="primary"
                              @click="handleGenTable(scope.row)"
                            >
                                <i class="iconfont-mini icon-daoru mr5"></i>
                            </el-button>
                        </el-tooltip>
                    </template>
                </el-table-column>
                </template>
            </qt-table>
        </qt-wrap>
        <!-- 预览界面 -->
        <el-dialog
          :title="preview.title"
          v-model="preview.open"
          width="80%"
          top="5vh"
          :append-to="$refs['app-container']"
          draggable
          destroy-on-close
          class="scrollbar"
        >
            <el-tabs v-model="preview.activeName">
                <el-tab-pane
                  v-for="(value, key) in preview.data"
                  :key="value"
                  :label="key.substring(key.lastIndexOf('/') + 1, key.indexOf('.vm'))"
                  :name="key.substring(key.lastIndexOf('/') + 1, key.indexOf('.vm'))"
                >
                    <!-- <div class="justify-between mb15">
              <div class="justify-end top-right-btn">
                  <el-link :underline="false" icon="DocumentCopy" v-copyText="value" v-copyText:callback="copyTextSuccess" style="float:right">&nbsp;复制</el-link>
              </div>
          </div> -->
                    <div class="precont">
                        <el-link
                          :underline="false"
                          icon="DocumentCopy"
                          v-copyText="value"
                          v-copyText:callback="copyTextSuccess"
                          class="link-appearance"
                        >&nbsp;复制</el-link>
                        <pre>{{ value }}</pre>
                    </div>
                </el-tab-pane>
            </el-tabs>
        </el-dialog>
        <import-table ref="importRef" @ok="handleQuery" />
        <create-table ref="createRef" @ok="handleQuery" />
    </div>
</template>

<script setup name="Gen">
import { useQtTableParams } from '@/composables/useQtTableParams';

import { listTable, previewTable, delTable, genCode } from '@/api/system/tool/gen.js';
import router from '@/router/index.js';
import importTable from './importTable.vue';
import createTable from './createTable.vue';

    const route = useRoute();
    const { proxy } = getCurrentInstance();

    const ids = ref([]);
    const single = ref(true);
    const multiple = ref(true);
    const tableNames = ref([]);
    const dateRange = ref([]);
    const uniqueId = ref('');
    const tableRef = ref(null);
    const searchRef = ref(null);

    const data = reactive({
        queryParams: {
            pageNum: 1,
            pageSize: 10,
            tableName: undefined,
            tableComment: undefined
        },
        preview: {
            open: false,
            title: '代码预览',
            data: {},
            activeName: 'do.java'
        }
    });

    const { queryParams, preview } = toRefs(data);

    const tableStore = reactive({
        config: {
            sort: true,
            table: {
                stripe: true,
                onSelectionChange: handleSelectionChange
            }
        },
        columns: [
            { type: 'selection', width: 55, minWidth: 55 },
            { prop: 'index', label: '序号', width: 55, minWidth: 55 },
            { prop: 'tableName', align: 'left', width: 300, minWidth: 300, label: '表名称', showOverflowTooltip: { effect: 'light' } },
            { prop: 'tableComment', align: 'left', minWidth: 300, label: '表描述', showOverflowTooltip: { effect: 'light' } },
            { prop: 'className', label: '实体', showOverflowTooltip: { effect: 'light' } },
            { prop: 'createTime', sortable: 'custom', label: '创建时间', minWidth: 150 },
            { prop: 'updateTime', label: '更新时间', width: 160, minWidth: 160 },
            { prop: 'actions', label: '操作', width: 240, minWidth: 240, fixed: 'right' }
        ],
        func: (params) => {
            const requestParams = proxy.addDateRange({ ...params }, dateRange.value);
            return listTable(requestParams).then((response) => ({
                data: { rows: response.rows || [], total: response.total || 0 }
            }));
        },
        params: useQtTableParams(() => queryParams),
        events: {
            onPageCurrentChange: syncPaginationParams,
            onPageSizeChange: syncPaginationParams
        }
    });

    function syncPaginationParams(params) {
        queryParams.value.pageNum = params.pageNum;
        queryParams.value.pageSize = params.pageSize;
    }

    onActivated(() => {
        const time = route.query.t;
        if (time != null && time != uniqueId.value) {
            uniqueId.value = time;
            queryParams.value.pageNum = Number(route.query.pageNum);
            dateRange.value = [];
            searchRef.value?.resetFields();
            tableRef.value?.getList();
        }
    });

    /** 搜索按钮操作 */
    function handleQuery() {
        queryParams.value.pageNum = 1;
        tableRef.value?.resetQuery();
    }

    /** 生成代码操作 */
    function handleGenTable(row) {
        const tbNames = row.tableName || tableNames.value;
        if (tbNames == '') {
            proxy.$modal.msgError('请选择要生成的数据');
            return;
        }
        if (row.genType === '1') {
            genCode(row.tableName).then(() => {
                proxy.$modal.msgSuccess('成功生成到自定义路径：' + row.genPath);
            });
        } else {
            proxy.$download.zip('/tool/gen/batchGenCode?tables=' + tbNames, 'anivia.zip');
        }
    }

    /** 打开导入表弹窗 */
    function openImportTable() {
        proxy.$refs['importRef'].show();
    }

    /** 打开创建表弹窗 */
    function openCreateTable() {
        proxy.$refs['createRef'].show();
    }

    /** 重置按钮操作 */
    function resetQuery() {
        dateRange.value = [];
        searchRef.value?.resetFields();
        handleQuery();
    }

    /** 预览按钮 */
    function handlePreview(row) {
        previewTable(row.tableId).then((response) => {
            preview.value.data = response.data;
            preview.value.open = true;
            preview.value.activeName = 'do.java';
        });
    }

    /** 复制代码成功 */
    function copyTextSuccess() {
        proxy.$modal.msgSuccess('复制成功');
    }

    // 多选框选中数据
    function handleSelectionChange(selection) {
        ids.value = selection.map((item) => item.tableId);
        tableNames.value = selection.map((item) => item.tableName);
        single.value = selection.length != 1;
        multiple.value = !selection.length;
    }

    /** 修改按钮操作 */
    function handleEditTable(row) {
        const tableId = row.tableId || ids.value[0];
        router.push({
            path: '/tool/gen-edit/index/' + tableId,
            query: { pageNum: queryParams.value.pageNum }
        });
    }

    /** 删除按钮操作 */
    function handleDelete(row) {
        const tableIds = row.tableId || ids.value;
        proxy.$modal
            .confirm('是否确认删除表编号为"' + tableIds + '"的数据项？')
            .then(function () {
                return delTable(tableIds);
            })
            .then(() => {
                tableRef.value?.getList();
                proxy.$modal.msgSuccess('删除成功');
            })
            .catch(() => {});
    }

</script>

<style scoped>
    .precont {
        padding: 0px 15px;
        height: 444px;
        overflow-y: auto;
    }
</style>

<style scoped>
.link-appearance {
  float: right;
}
</style>
