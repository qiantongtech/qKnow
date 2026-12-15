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
  @file src/layout/components/Sidebar/index.vue
  @description Renders the Sidebar application layout.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
    <div
      :class="{ 'has-logo': showLogo, 'navbar-logo': displayLogo }"
      class="sidebar-surface"
    >
        <logo v-if="showLogo" :collapse="isCollapse" :class="{ 'navbar-logo': displayLogo }" />
        <el-scrollbar v-if="!sidebar.hide" wrap-class="scrollbar-wrapper" :class="sideTheme">
            <el-menu
              :default-active="activeMenu"
              :collapse="isCollapse"
              :background-color="
                    sideTheme === 'theme-dark'
                        ? variables.menuBackground
                        : variables.menuLightBackground
                "
              :text-color="
                    sideTheme === 'theme-dark' ? variables.menuColor : variables.menuLightColor
                "
              :unique-opened="true"
              :active-text-color="/*系统配置 theme*/ '#fff'"
              :collapse-transition="false"
              mode="vertical"
            >
                <sidebar-item
                  v-for="(route, index) in sidebarRouters"
                  :key="route.path + index"
                  :item="route"
                  :base-path="route.path"
                  
                  class="sidebar-item sidebar-theme"
                />
            </el-menu>
        </el-scrollbar>

        <div :class="['help', { collapse: isCollapse }]">
            <!-- 折叠状态下只显示图标 -->
            <div v-if="isCollapse" class="help-icon-wrapper">
                <qt-svg-icon icon-class="help-title" class="help-icon" />
                <!-- 悬浮弹出菜单 -->
                <div class="help-popup">
                    <div class="wrap">
                        <div class="help-head">
                            <div class="help-title">
                                <qt-svg-icon icon-class="help-title" class="img" />
                                <span>社区与支持</span>
                            </div>
                            <div class="help-desc">使用帮助、常见问题解答</div>
                        </div>
                        <div @click="handleHelp" class="help-btn">
                            <el-icon><house /></el-icon>
                            <span>qKnow社区</span>
                        </div>
                        <div class="help-second">
                            <span @click="handleFAQ">文档站</span>
                            <span class="line"></span>
                            <span @click="handleAbout">关于</span>
                        </div>
                    </div>
                </div>
            </div>
            <!-- 展开状态显示完整内容 -->
            <div v-else class="wrap">
                <div class="help-head">
                    <div class="help-title">
                        <qt-svg-icon icon-class="help-title" class="img" />
                        <span>社区与支持</span>
                    </div>
                    <div class="help-desc">使用帮助、常见问题解答</div>
                </div>
                <div @click="handleHelp" class="help-btn">
                    <el-icon><house /></el-icon>
                    <span>qKnow社区</span>
                </div>
                <div class="help-second">
                    <span @click="handleFAQ">文档站</span>
                    <span class="line"></span>
                    <span @click="handleAbout">关于</span>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
    import Logo from './Logo';
import SidebarItem from './SidebarItem';
import useAppStore from '@/store/system/app';
import useSettingsStore from '@/store/system/settings';
import usePermissionStore from '@/store/system/permission';
import defaultSettings from '@/settings';

import variables from '@/styles/system/variables.module.scss';

    const route = useRoute();
    const appStore = useAppStore();
    const settingsStore = useSettingsStore();
    const permissionStore = usePermissionStore();

    const sidebarRouters = computed(() => permissionStore.sidebarRouters);
    const showLogo = computed(() => settingsStore.sidebarLogo);
    const sideTheme = computed(() => settingsStore.sideTheme);
    const theme = computed(() => settingsStore.theme);
    const isCollapse = computed(() => !appStore.sidebar.opened);
    const sidebar = computed(() => useAppStore().sidebar);

    const activeMenu = computed(() => {
        const { meta, path } = route;
        // if set path, the sidebar will highlight the path you set
        console.log(meta.activeMenu, sidebarRouters);
        if (meta.activeMenu) {
            return meta.activeMenu;
        }
        return path;
    });

    const displayLogo = computed(() => {
        console.log('defaultSettings.navbarLogoRoutes', defaultSettings.navbarLogoRoutes);
        const navbarLogoRoutes = defaultSettings.navbarLogoRoutes || [];
        const isSpecialRoute = navbarLogoRoutes.some((logoPath) => route.path.startsWith(logoPath));
        return isSpecialRoute;
    });

    const handleFAQ = () => {
        window.open('https://community.qknow.ai/docs/start/introduction.html', '_blank');
    };
    const handleAbout = () => {
        window.open('https://qiantong.tech/', '_blank');
    };
    const handleHelp = () => {
        window.open('https://community.qknow.ai', '_blank');
    };
</script>

