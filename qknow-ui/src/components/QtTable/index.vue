<!--
  This file is part of qData.

  Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.

  Use, reproduction, modification, and distribution of this file are
  subject to the terms of the LICENSE file in the project root directory.

  For both commercial and non-commercial use, you must comply with the
  requirements in LICENSE to retain the qData logo, copyright notices,
  license notices, and attribution information. Any removal, concealment,
  obscuring, replacement, or modification of such marks or notices requires
  a separate commercial license obtained in advance from
  Jiangsu Qiantong Technology Co., Ltd.

  When reproducing, modifying, or distributing this file or derivative
  source code, you must retain this file header notice in its entirety.

  This notice is a summary of the license terms. The LICENSE file governs
  the specific rights and obligations.

  Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html
-->

<!--
  @description 通用表格，支持接口加载及受控数据两种模式，统一分页、排序和列插槽。
  @prop config、columns、func、params、events 配置接口模式；data、loading、total、refresh、page、limit 配置受控模式。
  @emits update:page、update:limit、pagination；暴露 getList、resetQuery、reload、updateRow、updateRows、elTableRef。
-->

<template>
  <div v-loading="controlled ? loading : store.loading" class="qt-table">
    <div :class="['qt-table--main', config.table?.class, { 'is-empty': tableData?.length === 0 }]">
      <el-table
        v-if="store.showTable"
        ref="elTableRef"
        :data="tableData"
        v-bind="controlled ? $attrs : config.table"
        :default-sort="controlled ? $attrs['default-sort'] ?? $attrs.defaultSort : defaultTableSort"
        @sort-change="handleSortChange"
      >
        <slot name="columns" :is-column-visible="isColumnVisible">
          <template v-for="(column, index) in props.columns" :key="index">
            <qt-creator-column
              v-if="!column.hide && column.prop === 'createBy'"
              v-bind="getElColumnData(column)"
            />
            <el-table-column
              v-else-if="!column.hide"
              v-bind="getElColumnData(column)"
              :align="column.align || 'center'"
            >
              <template
                v-if="
                  column.tip ||
                    (column.headerTooltip && column.showHeaderTooltip) ||
                    column.required
                "
                #header
              >
                <div class="tip-wrap">
                  <div class="tip-label" :class="{ 'is-required': column.required }">
                    {{ column.label }}
                  </div>
                  <el-tooltip
                    v-if="column.tip"
                    v-bind="column.tip"
                    :effect="column.tip.effect || 'light'"
                    :placement="column.tip.placement || 'top'"
                  >
                    <template v-if="column.tip.custom" #content>
                      <div v-html="column.tip.content" class="tip-content"></div>
                    </template>
                    <slot :name="column.tip.slot || 'tip'">
                      <el-icon><InfoFilled /></el-icon>
                    </slot>
                  </el-tooltip>
                  <el-tooltip
                    v-else-if="column.headerTooltip && column.showHeaderTooltip"
                    effect="light"
                    placement="top"
                  >
                    <template #content>
                      <div v-html="column.headerTooltip"></div>
                    </template>
                    <el-icon><InfoFilled /></el-icon>
                  </el-tooltip>
                </div>
              </template>
              <template #default="scope">
                <!-- Empty data processing -->
                <template
                  v-if="
                    column.prop &&
                      !column.slot &&
                      !column.info &&
                      !column.list &&
                      [undefined, null, ''].includes(getPropValue(column.prop, scope.row))
                  "
                >
                  {{ getFormatValue(getPropValue(column.prop, scope.row)) }}
                </template>

                <!-- dictionary -->
                <qt-dict-tag
                  v-if="column.dict"
                  :options="getDictOptions(column.dict)"
                  :value="getPropValue(column.prop, scope.row)"
                />

                <!-- label -->
                <qt-dict-tag
                  v-if="column.tag && getPropValue(column.prop, scope.row)"
                  v-bind="typeof column.tag === 'object' ? column.tag : {}"
                  :type="
                    (typeof column.tag === 'object' ? column.tag.type : '') ||
                      'primary'
                  "
                  :title="getPropValue(column.prop, scope.row)"
                  :class="[
                    'qt-table-tag-ellipsis',
                    typeof column.tag === 'object' ? column.tag.class : '',
                  ]"
                >
                  {{ getPropValue(column.prop, scope.row) }}
                </qt-dict-tag>

                <!-- link -->
                <el-link
                  v-if="column.link"
                  v-bind="column.link"
                  :underline="column.link?.underline || 'never'"
                  :type="column.link?.type || 'primary'"
                  @click="handleLinkClick(column, scope.row)"
                  :class="{ 'qt-table-link-ellipsis': column.showOverflowTooltip }"
                >
                  {{ getPropValue(column.prop, scope.row) }}
                </el-link>

                <!-- icon -->
                <qt-svg-icon
                  v-if="column.svg"
                  v-bind="column.svg"
                  :icon-class="getPropValue(column.prop, scope.row)"
                />

                <!-- Uniform processing time -->
                <template v-if="column.date">
                  {{
                    parseTime(
                      getPropValue(column.prop, scope.row),
                      column.date === true ? "{y}-{m}-{d} {h}:{i}" : column.date
                    )
                  }}
                </template>

                <!-- Multi-field display -->
                <div
                  v-if="column.list"
                  :class="['flex-column', 'flex-column-gap', column.listClass || 'fz14']"
                  :style="{ alignItems: column.align || 'center' }"
                >
                  <template v-for="(item, i) in column.list" :key="i">
                    <div
                      :title="
                        item.title
                          ? getPropValue(item.title, scope.row)
                          : getPropValue(item.prop, scope.row)
                      "
                      :class="['flex-center', item.class]"
                    >
                      <span v-if="item.label" class="mr5">{{ item.label }}</span>
                      <qt-dict-tag
                        v-if="item.dict"
                        :options="getDictOptions(item.dict)"
                        :value="getPropValue(item.prop, scope.row)"
                      />
                      <span v-else class="text-ellipsis">
                        {{ getPropValue(item.prop, scope.row) || "-" }}
                      </span>
                    </div>
                  </template>
                </div>
                <!-- Information column (icon + title + label / description) -->
                <div v-if="column.info" class="qt-table-info">
                  <div class="qt-table-info__main">
                    <template v-if="column.info.iconSlot">
                      <slot :name="column.info.iconSlot" v-bind="scope" />
                    </template>
                    <img
                      v-else-if="column.info.icon"
                      v-show="getPropValue(column.info.icon, scope.row)"
                      :src="getPropValue(column.info.icon, scope.row)"
                      class="info-icon"
                    />
                    <template v-if="column.info.title">
                      <el-link
                        v-if="column.info.click"
                        type="primary"
                        :underline="false"
                        :title="getPropValue(column.info.title, scope.row)"
                        @click="
                          column.info.click &&
                            column.info.click(scope.row, scope.$index)
                        "
                        class="info-title text-ellipsis"
                      >
                        {{ getPropValue(column.info.title, scope.row) || "-" }}
                      </el-link>
                      <span
                        v-else
                        :title="getPropValue(column.info.title, scope.row)"
                        class="info-title text-ellipsis"
                      >
                        {{ getPropValue(column.info.title, scope.row) || "-" }}
                      </span>
                    </template>
                    <template v-if="column.info.tagGroup">
                      <qt-tag-group
                        v-bind="column.info.tagGroup"
                        :items="getPropValue(column.info.tagGroup.items, scope.row)"
                      />
                    </template>
                    <template v-if="column.info.custom">
                      <slot :name="column.info.custom" v-bind="scope" />
                    </template>
                    <template v-else-if="column.info.tags">
                      <qt-dict-tag
                        v-for="(tag, idx) in column.info.tags"
                        :key="idx"
                        :options="tag.options || getDictOptions(tag.dict)"
                        :value="getPropValue(tag.value, scope.row)"
                        :size="tag.size || 'small'"
                        :type="tag.type || 'primary'"
                        :class="[tag.class || '', idx > 0 ? 'ml4' : '']"
                      />
                    </template>
                    <qt-dict-tag
                      v-else-if="typeof column.info.tag === 'object'"
                      :options="column.info.tag.options || getDictOptions(column.info.tag.dict)"
                      :value="getPropValue(column.info.tag.value, scope.row)"
                      :size="column.info.tag.size || 'small'"
                      :type="column.info.tag.type || 'primary'"
                      :class="['info-tag', column.info.tag.class || '']"
                    />
                    <el-tag
                      v-else-if="
                        column.info.tag &&
                          (typeof column.info.tag === 'function'
                            ? column.info.tag(scope.row)
                            : scope.row[column.info.tag])
                      "
                      type="primary"
                      size="small"
                      class="info-tag"
                    >
                      {{
                        typeof column.info.tag === "function"
                          ? column.info.tag(scope.row)
                          : scope.row[column.info.tag]
                      }}
                    </el-tag>
                  </div>
                  <div
                    v-if="column.info.desc"
                    :title="getPropValue(column.info.desc, scope.row)"
                    class="info-desc text-ellipsis"
                  >
                    {{ getPropValue(column.info.desc, scope.row) || "-" }}
                  </div>
                </div>

                <!-- Custom slot -->
                <slot
                  v-if="scope.$index > -1 && column.slot"
                  :name="column.slot"
                  v-bind="scope"
                  :column_data="column"
                />
              </template>
            </el-table-column>
          </template>
        </slot>

        <template #empty>
          <slot name="empty">
            <div class="empty-bg">
              <span aria-hidden="true" class="empty-bg-image"></span>
              <p>{{ td("common.noData") }}</p>
            </div>
          </slot>
        </template>
      </el-table>
    </div>
    <qt-pagination
      v-if="controlled && total !== undefined"
      v-show="!hideEmptyPagination || total > 0"
      v-model:page="page"
      v-model:limit="limit"
      :total="total"
      v-bind="config.pagination"
      @pagination="emit('pagination', $event)"
    />
    <div
      v-if="!controlled && !config.notPagination"
      :class="['qt-table--pagination', config.pagination?.class]"
    >
      <!-- 分页区上方独立提示行: 悬浮定位, 不占分页布局空间 -->
      <div v-if="$slots['pagination-tip']" class="qt-table--tip">
        <slot name="pagination-tip" />
      </div>
      <el-pagination
        layout="total, sizes, prev, pager, next, jumper"
        :total="store.total"
        v-model:current-page="store.params.pageNum"
        v-model:page-size="store.params.pageSize"
        v-bind="config.pagination"
        :background="config.pagination?.background || true"
        :pager-count="config.pagination?.pagerCount || store.pagerCount"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      >
      </el-pagination>
    </div>
  </div>
