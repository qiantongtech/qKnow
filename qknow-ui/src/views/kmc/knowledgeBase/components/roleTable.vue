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
  @file src/views/kmc/knowledgeBase/components/roleTable.vue
  @description Implements the kmc knowledgeBase components roleTable view and its page interactions.
  @author chuhongen
  @created 2026-05-07
-->

<template>
    <div ref="app-container" class="app-container">
        <div class="pagecont-bottom">
            <div class="justify-between mb15">
                <div class="header-left">
                    <div class="blue-bar"></div>
                    权限设置
                </div>
                <div class="justify-end top-right-btn">
                    <qt-right-toolbar
                      v-model:showSearch="showSearch"
                      :columns="columns"
                      @queryTable="getList"
                    ></qt-right-toolbar>
                </div>
            </div>
            <!-- 表格数据 -->
            <el-table
              v-loading="loading"
              stripe
              :data="roleList"
              :default-sort="defaultSort"
            >
                <!--        <el-table-column type="selection" width="55" align="center" />-->
                <el-table-column
                  v-if="getColumnVisibility(1)"
                  label="编号"
                  prop="roleId"
                  align="center"
                  sortable="custom"
                  width="80"
                />
                <el-table-column
                  v-if="getColumnVisibility(2)"
                  label="角色名称"
                  prop="roleName"
                  align="left"
                  width="200"
                  :show-overflow-tooltip="{ effect: 'light' }"
                />
                <el-table-column
                  v-if="getColumnVisibility(3)"
                  label="权限字符"
                  prop="roleKey"
                  align="center"
                  :show-overflow-tooltip="{ effect: 'light' }"
                />
                <el-table-column
                  v-if="getColumnVisibility(4)"
                  label="显示顺序"
                  prop="roleSort"
                  align="center"
                  sortable="custom"
                />
                <el-table-column v-if="getColumnVisibility(5)" label="状态" align="center">
                    <template #default="scope">
                        <el-switch
                          :model-value="selectedRoleIds.includes(scope.row.roleId) ? '0' : '1'"
                          active-value="0"
                          inactive-value="1"
                          @update:model-value="handleSwitchUpdate(scope.row.roleId, $event)"
                        ></el-switch>
                    </template>
                </el-table-column>

                <el-table-column
                  v-if="getColumnVisibility(6)"
                  label="创建人"
                  align="center"
                  prop="createBy"
                >
                    <template #default="scope">
                        {{ scope.row.createBy || '-' }}
                    </template>
                </el-table-column>
                <el-table-column
                  v-if="getColumnVisibility(7)"
                  label="创建时间"
                  align="center"
                  prop="createTime"
                  width="160"
                  sortable="custom"
                  :sort-orders="['descending', 'ascending']"
                >
                    <template #default="scope">
                        <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}') }}</span>
                    </template>
                </el-table-column>
            </el-table>
        </div>
    </div>
</template>

<script setup name="RoleTable">
    import {
        addKnowledgeBase,
        getRerank,
        getTextEmbedding,
        updateKnowledgeBase,
        delKnowledgeBase,
        getKnowledgeBase,
        getRole,
        updateKnowledgeBaseRole,
        changeKnowledgeValid
    } from '@/api/kmc/knowledgeBase/knowledgeBase.js';
    const route = useRoute();
    const router = useRouter();
    const { proxy } = getCurrentInstance();
    const { sys_normal_disable } = proxy.useDict('sys_normal_disable');

    const roleList = ref([]);
    const loading = ref(true);
    const total = ref(0);
    const dateRange = ref([]);
    const kmcId = route.params.kbId;
    const selectedRoleIds = ref([]);
    const isInitializing = ref(true); // 新增：初始化标志位
    const defaultSort = ref({ prop: 'createTime', order: 'descending' });

    // 列显隐信息
    const columns = ref([
        { key: 1, label: '编号', visible: true },
        { key: 2, label: '角色名称', visible: true },
        { key: 3, label: '权限字符', visible: true },
        { key: 4, label: '显示顺序', visible: true },
        { key: 5, label: '状态', visible: true },
        { key: 6, label: '创建人', visible: true },
        { key: 7, label: '创建时间', visible: true }
    ]);
    const getColumnVisibility = (key) => {
        const column = columns.value.find((col) => col.key === key);
        // 如果没有找到对应列配置，默认显示
        if (!column) return true;
        // 如果找到对应列配置，根据visible属性来控制显示
        return column.visible;
    };

    const handleSwitchUpdate = (roleId, value) => {
        if (isInitializing.value) return;

        console.log('switch 更新:', roleId, value);

        if (value === '0') {
            // 开启
            if (!selectedRoleIds.value.includes(roleId)) {
                selectedRoleIds.value.push(roleId);
            }
        } else {
            // 关闭
            selectedRoleIds.value = selectedRoleIds.value.filter((id) => id !== roleId);
        }
        handleStatusChange();
    };

    /** 查询图谱角色列表 */
    function getList() {
        loading.value = true;
        getRole(kmcId).then((response) => {
            loading.value = false;
            roleList.value = response.data.roleList;
            // 开始初始化
            isInitializing.value = true;
            // 直接初始化 selectedRoleIds
            selectedRoleIds.value = response.data.knowledgeRoleList.map((item) => item.roleId);
            nextTick(() => {
                isInitializing.value = false;
            });
        });
    }

    /** 角色状态修改 */
    function handleStatusChange() {
        updateKnowledgeBaseRole({
            knowledgeId: kmcId,
            roleIds: selectedRoleIds.value.join(',')
        });
    }
    getList();
</script>

<style scoped lang="scss">
    .app-container {
        .pagecont-bottom {
            .header-left {
                display: flex;
                align-items: center;
                .blue-bar {
                    background-color: var(--qt-title-marker-color);
                    width: var(--qt-title-marker-width);
                    height: var(--qt-title-marker-height);
                    margin-right: 10px;
                    border-radius: var(--qt-title-marker-radius);
                }
            }
            height: 100%;
        }
    }
</style>
