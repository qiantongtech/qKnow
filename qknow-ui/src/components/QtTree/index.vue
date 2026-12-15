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
  @file src/components/QtTree/index.vue
  @description 通用分类树，支持搜索、节点操作、面板拖拽及与 QtWrap 对齐。
  @author chuhongen
  @created 2026-05-07
-->

<!--
@prop {Array} deptOptions 树节点列表，节点使用 id、name、children 字段。
  @prop {Number} leftWidth 左侧面板宽度，单位为 px，0 表示折叠。
  @prop {String} placeholder 搜索框提示文字。
  @prop {Boolean} defaultExpand 是否展开全部节点。
  @prop {Number} defaultExpandLevel 默认展开层数，默认为 1。
  @prop {Boolean} editable 是否显示新增、编辑和删除菜单。
  @prop {String} title 通过接口加载时的根节点名称。
  @prop {Object} api 可选的 list 查询方法和 del 删除方法。
  @prop {Object} extraParams 传给 list 方法的附加查询参数。
  @emits node-click 点击节点或删除当前节点时传递节点数据。
  @emits update:deptName 保留既有搜索词双向绑定事件声明。
  @emits update:leftWidth 折叠或展开面板时传递宽度。
  @emits node-add 新增子级或同级节点。
  @emits node-edit 编辑节点。
  @emits node-delete 未配置 api.del 时通知调用方删除节点。
  @exposes resetTree、getDeptTree、setCurrentKey、deptTreeRef。
-->

<template>
  <el-aside
    ref="asideRef"
    :class="{ 'is-collapsed': leftWidth === 0 }"
    class="left-pane"
  >
    <div class="search-wrapper">
      <el-input
        v-model="deptName"
        :placeholder="placeholder"
        clearable
        prefix-icon="Search"
        class="filter-tree"
      />
    </div>

    <div class="left-tree">
      <el-tree
        ref="deptTreeRef"
        :data="processedData"
        :props="{ label: 'name', children: 'children' }"
        :filter-node-method="filterNode"
        :default-expanded-keys="expandedKeys"
        :default-expand-all="defaultExpand"
        node-key="id"
        highlight-current
        @node-click="handleNodeClick"
        @node-expand="handleNodeExpand"
        @node-collapse="handleNodeCollapse"
        class="dept-tree"
      >
        <template #default="{ node, data }">
          <span :class="{ 'is-current': node.isCurrent }" class="custom-tree-node">
            <el-icon
              v-if="node.level === 1 || node.childNodes.length > 0"
              class="tree-node-icon tree-node-icon--branch"
            >
              <component :is="node.expanded ? FolderOpened : Folder" />
            </el-icon>
            <el-icon v-else class="tree-node-icon tree-node-icon--leaf">
              <tickets />
            </el-icon>

            <el-tooltip
              :content="node.label"
              :disabled="node.label.length < 10"
              effect="dark"
              placement="top-start"
            >
              <span class="tree-node-label">{{ node.label }}</span>
            </el-tooltip>

            <el-dropdown
              v-if="editable"
              trigger="click"
              @command="(command) => handleCommand(command, data)"
              @visible-change="(visible) => handleDropdownVisibleChange(visible, data.id)"
            >
              <el-tooltip content="节点操作" placement="top">
                <button
                  type="button"
                  aria-label="节点操作"
                  @click.stop
                  :class="{ 'is-active': activeDropdownNodeId === data.id }"
                  class="operation-trigger"
                >
                  <el-icon class="action-icon"><more-filled /></el-icon>
                </button>
              </el-tooltip>
              <template #dropdown>
                <el-dropdown-menu class="dept-tree-dropdown">
                  <el-dropdown-item :icon="Plus" command="add">新增子级</el-dropdown-item>
                  <template v-if="String(data.id) !== '0'">
                    <el-dropdown-item :icon="CopyDocument" command="addSibling">新增同级</el-dropdown-item>
                    <el-dropdown-item :icon="Edit" command="edit">编辑</el-dropdown-item>
                    <el-dropdown-item
                      :icon="Delete"
                      command="delete"
                      class="delete-item"
                    >
                      删除
                    </el-dropdown-item>
                  </template>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </span>
        </template>
      </el-tree>
    </div>
  </el-aside>

  <div @mousedown="startResize" class="resize-bar">
    <div class="resize-handle-sx">
      <el-tooltip :content="collapseLabel" placement="right">
        <button
          :aria-label="collapseLabel"
          :aria-expanded="leftWidth > 0"
          type="button"
          @mousedown.stop
          @click.stop="toggleCollapse"
          class="collapse-button"
        >
          <el-icon>
            <arrow-right v-if="leftWidth === 0" />
            <arrow-left v-else />
          </el-icon>
        </button>
      </el-tooltip>
    </div>
  </div>
