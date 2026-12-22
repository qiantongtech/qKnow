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
  @file src/views/system/monitor/operlog/index.vue
  @description Implements the system monitor operlog index view and its page interactions.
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
                <el-form-item label="操作地址" prop="operIp">
                    <el-input
                      v-model="queryParams.operIp"
                      placeholder="请输入操作地址"
                      clearable
                      @keyup.enter="handleQuery"
                      class="el-form-input-width"
                    />
                </el-form-item>
                <el-form-item label="系统模块" prop="title">
                    <el-input
                      v-model="queryParams.title"
                      placeholder="请输入系统模块"
                      clearable
                      @keyup.enter="handleQuery"
                      class="el-form-input-width"
                    />
                </el-form-item>
                <el-form-item label="操作人员" prop="operName">
                    <el-input
                      v-model="queryParams.operName"
                      placeholder="请输入操作人员"
                      clearable
                      @keyup.enter="handleQuery"
                      class="el-form-input-width"
                    />
                </el-form-item>
                <el-form-item label="类型" prop="businessType">
                    <el-select
                      v-model="queryParams.businessType"
                      placeholder="操作类型"
                      clearable
                      class="el-form-input-width"
                    >
                        <el-option
                          v-for="dict in sys_oper_type"
                          :key="dict.value"
                          :label="dict.label"
                          :value="dict.value"
                        />
                    </el-select>
                </el-form-item>
                <el-form-item label="状态" prop="status">
                    <el-select
                      v-model="queryParams.status"
                      placeholder="操作状态"
                      clearable
                      class="el-form-input-width"
                    >
                        <el-option
                          v-for="dict in sys_common_status"
                          :key="dict.value"
                          :label="dict.label"
                          :value="dict.value"
                        />
                    </el-select>
                </el-form-item>
                <el-form-item label="操作时间">
                    <el-date-picker
                      v-model="dateRange"
                      value-format="YYYY-MM-DD HH:mm:ss"
                      type="daterange"
                      range-separator="-"
                      start-placeholder="开始日期"
                      end-placeholder="结束日期"
                      :default-time="[
                            new Date(2000, 1, 1, 0, 0, 0),
                            new Date(2000, 1, 1, 23, 59, 59)
                        ]"
                      class="el-form-input-width"
                    ></el-date-picker>
                </el-form-item>
                    </template>
                </qt-search-bar>
            </template>
            <template #actions-data>
                <el-button
                  v-hasPermi="['monitor:operlog:remove']"
                  type="danger"
                  plain
                  :disabled="multiple"
                  @click="handleDelete"
                >
                    <i class="iconfont-mini icon-a-shanchuxianxing"></i>
                    删除</el-button>
                <el-button
                  v-hasPermi="['monitor:operlog:remove']"
                  type="danger"
                  plain
                  @click="handleClean"
                >
                    <i class="iconfont-mini icon-a-shanchuxianxing"></i> 清空</el-button>
                <el-button
                  v-hasPermi="['monitor:operlog:export']"
                  type="warning"
                  plain
                  @click="handleExport"
                >
                    <i class="iconfont-mini icon-daochu"></i> 导出</el-button>
            </template>
            <qt-table v-bind="tableStore" ref="tableRef" :columns="tableSortColumns">
                <template #columns="{ isColumnVisible }">
                <el-table-column type="selection" width="50" align="center" />
                <el-table-column
                  label="日志编号"
                  align="center"
                  prop="operId"
                  v-if="isColumnVisible(tableStore.columns, 'operId')"
                />
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'title')"
                  label="系统模块"
                  align="center"
                  prop="title"
                  :show-overflow-tooltip="true"
                />
                <el-table-column
                  label="操作类型"
                  align="center"
                  prop="businessType"
                  v-if="isColumnVisible(tableStore.columns, 'businessType')"
                >
                    <template #default="scope">
                        <qt-dict-tag :options="sys_oper_type" :value="scope.row.businessType" />
                    </template>
                </el-table-column>
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'operName')"
                  label="操作人员"
                  align="center"
                  width="110"
                  prop="operName"
                  :show-overflow-tooltip="true"
                  sortable="custom"
                  :sort-orders="['descending', 'ascending']"
                />
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'operIp')"
                  label="操作地址"
                  align="center"
                  prop="operIp"
                  width="130"
                  :show-overflow-tooltip="true"
                />
                <el-table-column
                  label="操作状态"
                  align="center"
                  prop="status"
                  v-if="isColumnVisible(tableStore.columns, 'status')"
                >
                    <template #default="scope">
                        <qt-dict-tag :options="sys_common_status" :value="scope.row.status" />
                    </template>
                </el-table-column>
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'operTime')"
                  label="操作日期"
                  align="center"
                  prop="operTime"
                  width="180"
                  sortable="custom"
                  :sort-orders="['descending', 'ascending']"
                >
                    <template #default="scope">
                        <span>{{ parseTime(scope.row.operTime) }}</span>
                    </template>
                </el-table-column>
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'costTime')"
                  label="消耗时间"
                  align="center"
                  prop="costTime"
                  width="110"
                  :show-overflow-tooltip="true"
                  sortable="custom"
                  :sort-orders="['descending', 'ascending']"
                >
                    <template #default="scope">
                        <span>{{ scope.row.costTime }}毫秒</span>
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
                          v-hasPermi="['monitor:operlog:query']"
                          link
                          type="primary"
                          @click="handleView(scope.row, scope.index)"
                        >
                            <i class="iconfont-mini icon-a-yincangxianxing"></i>
                            详细</el-button>
                    </template>
                </el-table-column>
                </template>
            </qt-table>
        </qt-wrap>

        <!-- 操作日志详细 -->
        <el-dialog
          title="操作日志详情"
          v-model="open"
          width="1000px"
          :append-to="$refs['app-container']"
          draggable
          destroy-on-close
          class="qt-record-detail-dialog"
        >
            <el-form :model="form" label-width="80px">
                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item label="操作模块">
                            <span>{{ form.title || '-' }}</span>
                            <span class="ml5 mr5">/</span>
                            <qt-dict-tag :options="sys_oper_type" :value="form.businessType" />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="登录信息">
                            <div class="form-value-ifon">
                                {{ form.operName }} / {{ form.operIp }} / {{ form.operLocation }}
                            </div>
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="请求地址">
                            <div class="form-value-ifon">
                                {{ form.operUrl }}
                            </div>
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="请求方式">
                            <div class="form-value-ifon">
                                {{ form.requestMethod }}
                            </div>
                        </el-form-item>
                    </el-col>
                    <el-col :span="24">
                        <el-form-item label="操作方法">
                            <div class="form-value-ifon">
                                {{ form.method }}
                            </div>
                        </el-form-item>
                    </el-col>
                    <el-col :span="24">
                        <el-form-item label="请求参数">
                            <div class="form-value-ifon">
                                {{ form.operParam }}
                            </div>
                        </el-form-item>
                    </el-col>
                    <el-col :span="24">
                        <el-form-item label="返回参数">
                            <div class="form-value-ifon">
                                {{ form.jsonResult }}
                            </div>
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="操作状态">
                            <qt-dict-tag :options="sys_common_status" :value="form.status" />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="消耗时间">
                            <div class="form-value-ifon">{{ form.costTime }}毫秒</div>
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="操作时间">
                            <div class="form-value-ifon">{{ parseTime(form.operTime) }}</div>
                        </el-form-item>
                    </el-col>
                    <el-col :span="24">
                        <el-form-item v-if="form.status === 1" label="异常信息">
                            <div class="form-value-ifon">{{ form.errorMsg }}</div>
                        </el-form-item>
                    </el-col>
                </el-row>
            </el-form>
            <template #footer>
                <div class="dialog-footer">
                    <el-button auto-insert-space @click="open = false">关闭</el-button>
                </div>
            </template>
        </el-dialog>
    </div>
