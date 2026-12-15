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
  @file src/views/kb/bot/build/components/overflowTooltipLabel.vue
  @description Implements the kb bot build components overflowTooltipLabel view and its page interactions.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
    <el-tooltip :content="text" placement="top" :disabled="!isOverflowing || !text">
        <span ref="labelRef" class="debug-overflow-tooltip-label">
            {{ text }}
        </span>
    </el-tooltip>
</template>

<script setup>
    import { nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue';

    const props = defineProps({
        text: {
            type: String,
            default: ''
        }
    });

    const labelRef = ref(null);
    const isOverflowing = ref(false);
    let resizeObserver = null;

    function updateOverflowState() {
        const labelElement = labelRef.value;

        isOverflowing.value = Boolean(
            labelElement && labelElement.scrollWidth > labelElement.clientWidth
        );
    }

    function observeLabelSize() {
        if (resizeObserver || typeof ResizeObserver === 'undefined') {
            return;
        }

        resizeObserver = new ResizeObserver(() => {
            updateOverflowState();
        });

        if (labelRef.value) {
            resizeObserver.observe(labelRef.value);
        }
    }

    onMounted(() => {
        observeLabelSize();
        nextTick(() => {
            updateOverflowState();
        });
    });

    watch(
        () => props.text,
        () => {
            nextTick(() => {
                updateOverflowState();
            });
        },
        {
            immediate: true
        }
    );

    onBeforeUnmount(() => {
        resizeObserver?.disconnect();
        resizeObserver = null;
    });
</script>

<style scoped lang="scss">
    .debug-overflow-tooltip-label {
        display: block;
        width: 100%;
        min-width: 0;
        overflow: hidden;
        white-space: nowrap;
        text-overflow: ellipsis;
        text-align: right;
    }
</style>
