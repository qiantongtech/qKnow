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
  @description Provides the shared QtTree component.
  @author zilaeu
  @created 2026-05-14
-->

<!--
  QtTree shared component.
  @description Renders hierarchical records with selection, search, and resize controls.
  @prop {Array} deptOptions dept options component property.
  @prop {Number} leftWidth left width component property.
  @prop {String} placeholder Text displayed while the value is empty.
  @prop {Boolean} defaultExpand default expand component property.
  @prop {Boolean} loading Whether the component is loading data.
  @emits node-click The node click event occurs.
  @emits update:deptName The update deptName event occurs.
  @emits update:leftWidth The update leftWidth event occurs.
  @emits nodeload-click The nodeload click event occurs.
-->
<template>
    <el-aside
      
      class="left-pane tree-pane-size"
    >
        <div v-loading="loading" class="left-tree">
            <!-- 搜索框 -->
            <el-input
              size="large"
              v-model="deptName"
              :placeholder="placeholder"
              clearable
              prefix-icon="Search"
              class="filter-tree"
            />

            <!-- 树 -->
            <el-tree
              ref="deptTreeRef"
              :data="deptOptions"
              node-key="id"
              highlight-current
              :props="{ label: 'name', children: 'children', isLeaf: 'isLeaf' }"
              :lazy="true"
              :load="handleNodeLoad"
              :default-expand-all="defaultExpand"
              :filter-node-method="filterNode"
              @node-contextmenu="onNodeContextMenu"
              class="dept-tree"
            >
                <template #default="{ node, data }">
                    <span
                      @dblclick.stop="handleNodeClick(data, node, 'node')"
                      class="custom-tree-node"
                    >
                        <!-- 数据源/层级图标 -->
                        <img
                          v-if="node.level === 1"
                          :src="getDatasourceIcon(data.datasourceType)"
                          class="node-icon"
                        />
                        <img
                          v-if="node.level === 2"
                          src="@/assets/common/images/img-sr.png"
                          class="node-icon"
                        />
                        <img
                          v-if="node.level === 3"
                          src="@/assets/common/images/img-zt.png"
                          class="node-icon"
                        />
                        <!-- label -->
                        <span class="treelable">{{ node.label }}</span>

                        <!-- 状态图标 -->
                        <el-icon
                          v-if="data.loadSuccess"
                          title="加载成功"
                          class="iconimg icon-text"
                        >
                            <circle-check-filled />
                        </el-icon>
                        <el-icon
                          v-if="data.loadError"
                          title="加载失败，点击重试"
                          @click.stop="retryLoad(node)"
                          class="iconimg icon-text-2"
                        >
                            <warn-triangle-filled />
                        </el-icon>
                    </span>
                </template>
            </el-tree>

            <!-- 右键菜单 -->
            <div
              v-if="contextMenuVisible"
              @click.stop
              
              class="context-menu tree-context-position"
            >
                <ul>
                    <li @click="generateSQL('SELECT')">SELECT</li>
                </ul>
            </div>
        </div>
    </el-aside>

    <!-- 拖拽栏 -->
    <div @mousedown="startResize" class="resize-bar">
        <div class="resize-handle-sx">
            <el-icon v-if="leftWidth == 0" @click.stop="toggleCollapse" class="collapse-icon">
                <arrow-right />
            </el-icon>
            <el-icon v-else @click.stop="toggleCollapse" class="collapse-icon">
                <arrow-left />
            </el-icon>
        </div>
    </div>
</template>

<script setup name="QtLazyTree">
    import { ref, watch, onMounted, onBeforeUnmount, getCurrentInstance } from 'vue';

