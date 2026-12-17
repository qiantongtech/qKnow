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
  @file src/views/kb/tool/detail/index.vue
  @description Implements the kb tool detail index view and its page interactions.
  @author chuhongen
  @created 2026-05-07
-->

<template>
    <div ref="app-container" class="app-container complex-detail-page">
        <qt-detail-info
            :data="toolDetail"
            :header="{
                idKey: 'id',
                nameKey: 'name',
                statusKey: 'status',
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
                <el-tab-pane label="工具方法" name="1">
                    <method
                        v-if="toolDetail.id"
                        :key="toolDetail.id"
                        :toolId="toolDetail.id"
                    ></method>
                </el-tab-pane>
            </el-tabs>
        </div>
    </div>
</template>

<script setup>
    import { ref, watch, getCurrentInstance } from 'vue';
    import { useRoute } from 'vue-router';
    import { getTool } from '@/api/kb/tool/tool';
    import Method from './method.vue';

    const { proxy } = getCurrentInstance();
    const route = useRoute();
    const toolDetail = ref({});
    const statusOptions = [
        { label: '正常', value: 1 },
        { label: '停用', value: 0 }
    ];
    const detailItems = [
        { key: 'name', label: '名称' },
        { key: 'categoryName', label: '分类' },
        { key: 'status', label: '状态', dictOptions: statusOptions },
        { key: 'description', label: '描述', span: 24, className: 'mt2 mb2' },
        { key: 'createBy', label: '创建人', span: 8 },
        { key: 'createTime', label: '创建时间', type: 'time', span: 16 },
        { key: 'updateBy', label: '更新人', span: 16 },
        { key: 'updateTime', label: '更新时间', type: 'time', span: 8 }
    ];
    const activeName = ref('1');
    let requestVersion = 0;
    watch(
        () => route.query.id,
        async (id) => {
            const version = ++requestVersion;
            toolDetail.value = {};
            if (!id) return;
            try {
                const response = await getTool(id);
                if (version === requestVersion) toolDetail.value = response.data;
            } catch {
                /* Errors are displayed by the shared request handler. */
            }
        },
        { immediate: true }
    );
    function handleReturn() {
        proxy.$tab.closeOpenPage({ path: '/kb/tool' });
    }
</script>
