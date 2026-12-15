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
  @file src/components/QtTree/lazy.vue
  @description 数据源懒加载树，支持搜索、加载重试、SQL 生成及面板拖拽。
  @author zilaeu
  @created 2026-05-14
-->

<!--
@prop {Array} deptOptions 数据源树节点，使用 id、name、children、isLeaf 字段。
  @prop {Number} leftWidth 面板宽度，单位为 px，0 表示折叠。
  @prop {String} placeholder 搜索框提示文字。
  @prop {Boolean} defaultExpand 是否展开全部节点。
  @prop {Boolean} loading 是否显示面板加载状态。
  @emits node-click 传递节点或 SQL，以及父节点、子节点和展开的数据源 ID。
  @emits update:deptName 搜索词变化时传递当前输入。
  @emits update:leftWidth 拖拽、展开或折叠时传递面板宽度。
  @emits nodeload-click 传递待加载节点、成功回调和失败回调。
-->

<template>
  <el-aside :class="{ 'is-collapsed': leftWidth === 0 }" class="left-pane">
    <div v-loading="loading" class="left-tree">
      <el-input
        v-model="deptName"
        :placeholder="placeholder"
        size="large"
        clearable
        prefix-icon="Search"
        class="filter-tree"
      />

      <el-tree
        ref="deptTreeRef"
        :data="deptOptions"
        :props="{ label: 'name', children: 'children', isLeaf: 'isLeaf' }"
        :load="handleNodeLoad"
        :default-expand-all="defaultExpand"
        :filter-node-method="filterNode"
        node-key="id"
        highlight-current
        lazy
        @node-contextmenu="handleNodeContextMenu"
        class="dept-tree"
      >
        <template #default="{ node, data }">
          <span
            @dblclick.stop="handleNodeClick(data, node, 'node')"
            :class="{ 'is-current': node.isCurrent }"
            class="custom-tree-node"
          >
            <img
              v-if="node.level === 1"
              :src="getDatasourceIcon(data.datasourceType)"
              alt=""
              class="node-icon"
            />
            <el-icon v-else-if="node.level === 2" title="模式" class="node-icon">
              <coin />
            </el-icon>
            <el-icon v-else-if="node.level === 3" title="表" class="node-icon">
              <tickets />
            </el-icon>
            <span class="tree-node-label">{{ node.label }}</span>

            <el-icon
              v-if="data.loadSuccess"
              title="加载成功"
              class="load-status load-status--success"
            >
              <circle-check-filled />
            </el-icon>
            <el-tooltip v-if="data.loadError" content="加载失败，点击重试" placement="top">
              <button
                type="button"
                aria-label="加载失败，点击重试"
                @click.stop="retryLoad(node)"
                @dblclick.stop
                class="load-retry"
              >
                <el-icon class="load-status load-status--warning"><warn-triangle-filled /></el-icon>
              </button>
            </el-tooltip>
          </span>
        </template>
      </el-tree>

      <div v-if="contextMenuVisible" @click.stop class="context-menu">
        <ul role="menu" class="context-menu-list">
          <li role="none">
            <button
              type="button"
              role="menuitem"
              @click="generateSql"
              class="context-menu-item"
            >
              SELECT
            </button>
          </li>
        </ul>
      </div>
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

<script setup name="QtLazyTree">
/* eslint vue/custom-event-name-casing: ["error", "camelCase", { "ignores": ["node-click", "nodeload-click"] }] -- 保留共享组件已发布的事件名。 */

import { computed, ref, watch, onMounted, onBeforeUnmount } from 'vue';

import { debounce } from 'lodash-es';
import {
  ArrowLeft,
  ArrowRight,
  CircleCheckFilled,
  WarnTriangleFilled,
  Coin,
  Tickets
} from '@element-plus/icons-vue';

import datasourceDmIcon from '@/assets/common/images/datasource/db/type/img-dm.png';
import datasourceOracleIcon from '@/assets/common/images/datasource/db/type/img-oracle.png';
import datasourceMysqlIcon from '@/assets/common/images/datasource/db/type/img-mysql.png';
import datasourceHiveIcon from '@/assets/common/images/datasource/db/type/img-hive.png';
import datasourceSqlServerIcon from '@/assets/common/images/datasource/db/type/img-sql-server.png';
import datasourceKafkaIcon from '@/assets/common/images/datasource/db/type/img-kafka.png';
import datasourceHdfsIcon from '@/assets/common/images/datasource/db/type/img-hdfs.png';
import datasourceShellIcon from '@/assets/common/images/datasource/db/type/img-shell.png';
import datasourceKingbaseIcon from '@/assets/common/images/datasource/db/type/img-kingbase.png';
import datasourceDorisIcon from '@/assets/common/icons/datasource/db/type/icon-doris.svg';