</template>

<script setup name="Operlog">
import { useQtTableParams } from '@/composables/useQtTableParams';

    import { list, delOperlog, cleanOperlog } from '@/api/system/monitor/operlog.js';

    const { proxy } = getCurrentInstance();
    const { sys_oper_type, sys_common_status } = proxy.useDict(
        'sys_oper_type',
        'sys_common_status'
    );

    const open = ref(false);
    const ids = ref([]);
    const multiple = ref(true);
    const dateRange = ref([]);
    const defaultSort = ref({ prop: 'operTime', order: 'descending' });
    const tableRef = ref(null);
    const searchRef = ref(null);

    const data = reactive({
        form: {},
        queryParams: {
            pageNum: 1,
            pageSize: 10,
            operIp: undefined,
            title: undefined,
            operName: undefined,
            businessType: undefined,
            status: undefined
        }
    });

    const { queryParams, form } = toRefs(data);

    const tableStore = reactive({
        config: {
            sort: {
                prop: 'orderByColumn',
                order: 'isAsc'
            },
            table: {
                stripe: true,
                defaultSort: defaultSort.value,
                onSelectionChange: handleSelectionChange
            }
        },
        columns: [
            { type: 'selection' },
            { label: '日志编号', prop: 'operId' },
            { label: '系统模块', prop: 'title' },
            { label: '操作类型', prop: 'businessType' },
            { label: '操作人员', prop: 'operName', sortable: 'custom', sortOrders: ['descending', 'ascending'] },
            { label: '操作地址', prop: 'operIp' },
            { label: '操作状态', prop: 'status' },
            { label: '操作日期', prop: 'operTime', sortable: 'custom', sortOrders: ['descending', 'ascending'] },
            { label: '消耗时间', prop: 'costTime', sortable: 'custom', sortOrders: ['descending', 'ascending'] },
            { label: '操作' }
        ],
        func: requestOperlogList,
        params: useQtTableParams(() => queryParams, true),
        events: {
            onPageCurrentChange: syncPaginationParams,
            onPageSizeChange: syncPaginationParams
        }
    });

    function requestOperlogList(params) {
        return list(proxy.addDateRange(params, dateRange.value)).then((response) => ({
            data: { rows: response.rows, total: response.total }
        }));
    }

    function getList() {
        tableRef.value?.getList();
    }

    function syncPaginationParams(params) {
        queryParams.value.pageNum = params.pageNum;
        queryParams.value.pageSize = params.pageSize;
    }

    /** 搜索按钮操作 */
    function handleQuery() {
        tableRef.value?.resetQuery();
    }

    /** 重置按钮操作 */
    function resetQuery() {
        dateRange.value = [];
        searchRef.value?.resetFields();
        tableRef.value?.resetQuery();
        tableRef.value?.elTableRef?.sort(defaultSort.value.prop, defaultSort.value.order);
    }

    /** 多选框选中数据 */
    function handleSelectionChange(selection) {
        ids.value = selection.map((item) => item.operId);
        multiple.value = !selection.length;
    }

    /** 详细按钮操作 */
    function handleView(row) {
        open.value = true;
        form.value = row;
    }

    /** 删除按钮操作 */
    function handleDelete(row) {
        const operIds = row.operId || ids.value;
        proxy.$modal
            .confirm('是否确认删除日志编号为"' + operIds + '"的数据项?')
            .then(function () {
                return delOperlog(operIds);
            })
            .then(() => {
                getList();
                proxy.$modal.msgSuccess('删除成功');
            })
            .catch(() => {});
    }

    /** 清空按钮操作 */
    function handleClean() {
        proxy.$modal
            .confirm('是否确认清空所有操作日志数据项?')
            .then(function () {
                return cleanOperlog();
            })
            .then(() => {
                getList();
                proxy.$modal.msgSuccess('清空成功');
            })
            .catch(() => {});
    }

    /** 导出按钮操作 */
    function handleExport() {
        proxy.download(
            'monitor/operlog/export',
            {
                ...queryParams.value
            },
            `config_${new Date().getTime()}.xlsx`
        );
    }

// 排序列顺序与实际显示的自定义列一致。
const tableSortColumns = computed(() => [
  {},
  { prop: "operId" },
  { prop: "title" },
  { prop: "businessType" },
  { prop: "operName" },
  { prop: "operIp" },
  { prop: "status" },
  { prop: "operTime" },
  { prop: "costTime" },
  {}
]);
</script>

<style scoped lang="scss">
    .form-value-ifon {
        width: 100%;
        border: 1px solid #c0c4cc;
        padding: 0px 10px;
        min-height: 34px;
    }
</style>
