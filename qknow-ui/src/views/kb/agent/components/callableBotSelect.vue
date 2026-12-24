<!--
  @file src/views/kb/agent/components/callableBotSelect.vue
  @description Implements the kb agent components callableBotSelect view and its page interactions.
  @author chuhongen
  @created 2026-11-03
-->

<template>
  <el-dialog
    v-model="visible"
    :title="single ? '选择 Agent / 工作流' : 'Agent / 工作流-多选'"
    width="1200px"
    style="max-width: calc(100% - 32px)"
    draggable
    destroy-on-close
    @close="cancel"
  >
    <qt-wrap
      :table-ref="tableRef"
      :columns="tableStore.columns"
      :config="{ actions: false, fullContent: false, searchShadow: false, search: true }"
    >
      <template #search>
        <qt-search-bar
          :visible-count="4"
          :items="searchItems"
          :params="queryParams"
          :config="{ form: { class: 'btn-style' } }"
          @query="handleQuery"
          @reset="resetQuery"
        >
          <template #name="{ params }">
            <el-input
              v-model="params.name"
              clearable
              placeholder="请输入Agent / 工作流名称"
              @keyup.enter="handleQuery"
              class="input-size"
            />
          </template>
        </qt-search-bar>
      </template>
      <template #default>
        <qt-table ref="tableRef" v-bind="tableStore" :columns="tableSortColumns">
          <template #columns="{ isColumnVisible }">
            <el-table-column type="selection" width="55" align="center" />
            <el-table-column
              v-if="isColumnVisible(tableStore.columns, 'id')"
              label="编号"
              prop="id"
              width="60"
              align="center"
              sortable="custom"
              :sort-orders="['descending', 'ascending']"
            />
            <el-table-column
              align="left"
              label="Agent / 工作流名称"
              prop="name"
              width="300"
              v-if="isColumnVisible(tableStore.columns, 'name')"
            >
              <template #default="{ row }">
                {{ row.name || "-" }}
              </template>
            </el-table-column>
            <el-table-column
              v-if="isColumnVisible(tableStore.columns, 'description')"
              align="left"
              label="描述"
              prop="description"
              width="300"
              :show-overflow-tooltip="{ effect: 'light' }"
            >
              <template #default="{ row }">
                {{ row.description || "-" }}
              </template>
            </el-table-column>
            <el-table-column
              label="类型"
              prop="type"
              width="100"
              align="center"
              v-if="isColumnVisible(tableStore.columns, 'type')"
            >
              <template #default="scope">
                <div>
                  <qt-dict-tag :options="kg_bot_type" :value="scope.row.type" />
                </div>
              </template>
            </el-table-column>
            <qt-creator-column v-if="isColumnVisible(tableStore.columns, 'createBy')" />
            <el-table-column
              v-if="isColumnVisible(tableStore.columns, 'createTime')"
              min-width="150"
              align="center"
              label="创建时间"
              prop="createTime"
              sortable="custom"
              :sort-orders="['descending', 'ascending']"
            >
              <template #default="{ row }">
                <span>{{ parseTime(row.createTime, "{y}-{m}-{d} {h}:{i}") }}</span>
              </template>
            </el-table-column>
          </template>
        </qt-table>
      </template>
    </qt-wrap>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="cancel">取 消</el-button>
        <el-button type="primary" @click="confirm">确 定</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup name="CallableBotMultipleSelection">
import { useQtTableParams } from "@/composables/useQtTableParams";
import { listBot } from "@/api/kb/bot/bot";

const props = defineProps({
  single: {
    type: Boolean,
    default: false,
  },
});

const { proxy } = getCurrentInstance();
const emit = defineEmits(["open", "confirm", "cancel"]);
const { kg_bot_type } = proxy.useDict("kg_bot_type");
const visible = ref(false);
const callableBotList = ref([]);
const selectedCallableBots = ref([]);
const tableRef = ref(null);
const searchItems = [
  { label: "Agent / 工作流名称", prop: "name", component: { is: "input" } },
  { label: "描述", prop: "description", component: { is: "input" } },
];
const syncingSelection = ref(false);
const ownerBotId = ref(null);
const defaultSort = { prop: "createTime", order: "descending" };
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  name: null,
  types: [0, 2],
  excludeId: null,
  validFlag: true,
  orderByColumn: "createTime",
  isAsc: "desc",
});

