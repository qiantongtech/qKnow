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
  @file src/layout/components/Sidebar/Logo.vue
  @description Renders the Sidebar application layout.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
    <div class="sidebar-logo-container" :class="{ collapse: collapse }">
        <transition name="sidebar-logo-fade">
            <router-link
              v-if="collapse"
              key="collapse"
              to="/"
              class="sidebar-logo-link"
            >
                <!--        <img v-if="logo" :src="simpLogo" class="sidebar-logo" />-->
                <img v-if="logo" :src="displaySimpLogo" class="sidebar-logo" />
                <h1
                  v-else
                  class="sidebar-title sidebar-title-color"
                  
                >
                    {{ title }}
                </h1>
            </router-link>
            <router-link
              v-else
              key="expand"
              to="/"
              class="sidebar-logo-link"
            >
                <!--        <img v-if="logo" :src="logo" class="sidebar-logo" /> -->
                <span
                  v-if="useSplitLogo"
                  class="sidebar-logo-split"
                  :class="{ 'logo-intro': logoIntroActive }"
                >
                    <img :src="logoK" class="sidebar-logo-k" />
                    <img :src="logoQknow" class="sidebar-logo-word" />
                </span>
                <img v-else-if="logo" :src="displayLogo" class="sidebar-logo" />
            </router-link>
        </transition>
    </div>
</template>

<script setup>
    import { computed, onBeforeUnmount } from 'vue';

import logo from '@/assets/modules/sys/images/logo/logo.png';
import logo2 from '@/assets/modules/sys/images/logo/logo-2.png';
import simpLogo from '@/assets/modules/sys/images/logo/simp-logo.png';
import logoK from '@/assets/modules/sys/images/logo/logo-k.png';
import logoQknow from '@/assets/modules/sys/images/logo/logo-qknow.png';
import useSettingsStore from '@/store/system/settings';
import defaultSettings from '@/settings';
import { getContent } from '@/api/system/system/content';
import { normalizeResourceUrl } from '@/utils/resource';

import variables from '@/styles/system/variables.module.scss';
    const route = useRoute();
    // 使用 ref 来创建响应式的 logo
    const refLogo = ref(null); // 初始化 logo 为 simpLogo.png
    const refSimpLogo = ref(null); // 初始化 logo 为 simpLogo.png

    const logoIntroActive = ref(false);

    defineProps({
        collapse: {
            type: Boolean,
            required: true
        },
        currentRoute: {
            type: String,
            default: '/'
        }
    });

    const displayLogo = computed(() => {
        console.log('defaultSettings.navbarLogoRoutes', defaultSettings.navbarLogoRoutes);
        const navbarLogoRoutes = defaultSettings.navbarLogoRoutes || [];
        const isSpecialRoute = navbarLogoRoutes.some((logoPath) => route.path.startsWith(logoPath));
        return isSpecialRoute ? logo2 : refLogo.value;
    });

    const useSplitLogo = computed(() => {
        const navbarLogoRoutes = defaultSettings.navbarLogoRoutes || [];
        const isSpecialRoute = navbarLogoRoutes.some((logoPath) => route.path.startsWith(logoPath));
        return !isSpecialRoute && (!refLogo.value || refLogo.value === logo);
    });

    const displaySimpLogo = computed(() => {
        const navbarLogoRoutes = defaultSettings.navbarLogoRoutes || [];
        const isSpecialRoute = navbarLogoRoutes.some((logoPath) => route.path.startsWith(logoPath));
        return isSpecialRoute ? logo : refSimpLogo.value;
    });
    onMounted(() => {
        logoIntroActive.value = true;
        window.setTimeout(() => {
            logoIntroActive.value = false;
        }, 2200);
        fetchContent();
        window.addEventListener('system-content-updated', fetchContent);
    });
    onBeforeUnmount(() => window.removeEventListener('system-content-updated', fetchContent));
    // 使用 getContent 来获取数据，而不是重新定义一个 getContent 函数
    const fetchContent = async () => {
        try {
            const res = await getContent(1);
            if (res.code == 200) {
                const data = res.data;
                let config = {};
                try { config = data.configJson ? JSON.parse(data.configJson) : {}; } catch { config = {}; }
                refLogo.value = normalizeResourceUrl(config.systemMenuFullLogo) || logo;
                refSimpLogo.value = normalizeResourceUrl(config.systemMenuLogo) || simpLogo;
            }

            // this.$message.success('内容加载成功');
        } catch {
            refLogo.value = logo;
            refSimpLogo.value = simpLogo;
        }
    };

    const title = import.meta.env.VITE_APP_TITLE;
    const settingsStore = useSettingsStore();
    const sideTheme = computed(() => settingsStore.sideTheme);
