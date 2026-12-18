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
  @file src/views/kmc/knowledgeSegment/detail/index.vue
  @description Implements the kmc knowledgeSegment detail index view and its page interactions.
  @author chuhongen
  @created 2026-05-07
-->

<!-- 复杂详情路由模板
    {
        path: '/kmc/knowledgeSegment',
        component: Layout,
        redirect: 'knowledgeSegment',
        hidden: true,
        children: [
            {
                path: 'knowledgeSegmentDetail',
                component: () => import('@/views/kmc/knowledgeSegment/detail/index.vue'),
                name: 'tree',
                meta: { title: '文件分段详情', activeMenu: '/kmc/knowledgeSegment'  }
            }
        ]
    }
 -->

<template>
    <div v-loading="loading" class="app-container complex-detail-page">
        <qt-detail-info
            :data="record"
            :header="{
                idKey: 'id',
                nameKey: 'documentName',
                statusKey: 'syncStatus',
                statusOptions: sync_status,
                routerBack: false
            }"
            :items="detailItems"
            mode="free"
            @back="back"
        />
        <div class="pagecont-bottom">
            <el-tabs v-model="activeTab">
                <el-tab-pane label="分段内容" name="content">
                    <div class="segment-text">{{ record.content ?? '-' }}</div>
                </el-tab-pane>
                <el-tab-pane
                    v-if="record.answer != null && record.answer !== ''"
                    label="答案"
                    name="answer"
                >
                    <div class="segment-text">{{ record.answer }}</div>
                </el-tab-pane>
                <el-tab-pane label="检索信息" name="retrieval">
                    <el-descriptions :column="1" border>
                        <el-descriptions-item label="关键词">
                            {{ keywordText }}
                        </el-descriptions-item>
                        <el-descriptions-item label="访问次数">
                            {{ record.hitCount ?? '-' }}
                        </el-descriptions-item>
                        <el-descriptions-item label="备注">
                            {{ record.remark ?? '-' }}
                        </el-descriptions-item>
                    </el-descriptions>
                </el-tab-pane>
            </el-tabs>
        </div>
    </div>
</template>

<script setup name="KnowledgeSegmentDetail">
    import { computed, getCurrentInstance, ref, watch } from 'vue';
    import { useRoute } from 'vue-router';
    import { getKnowledgeSegment } from '@/api/kmc/knowledgeSegment/knowledgeSegment';
    import { selectList } from '@/api/kmc/kmcDocument/kmcDocument';

    const { proxy } = getCurrentInstance();
    const route = useRoute();
    const { sync_status } = proxy.useDict('sync_status');
    const record = ref({});
    const document = ref({});
    const loading = ref(false);
    const activeTab = ref('content');
    let version = 0;
    const detailItems = [
        { label: '所属文件', key: 'documentName' },
        { label: '内容长度', key: 'wordCount' },
        { label: '访问次数', key: 'hitCount' },
        { label: '分段内容', key: 'content', span: 24, className: 'mt2 mb2' },
        { label: '创建人', key: 'createBy', span: 6 },
        { label: '创建时间', key: 'createTime', type: 'time', span: 6 },
        { label: '更新人', key: 'updateBy', span: 6 },
        { label: '更新时间', key: 'updateTime', type: 'time', span: 6 }
    ];
    const keywordText = computed(() => {
        const value = record.value.keywords;
        if (!value) return '-';
        try {
            const keywords = JSON.parse(value);
            return Array.isArray(keywords) ? keywords.join('、') || '-' : value;
        } catch {
            return value;
        }
    });
    function back() {
        const documentId = document.value.id || route.query.documentId;
        proxy.$tab.closeOpenPage({
            path:
                '/kmc/' +
                route.params.kbId +
                (documentId ? '/knowledgeSegment/index' : '/kmcDocument'),
            query: documentId
                ? { id: documentId, mode: document.value.docForm || route.query.mode }
                : {}
        });
    }
    watch(
        () => [route.params.kbId, route.query.id],
        async ([kbId, id]) => {
            const current = ++version;
            record.value = {};
            document.value = {};
            activeTab.value = 'content';
            loading.value = false;
            if (!kbId || !id) return;
            loading.value = true;
            try {
                const response = await getKnowledgeSegment(id);
                if (current !== version) return;
                const documents = await selectList();
                if (current !== version) return;
                const matched = documents.data.find(
                    (item) =>
                        String(item.id) === String(response.data?.documentId) &&
                        String(item.knowledgeBaseId) === String(kbId)
                );
                if (!matched) {
                    proxy.$modal.msgWarning('分段不属于当前知识库或已不存在');
                    return;
                }
                document.value = { ...matched };
                record.value = { ...response.data };
            } catch {
                // 请求层统一提示异常。
            } finally {
                if (current === version) loading.value = false;
            }
        },
        { immediate: true }
    );
</script>

<style scoped>
    .segment-text {
        white-space: pre-wrap;
        overflow-wrap: anywhere;
        line-height: 1.8;
    }
</style>
