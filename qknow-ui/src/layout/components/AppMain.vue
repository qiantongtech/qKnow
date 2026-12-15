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
  @file src/layout/components/AppMain.vue
  @description Renders the components application layout.
  @author guchunxiao
  @created 2025-05-26
-->

<!-- eslint-disable vue/require-toggle-inside-transition -->
<template>
    <section class="app-main">
        <router-view v-slot="{ Component, route }">
            <transition name="fade-transform" mode="out-in">
                <div class="app-main-inner">
                    <keep-alive :include="tagsViewStore.cachedViews">
                        <component v-if="!route.meta.link" :key="route.path" :is="Component" />
                    </keep-alive>
                </div>
            </transition>
        </router-view>
        <iframe-toggle />
    </section>
</template>

<script setup>
    import iframeToggle from './IframeToggle/index';
import useTagsViewStore from '@/store/system/tagsView';

    const tagsViewStore = useTagsViewStore();
</script>

<style lang="scss" scoped>
    .app-main {
        background-color: var(--qt-page-background);
        width: 100%;
        height: 100%;
        overflow: hidden;
        .app-main-inner {
            position: relative;
            width: 100%;
            height: 100%;
            overflow: hidden auto;
        }
    }

    .fixed-header + .app-main {
        padding-top: 60px;
    }

    .has-tags-view {
        .app-main {
            /* 84 = navbar + tags-view = 60 + 34 */
            min-height: calc(100% - 94px);
        }

        .fixed-header + .app-main {
            padding-top: 94px;
        }
    }
</style>

<!-- 弹窗打开时的布局补偿和滚动条样式作用于全站。 -->
<style lang="scss">
    // fix css style bug in open el-dialog
    .el-popup-parent--hidden {
        .fixed-header {
            padding-right: 6px;
        }
    }

    ::-webkit-scrollbar {
        width: 6px;
        height: 6px;
    }

    ::-webkit-scrollbar-track {
        background-color: #f1f1f1;
    }

    ::-webkit-scrollbar-thumb {
        background-color: #c0c0c0;
        border-radius: 3px;
    }
</style>
