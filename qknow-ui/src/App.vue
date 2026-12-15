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
  @file src/App.vue
  @description Defines App project behavior.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
    <!-- 页面内容 -->
    <el-watermark
      v-if="watermarkText"
      :font="config.font"
      :content="watermarkText"
      :gap="[200, 150]"
      :width="120"
      :height="80"
      class="watermark"
    >
        <router-view />
    </el-watermark>
    <router-view v-else />
</template>

<script setup>
    import { useRoute } from 'vue-router';
import { alertEffects } from 'element-plus';

import useSettingsStore from '@/store/system/settings';
import { handleThemeStyle } from '@/utils/theme';
// 引入 useRoute 钩子
    import useUserStore from '@/store/system/user';
    onMounted(() => {
        nextTick(() => {
            // 初始化ico
            createIco();
            // 初始化主题样式
            handleThemeStyle(useSettingsStore().theme);
        });
    });
    // 使用 useRoute 钩子获取当前路由对象
    const route = useRoute();
    const storedUser = useUserStore();
    // 计算水印文本，动态获取当前路由的名称
    const watermarkText = computed(() => {
        if (localStorage.getItem('username')) {
            if (route.path != '/login' && route.path != '/sso/login') {
                return localStorage.getItem('username') || '默认水印'; //需要水印赋值不需要给空
            } else {
                return '';
            }
        }
    });
    const config = reactive({
        content: 'Element Plus',
        font: {
            fontSize: 16,
            color: 'rgba(0, 0, 0, 0.15)',
            textBaseline: 'top'
        }
    });
    const createIco = () => {
        let link = document.querySelector("link[rel*='icon']") || document.createElement('link');
        link.type = 'image/x-icon';
        link.rel = 'shortcut icon';
        link.href = localStorage.getItem('icoUrl') || '/favicon.ico';
        document.getElementsByTagName('head')[0].appendChild(link);
    };
</script>

<style scoped>
    .watermark {
        position: relative;
        height: 100%;
        width: 100%;
        overflow: hidden;
    }
</style>