// 复用项目资源，保留后端字典的数据源类型编码。
const DATASOURCE_ICONS = {
  DM8: datasourceDmIcon,
  Oracle: datasourceOracleIcon,
  Oracle11: datasourceOracleIcon,
  MySql: datasourceMysqlIcon,
  Hive: datasourceHiveIcon,
  Sqlerver: datasourceSqlServerIcon,
  Kafka: datasourceKafkaIcon,
  HDFS: datasourceHdfsIcon,
  SHELL: datasourceShellIcon,
  Kingbase8: datasourceKingbaseIcon,
  SQL_Server: datasourceSqlServerIcon,
  SQL_Server2008: datasourceSqlServerIcon,
  Doris: datasourceDorisIcon
};

const SCHEMA_DATASOURCE_TYPES = ['Kingbase8', 'SQL_Server', 'SQL_Server2008'];
const FILTER_DELAY = 300;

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
  loading: {
    type: Boolean,
    default: false
  }
});
const emit = defineEmits([
  'node-click',
  'update:deptName',
  'update:leftWidth',
  'nodeload-click'
]);

const deptName = ref('');
const deptTreeRef = ref(null);
const leftWidth = ref(props.leftWidth);
const paneWidth = computed(() => leftWidth.value + 'px');
const collapseLabel = computed(() => leftWidth.value === 0 ? '展开树面板' : '收起树面板');
const isResizing = ref(false);
let startX = 0;

const contextMenuVisible = ref(false);
const contextMenuX = ref(0);
const contextMenuY = ref(0);
const contextMenuNode = ref(null);
const contextMenuTop = computed(() => contextMenuY.value + 'px');
const contextMenuLeft = computed(() => contextMenuX.value + 'px');

/** 按后端数据源类型编码获取项目已有图标。 */
const getDatasourceIcon = (type) => DATASOURCE_ICONS[type] || null;

/** 仅在模式层级记录菜单位置和关联节点。 */
const handleNodeContextMenu = (event, data, node) => {
  event.preventDefault();
  if (node.level !== 2) {
    contextMenuVisible.value = false;
    return;
  }
  contextMenuVisible.value = true;
  contextMenuX.value = event.clientX;
  contextMenuY.value = event.clientY;
  contextMenuNode.value = { data, node };
};

/** 根据节点字段、数据源类型与 schema 生成 SELECT 语句。 */
const generateSql = () => {
  if (!contextMenuNode.value) return;
  const { data, node } = contextMenuNode.value;
  const parentData = node.parent ? node.parent.data : null;
  const dbname = parentData?.dbname;
  const datasourceType = parentData?.datasourceType;
  // 金仓和 SQL Server 使用 schema 参与表名拼接。
  const sid = parentData?.sid;
  const tableName = data.name || null;

  const fields = (node.childNodes || [])
    .map((childNode) => childNode.data?.name)
    .filter(Boolean)
    .join(', ') || '*';

  let fromPart = tableName;
  if (SCHEMA_DATASOURCE_TYPES.includes(datasourceType)) {
    fromPart = dbname ? `${dbname}.${sid}.${tableName}` : tableName;
  } else {
    fromPart = dbname ? `${dbname}.${tableName}` : tableName;
  }
  const sql = `SELECT ${fields} FROM ${fromPart};`;
  contextMenuVisible.value = false;
  handleNodeClick(sql, node, 'sql');
};

/** 点击菜单外部时关闭右键菜单。 */
const closeContextMenu = () => {
  contextMenuVisible.value = false;
};

/** 记录拖拽起点并注册鼠标监听。 */
const startResize = (event) => {
  isResizing.value = true;
  startX = event.clientX;
  document.addEventListener('mousemove', updateResize);
  document.addEventListener('mouseup', stopResize);
};

/** 结束拖拽并清理文档级鼠标监听。 */
const stopResize = () => {
  isResizing.value = false;
  document.removeEventListener('mousemove', updateResize);
  document.removeEventListener('mouseup', stopResize);
};

/** 更新非负面板宽度并通知调用方。 */
const updateResize = (event) => {
  if (isResizing.value) {
    const delta = event.clientX - startX;
    let newWidth = leftWidth.value + delta;
    if (newWidth < 0) newWidth = 0;
    leftWidth.value = newWidth;
    startX = event.clientX;
    emit('update:leftWidth', newWidth);
  }
};

/** 切换面板折叠状态并通知调用方。 */
const toggleCollapse = () => {
  leftWidth.value = leftWidth.value === 0 ? 300 : 0;
  emit('update:leftWidth', leftWidth.value);
};

/** 向上查找已成功展开的数据源根节点 ID。 */
const findExpandedLevelOneId = (node) => {
  if (!node) return null;

  if (node.level !== 1) {
    return findExpandedLevelOneId(node.parent);
  }
  return node.expanded && node.data.loadError !== true ? node.data.id : null;
};

/** 向调用方传递节点或 SQL，并补充父子节点上下文。 */
const handleNodeClick = (payload, node, type = 'node') => {
  contextMenuVisible.value = false;
  if (payload?.level === 1) return;

  const parent = node?.parent?.data || null;
  const children = node?.childNodes?.map((n) => n.data) || [];

  const expandedRootId = findExpandedLevelOneId(node);
  emit('node-click', { type, payload, parent, children, expandedRootId }, node);
};

