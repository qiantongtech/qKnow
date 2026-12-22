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
  @file src/views/kb/bot/build/components/nodeConfig/conditionConfigForm.vue
  @description Implements the kb bot build components nodeConfig conditionConfigForm view and its page interactions.
  @author chuhongen
  @created 2026-05-07
-->

<template>
    <div class="condition-editor">
        <div class="condition-editor-header">
            <div>
                <div class="condition-editor-title node-config-section-title">分支条件</div>
                <div class="condition-editor-tip">
                    每个分支右侧都有独立连接点，最后一个分支固定为 ELSE。
                </div>
            </div>
            <el-button link type="primary" @click="$emit('addCase')">新增分支</el-button>
        </div>

        <div v-for="(caseItem, index) in cases" :key="caseItem.id" class="condition-case-card">
            <div class="condition-case-header">
                <div class="condition-case-title">
                    <span>{{ getCaseLabel(index) }}</span>
                    <span class="condition-case-tag">{{
                        getBranchLabel(index, cases.length)
                    }}</span>
                </div>
                <el-button
                  v-if="!caseItem.isElse"
                  link
                  type="danger"
                  icon="Delete"
                  @click="$emit('removeCase', caseItem.id)"
                >
                    删除
                </el-button>
            </div>

            <el-input
              v-if="!caseItem.isElse"
              :model-value="caseItem.expression"
              placeholder="例如：变量 > 10"
              @update:model-value="$emit('updateCase', { id: caseItem.id, expression: $event })"
            />
            <div v-else class="condition-case-placeholder">未命中以上条件时，进入该兜底分支。</div>
        </div>
    </div>
</template>

<script setup>
    defineProps({
        cases: {
            type: Array,
            default: () => []
        }
    });

    defineEmits(['addCase', 'removeCase', 'updateCase']);

    function getCaseLabel(index) {
        return `CASE ${index + 1}`;
    }

    function getBranchLabel(index, total) {
        if (index === 0) return 'IF';
        if (index === total - 1) return 'ELSE';
        return 'ELIF';
    }
</script>

<style scoped lang="scss">
    .condition-editor {
        display: flex;
        flex-direction: column;
        gap: var(--qt-space-3);
    }
    .condition-editor-header {
        display: flex;
        align-items: flex-start;
        justify-content: space-between;
        gap: var(--qt-space-3);
        margin-bottom: var(--qt-space-1);
    }
    .condition-editor-title {
        font-size: var(--qt-font-size-base);
        font-weight: var(--qt-font-weight-regular);
        color: #111827;
    }
    .condition-editor-tip {
        margin-top: var(--qt-space-1);
        font-size: 12px;
        line-height: 1.5;
        color: #6b7280;
    }
    .condition-case-card {
        padding: var(--qt-space-3);
        border: 1px solid #e5e7eb;
        border-radius: 12px;
        background-color: #f9fafb;
    }
    .condition-case-header {
        display: flex;
        align-items: center;
        justify-content: space-between;
        gap: var(--qt-space-3);
        margin-bottom: 10px;
    }
    .condition-case-title {
        display: flex;
        align-items: center;
        gap: var(--qt-space-2);
        font-size: 13px;
        font-weight: 600;
        color: #111827;
    }
    .condition-case-tag {
        padding: 2px var(--qt-space-2);
        border-radius: 999px;
        background-color: #eff6ff;
        color: #2563eb;
        font-size: 11px;
        font-weight: var(--qt-font-weight-bold);
    }
    .condition-case-placeholder {
        padding: 10px var(--qt-space-3);
        border-radius: 8px;
        background-color: var(--qt-surface-background);
        color: #6b7280;
        font-size: 12px;
        line-height: 1.6;
    }
</style>
