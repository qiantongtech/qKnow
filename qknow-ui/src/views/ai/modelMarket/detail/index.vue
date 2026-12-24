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
  @file src/views/ai/modelMarket/detail/index.vue
  @description Implements the ai modelMarket detail index view and its page interactions.
  @author chuhongen
  @created 2026-04-29
-->

<template>
    <div ref="app-container" class="app-container complex-detail-page">
        <qt-detail-info
            :data="detailData"
            :header="{
                idKey: 'id',
                nameKey: 'name',
                statusKey: modelDetail.status == null ? undefined : 'status',
                statusOptions,
                routerBack: false
            }"
            :items="detailItems"
            :default-span="8"
            mode="free"
            @back="handleReturn"
        />

        <div class="pagecont-bottom">
            <el-tabs v-model="activeName" class="demo-tabs">
                <el-tab-pane
                  v-for="item in platformKeyList"
                  :key="item.id"
                  :label="item.name"
                  :name="item.id"
                ></el-tab-pane>
            </el-tabs>
            <model-table v-if="activeName !== ''" :keyId="activeName" />
        </div>
    </div>
</template>

<script setup name="ModelMarketDetail">
    import { computed, getCurrentInstance, ref, watch } from 'vue';

    import { useRoute } from 'vue-router';

    import { listByPlatform, getByPlatform } from '@/api/ai/modelMarket/key.js';
    import { modelPlatforms, statusOptions } from '../modelOptions';
    import ModelTable from './modelTable.vue';

    const { proxy } = getCurrentInstance();
    const { ai_model_platform } = proxy.useDict('ai_model_platform');

    const activeName = ref('');
    const platformKeyList = ref([]);
    const modelDetail = ref({});
    const route = useRoute();
    const detailData = computed(() => {
        const detail = { ...modelDetail.value };
        const firstKey = platformKeyList.value[0];
        for (const field of ['id', 'createBy', 'creatorId', 'createTime', 'updateBy', 'updateTime']) {
            detail[field] ??= firstKey?.[field];
        }
        return detail;
    });
    const detailItems = computed(() => [
        { key: 'platform', label: '模型提供方', dictOptions: modelPlatforms(ai_model_platform.value) },
        { label: '支持语言', value: modelDetail.value.language || '中/英文' },
        { key: 'createBy', label: '创建人' },
        { key: 'description', label: '描述', span: 24, className: 'mt2' },
        { key: 'createTime', label: '创建时间', type: 'time', className: 'mt2' },
        { key: 'updateBy', label: '更新人', className: 'mt2' },
        { key: 'updateTime', label: '更新时间', type: 'time', className: 'mt2' }
    ]);
    let requestVersion = 0;

    // 平台切换或刷新时重新读取详情，空密钥列表也保留完整的详情信息区。
    watch(
        () => route.query.platform,
        async (platform) => {
            const version = ++requestVersion;
            modelDetail.value = {};
            platformKeyList.value = [];
            activeName.value = '';
            if (!platform) return;
            const [keys, detail] = await Promise.allSettled([
                listByPlatform(platform),
                getByPlatform(platform)
            ]);
            if (version !== requestVersion) return;
            if (keys.status === 'fulfilled') {
                platformKeyList.value = keys.value.data || [];
                activeName.value = platformKeyList.value[0]?.id ?? '';
            }
            if (detail.status === 'fulfilled') modelDetail.value = detail.value.data || {};
        },
        { immediate: true }
    );

    function handleReturn() {
        proxy.$tab.closeOpenPage({
            path: route.path.includes('/system/ai/myModel/')
                ? '/system/ai/myModel'
                : '/system/ai/modelMarket'
        });
    }
</script>