<style lang="scss" scoped>
    /* 子菜单颜色 */
    .theme-dark {
        :deep(.nest-menu li) {
            // background-color: #0c2135 !important;
        }
    }

    /* 选中子菜单颜色 */
    .theme-dark {
        :deep(div .nest-menu li.is-active) {
            background-color: var(--bg-color) !important;
        }
    }
    .navbar-logo {
        // background-color: #fff !important;
        // webkit-box-shadow: 2px 0 6px rgb(255 255 255 / 35%) !important;
        // box-shadow: 2px 0 6px rgb(255 255 255 / 35%) !important;
    }

    :deep(.el-scrollbar) {
        height: calc(100% - 220px) !important;
        background: transparent;
        padding: var(--qt-space-5) 0;
    }

    .help {
        height: auto;
        display: flex;
        flex-direction: column;
        align-items: center;
        padding: 0 var(--qt-space-5);

        .wrap {
            position: relative;
            flex-shrink: 0;
            overflow: hidden;
            isolation: isolate;
            // background:
            //     linear-gradient(135deg, rgba(76, 129, 255, 0.18), rgba(255, 255, 255, 0.05)),
            //     rgba(255, 255, 255, 0.06);
            background: #112337;
            border-radius: var(--qt-radius-medium);
            border: 1px solid rgba(255, 255, 255, 0.2);
            padding: var(--qt-space-3);
            box-shadow:
                inset 0 0 0 1px rgba(92, 144, 255, 0.08),
                0 10px 28px rgba(33, 103, 255, 0.08);
        }

        .help-head {
            position: relative;
            z-index: 1;
            margin-bottom: var(--qt-space-5);
            color: var(--qt-text-inverse);
            .svg-icon {
                width: 17px;
                margin-right: 10px !important;
                filter: drop-shadow(0 0 8px rgba(99, 166, 255, 0.36));
            }

            .help-desc {
                color: rgba(255, 255, 255, 0.75);
                font-size: 12px;
            }
        }

        .help-btn {
            cursor: pointer;
            position: relative;
            z-index: 1;
            overflow: hidden;
            width: 153px;
            height: 30px;
            background: linear-gradient(90deg, #5d90f9 0%, #2c6fff 100%);
            border-radius: var(--qt-radius-small);
            display: flex;
            justify-content: center;
            align-items: center;
            margin: 10px 0;
            box-shadow: 0 8px 18px rgba(44, 111, 255, 0.2);

            .el-icon {
                font-size: var(--qt-font-size-base);
                color: var(--qt-text-inverse);
                margin-right: var(--qt-space-1);
                position: relative;
                z-index: 1;
            }

            .img {
                width: 15px !important;
                height: 15px !important;
                margin-right: 10px;
            }

            span {
                font-family: PingFang SC;
                font-weight: var(--qt-font-weight-regular);
                font-size: 12px;
                color: var(--qt-text-inverse);
                position: relative;
                z-index: 1;
            }
        }

        .help-title {
            position: relative;
            z-index: 1;
            font-family:
                PingFangSC,
                PingFang SC;
            font-weight: var(--qt-font-weight-medium);
            font-size: var(--qt-font-size-base);
            color: var(--qt-text-inverse);
            line-height: 20px;
            margin-bottom: 10px;
        }

        .help-second {
            position: relative;
            z-index: 1;
            display: flex;
            justify-content: center;
            align-items: center;
            font-family: PingFang SC;
            font-size: 12px;
            color: #a8b2bc;

            span {
                cursor: pointer;
            }

            .line {
                cursor: default;
                width: 1px;
                height: 8px;
                background: #a8b2bc;
                margin: 0 15px;
            }
        }

        // 折叠状态下的样式
        &.collapse {
            padding: 0;

            .help-icon-wrapper {
                position: relative;
                display: flex;
                align-items: center;
                justify-content: center;
                width: 60px;
                height: 60px;
                background: rgba(255, 255, 255, 0.06);
                border-radius: var(--qt-radius-medium);
                border: 1px solid rgba(255, 255, 255, 0.2);
                box-shadow: 0 10px 24px rgba(33, 103, 255, 0.1);

                .help-icon {
                    width: 24px;
                    height: 24px;
                    color: var(--qt-text-inverse);
                    cursor: pointer;
                    margin-right: 0 !important;
                    position: relative;
                    z-index: 1;
                }

                .help-popup {
                    position: absolute;
                    left: 100%;
                    top: 50%;
                    transform: translateY(-50%);
                    margin-left: var(--qt-space-2);
                    opacity: 0;
                    visibility: hidden;
                    z-index: 1002;
                    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
                    border-radius: var(--qt-radius-medium);
                    overflow: hidden;

                    .wrap {
                        background: linear-gradient(180deg, #1a365d 0%, #0d1b2a 100%);
                        border: 1px solid rgba(255, 255, 255, 0.1);
                        padding: var(--qt-space-4);
                        min-width: 200px;
                    }
                }

                &:hover .help-popup {
                    opacity: 1;
                    visibility: visible;
                }
            }
        }
    }
</style>

<style scoped>
.sidebar-container.sidebar-surface {
  background-color: v-bind("sideTheme === 'theme-dark' ? variables.menuBackground : variables.menuLightBackground");
  height: v-bind("sidebar.hide ? '60px' : '100%'");
}
</style>

<style scoped>
.sidebar-theme {
  --bg-color: v-bind("theme");
}
</style>