</template>

<script setup name="QtTable">
import {
  reactive, computed, nextTick, toRaw, ref, getCurrentInstance, provide
} from 'vue';

import { useRouter } from 'vue-router';

import QtSvgIcon from '@/components/QtSvgIcon/index.vue';
import QtTagGroup from '@/components/QtTagGroup/index.vue';
import QtCreatorColumn from '@/components/QtCreatorColumn/index.vue';
import { creatorTableRowsKey } from '@/utils/useCreatorPhones';
import { scrollTo } from '@/utils/scroll-to';
import useDefaultLang from '@/composables/useDefaultLang';
import { isColumnVisible } from '@/utils/tableColumns';

defineOptions({
  inheritAttrs: false
});

/** 表格扩展字段通过 columns 和 events 配置；Element Plus 属性放在 config.table 中。 */
const props = defineProps({
  config: {
    type: Object,
    default: () => ({})
  },
  columns: {
    type: Array,
    default: () => []
  },
  func: {
    type: Function,
    default: undefined
  },
  // 受控列表继续由调用方管理请求和排序。
  data: {
    type: Array,
    default: undefined
  },
  loading: {
    type: Boolean,
    default: false
  },
  total: {
    type: Number,
    default: undefined
  },
  refresh: {
    type: Function,
    default: undefined
  },
  hideEmptyPagination: {
    type: Boolean,
    default: true
  },
  params: {
    type: Object,
    default: () => ({})
  },
  events: {
    type: Object,
    default: () => ({})
  }
});

