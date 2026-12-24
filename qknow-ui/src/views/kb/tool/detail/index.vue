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
        >
            <template #categoryName>
                <qt-category-tag :name="toolDetail.categoryName" />
            </template>
            <template #tags>
                <qt-tag-group :items="toolTags" type="none" align="left" />
            </template>
        </qt-detail-info>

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
    import { computed, ref, watch, getCurrentInstance } from 'vue';
    import { useRoute } from 'vue-router';
    import { getTool } from '@/api/kb/tool/tool';
    import { getToolCategory } from '@/api/kb/tool/toolCategory';
    import Method from './method.vue';

    const { proxy } = getCurrentInstance();
    const route = useRoute();
    const toolDetail = ref({});
    const statusOptions = [
        { label: '正常', value: 1 },
        { label: '停用', value: 0 }
    ];
    const detailItems = [
        { key: 'categoryName', label: '工具分类', slot: 'categoryName' },
        { key: 'tags', label: '标签', slot: 'tags', span: 16 },
        { key: 'description', label: '描述', span: 24, className: 'mt2 mb2' },
        { key: 'createBy', label: '创建人', span: 8 },
        { key: 'createTime', label: '创建时间', type: 'time', span: 8 },
        { key: 'updateTime', label: '更新时间', type: 'time', span: 8 }
    ];
    const toolTags = computed(() => {
        const value = toolDetail.value.tags;
        if (!value) return [];
        try {
            const tags = Array.isArray(value) ? value : JSON.parse(value);
            if (!Array.isArray(tags)) return [];
            return tags
                .map((tag) => (typeof tag === 'string' ? tag : tag?.name || tag?.label))
                .filter(Boolean);
        } catch {
            return [];
        }
    });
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
                if (version !== requestVersion) return;
                const detail = response.data || {};
                toolDetail.value = detail;
                // 详情接口未提供分类名称时，按分类编号补充展示数据。
                if (detail.categoryName || detail.categoryId == null) return;
                const category = await getToolCategory(detail.categoryId);
                if (version === requestVersion) {
                    toolDetail.value.categoryName = category.data?.name || '';
                }
            } catch {
                /* Errors are displayed by the shared request handler. */
            }
        },
        { immediate: true }
    );
    function handleReturn() {
        proxy.$tab.closeOpenPage({ path: '/kb/tool/tool' });
    }
</script>
