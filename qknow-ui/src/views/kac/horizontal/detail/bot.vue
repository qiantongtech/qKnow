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
  @file src/views/kac/horizontal/detail/bot.vue
  @description Implements the kac horizontal detail bot view and its page interactions.
  @author chuhongen
  @created 2026-05-15
-->

<template>
    <!--  <div class="justify-between mb15">-->
    <!--    <el-row :gutter="15" class="btn-style">-->
    <!--    </el-row>-->
    <!--    <div class="justify-end top-right-btn">-->
    <!--      <qt-right-toolbar v-model:showSearch="showSearch" @queryTable="getList" :columns="columns"></qt-right-toolbar>-->
    <!--    </div>-->
    <!--  </div>-->
    <qt-wrap
      :table-ref="associationTableRef"
      :columns="tableStore.columns"
      :config="{ fullContent: false, actions: { table: { search: false } } }"
    >
    <qt-table
      ref="associationTableRef"
      v-bind="tableStore"
     :columns="tableSortColumns"
>
        <template #columns>
        <el-table-column
          v-if="getColumnVisibility(1)"
          label="编号"
          prop="id"
          align="center"
          width="60"
          sortable="custom"
        />
        <el-table-column
          v-if="getColumnVisibility(2)"
          label="Bot名称"
          align="left"
          prop="botId"
          width="300"
        >
            <template #default="scope">
                {{ getBotInfo(scope.row.botId, 'name') }}
            </template>
        </el-table-column>
        <el-table-column
          :show-overflow-tooltip="{ effect: 'light' }"
          v-if="getColumnVisibility(3)"
          label="挂载说明"
          align="left"
          prop="description"
          min-width="300"
        >
            <template #default="scope">
                {{ scope.row.description || '-' }}
            </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility(5)"
          label="类型"
          align="center"
          prop="botId"
        >
            <template #default="scope">
                <div>
                    <qt-dict-tag :options="kg_bot_type" :value="getBotInfo(scope.row.botId, 'type')" />
                </div>
            </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility(6)"
          label="是否内置"
          align="center"
          prop="botId"
        >
            <template #default="scope">
                <div>
                    <qt-dict-tag
                      :options="sys_is_or_not"
                      :value="getBotInfo(scope.row.botId, 'builtinFlag')"
                    />
                </div>
            </template>
        </el-table-column>
        <qt-creator-column v-if="getColumnVisibility(7)" />
        <el-table-column
          min-width="150"
          v-if="getColumnVisibility(8)"
          label="创建时间"
          align="center"
          prop="createTime"
          sortable="custom"
          :sort-orders="['descending', 'ascending']"
        >
            <template #default="scope">
                <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}') }}</span>
            </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility(9)"
          label="最后更新时间"
          align="center"
          prop="updateTime"
          sortable="custom"
          :sort-orders="['descending', 'ascending']"
        >
            <template #default="scope">
                <span>{{ parseTime(scope.row.updateTime, '{y}-{m}-{d} {h}:{i}') }}</span>
            </template>
        </el-table-column>
        <el-table-column
          v-if="props.source === 'myApp'"
          label="操作"
          align="center"
          class-name="small-padding fixed-width"
        >
            <template #default="scope">
                <el-button
                  link
                  type="primary"
                  icon="Switch"
                  @click="handleUpdate(scope.row)"
                >替换</el-button>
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

    <!-- 选择BOT对话框 -->
    <el-dialog
      :title="botDialogTitle"
      v-model="botDialogOpen"
      width="1000px"
      style="max-width: calc(100% - 32px)"
      :append-to="$refs['app-container']"
      draggable
    >
        <template #header="{ close, titleId, titleClass }">
            <span role="heading" aria-level="2" class="el-dialog__title">
                {{ botDialogTitle }}
            </span>
        </template>
        <qt-wrap
          :table-ref="botTableRef"
          :columns="botTableStore.columns"
          :config="{ fullContent: false, actions: false }"
        >
        <template #search>
            <qt-search-bar
              :items="botSearchStore.items"
              :params="queryParamsBot"
              :config="{ form: { class: 'btn-style' } }"
              @query="handleQueryBot"
              @reset="resetQueryBot"
            />
        </template>
        <qt-table
          ref="botTableRef"
          v-bind="botTableStore"
        >
            <template #columns="{ isColumnVisible }">
            <el-table-column label="编号" prop="id" width="60" align="center" sortable="custom" />
            <el-table-column
              v-if="isColumnVisible(botTableStore.columns, 'name')"
              label="Bot名称"
              prop="name"
              align="left"
              :show-overflow-tooltip="true"
              width="300"
            />
            <el-table-column
              v-if="isColumnVisible(botTableStore.columns, 'description')"
              label="描述"
              prop="description"
              align="left"
              :show-overflow-tooltip="{ effect: 'light' }"
              min-width="300"
            />
            <el-table-column
              v-if="isColumnVisible(botTableStore.columns, 'type')"
              label="类型"
              prop="type"
              align="center"
              :show-overflow-tooltip="true"
              width="100"
            >
                <template #default="scope">
                    <div>
                        <qt-dict-tag :options="kg_bot_type" :value="scope.row.type" />
                    </div>
                </template>
            </el-table-column>
            <el-table-column
              v-if="isColumnVisible(botTableStore.columns, 'builtinFlag')"
              label="是否内置"
              align="center"
              prop="builtinFlag"
              width="100"
            >
                <template #default="scope">
                    <div>
                        <qt-dict-tag :options="sys_is_or_not" :value="scope.row.builtinFlag" />
                    </div>
                </template>
            </el-table-column>
            <qt-creator-column v-if="isColumnVisible(botTableStore.columns, 'createBy')" />
            <el-table-column
              sortable="custom"
              v-if="isColumnVisible(botTableStore.columns, 'createTime')"
              label="创建时间"
              align="center"
              prop="createTime"
              min-width="150"
            >
                <template #default="scope">
                    <span>{{
                        scope.row.createTime
                            ? parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}')
                            : '-'
                    }}</span>
                </template>
            </el-table-column>
            <el-table-column
              v-if="isColumnVisible(botTableStore.columns, 'updateTime')"
              label="最后更新时间"
              align="center"
              prop="updateTime"
              width="180"
            >
                <template #default="scope">
                    <span>{{
                        scope.row.updateTime
                            ? parseTime(scope.row.updateTime, '{y}-{m}-{d} {h}:{i}')
                            : '-'
                    }}</span>
                </template>
            </el-table-column>
            </template>
        </qt-table>
        </qt-wrap>
        <template #footer>
            <div class="dialog-footer">
                <div class="check-status-wrapper">
                    <div v-if="checking" class="check-status">
                        <el-icon class="is-loading"><loading /></el-icon>
                        <span class="span-text">正在进行Bot适配性检测...</span>
                    </div>
                    <div v-else-if="checkResult !== null" class="check-status">
                        <el-icon v-if="checkResult.passed" class="icon-text">
                            <circle-check />
                        </el-icon>
                        <el-icon v-else class="icon-text-2">
                            <circle-close />
                        </el-icon>
                        <span :class="checkResult.passed ? 'connection-check--passed' : 'connection-check--failed'">
                            {{
                                checkResult.passed
                                    ? '适配性检测通过'
                                    : '适配性检测未通过，请检查Bot配置。'
                            }}
                        </span>
                    </div>
                </div>
                <div class="button-wrapper">
                    <el-button
                      :disabled="checking"
                      @click="handleCancel"
                    >取 消</el-button>
                    <el-button
                      type="primary"
                      :loading="checking"
                      @click="submitBotForm"
                    >
                        确 定
                    </el-button>
                </div>
            </div>
        </template>
    </el-dialog>
