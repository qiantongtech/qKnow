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
  @file src/views/kb/mcp/detail/index.vue
  @description Implements the kb mcp detail index view and its page interactions.
  @author fangbiao
  @created 2026-07-30
-->

<template>
    <div ref="app-container" class="app-container complex-detail-page">
        <qt-detail-info
            :data="mcpConfigDetail"
            :header="{
                idKey: 'id',
                nameKey: 'name',
                statusKey: 'status',
                statusOptions: bot_mcp_status,
                routerBack: false
            }"
            :items="detailItems"
            :default-span="8"
            mode="free"
            @back="handleReturn"
        />

        <div class="pagecont-bottom">
            <el-tabs v-model="activeName" class="demo-tabs">
                <el-tab-pane label="工具" name="1">
                    <mcp-tool-list
                        v-if="mcpConfigDetail.id"
                        :key="mcpConfigDetail.id"
                        :mcpId="mcpConfigDetail.id"
                    ></mcp-tool-list>
                </el-tab-pane>
            </el-tabs>
        </div>
    </div>
</template>

<script setup>
    import { computed, ref, watch, getCurrentInstance } from 'vue';
    import { useRoute } from 'vue-router';
    import { getMcpConfig } from '@/api/kb/mcp/mcpConfig';
    import McpToolList from './mcpToolList.vue';

    const { proxy } = getCurrentInstance();
    const route = useRoute();
    const mcpConfigDetail = ref({});
    const { bot_mcp_type, bot_mcp_status } = proxy.useDict('bot_mcp_type', 'bot_mcp_status');
    const detailItems = computed(() => [
        { key: 'name', label: '名称' },
        { key: 'type', label: '类型', dictOptions: bot_mcp_type.value },
        { key: 'status', label: '状态', dictOptions: bot_mcp_status.value },
        { key: 'description', label: '描述', span: 24, className: 'mt2 mb2' },
        { key: 'url', label: 'URL' },
        { key: 'command', label: '命令' },
        { key: 'createBy', label: '创建人' },
        { key: 'createTime', label: '创建时间', type: 'time' },
        { key: 'updateBy', label: '更新人' },
        { key: 'updateTime', label: '更新时间', type: 'time' }
    ]);
    const activeName = ref('1');
    let requestVersion = 0;
    watch(
        () => route.query.id,
        async (id) => {
            const version = ++requestVersion;
            mcpConfigDetail.value = {};
            if (!id) return;
            try {
                const response = await getMcpConfig(id);
                if (version === requestVersion) mcpConfigDetail.value = response.data;
            } catch {
                /* Errors are displayed by the shared request handler. */
            }
        },
        { immediate: true }
    );
    function handleReturn() {
        proxy.$tab.closeOpenPage({ path: '/kb/mcp' });
    }
</script>