</template>

<script setup name="QtTree">
/* eslint vue/custom-event-name-casing: ["error", "camelCase", { "ignores": ["node-click", "node-add", "node-edit", "node-delete"] }] -- 保留共享组件已发布的事件名。 */

import {
  computed,
  ref,
  watch,
  getCurrentInstance,
  onMounted,
  onUnmounted,
  nextTick
} from 'vue';

import {
  Plus,
  CopyDocument,
  Edit,
  Delete,
  MoreFilled,
  FolderOpened,
  Folder,
  Tickets,
  ArrowRight,
  ArrowLeft
} from '@element-plus/icons-vue';

const { proxy } = getCurrentInstance();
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
  },
  // 按页面配置默认展开层数，默认仍沿用原有的一层展开行为。
  defaultExpandLevel: {
    type: Number,
    default: 1
  },
  editable: {
    type: Boolean,
    default: false
  },
  title: {
    type: String,
    default: '类目'
  },
  api: {
    type: Object,
    default: () => ({})
  },
  extraParams: {
    type: Object,
    default: () => ({})
  }
});
const emit = defineEmits([
  'node-click',
  'update:deptName',
  'update:leftWidth',
  'node-add',
  'node-edit',
  'node-delete'
]);

const asideRef = ref(null);
const deptTreeRef = ref(null);
const deptName = ref('');
const leftWidth = ref(props.leftWidth);
const paneWidth = computed(() => leftWidth.value + 'px');
const collapseLabel = computed(() => leftWidth.value === 0 ? '展开树面板' : '收起树面板');
const qtWrapHeight = ref('86vh');
const qtTreeOffsetTop = ref('0px');
const processedData = ref([]);
const expandedKeys = ref([]);
const currentNodeKey = ref(null);
const activeDropdownNodeId = ref(null);
const isResizing = ref(false);
let resizeObserver = null;
let startX = 0;

/** 通知调用方新增子级节点。 */
function handleNodeAdd(data) {
  emit('node-add', data);
}

/** 通知调用方在当前父节点下新增同级节点。 */
function handleNodeAddSibling(data) {
  const parentId = data.parentId || '0';
  emit('node-add', { ...data, parentId });
}

/** 将节点菜单命令分发给对应的操作方法。 */
function handleCommand(command, data) {
  switch (command) {
    case 'add':
      handleNodeAdd(data);
      break;
    case 'addSibling':
      handleNodeAddSibling(data);
      break;
    case 'edit':
      handleNodeEdit(data);
      break;
    case 'delete':
      handleNodeDelete(data);
      break;
  }
}

/** 通知调用方编辑当前节点。 */
function handleNodeEdit(data) {
  emit('node-edit', data);
}

/** 优先调用已配置的删除接口，否则交由调用方处理。 */
function handleNodeDelete(data) {
  if (!props.api.del) {
    emit('node-delete', data);
    return;
  }

  proxy.$modal
    .confirm('是否确认删除"' + data.name + '"？')
    .then(() => {
      if (props.api.del) {
        return props.api.del(data.id);
      }
    })
    .then(() => {
      proxy.$modal.msgSuccess('删除成功');
      // 删除当前节点后通知调用方清空关联内容。
      if (currentNodeKey.value === data.id) {
        currentNodeKey.value = null;
        emit('node-click', {});
      }
      getDeptTree();
    });
}

/** 加载并包装分类树，保留展开状态和当前选中节点。 */
function getDeptTree() {
  if (props.api.list) {
    props.api.list(props.extraParams).then((response) => {
      const tree = proxy.handleTree(response.data, 'id', 'parentId');
      processedData.value = [
        {
          name: props.title,
          value: '',
          id: 0,
          children: tree
        }
      ];
      const defaultExpanded = [0];
      if (expandedKeys.value.length === 0) {
        expandedKeys.value = defaultExpanded;
      } else if (!expandedKeys.value.some((k) => String(k) === '0')) {
        expandedKeys.value.unshift(0);
      }
      if (currentNodeKey.value) {
        nextTick(() => {
          deptTreeRef.value.setCurrentKey(currentNodeKey.value);
        });
      }
    });
  } else if (props.deptOptions && props.deptOptions.length > 0) {
    processedData.value = props.deptOptions;
  }
}