const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();
const router = useRouter();

const page = defineModel('page', {
  type: Number,
  default: 1
});
const limit = defineModel('limit', {
  type: Number,
  default: 10
});
const emit = defineEmits(['pagination']);
const elTableRef = ref(null);
const controlled = computed(() => typeof props.refresh === 'function');

const DEFAULT_PAGE_PARAMS = {
  pageNum: 1,
  pageSize: 10
};

const store = reactive({
  loading: false,
  params: {},
  total: 0,
  data: [],
  rows: [],
  defaultSort: {},
  sort: {
    prop: 'orderByColumn',
    order: 'isAsc'
  },
  dict: {},
  showTable: true,
  pagerCount: document.body.clientWidth < 1300 ? 4 : 7
});

const config = computed(() => props.config || {});

const defaultTableSort = computed(() => {
  const { table } = config.value;
  return table?.defaultSort || store.defaultSort;
});

// 按分页模式生成当前显示的数据。
const tableData = computed(() => {
  if (controlled.value) return props.data ?? [];
  const { notPagination, autoPagination } = config.value;
  if (notPagination) return store.data;
  const { pageNum, pageSize } = store.params;
  if (autoPagination) {
    return store.data.slice((pageNum - 1) * pageSize, pageNum * pageSize);
  }
  return store.data;
});