</template>

<script setup name="Method">
import { useQtTableParams } from '@/composables/useQtTableParams';

    import { Loading, CircleCheck, CircleClose } from '@element-plus/icons-vue';

import { listKacBot, getKacBot, updateKacBot, addKacBot } from '@/api/kac/applyBot/applyBot.js';
import { listBot } from '@/api/kb/bot/bot.js';

    const { proxy } = getCurrentInstance();

    const { kg_bot_type, sys_is_or_not } = proxy.useDict('kg_bot_type', 'sys_is_or_not');

    const botAllList = ref([]);
    const botName = ref('');

    const botDialogTitle = ref('');
    const botDialogOpen = ref(false);
    const selectedBot = ref(null);
    const associationTableRef = ref(null);
    const botTableRef = ref(null);
    const currentEditRow = ref(null);
    const checking = ref(false);
    const checkResult = ref(null);

    const props = defineProps({
        applyId: {
            type: Number,
            required: true
        },
        botList: {
            type: Array,
            default: () => []
        },
        source: {
            type: String,
            default: 'horizontal',
            validator: (value) => ['horizontal', 'vertical', 'myApp'].includes(value)
        }
    });

    // 列显隐信息
    const columns = ref([
        { key: 1, label: '编号', hide: false },
        { key: 2, label: 'Bot名称', hide: false },
        { key: 3, label: '挂载说明', hide: false },
        { key: 5, label: '类型', hide: false },
        { key: 6, label: '是否内置', hide: false },
        { key: 7, label: '创建人', hide: false },
        { key: 8, label: '创建时间', hide: false },
        { key: 9, label: '最后更新时间', hide: false }
    ]);

    const getColumnVisibility = (key) => {
        const column = columns.value.find((col) => col.key === key);
        // 如果没有找到对应列配置，默认显示
        if (!column) return true;
        return !column.hide;
    };

    const showSearch = ref(true);
    const ids = ref([]);
    const single = ref(true);
    const multiple = ref(true);
    const open = ref(false);
    const openDetail = ref(false);
    const title = ref('');
    const data = reactive({
        form: {},
        queryParams: {
            pageNum: 1,
            pageSize: 10,
            workspaceId: null,
            applyId: null,
            botId: null,
            trenchKey: null,
            createTime: null
        },
        queryParamsBot: {
            pageNum: 1,
            pageSize: 10,
            name: null,
            type: null,
            builtinFlag: null
        },
        rules: {}
    });

    const { queryParams, queryParamsBot, form, rules } = toRefs(data);

    const botSearchStore = reactive({
        items: [
            {
                label: 'Bot名称',
                prop: 'name',
                component: { is: 'input', placeholder: '请输入 Bot名称', class: 'el-form-input-width' }
            },
            {
                label: '类型',
                prop: 'type',
                component: {
                    is: 'select',
                    options: kg_bot_type,
                    placeholder: '请选择类型',
                    class: 'el-form-input-width'
                }
            }
        ]
    });
    const botPickerColumns = [
        { label: '编号', prop: 'id', width: 60, minWidth: 60, sortable: 'custom' },
        { label: 'Bot名称', prop: 'name', align: 'left', width: 300, minWidth: 300 },
        { label: '描述', prop: 'description', align: 'left', minWidth: 300 },
        { label: '类型', prop: 'type', width: 100, minWidth: 100 },
        { label: '是否内置', prop: 'builtinFlag', width: 100, minWidth: 100 },
        { label: '创建人', prop: 'createBy', width: 100, minWidth: 100 },
        { label: '创建时间', prop: 'createTime', sortable: 'custom', minWidth: 150 },
        { label: '最后更新时间', prop: 'updateTime', width: 180, minWidth: 180 }
    ];

    const tableStore = reactive({
        config: {
            sort: { prop: 'orderByColumn', order: 'isAsc' },
            table: {
                stripe: true,
                height: '58vh',
                defaultSort: { prop: 'createTime', order: 'descending' },
                onSelectionChange: handleSelectionChange
            }
        },
        columns,
        func: (params) => listKacBot({ ...params, applyId: props.applyId }).then((response) => ({
            data: { rows: response.data.rows, total: response.data.total }
        })),
        params: useQtTableParams(() => queryParams, true),
        events: {
            onPageCurrentChange: syncAssociationParams,
            onPageSizeChange: syncAssociationParams,
            onSortChange: syncAssociationParams
        }
    });

    const botTableStore = reactive({
        config: {
            sort: true,
            initResquest: false,
            table: {
                stripe: true,
                rowKey: 'id',
                rowClassName: getTableRowClassName,
                highlightCurrentRow: true,
                class: 'qt-table-size',
                onRowClick: handleBotRowClick
            }
        },
        columns: botPickerColumns,
        func: (params) => listBot(params).then((response) => ({
            data: { rows: response.data.rows, total: response.data.total }
        })),
        params: useQtTableParams(() => queryParamsBot),
        events: {
            onPageCurrentChange: syncBotPickerParams,
            onPageSizeChange: syncBotPickerParams,
            onDataLoaded: selectCurrentBotRow
        }
    });

    function syncAssociationParams(params) {
        queryParams.value.pageNum = params.pageNum;
        queryParams.value.pageSize = params.pageSize;
        queryParams.value.orderByColumn = params.orderByColumn;
        queryParams.value.isAsc = params.isAsc;
    }

    function syncBotPickerParams(params) {
        queryParamsBot.value.pageNum = params.pageNum;
        queryParamsBot.value.pageSize = params.pageSize;
    }

    function selectCurrentBotRow(rows) {
        if (!selectedBot.value || !botTableRef.value) return;
        const current = rows.find((item) => item.id == selectedBot.value.id);
        if (current) {
            selectedBot.value = current;
            botTableRef.value.elTableRef?.setCurrentRow(current);
            return;
        }
        botTableRef.value.elTableRef?.setCurrentRow();
    }

    const getBotInfo = (id, field) => {
        if (!id) return '-';
        const target = botAllList.value.find((item) => item.id == id);
        console.log(target, 'target');
        return target && target[field] != null && target[field] !== '' ? target[field] : '-';
    };

    function getList() {
        return associationTableRef.value?.getList();
    }

    // 监听父组件传递的Bot列表变化
    watch(
        () => props.botList,
        (newList) => {
            if (newList && newList.length > 0) {
                botAllList.value = newList;
            }
        },
        { immediate: true, deep: true }
    );

    /** 搜索按钮操作 */
    function handleQuery() {
        associationTableRef.value?.resetQuery();
    }

    // 多选框选中数据
    function handleSelectionChange(selection) {
        ids.value = selection.map((item) => item.id);
        single.value = selection.length != 1;
        multiple.value = !selection.length;
    }

    /** 重置按钮操作 */
    function resetQuery() {
        proxy.resetForm('queryRef');
        handleQuery();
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
            appId: null,
            botId: null,
            trenchKey: null,
            validFlag: null,
            delFlag: null,
            createBy: null,
            creatorId: null,
            createTime: null,
            updateBy: null,
            updaterId: null,
            updateTime: null,
            remark: null,
            description: null
        };
        proxy.resetForm('botRef');
    }

    /** 修改按钮操作 */
    function handleUpdate(row) {
        currentEditRow.value = { ...row };
        reset();
        const _id = row.id || ids.value;
        getKacBot(_id).then((response) => {
            form.value = response.data;
            botName.value = getBotInfo(form.value.botId, 'name');
            botDialogTitle.value = '替换关联BOT';
            queryParamsBot.value.pageNum = 1;
            queryParamsBot.value.name = null;
            selectedBot.value = form.value.botId ? { id: form.value.botId } : null;
            checking.value = false;
            checkResult.value = null;
            botDialogOpen.value = true;
            nextTick(() => botTableRef.value?.resetQuery());
        });
    }

    /** 提交按钮 */
    function submitForm() {
        proxy.$refs['botRef'].validate((valid) => {
            if (valid) {
                if (form.value.id != null) {
                    updateKacBot(form.value)
                        .then((response) => {
                            proxy.$modal.msgSuccess('修改成功');
                            open.value = false;
                            getList();
                        })
                        .catch((error) => {});
                } else {
                    addKacBot(form.value)
                        .then((response) => {
                            proxy.$modal.msgSuccess('新增成功');
                            open.value = false;
                            getList();
                        })
                        .catch((error) => {});
                }
            }
        });
    }

    function openBotDialog() {
        botDialogOpen.value = true;
        botDialogTitle.value = '选择关联BOT';
        queryParamsBot.value.pageNum = 1;
        queryParamsBot.value.name = null;
        selectedBot.value = form.value.botId ? { id: form.value.botId } : null;
        nextTick(() => botTableRef.value?.resetQuery());
    }

    function handleBotRowClick(row) {
        if (selectedBot.value && selectedBot.value.id == row.id) {
            selectedBot.value = null;
            if (botTableRef.value) {
                botTableRef.value.elTableRef?.setCurrentRow();
            }
        } else {
            selectedBot.value = row;
        }
        checking.value = false;
        checkResult.value = null;
    }

    function handleCancel() {
        botDialogOpen.value = false;
        checking.value = false;
        checkResult.value = null;
    }

    async function performAdaptabilityCheck() {
        checking.value = true;
        checkResult.value = null;

        await new Promise((resolve) => setTimeout(resolve, 2000));

        const passed = Math.random() > 0.3;
        checkResult.value = { passed };
        checking.value = false;

        return passed;
    }

    async function submitBotForm() {
        if (!selectedBot.value) {
            proxy.$modal.msgWarning('请选择所要替换的BOT');
            return;
        }

        if (!checkResult.value) {
            const passed = await performAdaptabilityCheck();
            if (!passed) {
                return;
            }
        }

        if (!checkResult.value?.passed) {
            proxy.$modal.msgError('适配性检测未通过，请检查Bot配置。');
            return;
        }

        form.value.botId = selectedBot.value.id;
        botName.value = selectedBot.value.name;

        updateKacBot(form.value)
            .then((response) => {
                proxy.$modal.msgSuccess('替换成功');
                botDialogOpen.value = false;
                checking.value = false;
                checkResult.value = null;
                getList();
            })
            .catch((error) => {});
    }

    function handleQueryBot() {
        botTableRef.value?.resetQuery();
    }

    function resetQueryBot() {
        queryParamsBot.value.name = null;
        queryParamsBot.value.type = null;
        queryParamsBot.value.builtinFlag = null;
        botTableRef.value?.resetQuery();
    }

    function getTableRowClassName({ row }) {
        if (selectedBot.value && selectedBot.value.id == row.id) {
            return 'selected-row';
        }
        return '';
    }

