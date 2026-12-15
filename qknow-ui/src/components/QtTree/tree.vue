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
  @file src/components/QtTree/tree.vue
  @description 基础只读树面板，支持默认展开、节点选择与高亮重置。
  @author chuhongen
  @created 2026-05-07
-->

<!--
@prop {Array} deptOptions 树节点列表，使用 id、name、children 字段。
  @prop {Number} leftWidth 面板宽度，单位为 px，0 表示折叠。
  @prop {String} placeholder 保留的搜索提示配置。
  @prop {Boolean} defaultExpand 是否展开全部节点。
  @emits node-click 点击节点时传递节点数据。
  @emits update:deptName 保留既有搜索词双向绑定事件声明。
  @emits update:leftWidth 保留既有面板宽度双向绑定事件声明。
  @exposes resetTree 清除当前选中节点的高亮。
-->

<template>
  <el-aside :class="{ 'is-collapsed': leftWidth === 0 }" class="left-pane">
    <div class="left-tree">
      <div class="head-container">
        <el-tree
          ref="deptTreeRef"
          :data="deptOptions"
          :props="{ label: 'name', children: 'children' }"
          :filter-node-method="filterNode"
          :default-expanded-keys="expandedKeys"
          :default-expand-all="defaultExpand"
          node-key="id"
          highlight-current
          @node-click="handleNodeClick"
          class="dept-tree"
        >
          <template #default="{ node }">
            <span :class="{ 'is-current': node.isCurrent }" class="custom-tree-node">
              <img
                v-if="node.childNodes.length > 0"
                :src="treeBranchIcon"
                alt=""
                class="node-icon"
              />
              <el-icon v-else class="tree-node-icon"><tickets /></el-icon>
              <span class="tree-node-label">{{ node.label }}</span>
            </span>
          </template>
        </el-tree>
      </div>
    </div>
  </el-aside>
</template>

<script setup name="QtTreePanel">
/* eslint vue/custom-event-name-casing: ["error", "camelCase", { "ignores": ["node-click"] }] -- 保留共享组件已发布的事件名。 */

import { computed, ref, watch } from 'vue';

import { Tickets } from '@element-plus/icons-vue';

import treeBranchIcon from '@/assets/modules/da/images/asset/tree-branch-icon.png';

const props = defineProps({
  deptOptions: {
    type: Array,
    default: () => []
  },
  leftWidth: {
    type: Number,
    default: 300
  },
  placeholder: {
    type: String,
    default: '请输入部门名称'
  },
  defaultExpand: {
    type: Boolean,
    default: false
  }
});
const emit = defineEmits(['node-click', 'update:deptName', 'update:leftWidth']);

const deptTreeRef = ref(null);
const expandedKeys = ref([]);
const paneWidth = computed(() => props.leftWidth + 'px');

// 节点加载后默认展开第一层，全部展开仍由 defaultExpand 控制。
watch(
  () => props.deptOptions,
  (options) => {
    if (!Array.isArray(options) || options.length === 0) return;
    expandedKeys.value = options.map((item) => item.id);
  },
  { immediate: true }
);

/** 根据名称匹配节点，保留 el-tree 的过滤能力。 */
function filterNode(value, data) {
  if (!value) return true;
  return data.name.includes(value);
}

/** 通知调用方当前点击的节点。 */
function handleNodeClick(data) {
  emit('node-click', data);
}

/** 清除当前节点高亮，供调用方通过组件实例使用。 */
function resetTree() {
  deptTreeRef.value?.setCurrentKey(null);
}

defineExpose({ resetTree });
</script>

<style scoped lang="scss">
.left-pane {
  --qt-tree-panel-height: 660px;
  --qt-tree-panel-padding: 15px;
  --qt-tree-scrollbar-size: 6px;
  --qt-tree-node-padding-right: 36px;
  --qt-tree-node-icon-size: 18px;
  --qt-tree-label-gap: 10px;
  --qt-tree-expand-icon-inset: 10px;

  display: flex;
  flex-direction: column;
  overflow: hidden;
  width: v-bind(paneWidth);
  height: var(--qt-tree-panel-height);
  background-color: var(--qt-surface-background);
}

.left-pane.is-collapsed {
  margin-left: calc(0px - var(--qt-tree-panel-padding));
}

.left-tree {
  flex: 1;
  overflow-y: auto;
  padding: var(--qt-tree-panel-padding);
  scrollbar-width: thin;
}

.left-tree::-webkit-scrollbar {
  width: var(--qt-tree-scrollbar-size);
}

.left-tree::-webkit-scrollbar-thumb {
  border-radius: var(--qt-radius-medium);
  background-color: var(--qt-border-color);
}

.left-tree::-webkit-scrollbar-track {
  background: transparent;
}

.custom-tree-node {
  display: flex;
  align-items: center;
  width: 100%;
  min-width: 0;
  padding: 0 var(--qt-tree-node-padding-right) 0 var(--qt-space-3);
}

.node-icon {
  flex-shrink: 0;
  width: var(--qt-tree-node-icon-size);
  height: var(--qt-tree-node-icon-size);
}

.tree-node-icon {
  flex-shrink: 0;
  font-size: var(--el-font-size-extra-small);
  color: var(--el-color-primary);
}

.tree-node-label {
  flex: 1;
  overflow: hidden;
  min-width: 0;
  margin-left: var(--qt-tree-label-gap);
  font-family: var(--qt-font-family);
  font-size: var(--qt-font-size-base);
  font-weight: var(--qt-font-weight-regular);
  color: var(--qt-text-primary);
  text-overflow: ellipsis;
  white-space: nowrap;
}

.custom-tree-node.is-current .tree-node-label {
  color: var(--el-color-primary);
}

.dept-tree :deep(.el-tree-node.is-current > .el-tree-node__content) {
  border: none;
  /* 页面全局树样式使用 !important，选中态保留组件级覆盖。 */
  background-color: var(--qt-primary-light) !important;
}

.dept-tree :deep(.el-tree-node__content) {
  position: relative;
}

.dept-tree :deep(.el-tree-node__expand-icon) {
  position: absolute;
  right: var(--qt-tree-expand-icon-inset);
  color: transparent;
}

.dept-tree :deep(.el-tree-node__expand-icon > svg) {
  background: url('@/assets/modules/da/images/asset/arrow.png') no-repeat;
  background-size: 100% 100%;
}
</style>
