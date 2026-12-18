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
    <div class="app-container">
        <qt-wrap :columns="columns" :table-ref="tableRef">
            <template #search>
                <qt-search-bar
                    :items="searchItems"
                    :params="queryParams"
                    :visible-count="4"
                    @query="handleQuery"
                    @reset="resetQuery"
                />
            </template>
            <qt-table
                ref="tableRef"
                :columns="columns"
                :data="pageRows"
                :loading="loading"
                :total="filteredRows.length"
                :refresh="getList"
                v-model:page="queryParams.pageNum"
                v-model:limit="queryParams.pageSize"
                stripe
                row-key="roleId"
                :default-sort="{ prop: 'createTime', order: 'descending' }"
                @sort-change="handleSortChange"
            >
                <template #roleName="{ row }">
                    <el-button
                        type="primary"
                        link
                        @click="detailRef.show({ ...row, id: row.roleId })"
                    >
                        {{ row.roleName || '-' }}
                    </el-button>
                </template>
                <template #authorized="{ row }">
                    <el-switch
                        :model-value="selectedRoleIds.includes(String(row.roleId))"
                        :loading="savingRoleId === String(row.roleId)"
                        :disabled="saving || loading"
                        @change="handleSwitchUpdate(row, $event)"
                    />
                </template>
            </qt-table>
        </qt-wrap>
        <qt-record-detail
            :key="route.params.kbId"
            ref="detailRef"
            title="角色详情"
            :fields="detailFields"
        />
    </div>
</template>

<script setup name="RoleTable">
    import { computed, getCurrentInstance, reactive, ref, watch } from 'vue';
    import { useRoute } from 'vue-router';
    import { getRole, updateKnowledgeBaseRole } from '@/api/kmc/knowledgeBase/knowledgeBase';
    import QtRecordDetail from '@/components/QtRecordDetail/index.vue';

    const route = useRoute();
    const { proxy } = getCurrentInstance();
    const tableRef = ref(null);
    const detailRef = ref(null);
    const roleList = ref([]);
    const selectedRoleIds = ref([]);
    const loading = ref(false);
    const saving = ref(false);
    const savingRoleId = ref('');
    let version = 0;
    const queryParams = reactive({ roleName: '', roleKey: '', pageNum: 1, pageSize: 10 });
    const sort = reactive({ prop: 'createTime', order: 'descending' });
    const searchItems = [
        {
            label: '角色名称',
            prop: 'roleName',
            component: { is: 'input', placeholder: '请输入角色名称', class: 'el-form-input-width' }
        },
        {
            label: '权限字符',
            prop: 'roleKey',
            component: { is: 'input', placeholder: '请输入权限字符', class: 'el-form-input-width' }
        }
    ];
    const columns = ref([
        {
            label: '编号',
            prop: 'roleId',
            width: 60,
            minWidth: 60,
            align: 'center',
            sortable: 'custom'
        },
        { label: '角色名称', prop: 'roleName', slot: 'roleName', minWidth: 300, align: 'left' },
        {
            label: '权限字符',
            prop: 'roleKey',
            minWidth: 180,
            align: 'left',
            showOverflowTooltip: true
        },
        { label: '显示顺序', prop: 'roleSort', width: 100, minWidth: 100, align: 'center' },
        { label: '已授权', slot: 'authorized', width: 100, minWidth: 100, align: 'center' },
        { label: '创建人', prop: 'createBy', width: 80, minWidth: 80, align: 'center' },
        {
            label: '创建时间',
            prop: 'createTime',
            minWidth: 150,
            date: '{y}-{m}-{d} {h}:{i}',
            align: 'center',
            sortable: 'custom'
        }
    ]);
    const detailFields = [
        { key: 'roleId', label: '编号' },
        { key: 'roleName', label: '角色名称' },
        { key: 'roleKey', label: '权限字符' },
        { key: 'roleSort', label: '显示顺序' }
    ];
    const filteredRows = computed(() => {
        const name = String(queryParams.roleName || '')
            .trim()
            .toLowerCase();
        const key = String(queryParams.roleKey || '')
            .trim()
            .toLowerCase();
        const rows = roleList.value.filter(
            (row) =>
                String(row.roleName || '')
                    .toLowerCase()
                    .includes(name) &&
                String(row.roleKey || '')
                    .toLowerCase()
                    .includes(key)
        );
        const direction = sort.order === 'ascending' ? 1 : -1;
        return rows.sort((a, b) => {
            if (sort.prop === 'createTime')
                return (
                    direction *
                    (new Date(a.createTime || 0).getTime() - new Date(b.createTime || 0).getTime())
                );
            return direction * (Number(a[sort.prop] || 0) - Number(b[sort.prop] || 0));
        });
    });
    const pageRows = computed(() =>
        filteredRows.value.slice(
            (queryParams.pageNum - 1) * queryParams.pageSize,
            queryParams.pageNum * queryParams.pageSize
        )
    );

    async function getList() {
        const current = ++version;
        const kbId = route.params.kbId;
        if (!kbId) return;
        loading.value = true;
        try {
            const response = await getRole(kbId);
            if (current !== version) return;
            roleList.value = response.data.roleList || [];
            selectedRoleIds.value = response.data.knowledgeRoleList.map((row) =>
                String(row.roleId)
            );
            queryParams.pageNum = Math.min(
                queryParams.pageNum,
                Math.max(1, Math.ceil(filteredRows.value.length / queryParams.pageSize))
            );
        } catch {
            if (current === version) {
                roleList.value = [];
                selectedRoleIds.value = [];
            }
        } finally {
            if (current === version) loading.value = false;
        }
    }
    function handleQuery() {
        queryParams.pageNum = 1;
    }
    function resetQuery() {
        queryParams.roleName = '';
        queryParams.roleKey = '';
        handleQuery();
    }
    function handleSortChange({ prop, order }) {
        sort.prop = order ? prop : 'createTime';
        sort.order = order || 'descending';
        handleQuery();
    }
    async function handleSwitchUpdate(row, enabled) {
        if (saving.value || loading.value) return;
        const current = version;
        const knowledgeId = route.params.kbId;
        const roleId = String(row.roleId);
        const nextIds = enabled
            ? [...new Set([...selectedRoleIds.value, roleId])]
            : selectedRoleIds.value.filter((id) => id !== roleId);
        saving.value = true;
        savingRoleId.value = roleId;
        try {
            await updateKnowledgeBaseRole({ knowledgeId, roleIds: nextIds.join(',') });
            if (current === version) {
                selectedRoleIds.value = nextIds;
                proxy.$modal.msgSuccess('权限设置已保存');
            }
        } catch {
            // 保留原授权状态，错误由请求层提示。
        } finally {
            saving.value = false;
            savingRoleId.value = '';
        }
    }
    watch(
        () => route.params.kbId,
        () => {
            roleList.value = [];
            selectedRoleIds.value = [];
            queryParams.pageNum = 1;
            getList();
        },
        { immediate: true }
    );
</script>