watch(
  () => props.extraParams,
  () => {
    if (props.api.list) {
      getDeptTree();
    }
  },
  { deep: true }
);

watch(
  () => props.deptOptions,
  (val) => {
    if (!props.api.list && Array.isArray(val)) {
      processedData.value = val;
    }
  },
  { immediate: true }
);

/** 仅在当前面板的父容器内查找对应的 QtWrap。 */
const getQtWrapTarget = () => {
  const aside = asideRef.value?.$el;
  const container = aside?.parentElement;
  return {
    aside,
    container,
    wrap: container ? container.querySelector('.qt-wrap') : null
  };
};

/** 根据 QtWrap 的实际位置与高度对齐树面板和拖拽栏。 */
const updateQtWrapHeight = () => {
  const { wrap, container } = getQtWrapTarget();
  if (!wrap || !container) {
    qtTreeOffsetTop.value = '0px';
    qtWrapHeight.value = '86vh';
    return;
  }

  const wrapRect = wrap.getBoundingClientRect();
  const containerRect = container.getBoundingClientRect();
  const offset = Math.max(Math.round(wrapRect.top - containerRect.top), 0);
  qtTreeOffsetTop.value = offset + 'px';
  qtWrapHeight.value = Math.max(Math.round(wrapRect.height), 0) + 'px';
};

/** 记录当前打开操作菜单的节点。 */
function handleDropdownVisibleChange(visible, nodeId) {
  activeDropdownNodeId.value = visible ? nodeId : null;
}

/** 记录展开的节点，刷新树后继续保留展开状态。 */
function handleNodeExpand(data) {
  if (!expandedKeys.value.includes(data.id)) {
    expandedKeys.value.push(data.id);
  }
}

/** 移除已折叠节点的展开记录。 */
function handleNodeCollapse(data) {
  const index = expandedKeys.value.indexOf(data.id);
  if (index > -1) {
    expandedKeys.value.splice(index, 1);
  }
}

/**
 * 递归收集指定层数以内的节点 ID。
 * @param {Array} nodes 当前层级的节点列表。
 * @param {number} level 需要展开的最大层数。
 * @param {number} currentLevel 当前递归层数。
 * @returns {Array<string | number>} 需要展开的节点 ID。
 */
function getIdsByLevel(nodes, level = 2, currentLevel = 1) {
  let ids = [];
  if (!nodes || currentLevel > level) return ids;

  for (const node of nodes) {
    ids.push(node.id);
    if (node.children && node.children.length > 0) {
      ids = ids.concat(getIdsByLevel(node.children, level, currentLevel + 1));
    }
  }
  return ids;
}

watch(
  () => props.deptOptions,
  (options) => {
    if (!Array.isArray(options) || options.length === 0) return;
    const root = options[0];
    if (
      options.length === 1 &&
      root &&
      String(root.id) === '0' &&
      props.defaultExpandLevel === 1 &&
      Array.isArray(root.children)
    ) {
      expandedKeys.value = [root.id];
      return;
    }
    expandedKeys.value = getIdsByLevel(options, props.defaultExpandLevel);
  },
  { immediate: true }
);

/** 根据搜索词匹配节点名称。 */
const filterNode = (value, data) => {
  if (!value) return true;
  return data.name.includes(value);
};

watch(deptName, (val) => {
  if (deptTreeRef.value) {
    deptTreeRef.value.filter(val);
  }
});

watch(
  () => props.leftWidth,
  (val) => {
    leftWidth.value = val;
  }
);

/** 记录拖拽起点并监听鼠标移动。 */
const startResize = (event) => {
  isResizing.value = true;
  startX = event.clientX;
  document.addEventListener('mousemove', updateResize);
  document.addEventListener('mouseup', stopResize);
};
/** 结束拖拽并移除文档级鼠标监听。 */
const stopResize = () => {
  isResizing.value = false;
  document.removeEventListener('mousemove', updateResize);
  document.removeEventListener('mouseup', stopResize);
};
/** 根据鼠标相对位移调整面板宽度。 */
const updateResize = (event) => {
  if (isResizing.value) {
    const delta = event.clientX - startX;
    leftWidth.value += delta;
    startX = event.clientX;
  }
};