provide(creatorTableRowsKey, tableData);

// 加载表格数据；受控模式交给调用方刷新。
function getList() {
  if (controlled.value) return props.refresh?.();
  if (!props.func) return;
  store.loading = true;
  const { formatParams, formatData } = props.events;
  const { notPagination, autoPagination } = config.value;
  let params = Object.assign({}, store.params, props.params);
  params = formatParams ? formatParams(params) : params;
  props
    .func(params)
    .then((res) => {
      let data = Array.isArray(res.data) ? res.data : res.data.rows;
      if (!notPagination) {
        store.total = res.data.total;
      }
      if (autoPagination) {
        store.total = data.length;
      }
      store.total = store.total || 0;
      data = formatData ? formatData(data, params) : data;
      store.data = data;
      store.loading = false;
      // 列表加载完成后通知业务页面，用于恢复依赖当前行数据的状态同步任务。
      props.events?.onDataLoaded?.(store.data);
    })
    .catch(() => {
      store.loading = false;
      store.data = [];
      store.total = 0;
    });
}

// 按表格 rowKey 更新当前数据行，避免列表刷新后轮询仍只修改旧行对象。
function updateRow(rowKey, patch) {
  const key = props.config?.table?.rowKey || 'id';
  const target = store.data.find((item) => String(item?.[key]) === String(rowKey));
  if (target) Object.assign(target, patch);
  return target;
}

// 对多行建立一次索引，避免整库同步批量更新时逐行扫描表格。
function updateRows(rows = []) {
  if (!rows.length) return;
  const key = props.config?.table?.rowKey || 'id';
  const index = new Map();
  for (const row of toRaw(store.data)) {
    if (!row) continue;
    const id = String(row[key]);
    if (!index.has(id)) index.set(id, row);
  }
  for (const patch of rows) {
    const row = index.get(String(patch[key]));
    if (row) Object.assign(reactive(row), patch);
  }
}

// 重置页码并刷新列表。
function resetQuery() {
  if (controlled.value) {
    page.value = 1;
    return getList();
  }
  setupDefaultPageParams();
  getList();
}

// 每页条数变化后刷新列表。
function handleSizeChange(pageSize) {
  const { onPageSizeChange } = props.events;
  const { pageNum } = store.params;
  if (pageNum * pageSize > store.total) {
    store.params.pageNum = 1;
  }
  const { pagination } = config.value;
  onPageSizeChange && onPageSizeChange({ ...store.params });
  getList();
  if (pagination?.notAutoScroll) return;
  scrollTo(0, 800);
}

// 当前页变化后刷新列表。
function handleCurrentChange() {
  const { onPageCurrentChange } = props.events;
  const { pagination } = config.value;
  onPageCurrentChange && onPageCurrentChange({ ...store.params });
  getList();
  if (pagination?.notAutoScroll) return;
  scrollTo(0, 800);
}

