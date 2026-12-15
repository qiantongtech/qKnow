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
  @file src/views/kb/bot/build/components/nodeConfig/loopConfigForm.vue
  @description Implements the kb bot build components nodeConfig loopConfigForm view and its page interactions.
  @author chuhongen
  @created 2026-05-07
-->

<template>
    <div class="loop-config-panel">
        <div class="loop-config-title node-config-section-title">循环设置</div>
        <el-form label-position="top" size="default">
            <div class="loop-settings-grid">
                <div class="loop-settings-item">
                    <div class="loop-settings-label">循环变量</div>
                    <el-input
                      :model-value="itemAlias"
                      placeholder="例如：item"
                      @update:model-value="emitField('itemAlias', $event)"
                    />
                </div>
                <div class="loop-settings-item">
                    <div class="loop-settings-label">最大迭代次数</div>
                    <el-input-number
                      :model-value="maxIterations"
                      :min="1"
                      :max="999"
                      controls-position="right"
                      @update:model-value="emitField('maxIterations', $event)"
                      class="input-number-size"
                    />
                </div>
            </div>
        </el-form>
    </div>
</template>

<script setup>
    defineProps({
        itemAlias: {
            type: String,
            default: ''
        },
        maxIterations: {
            type: Number,
            default: 1
        }
    });

    const emit = defineEmits(['updateField']);

    function emitField(field, value) {
        emit('updateField', { field, value });
    }
</script>

<style scoped lang="scss">
    .loop-config-panel {
        display: flex;
        flex-direction: column;
        gap: var(--qt-space-4);
    }

    .loop-settings-grid {
        display: grid;
        grid-template-columns: repeat(2, minmax(0, 1fr));
        gap: var(--qt-space-3);
    }
    .loop-settings-item {
        display: flex;
        flex-direction: column;
        gap: var(--qt-space-2);
    }
    .loop-settings-label {
        font-size: 12px;
        font-weight: 600;
        color: #374151;
    }
</style>

<style scoped>
.input-number-size {
  width: 100%;
}
</style>