import { debounce } from 'lodash-es';
import {
        ArrowLeft,
        ArrowRight,
        CircleCheckFilled,
        WarnTriangleFilled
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

    const { proxy } = getCurrentInstance();

    const props = defineProps({
        deptOptions: { type: Array, default: () => [] },
        leftWidth: { type: Number, default: 300 },
        placeholder: { type: String, default: '请输入部门名称' },
        defaultExpand: { type: Boolean, default: false },
        loading: { type: Boolean, default: false }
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
    const isResizing = ref(false);
    let startX = 0;

    const contextMenuVisible = ref(false);
    const contextMenuX = ref(0);
    const contextMenuY = ref(0);
    const contextMenuNode = ref(null);

    // 图标
    const datasourceIcons = {
        DM8: datasourceDmIcon,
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

    const getDatasourceIcon = (type) => datasourceIcons[type] || null;

    // 右键菜单
    const onNodeContextMenu = (event, data, node) => {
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

    const generateSQL = (type) => {
        if (!contextMenuNode.value) return;
        const { data, node } = contextMenuNode.value;
        const parentData = node.parent ? node.parent.data : null;
        const dbname = parentData?.dbname;
        const datasourceType = parentData?.datasourceType;
        const sid = parentData?.sid; // schema
        const tableName = data.name || null;

        const fields =
            (node.childNodes || [])
                .map((childNode) => childNode.data?.name)
                .filter(Boolean)
                .join(', ') || '*';

        let fromPart = tableName;
        console.log('🚀 ~ generateSQL ~ datasourceType:', datasourceType);
        if (
            datasourceType == 'Kingbase8' ||
            datasourceType == 'SQL_Server' ||
            datasourceType == 'SQL_Server2008'
        ) {
            fromPart = dbname ? `${dbname}.${sid}.${tableName}` : tableName;
        } else {
            fromPart = dbname ? `${dbname}.${tableName}` : tableName;
        }
        const sql = `SELECT ${fields} FROM ${fromPart};`;
        contextMenuVisible.value = false;
        handleNodeClick(sql, node, 'sql');
    };

    // 点击空白关闭右键菜单
    const onClickOutside = () => {
        contextMenuVisible.value = false;
    };

    // 拖拽
    const startResize = (event) => {
        isResizing.value = true;
        startX = event.clientX;
        document.addEventListener('mousemove', updateResize);
        document.addEventListener('mouseup', stopResize);
    };

    const stopResize = () => {
        isResizing.value = false;
        document.removeEventListener('mousemove', updateResize);
        document.removeEventListener('mouseup', stopResize);
    };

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

    const toggleCollapse = () => {
        leftWidth.value = leftWidth.value === 0 ? 300 : 0;
        emit('update:leftWidth', leftWidth.value);
    };

    const findExpandedLevelOneId = (node) => {
        if (!node) return null;

        if (node.level === 1) {
            if (node.expanded && node.data.loadError !== true) {
                return node.data.id;
            }
            return null;
        }
        return findExpandedLevelOneId(node.parent);
    };

    const handleNodeClick = (payload, node, type = 'node') => {
        contextMenuVisible.value = false;
        if (payload?.level === 1) return;

        const parent = node?.parent?.data || null;
        const children = node?.childNodes?.map((n) => n.data) || [];

        const expandedRootId = findExpandedLevelOneId(node);
        console.log('🚀 ~ handleNodeClick ~ expandedRootId:', expandedRootId);
        emit('node-click', { type, payload, parent, children, expandedRootId }, node);
    };

    // 懒加载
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

    const retryLoad = (node) => {
        if (!node) return;
        node.data.loadError = false;
        node.data.loadSuccess = false;
        node.loaded = false;
        node.expand();
    };

    // 树过滤
    const filterNode = (value, data) => {
        if (!value) return true;
        return data.name.includes(value);
    };
    const filterTree = debounce((val) => {
        if (deptTreeRef.value) deptTreeRef.value.filter(val);
    }, 300);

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
        window.addEventListener('click', onClickOutside);
    });
    onBeforeUnmount(() => {
        window.removeEventListener('click', onClickOutside);
    });
</script>

<style scoped lang="scss">
    .left-pane {
        background-color: var(--qt-surface-background);
        overflow: hidden;
        height: 80vh;
    }

    .left-tree {
        height: 80vh;
        overflow-y: auto;
        overflow-x: hidden;
        scrollbar-width: thin;
        -ms-overflow-style: auto;
    }

    .left-tree::-webkit-scrollbar {
        width: 6px;
        height: 6px;
    }

    .left-tree::-webkit-scrollbar-thumb {
        background-color: rgba(0, 0, 0, 0.2);
        border-radius: 3px;
    }

    .left-tree::-webkit-scrollbar-track {
        background: transparent;
    }

    /* 自定义节点样式 */
    .custom-tree-node {
        width: 100%;
        display: flex;
        align-items: center;
        padding: 0 36px 0 var(--qt-space-3);

        .node-icon {
            width: 18px;
            height: 18px;
        }

        .treelable {
            margin-left: 10px;
            flex: 1;
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
            font-family: PingFang SC;
            font-size: var(--qt-font-size-base);
            color: rgba(0, 0, 0, 0.85);
        }
    }

    .iconimg {
        font-size: 15px;
    }

    /* 拖拽栏 */
    .resize-bar {
        cursor: ew-resize;
        background-color: var(--qt-page-background);
        display: flex;
        align-items: center;
        justify-content: center;
    }

    .resize-handle-sx {
        width: 15px;
        text-align: center;
        position: relative;
    }

    .collapse-icon {
        position: absolute;
        top: 50%;
        left: 50%;
        transform: translate(-50%, -50%);
        font-size: 28px;
        color: #aaa;
        cursor: pointer;
        z-index: 10;
        padding: 5px;
    }

    /* 搜索框样式 */
    :deep(.filter-tree) {
        margin-bottom: var(--qt-space-4);

        .el-input__wrapper {
            border: 1px solid var(--el-color-primary);
        }

        .el-input__prefix {
            color: var(--el-color-primary);
        }
    }

    /* 树选中样式 */
    :deep(.dept-tree) {
        &.el-tree--highlight-current .el-tree-node.is-current > .el-tree-node__content {
            background: rgba(51, 103, 252, 0.06) !important;
            border: none;

            .custom-tree-node {
                .treelable {
                    color: var(--el-color-primary);
                }
            }
        }
    }

    /* 右键菜单 */
    .context-menu {
        position: fixed;
        background-color: var(--qt-surface-background);
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
        border-radius: var(--qt-radius-medium);
        z-index: 1000;
        user-select: none;
    }

    .context-menu ul {
        margin: 0;
        padding: var(--qt-space-2) 0;
        list-style: none;
    }

    .context-menu li {
        padding: 6px var(--qt-space-5);
        cursor: pointer;
        white-space: nowrap;
    }

    .context-menu li:hover {
        background-color: #f0f0f0;
    }
</style>

<style scoped>
.icon-text {
  color: #22c55e;
  margin-left: 6px;
}

.icon-text-2 {
  color: #facc15;
  margin-left: 6px;
  cursor: pointer;
}
</style>

<style scoped>
.tree-pane-size {
  width: v-bind("leftWidth + 'px'");
  margin-left: v-bind("leftWidth == 0 ? '-15px' : '0px'");
}
</style>

<style scoped>
.tree-context-position {
  top: v-bind("contextMenuY + 'px'");
  left: v-bind("contextMenuX + 'px'");
}
</style>
