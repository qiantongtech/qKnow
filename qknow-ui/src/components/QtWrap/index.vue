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
  @description 列表页布局容器，组织搜索区、操作区、页签和表格内容。
  @prop config 布局及工具栏配置；columns 列显隐配置；tableRef 表格实例。
  @emits 无；插槽：search、tabs、actions-data、default。
-->

<template>
  <div class="qt-wrap">
    <div
      v-if="$slots.search"
      v-show="store.search"
      :class="[config.search ? '' : 'qt-wrap--search', config.searchShadow ? '' : 'no-shadow', config.searchPadding ? '' : 'no-padding']"
    >
      <slot name="search"></slot>
    </div>
    <div :class="['qt-wrap--content', config.fullContent ? 'full' : '']">
      <div v-if="$slots.tabs" class="qt-wrap--tabs">
        <slot name="tabs"></slot>
      </div>
      <div v-if="config.actions.show" class="qt-wrap--actions">
        <div class="data-actions qt-actions-sm">
          <slot name="actions-data"></slot>
        </div>
        <div v-if="config.actions.table.show" class="table-actions">
          <el-tooltip effect="dark" :content="store.search ? '隐藏搜索' : '显示搜索'" placement="top">
            <el-button
              v-show="config.actions.table.search"
              :aria-label="store.search ? '隐藏搜索' : '显示搜索'"
              circle
              @click="store.search = !store.search"
            >
              <i class="iconfont icon-a-chaxunxianxing"></i>
            </el-button>
          </el-tooltip>

          <el-tooltip effect="dark" content="刷新" placement="top">
            <el-button
              v-show="config.actions.table.refresh"
              aria-label="刷新"
              circle
              @click="handleRefreshClick"
            >
              <i class="iconfont icon-a-shuaxinxianxing"></i>
            </el-button>
          </el-tooltip>

          <el-tooltip effect="dark" content="显隐列" placement="top">
            <el-dropdown
              v-if="config.actions.table.columns && toggleColumns.length"
              trigger="click"
              :hide-on-click="false"
              popper-class="columns-popper"
            >
              <el-button circle icon="Menu" aria-label="显隐列" />
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item
                    v-for="item in toggleColumns"
                    :key="item.prop ?? item.key ?? item.label"
                  >
                    <el-checkbox
                      :model-value="!item.hide"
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
import { computed, reactive } from 'vue';

import { merge } from 'lodash-es';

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
      columns: true
    }
  }
};

const props = defineProps({
  config: {
    type: Object,
    default: () => ({})
  },
  columns: {
    type: Array,
    default: () => []
  },
  tableRef: {
    type: Object,
    default: () => ({})
  }
});

const config = computed(() => {
  return merge({}, DEFAULT_CONFIG, props.config);
});

const toggleColumns = computed(() => props.columns.filter((item) => item.type !== 'selection' && item.label));

const store = reactive({
  search: true
});

/** 刷新当前表格，保留表格自身的分页状态。 */
function handleRefreshClick() {
  props.tableRef.getList();
}

/** 修改共享列配置，由表格同步更新列显隐。 */
function handleCheckboxChange(checked, item) {
  item.hide = !checked;
}
</script>

<style lang="scss" scoped>
.qt-wrap {
  width: 100%;
}

.qt-wrap--search {
  padding: 15px 15px 1px;
  border-radius: var(--qt-radius-small);
  margin-bottom: 15px;
  background-color: var(--qt-surface-background);
  box-shadow: 0 5px 8px #8091a51a;
  &.no-shadow {
    margin-bottom: 0px;
    box-shadow: none;
  }
  &.no-padding {
    padding: 0;
    height: 35px;
  }
}

.qt-wrap--content {
  border-radius: var(--qt-radius-small);
  background-color: var(--qt-surface-background);
}

.qt-wrap--tabs {
  padding-top: 0;
  margin-bottom: var(--qt-space-1);
}

/* 内容区撑满时顶部有 13px 内边距, 抵消掉使页签与搜索卡片的间距保持 15px (搜索卡片自带 margin-bottom 15px) */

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

/* 小按钮尺寸走全局公共类 qt-actions-sm, 这里只保留布局 */

.data-actions, .table-actions {
  display: flex;
  align-items: center;
  gap: var(--qt-space-3);
  :deep(.el-button + .el-button) {
    margin-left: 0;
  }
}

/* 左侧操作区撑满工具栏行, 靠右的筛选/搜索控件才能贴到右侧图标组旁 */

.data-actions {
  flex: 1;
}
</style>

<style lang="scss">
.columns-popper {
  .el-dropdown-menu__item {
    padding: 0px 17px;
    line-height: 30px;
  }
}
</style>
