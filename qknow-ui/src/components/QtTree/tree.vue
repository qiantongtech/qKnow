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
  @description Provides the shared QtTree component.
  @author chuhongen
  @created 2026-05-07
-->

<!--
  QtTree shared component.
  @description Renders hierarchical records with selection, search, and resize controls.
  @prop {Array} deptOptions dept options component property.
  @prop {Number} leftWidth left width component property.
  @prop {String} placeholder Text displayed while the value is empty.
  @prop {Boolean} defaultExpand default expand component property.
  @emits node-click The node click event occurs.
  @emits update:deptName The update deptName event occurs.
  @emits update:leftWidth The update leftWidth event occurs.
-->
<template>
    <el-aside
      
      class="left-pane tree-pane-size"
    >
        <div class="left-tree">
            <div class="head-container">
                <el-tree
                  :data="deptOptions"
                  :props="{ label: 'name', children: 'children' }"
                  :filter-node-method="filterNode"
                  ref="deptTreeRef"
                  node-key="id"
                  highlight-current
                  :default-expanded-keys="expandedKeys"
                  :default-expand-all="defaultExpand"
                  @node-click="handleNodeClick"
                  class="dept-tree"
                >
                    <template #default="{ node, data }">
                        <span class="custom-tree-node">
                            <img
                              v-if="node.childNodes.length"
                              src="@/assets/modules/da/images/asset/tree-branch-icon.png"
                              alt=""
                              class="node-icon"
                            />
                            <el-icon
                              v-if="!node.childNodes.length"
                              class="zjiconimg"
                              :class="node.isCurrent ? 'colorxz' : 'colorwxz'"
                            >
                                <tickets />
                            </el-icon>
                            <span @click="getNode(node)" class="treelable">
                                {{ node.label }}
                            </span>
                        </span>
                    </template>
                </el-tree>
            </div>
        </div>
    </el-aside>
</template>

<script setup name="QtTreePanel">
    import { ref, defineProps, defineEmits, watch, getCurrentInstance } from 'vue';

import { ArrowLeft, ArrowRight, Tickets } from '@element-plus/icons-vue';

    const { proxy } = getCurrentInstance();

    const props = defineProps({
        deptOptions: Array,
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

    const deptName = ref('');
    const deptTreeRef = ref(null);
    const leftWidth = ref(props.leftWidth);
    const expandedKeys = ref([]);

    // 等 deptOptions 加载后设置一级节点展开
    watch(
        () => props.deptOptions,
        (val) => {
            if (Array.isArray(val) && val.length > 0) {
                expandedKeys.value = val.map((item) => item.id); // 展开第一层
            }
        },
        { immediate: true }
    );

    // 过滤节点
    const filterNode = (value, data) => {
        if (!value) return true;
        return data.name.indexOf(value) !== -1;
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

    // 拖拽逻辑
    const isResizing = ref(false);
    let startX = 0;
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
            leftWidth.value += delta;
            startX = event.clientX;
            requestAnimationFrame(() => {});
        }
    };

    // 折叠展开
    const toggleCollapse = () => {
        if (leftWidth.value === 0) {
            leftWidth.value = 300;
        } else {
            leftWidth.value = 0;
        }
        emit('update:leftWidth', leftWidth.value);
    };

    function handleNodeClick(data) {
        emit('node-click', data);
    }

    const getNode = (node) => {
        console.log(node);
    };

    const resetTree = () => {
        if (deptTreeRef.value) {
            proxy.$refs.deptTreeRef.setCurrentKey(null);
        }
    };

    defineExpose({ resetTree });
</script>

<style scoped lang="scss">
    .left-pane {
        background-color: var(--qt-surface-background);
        overflow: hidden;
        height: 660px;
        display: flex;
        flex-direction: column;
    }

    .left-tree {
        padding: 15px;
        flex: 1;
        overflow-y: auto;
        /* 超出显示滚动条 */
        scrollbar-width: thin;
    }

    .left-tree::-webkit-scrollbar {
        width: 6px;
    }

    .left-tree::-webkit-scrollbar-thumb {
        background-color: rgba(0, 0, 0, 0.2);
        border-radius: 3px;
    }

    .left-tree::-webkit-scrollbar-track {
        background: transparent;
    }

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
            font-weight: var(--qt-font-weight-regular);
            font-size: var(--qt-font-size-base);
            color: rgba(0, 0, 0, 0.85);
        }
    }

    .zjiconimg {
        font-size: 12px;
    }

    .colorxz {
        color: #358cf3;
    }

    .colorwxz {
        color: var(--el-color-primary);
    }

    .resize-bar {
        height: 660px;
        cursor: ew-resize;
        display: flex;
        align-items: center;
        justify-content: center;
    }

    .resize-handle-sx {
        width: 15px;
        text-align: center;
        position: relative;
    }

    .zjsx {
        display: none;
        width: 5px;
        height: 50px;
        border-left: 1px solid #ccc;
        border-right: 1px solid #ccc;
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

    :deep(.dept-tree) {
        &.el-tree--highlight-current .el-tree-node.is-current > .el-tree-node__content {
            background: rgba(51, 103, 252, 0.06) !important;
            border: none;

            .custom-tree-node .treelable {
                color: var(--el-color-primary);
            }
        }

        .el-tree-node__content {
            position: relative;

            .el-tree-node__expand-icon {
                position: absolute;
                right: 10px;
                color: transparent;

                & > svg {
                    background: url('@/assets/modules/da/images/asset/arrow.png') no-repeat;
                    background-size: 100% 100%;
                }
            }
        }
    }
</style>

<style scoped>
.tree-pane-size {
  width: v-bind("leftWidth + 'px'");
  margin-left: v-bind("leftWidth == 0 ? '-15px' : '0px'");
}
</style>