const tableStore = reactive({
  config: {
    initResquest: false,
    sort: { prop: "orderByColumn", order: "isAsc" },
    table: {
      stripe: true,
      rowKey: "id",
      defaultSort,
      onSelectionChange: handleSelectionChange,
      onRowClick: handleRowClick,
    },
  },
  columns: [
    { type: "selection", width: 55, minWidth: 55, reserveSelection: false },
    { label: "编号", prop: "id", width: 60, minWidth: 60, sortable: true },
    { label: "Agent / 工作流名称", prop: "name", align: 'left', width: 300, minWidth: 300 },
    { label: "描述", prop: "description", align: 'left', width: 300, minWidth: 300, showOverflowTooltip: { effect: "light" } },
    { label: "类型", prop: "type", width: 100, minWidth: 100, dict: "kg_bot_type" },
    { label: "创建人", prop: "createBy", width: 80, minWidth: 80, align: "center" },
    {
      label: "创建时间",
      prop: "createTime",
      date: "{y}-{m}-{d} {h}:{i}",
      sortable: true,
      minWidth: 150,
      align: "center",
    },
  ],
  func: (params) => listBot(params).then((response) => ({ data: response.data })),
  params: useQtTableParams(() => queryParams, true),
  events: {
    formatParams: (params) => {
      const isAsc = params.isAsc === "ascending" ? "asc" : "desc";
      queryParams.orderByColumn = params.orderByColumn;
      queryParams.isAsc = isAsc;
      return { ...params, isAsc };
    },
    onDataLoaded: (rows) => {
      callableBotList.value = rows;
      syncingSelection.value = true;
      syncTableSelection().finally(() => {
        syncingSelection.value = false;
      });
    },
  },
});

function open(current = [], currentOwnerBotId = null) {
  selectedCallableBots.value = Array.isArray(current) ? [...current] : current ? [current] : [];
  ownerBotId.value = currentOwnerBotId;
  queryParams.excludeId = currentOwnerBotId;
  queryParams.name = null;
  queryParams.description = null;
  visible.value = true;
  nextTick(handleQuery);
}

async function syncTableSelection() {
  await nextTick();
  tableRef.value?.elTableRef?.clearSelection();
  callableBotList.value.forEach((callableBot) => {
    if (selectedCallableBots.value.some((selected) => selected.id === callableBot.id)) {
      tableRef.value?.elTableRef?.toggleRowSelection(callableBot, true);
    }
  });
}

function handleSelectionChange(selection) {
  if (syncingSelection.value) return;

  if (props.single) {
    const selected = selection[selection.length - 1];
    selectedCallableBots.value = selected ? [selected] : [];

    // Element Plus uses a checkbox column for the shared selector. Keep its
    // visual state in sync with the node's single-target contract instead of
    // merely dropping extra values when the dialog is confirmed.
    if (selection.length > 1) {
      syncingSelection.value = true;
      nextTick(() => {
        tableRef.value?.elTableRef?.clearSelection();
        if (selected) {
          tableRef.value?.elTableRef?.toggleRowSelection(selected, true);
        }
        syncingSelection.value = false;
      });
    }
    return;
  }

  const currentPageIds = new Set(callableBotList.value.map((item) => String(item.id)));
  selectedCallableBots.value = [
    ...selectedCallableBots.value.filter((item) => !currentPageIds.has(String(item.id))),
    ...selection,
  ];
}

function handleRowClick(row, column) {
  if (column?.type === "selection") return;
  const selected = selectedCallableBots.value.some((item) => item.id === row.id);
  tableRef.value?.elTableRef?.toggleRowSelection(row, !selected);
}

function handleQuery() {
  queryParams.pageNum = 1;
  tableStore.config.pagination = { params: { pageNum: 1, pageSize: queryParams.pageSize || 10 } };
  tableRef.value?.resetQuery();
}

function resetQuery() {
  queryParams.name = null;
  queryParams.description = null;
  queryParams.types = [0, 2];
  queryParams.validFlag = true;
  queryParams.excludeId = ownerBotId.value;
  handleQuery();
}

function cancel() {
  visible.value = false;
  emit("cancel");
}

function confirm() {
  if (selectedCallableBots.value.length === 0) {
    proxy.$modal.msgWarning("未选择数据！");
    return;
  }
  const result = props.single
    ? [selectedCallableBots.value[selectedCallableBots.value.length - 1]]
    : [...selectedCallableBots.value];
  emit("confirm", result);
  visible.value = false;
}

defineExpose({ open });

// 排序列顺序与实际显示的自定义列一致。
const tableSortColumns = computed(() => [
  {},
  { prop: "id" },
  { prop: "name" },
  { prop: "description" },
  { prop: "type" },
  { prop: "createBy" },
  { prop: "createTime" },
]);
</script>

<style scoped>
.input-size {
  width: 240px;
}
</style>