/** 通过成功和失败回调更新节点状态并完成懒加载。 */
const handleNodeLoad = (node, resolve) => {
  node.data.loadError = false;
  node.data.loadSuccess = false;
  emit(
    'nodeload-click',
    node,
    (children) => {
      node.data.loadSuccess = true;
      resolve(children);
    },
    () => {
      node.data.loadError = true;
      resolve([]);
    }
  );
};

/** 清除失败标记并重新展开节点以触发加载。 */
const retryLoad = (node) => {
  if (!node) return;
  node.data.loadError = false;
  node.data.loadSuccess = false;
  node.loaded = false;
  node.expand();
};

/** 按名称过滤节点，空搜索词匹配全部节点。 */
const filterNode = (value, data) => {
  if (!value) return true;
  return data.name.includes(value);
};
/** 防抖执行树过滤，避免连续输入时频繁遍历节点。 */
const filterTree = debounce((val) => {
  if (deptTreeRef.value) deptTreeRef.value.filter(val);
}, FILTER_DELAY);

watch(deptName, (val) => {
  emit('update:deptName', val);
  filterTree(val);
});
watch(
  () => props.leftWidth,
  (val) => {
    leftWidth.value = val;
  }
);

onMounted(() => {
  window.addEventListener('click', closeContextMenu);
});
// 卸载时停止拖拽和延迟过滤，避免回调继续访问已销毁的树。
onBeforeUnmount(() => {
  window.removeEventListener('click', closeContextMenu);
  stopResize();
  filterTree.cancel();
});
</script>

<style scoped lang="scss">
.left-pane,
.resize-bar {
  --qt-tree-resize-width: 15px;
  --qt-tree-toggle-size: 38px;
  --qt-tree-panel-height: 80vh;
  --qt-tree-scrollbar-size: 6px;
  --qt-tree-node-padding-right: 36px;
  --qt-tree-node-icon-size: 18px;
  --qt-tree-label-gap: 10px;
  --qt-tree-status-gap: 6px;
  --qt-tree-status-icon-size: 15px;
  --qt-tree-toggle-font-size: 28px;
  --qt-tree-toggle-inset: 5px;
  --qt-tree-menu-padding-y: 6px;
}

.left-pane {
  overflow: hidden;
  width: v-bind(paneWidth);
  height: var(--qt-tree-panel-height);
  background-color: var(--qt-surface-background);
}

.left-pane.is-collapsed {
  margin-left: calc(0px - var(--qt-tree-resize-width));
}

.left-tree {
  overflow: hidden auto;
  height: var(--qt-tree-panel-height);
  scrollbar-width: thin;
}

.left-tree::-webkit-scrollbar {
  width: var(--qt-tree-scrollbar-size);
  height: var(--qt-tree-scrollbar-size);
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
  font-size: var(--qt-tree-node-icon-size);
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

.load-status {
  flex-shrink: 0;
  margin-left: var(--qt-tree-status-gap);
  font-size: var(--qt-tree-status-icon-size);
}

.load-status--success {
  color: var(--el-color-success);
}

.load-status--warning {
  color: var(--el-color-warning);
}

.load-retry {
  display: inline-flex;
  align-items: center;
  padding: 0;
  border: 0;
  background: transparent;
  cursor: pointer;
}

.resize-bar {
  display: flex;
  flex-shrink: 0;
  align-items: center;
  justify-content: center;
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

.filter-tree {
  margin-bottom: var(--qt-space-4);
}

.filter-tree :deep(.el-input__wrapper) {
  border: 1px solid var(--el-color-primary);
}

.filter-tree :deep(.el-input__prefix) {
  color: var(--el-color-primary);
}

.dept-tree :deep(.el-tree-node.is-current > .el-tree-node__content) {
  border: none;
  /* 页面全局树样式使用 !important，选中态保留组件级覆盖。 */
  background-color: var(--qt-primary-light) !important;
}

.custom-tree-node.is-current .tree-node-label {
  color: var(--el-color-primary);
}

.context-menu {
  position: fixed;
  z-index: 1000;
  top: v-bind(contextMenuTop);
  left: v-bind(contextMenuLeft);
  border-radius: var(--qt-radius-medium);
  background-color: var(--qt-surface-background);
  box-shadow: var(--el-box-shadow-light);
  user-select: none;
}

.context-menu-list {
  margin: 0;
  padding: var(--qt-space-2) 0;
  list-style: none;
}

.context-menu-item {
  display: block;
  width: 100%;
  padding: var(--qt-tree-menu-padding-y) var(--qt-space-5);
  border: 0;
  background: transparent;
  font: inherit;
  color: var(--qt-text-primary);
  text-align: left;
  white-space: nowrap;
  cursor: pointer;
}

.context-menu-item:hover,
.context-menu-item:focus-visible {
  background-color: var(--qt-control-disabled-background);
}
</style>