/** 切换面板折叠状态并通知调用方。 */
const toggleCollapse = () => {
  leftWidth.value = leftWidth.value === 0 ? 300 : 0;
  emit('update:leftWidth', leftWidth.value);
};

/** 记录选中节点并通知调用方。 */
function handleNodeClick(data) {
  currentNodeKey.value = data.id;
  emit('node-click', data);
}

/** 清除树组件的当前高亮。 */
const resetTree = () => {
  if (deptTreeRef.value) {
    deptTreeRef.value.setCurrentKey(null);
  }
};

/** 按节点 ID 设置当前高亮并记录选中状态。 */
const setCurrentKey = (key) => {
  if (deptTreeRef.value) {
    deptTreeRef.value.setCurrentKey(key);
    currentNodeKey.value = key;
  }
};

onMounted(() => {
  if (props.api.list) {
    getDeptTree();
  }

  updateQtWrapHeight();

  const { wrap } = getQtWrapTarget();
  if (wrap) {
    resizeObserver = new ResizeObserver(() => {
      updateQtWrapHeight();
    });
    resizeObserver.observe(wrap);
  }

  window.addEventListener('resize', updateQtWrapHeight);
});

onUnmounted(() => {
  if (resizeObserver) {
    resizeObserver.disconnect();
    resizeObserver = null;
  }
  window.removeEventListener('resize', updateQtWrapHeight);
  stopResize();
});

defineExpose({ resetTree, getDeptTree, setCurrentKey, deptTreeRef });
</script>

<style scoped lang="scss">
.left-pane,
.resize-bar {
  --qt-tree-resize-width: 15px;
  --qt-tree-search-inset: 10px;
  --qt-tree-node-height: 26px;
  --qt-tree-toggle-size: 38px;
  --qt-tree-toggle-font-size: 28px;
  --qt-tree-toggle-inset: 5px;
  --qt-tree-expand-icon-height: 24px;
  --qt-tree-label-line-height: 18px;
  --qt-tree-label-gap: 6px;
  --qt-tree-branch-icon-size: 15px;
  --qt-tree-node-inset: 2px;
  --qt-tree-arrow-stroke: 1.5px;
  --qt-tree-card-shadow: 0 5px 8px #8091a51a;
}

.left-pane {
  display: flex;
  flex-direction: column;
  overflow: hidden;
  width: v-bind(paneWidth);
  height: v-bind(qtWrapHeight);
  margin-top: v-bind(qtTreeOffsetTop);
  margin-bottom: 0;
  padding: 0;
  border-radius: var(--qt-radius-small);
  background-color: var(--qt-surface-background);
  box-shadow: var(--qt-tree-card-shadow);
}

.left-pane.is-collapsed {
  margin-left: calc(0px - var(--qt-tree-resize-width));
}

.search-wrapper {
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
}

.filter-tree {
  width: auto;
  margin: var(--qt-tree-search-inset) var(--qt-tree-search-inset) var(--qt-tree-resize-width);
}

.left-tree {
  flex: 1;
  overflow: hidden auto;
  min-height: 0;
  padding: 0 var(--qt-tree-search-inset) var(--qt-space-3);
  scrollbar-width: none;
}

.left-tree::-webkit-scrollbar {
  display: none;
  width: 0;
  height: 0;
}

.dept-tree {
  min-width: 100%;
  background: transparent;
  color: var(--qt-text-primary);
}

.dept-tree :deep(.el-tree-node__content) {
  height: var(--qt-tree-node-height) !important;
  padding: var(--qt-space-1) var(--qt-tree-node-inset);
}

.dept-tree :deep(.el-tree-node__content:hover) {
  background-color: var(--qt-control-disabled-background);
}

.dept-tree :deep(.el-tree-node.is-current > .el-tree-node__content) {
  border: none;
  background-color: var(--qt-primary-light);
}

