

<template>
  <el-dialog
    v-model="visible"
    title="知识文件"
    width="1200px"
    :append-to="appendTo"
    draggable
    destroy-on-close
    @close="cancel"
  >
    <qt-search-bar
      :items="searchItems"
      :params="queryParams"
      :table-ref="multipleTableRef"
    />

    <qt-table v-bind="tableStore" ref="multipleTableRef">
      <template #categoryName="{ row }">
        <qt-category-tag :name="row.categoryName" />
      </template>
      <template #fileType="{ row }">
        <qt-dict-tag :options="kmc_file_type" :value="row.fileType || 'text'" />
      </template>
      <template #fileSize="{ row }">{{ formatSize(row.fileSize) }}</template>
      <template #creator="{ row }">
        <div class="flex-column overflow-hidden">
          <span class="text-ellipsis" :title="row.createBy || ''">{{ row.createBy || '-' }}</span>
          <span v-if="creatorPhones[row.creatorId]" class="desc-text">{{ creatorPhones[row.creatorId] }}</span>
        </div>
      </template>
      <template #createTime="{ row }">{{
        parseTime(row.createTime, "{y}-{m}-{d} {h}:{i}") || "-"
      }}</template>
    </qt-table>
    <template #footer><div class="dialog-footer">
        <el-button @click="cancel">取 消</el-button><el-button type="primary" @click="confirm">确 定</el-button>
      </div></template>
  </el-dialog>
</template>

<script setup name="AppFileMultiple">
import { listDocument } from "@/api/kg/knowledge/document";
import { getFileIcon } from "@/utils/fileIcon";
import { formatSize } from "@/views/ext/components/taskFormat";
import { useSystemUsers } from "@/composables/useSystemUsers";

const { proxy } = getCurrentInstance();
const { kmc_file_type } = proxy.useDict("kmc_file_type");
const { creatorPhones } = useSystemUsers();
defineProps({
  appendTo: {
    type: [Object, String],
    default: undefined,
  },
});
const emit = defineEmits(["confirm", "cancel"]);
const visible = ref(false);
const dataList = ref([]);
const selectedRows = ref([]);
const automaticSelection = ref(false);
const multipleTableRef = ref();
const queryParams = reactive({
  fileName: undefined,
  syncStatus: 2,
});
const searchItems = [
  { label: "文件名称", prop: "fileName", component: { is: "input" } },
];
const tableStore = reactive({
  config: {
    sort: true,
    initResquest: false,
    table: {
      height: 420,
      stripe: true,
      rowKey: "id",
      onSelectionChange: handleSelectionChange,
      onRowClick: handleRowClick,
    },
    pagination: { notAutoScroll: true },
  },
  columns: [
    { type: "selection", width: 55, minWidth: 55 },
    { label: "编号", prop: "id", sortable: 'custom', width: 60, minWidth: 60 },
    {
      label: "文件名称",
      prop: "fileName",
      minWidth: 400,
      align: "left",
      showOverflowTooltip: false,
      info: {
        icon: (row) => getFileIcon(row.fileName),
        title: "fileName",
        desc: "description",
      },
    },
    {
      label: "文件分类",
      prop: "categoryName",
      slot: "categoryName",
      width: 120,
      align: "left",
      showOverflowTooltip: false,
    },
    {
      label: "文件类型",
      prop: "fileType",
      slot: "fileType",
      width: 140,
      align: "center",
    },
    {
      label: "文件大小",
      prop: "fileSize",
      slot: "fileSize",
      width: 100,
      align: "center",
    },
    {
      label: "备注",
      prop: "remark",
      minWidth: 250,
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },
    { label: "创建人", slot: "creator", minWidth: 100, align: "left" },
    {
      label: "创建时间",
      prop: "createTime",
      sortable: 'custom',
      slot: "createTime",
      minWidth: 150,
    },
  ],
  func: params => {
    const { fileName, ...query } = params;
    return listDocument({ ...query, name: fileName }).then(response => {
      const rows = response.data?.rows || response.data?.list || [];
      return { ...response, data: { rows: rows.map(row => ({ ...row, fileName: row.fileName || row.name, fileSize: row.fileSize ?? row.size })), total: response.data?.total ?? rows.length } };
    });
  },
  params: queryParams,
  events: {
    formatData: (rows) => {
      automaticSelection.value = true;
      return rows;
    },
    onDataLoaded: restoreSelection,
  },
});

/** 分页刷新后回显跨页勾选。 */
function restoreSelection(rows) {
  dataList.value = rows;
  nextTick(() => {
    selectedRows.value.forEach((row) => {
      const currentRow = rows.find((item) => String(item.id) === String(row.id));
      if (currentRow)
        multipleTableRef.value?.elTableRef?.toggleRowSelection(
          currentRow,
          true
        );
    });
    automaticSelection.value = false;
  });
}

/** 记录跨页选择结果。 */
function handleSelectionChange(selection) {
  if (automaticSelection.value) return;
  const currentIds = new Set(dataList.value.map((item) => String(item.id)));
  const selectedIds = new Set(selection.map((item) => String(item.id)));
  selectedRows.value = selectedRows.value.filter(
    (item) => !currentIds.has(String(item.id)) || selectedIds.has(String(item.id))
  );
  selection.forEach((item) => {
    if (!selectedRows.value.some((selected) => String(selected.id) === String(item.id)))
      selectedRows.value.push(item);
  });
}

/** 点击行时切换选中状态。 */
function handleRowClick(row) {
  multipleTableRef.value?.elTableRef?.toggleRowSelection(row);
}

/** 重置查询条件与选中状态。 */
function rest() {
  selectedRows.value = [];
  queryParams.fileName = undefined;
}

/** 打开文件选择弹框并回显已选文件。 */
function open(rows = []) {
  queryParams.fileName = undefined;
  selectedRows.value = Array.isArray(rows) ? [...rows] : [];
  visible.value = true;
  nextTick(() => multipleTableRef.value?.resetQuery());
}

/** 关闭文件选择弹框。 */
function cancel() {
  multipleTableRef.value?.elTableRef?.clearSelection();
  rest();
  visible.value = false;
  emit("cancel");
}

/** 确认选择文件。 */
function confirm() {
  if (!selectedRows.value.length) {
    proxy.$modal.msgWarning("未选择数据！");
    return;
  }
  emit("confirm", [...selectedRows.value]);
  rest();
  visible.value = false;
}

defineExpose({ open });
</script>
