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
  @file src/views/system/developing/index.vue
  @description Implements the system developing index view and its page interactions.
  @author chuhongen
  @created 2026-04-27
-->

<template>
    <div class="app-container">
        <div class="empty-bg">
            <div class="empty-content">
                <img
                  src="@/assets/common/images/empty-state/no-data.png"
                  alt="功能开发中"
                  class="empty-image"
                />
                <p class="empty-text">功能开发中</p>
            </div>
        </div>
    </div>
</template>

<script setup>
    // 无需逻辑，仅展示组件
</script>

<style scoped>
    .empty-bg {
        display: flex;
        justify-content: center;
        align-items: center;
        height: calc(100vh - 124px);
        padding: 40px 0;
        background-color: var(--qt-surface-background);
    }

    .empty-content {
        text-align: center;
    }

    .empty-image {
        max-width: 300px;
        width: 100%;
        height: auto;
        margin-bottom: var(--qt-space-4);
    }

    .empty-text {
        font-size: 18px;
        color: #666;
    }
</style>