</script>

<style lang="scss" scoped>
    .sidebar-logo-fade-enter-active {
        transition: opacity 1.5s;
    }

    .sidebar-logo-fade-enter-from,
    .sidebar-logo-fade-leave-to {
        opacity: 0;
    }

    .sidebar-logo-container {
        position: relative;
        width: 100%;
        height: 60px;
        line-height: 50px;
        background: transparent;
        text-align: center;
        overflow: hidden;
        border: 1px solid rgba(255, 255, 255, 0.06);

        & .sidebar-logo-link {
            height: 100%;
            width: 100%;

            & .sidebar-logo {
                height: 48px;
                margin-top: var(--qt-space-2);
                vertical-align: middle;
                transform: scale(0.58);
                margin-left: -12px;
            }

            & .sidebar-logo-split {
                display: inline-flex;
                align-items: center;
                justify-content: center;
                height: 100%;
                gap: 2px;
                transform: translateX(-4px);
                vertical-align: middle;
            }

            & .sidebar-logo-k {
                display: block;
                height: 30px;
                object-fit: contain;
                transform-origin: center;
            }

            & .sidebar-logo-word {
                display: block;
                height: 28px;
                object-fit: contain;
            }

            & .logo-intro,
            &:hover .sidebar-logo-split {
                .sidebar-logo-k {
                    animation: sidebarLogoKRunIn 1.45s cubic-bezier(0.16, 0.88, 0.2, 1) 0.18s both;
                }

                .sidebar-logo-word {
                    animation: sidebarLogoWordSettle 0.55s ease-out 0.72s both;
                }
            }

            & .sidebar-title {
                display: inline-block;
                margin: 0;
                color: var(--qt-text-inverse);
                font-weight: 600;
                line-height: 50px;
                font-size: var(--qt-font-size-base);
                font-family:
                    Avenir,
                    Helvetica Neue,
                    Arial,
                    Helvetica,
                    sans-serif;
                vertical-align: middle;
            }
        }

        &.navbar-logo {
            background-color: var(--qt-surface-background) !important;
        }

        &.collapse {
            .sidebar-logo {
                height: 40px;
                margin-top: 0px;
                margin-right: 0px;
                margin-left: -4px;
            }
        }
    }

    @keyframes sidebarLogoKRunIn {
        0% {
            opacity: 0;
            filter: drop-shadow(0 0 0 rgba(69, 145, 255, 0));
            transform: translateX(-90px) scaleX(0.88) scaleY(1.04) rotate(-8deg);
        }

        38% {
            opacity: 1;
            filter: drop-shadow(12px 0 12px rgba(69, 145, 255, 0.48));
            transform: translateX(18px) scaleX(1.08) scaleY(0.94) rotate(4deg);
        }

        54% {
            transform: translateX(-7px) scaleX(0.98) scaleY(1.02) rotate(-2deg);
        }

        70% {
            transform: translateX(4px) scaleX(1.02) scaleY(0.98) rotate(1deg);
        }

        84% {
            filter: drop-shadow(3px 0 8px rgba(69, 145, 255, 0.28));
            transform: translateX(-1px) scale(1) rotate(0deg);
        }

        100% {
            opacity: 1;
            filter: drop-shadow(0 0 0 rgba(69, 145, 255, 0));
            transform: translateX(0) scale(1) rotate(0deg);
        }
    }

    @keyframes sidebarLogoWordSettle {
        0% {
            opacity: 0;
            transform: translateX(-10px);
        }

        100% {
            opacity: 1;
            transform: translateX(0);
        }
    }
</style>

<style scoped>
.sidebar-title-color {
  color: v-bind("sideTheme === 'theme-dark' ? variables.logoTitleColor : variables.logoLightTitleColor");
}
</style>
