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
  @file src/views/kb/bot/detail/index.vue
  @description Implements the kb bot detail index view and its page interactions.
  @author chuhongen
  @created 2026-05-07
-->

<template>
    <div ref="app-container" class="app-container complex-detail-page">
        <qt-detail-info
            :data="bot"
            :header="{
                idKey: 'id',
                nameKey: 'name',
                typeKey: 'builtinFlag',
                typeOptions: sys_is_or_not,
                routerBack: false
            }"
            :items="detailItems"
            :default-span="8"
            mode="free"
            @back="handleReturn"
        />

        <div class="pagecont-bottom">
            <el-tabs v-model="activeName" class="demo-tabs">
                <el-tab-pane label="访问密钥" name="apiKey">
                    <bot-api-key-table
                        v-if="bot.id && activeName === 'apiKey'"
                        :key="bot.id"
                        :botId="bot.id"
                        ref="botApuKeyTable"
                        @changed="refreshBot"
                    ></bot-api-key-table>
                </el-tab-pane>
                <el-tab-pane label="执行日志" name="log">
                    <bot-log-table
                        v-if="bot.id && activeName === 'log'"
                        :key="bot.id"
                        :botId="bot.id"
                    ></bot-log-table>
                </el-tab-pane>
            </el-tabs>
        </div>
    </div>
</template>

<script setup>
    import { computed, ref, watch, getCurrentInstance } from 'vue';
    import { useRoute } from 'vue-router';
    import { getBot } from '@/api/kb/bot/bot';
    import BotLogTable from './botLogTable.vue';
    import BotApiKeyTable from './botApiKeyTable.vue';

    const { proxy } = getCurrentInstance();
    const route = useRoute();
    const bot = ref({});
    const { kg_bot_type, sys_is_or_not } = proxy.useDict('kg_bot_type', 'sys_is_or_not');
    const detailItems = computed(() => [
        { key: 'type', label: '类型', dictOptions: kg_bot_type.value },
        { key: 'nodeNum', label: Number(bot.value.type) === 2 ? '工具数' : '节点数' },
        { key: 'apiKeyNum', label: '密钥数' },
        { key: 'description', label: '描述', span: 24, className: 'mt2 mb2' },
        { key: 'createBy', label: '创建人', span: 8 },
        { key: 'createTime', label: '创建时间', type: 'time', span: 8 },
        { key: 'updateTime', label: '更新时间', type: 'time', span: 8 }
    ]);
    const activeName = ref('apiKey');
    let requestVersion = 0;
    watch(
        () => route.query.botId,
        (id) => {
            bot.value = {};
            refreshBot(id);
        },
        { immediate: true }
    );
    /** 加载详情，并在密钥新增或删除后更新统计。 */
    async function refreshBot(id) {
        const version = ++requestVersion;
        if (!id) return;
        try {
            const response = await getBot(id);
            if (version === requestVersion) bot.value = response.data ?? {};
        } catch {
            /* 接口异常由统一拦截器提示。 */
        }
    }

    function handleReturn() {
        const storedType = Number(bot.value.type);
        const type =
            bot.value.type != null && [0, 1, 2, 3].includes(storedType)
                ? storedType
                : route.path.includes('chatflow')
                  ? 1
                  : route.path.includes('agent')
                    ? 2
                    : 0;
        const page = type === 0 ? 'workflow' : type === 1 ? 'chatflow' : 'agent';
        proxy.$tab.closeOpenPage({ path: '/kb/bot/' + page, query: { botType: type } });
    }
</script>