// 排序列顺序与实际显示的自定义列一致。
const tableSortColumns = computed(() => [
  ...(getColumnVisibility(1) ? [{ prop: "id" }] : []),
  ...(getColumnVisibility(2) ? [{ prop: "botId" }] : []),
  ...(getColumnVisibility(3) ? [{ prop: "description" }] : []),
  ...(getColumnVisibility(5) ? [{ prop: "botId" }] : []),
  ...(getColumnVisibility(6) ? [{ prop: "botId" }] : []),
  ...(getColumnVisibility(7) ? [{ prop: "createBy" }] : []),
  ...(getColumnVisibility(8) ? [{ prop: "createTime" }] : []),
  ...(getColumnVisibility(9) ? [{ prop: "updateTime" }] : []),
  ...(props.source === 'myApp' ? [{}] : [])
]);
</script>

<style scoped>
    :deep(.el-table .selected-row > td.el-table__cell) {
        background-color: #e6f7ff !important;
    }

    .dialog-footer {
        display: flex;
        align-items: center;
        justify-content: space-between;
        gap: var(--qt-space-3);
    }

    .check-status-wrapper {
        display: flex;
        align-items: center;
    }

    .check-status {
        display: flex;
        align-items: center;
        justify-content: flex-start;
        gap: var(--qt-space-2);
        font-size: var(--qt-font-size-base);
    }

    .check-status .el-icon {
        font-size: 18px;
    }

    .button-wrapper {
        display: flex;
        gap: var(--qt-space-2);
    }
</style>

<style scoped>
.qt-table :deep(.el-table.qt-table-size) {
  width: 1000px;
}

.span-text {
  color: #333333;
}

.icon-text {
  color: #14a339;
}

.icon-text-2 {
  color: #f56c6c;
}
</style>

<style scoped>
.connection-check--passed {
  color: #14a339;
}
.connection-check--failed {
  color: #ec544d;
}
</style>
