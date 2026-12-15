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
  @file src/components/QtWrap/index.vue
  @description Provides the shared QtWrap component.
  @author gpz
  @created 2026-12-09
-->

<!--
  QtWrap shared component.
  @description Composes search, action, and table sections for a standard list page.
  @prop {Object} config Component behavior and presentation configuration.
  @prop {Array} columns Column definitions rendered by the table.
  @prop {Object} tableRef table ref component property.
  @emits update:showSearch The search visibility changes.
-->
<template>
  <div class="qt-wrap">
    <div
      v-if="$slots.search"
      v-show="showSearch"
      :class="searchClasses"
    >
      <slot name="search"></slot>
    </div>
    <div :class="contentClasses">
      <div v-if="$slots.tabs" class="qt-wrap--tabs">
        <slot name="tabs"></slot>
      </div>
      <div v-if="config.actions.show" :class="actionsClasses">
        <div class="data-actions qt-actions-sm">
          <slot name="actions-data"></slot>
        </div>
        <div v-if="config.actions.table.show" class="table-actions">
          <el-tooltip
            effect="dark"
            :content="showSearch ? '隐藏搜索' : '显示搜索'"
            placement="top"
          >
            <el-button
              v-show="config.actions.table.search"
              circle
              :aria-label="showSearch ? '隐藏搜索' : '显示搜索'"
              @click="showSearch = !showSearch"
            >
              <i class="iconfont icon-a-chaxunxianxing"></i>
            </el-button>
          </el-tooltip>

          <el-tooltip effect="dark" content="刷新" placement="top">
            <el-button
              v-show="config.actions.table.refresh"
              circle
              title="刷新"
              aria-label="刷新"
              @click="handleRefreshClick"
            >
              <i class="iconfont icon-a-shuaxinxianxing"></i>
            </el-button>
          </el-tooltip>

          <el-tooltip effect="dark" content="显隐列" placement="top">
            <el-dropdown
              v-show="config.actions.table.columns"
              trigger="click"
              :hide-on-click="false"
              popper-class="columns-popper"
            >
              <el-button circle icon="Menu" aria-label="显隐列" />
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item
                    v-for="item in props.columns"
                    :key="item.prop"
                  >
                    <el-checkbox
                      v-show="item?.type != 'selection'"
                      :checked="!item.hide"
                      :label="item.label"
                      @change="handleCheckboxChange($event, item)"
                    />
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </el-tooltip>
        </div>
      </div>
      <div v-if="$slots.default" class="qt-wrap--main">
        <slot name="default" />
      </div>
    </div>
  </div>
</template>

<script setup name="QtWrap">
import { computed } from "vue";

import { merge } from "lodash-es";

const DEFAULT_CONFIG = {
  fullContent: true, // 是否撑满全屏高度
  searchShadow: true, // 搜索区域是否有阴影及底部边距
  searchPadding: true, // 搜索区域是否有内边距，传false可去除padding
  actions: {
    show: true,
    table: {
      show: true,
      search: true,
      refresh: true,
      columns: true,
    },
  },
};

const props = defineProps({
  config: {
    type: Object,
    default: () => {
      return {};
    },
  },
  columns: {
    type: Array,
    default: () => {
      return [];
    },
  },
  tableRef: {
    type: Object,
    default: () => {
      return {};
    },
  },
});

const showSearch = defineModel("showSearch", { type: Boolean, default: true });

const config = computed(() => {
  return merge({}, DEFAULT_CONFIG, props.config);
});

const searchClasses = computed(() => [
  config.value.search ? '' : 'qt-wrap--search',
  config.value.searchClass,
  {
    'no-shadow': !config.value.searchShadow,
    'no-padding': !config.value.searchPadding,
  },
]);
const contentClasses = computed(() => [
  'qt-wrap--content',
  config.value.fullContent ? 'full' : '',
  config.value.contentClass,
]);
const actionsClasses = computed(() => ['qt-wrap--actions', config.value.actionsClass]);

// Refresh
function handleRefreshClick() {
  props.tableRef?.getList?.();
}

// 更新列显隐配置。
function handleCheckboxChange(checked, item) {
  item.hide = !checked;
}
</script>

<style lang="scss" scoped>
.qt-wrap {
  width: 100%;
  // height: 100%;
}
.qt-wrap--search {
  padding: 15px 15px 1px;
  background-color: var(--qt-surface-background);
  border-radius: var(--qt-radius-small);
  box-shadow: 0 5px 8px #8091a51a;
  margin-bottom: 15px;

  &.no-shadow {
    box-shadow: none;
    margin-bottom: 0px;
  }

  &.no-padding {
    padding: 0;
    height: 35px;
   }
}

.qt-wrap--content {
  background-color: var(--qt-surface-background);
  border-radius: var(--qt-radius-small);
}

.qt-wrap--tabs {
  padding-top: 0;
  margin-bottom: var(--qt-space-1);
}

// 内容区撑满时顶部有 13px 内边距, 抵消掉使页签与搜索卡片的间距保持 15px (搜索卡片自带 margin-bottom 15px)
.qt-wrap--content.full .qt-wrap--tabs {
  margin-top: -13px;
}

.qt-wrap--content.full {
  flex: 1;
  padding: 13px 15px;
  min-height: calc(100vh - 250px);
  box-shadow: 0 5px 8px rgba(128, 145, 165, 0.1);
}

.qt-wrap--actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

// 小按钮尺寸走全局公共类 qt-actions-sm, 这里只保留布局
.data-actions,
.table-actions {
  display: flex;
  align-items: center;
  gap: var(--qt-space-3);
  ::v-deep(.el-button + .el-button) {
    margin-left: 0;
  }
}

// 左侧操作区撑满工具栏行, 靠右的筛选/搜索控件才能贴到右侧图标组旁
.data-actions {
  flex: 1;
}
</style>

<style lang="scss">
.columns-popper {
  .el-dropdown-menu__item {
    line-height: 30px;
    padding: 0px 17px;
  }
}
</style>