/* 使用可随主题变色的 CSS 箭头，保留 Element Plus 的展开状态类。 */
.dept-tree :deep(.el-tree-node__expand-icon) {
  position: relative;
  right: auto;
  flex-shrink: 0;
  width: var(--qt-font-size-base);
  height: var(--qt-tree-expand-icon-height);
  padding: 0 var(--qt-space-1) 0 0;
  font-size: var(--qt-font-size-base);
  line-height: var(--qt-tree-expand-icon-height);
  color: transparent;
  transform: none;
}

.dept-tree :deep(.el-tree-node__expand-icon > svg) {
  display: none;
}

.dept-tree :deep(.el-tree-node__expand-icon::before) {
  position: absolute;
  top: 50%;
  left: 50%;
  width: var(--qt-space-1);
  height: var(--qt-space-1);
  border-right: var(--qt-tree-arrow-stroke) solid var(--qt-text-regular);
  border-bottom: var(--qt-tree-arrow-stroke) solid var(--qt-text-regular);
  content: '';
  transform: translate(-60%, -50%) rotate(-45deg);
  transition: transform var(--qt-motion-duration) ease;
}

.dept-tree :deep(.el-tree-node__expand-icon.expanded::before) {
  transform: translate(-50%, -65%) rotate(45deg);
}

.dept-tree :deep(.el-tree-node__expand-icon.is-leaf::before) {
  display: none;
}

.custom-tree-node {
  display: flex;
  flex: 1;
  align-items: center;
  width: calc(100% - var(--qt-space-1));
  min-width: 0;
  padding-right: var(--qt-space-3);
  line-height: 1;
}

.tree-node-icon {
  flex-shrink: 0;
  color: var(--el-color-primary);
}

.tree-node-icon--branch {
  font-size: var(--qt-tree-branch-icon-size);
}

.tree-node-icon--leaf {
  font-size: var(--el-font-size-extra-small);
  color: var(--el-color-primary-light-7);
}

.tree-node-label {
  flex: 1;
  overflow: hidden;
  min-width: 0;
  margin-left: var(--qt-tree-label-gap);
  font-family: var(--qt-font-family);
  font-size: var(--qt-font-size-base);
  font-weight: var(--qt-font-weight-regular);
  line-height: var(--qt-tree-label-line-height);
  color: var(--qt-text-primary);
  text-overflow: ellipsis;
  white-space: nowrap;
}

.custom-tree-node.is-current .tree-node-label,
.custom-tree-node.is-current .tree-node-icon--leaf {
  color: var(--el-color-primary);
}

.operation-trigger {
  display: inline-flex;
  flex-shrink: 0;
  align-items: center;
  justify-content: center;
  margin-left: auto;
  padding: var(--qt-tree-node-inset) var(--qt-space-1);
  border: 0;
  border-radius: var(--qt-radius-small);
  background: transparent;
  opacity: 0;
  color: var(--qt-text-secondary);
  cursor: pointer;
  transform: rotate(90deg);
  transition: opacity var(--qt-motion-duration) ease;
}

.custom-tree-node:hover .operation-trigger,
.custom-tree-node:focus-within .operation-trigger,
.operation-trigger.is-active,
.operation-trigger:hover,
.operation-trigger:focus-visible {
  opacity: 1;
}

.operation-trigger.is-active,
.operation-trigger:hover {
  background-color: var(--qt-control-disabled-background);
}

.action-icon {
  font-size: var(--el-font-size-medium);
}

.resize-bar {
  display: flex;
  flex-shrink: 0;
  align-items: center;
  justify-content: center;
  width: var(--qt-tree-resize-width);
  height: v-bind(qtWrapHeight);
  margin-top: v-bind(qtTreeOffsetTop);
  background-color: var(--qt-page-background);
  cursor: ew-resize;
}

.resize-handle-sx {
  position: relative;
  width: var(--qt-tree-resize-width);
  text-align: center;
}

.collapse-button {
  position: absolute;
  z-index: 10;
  top: 50%;
  left: 50%;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: var(--qt-tree-toggle-size);
  height: var(--qt-tree-toggle-size);
  padding: var(--qt-tree-toggle-inset);
  border: 0;
  background: transparent;
  font-size: var(--qt-tree-toggle-font-size);
  color: var(--qt-text-secondary);
  cursor: pointer;
  transform: translate(-50%, -50%);
}

/* 下拉菜单会被传送到 body，使用组件菜单类约束全局规则。 */
:global(.dept-tree-dropdown .delete-item) {
  color: var(--el-color-danger);
}
</style>