// 同步排序字段并刷新列表。
function handleSortChange({ column, order, prop }) {
  if (controlled.value) return;
  const { onSortChange } = props.events;
  const index = column?.getColumnIndex?.();
  const columns = props.columns.filter((item) => !item.hide);
  const data = columns[index]?.prop === prop
    ? columns[index]
    : columns.find((item) => item.prop === prop);
  const sort = store.sort;
  store.params[sort.prop] = data?.sortableKey || prop;
  store.params[sort.order] = order;
  onSortChange &&
  onSortChange({
    ...store.params,
    ...props.params
  }, { ...sort });
  getList();
}

// 剔除内部配置，生成 Element Plus 列属性。
function getElColumnData(column) {
  const otherData = { ...column };
  for (const key of ['hide', 'dict', 'link', 'headerTooltip', 'showHeaderTooltip']) {
    delete otherData[key];
  }
  // 必填标识仅用于表头渲染, 不透传给 el-table-column
  delete otherData.required;
  if (otherData.width && !otherData.minWidth) {
    otherData.minWidth = otherData.width;
    delete otherData.width;
  }
  // 标签列缩略悬浮提示由 dict-tag 原生 title 实现, 剔除 el-table 气泡避免双重提示
  if (otherData.tag) {
    delete otherData.showOverflowTooltip;
  } else if (
    otherData.prop &&
    otherData.showOverflowTooltip === undefined
  ) {
    // 数据列默认开启超出省略 + 悬浮展示全部, 页面显式配 false 可关闭
    otherData.showOverflowTooltip = { effect: 'light' };
  }
  return otherData;
}

// 处理链接回调及路由跳转。
function handleLinkClick(column, row) {
  const { onLinkClick } = props.events;
  const { path, name, external, params: getParams, query: getQuery } = column.link;
  onLinkClick && onLinkClick(column, row);
  if (external) return external(row);
  const params = getParams ? getParams(row) : undefined;
  const query = getQuery ? getQuery(row) : undefined;
  router.push({
    name,
    path,
    params,
    query
  });
}

// 缓存并读取列使用的字典数据。
function getDictOptions(key) {
  if (store.dict[key]) return store.dict[key];
  const value = proxy.useDict(key)[key];
  store.dict[key] = value;
  return value;
}

// 获取列字段值, 支持函数
function getPropValue(prop, row) {
  return typeof prop === 'function' ? prop(row) : row[prop];
}

// 重新挂载表格以应用新的列配置。
function reload() {
  store.showTable = false;
  nextTick(() => {
    store.showTable = true;
  });
}

// 根据配置初始化分页参数。
function setupDefaultPageParams() {
  const { notPagination, pagination } = config.value;
  if (pagination?.params) {
    const { notPaginationParams } = config.value;
    const defaultParams = notPaginationParams ? { ...DEFAULT_PAGE_PARAMS } : {};
    const params = Object.assign(
      {},
      defaultParams,
      config.value.pagination.params
    );
    for (let key in params) {
      store.params[key] = params[key];
    }
    return;
  }

  if (notPagination) return;

  for (let key in DEFAULT_PAGE_PARAMS) {
    store.params[key] = DEFAULT_PAGE_PARAMS[key];
  }
}

// 初始化分页或排序参数。
setupDefaultPageParams();

// Initialize sorting parameters
if (config.value.sort) {
  let sort = config.value.sort;
  if (typeof sort == 'boolean') {
    sort = { ...store.sort };
  }
  store.sort = { ...sort };
  let defaultSort = defaultTableSort.value;
  if (!Object.keys(defaultSort).length) {
    defaultSort = {
      prop: 'createTime',
      order: 'descending'
    };
    store.defaultSort = { ...defaultSort };
  }
  store.params[sort.prop] = defaultSort.prop;
  store.params[sort.order] = defaultSort.order;
}

if (!controlled.value && (config.value.initResquest || config.value.initResquest === undefined)) {
  getList();
}

defineExpose({
  getList,
  updateRow,
  updateRows,
  resetQuery,
  reload,
  elTableRef
});
</script>

