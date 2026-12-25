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
  @file src/layout/components/Settings/index.vue
  @description Renders the Settings application layout.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
    <el-drawer
      v-model="showSettings"
      :withHeader="false"
      direction="rtl"
      size="300px"
    >
        <div class="setting-drawer-title">
            <h3 class="drawer-title">主题风格设置</h3>
        </div>
        <div class="setting-drawer-block-checbox">
            <div @click="handleTheme('theme-dark')" class="setting-drawer-block-checbox-item">
                <img src="@/assets/common/icons/theme/dark.svg" alt="dark" />
                <div
                  v-if="sideTheme === 'theme-dark'"
                  class="setting-drawer-block-checkbox-select-icon div-layout"
                >
                    <i aria-label="图标: check" class="anticon anticon-check">
                        <svg
                          viewBox="64 64 896 896"
                          data-icon="check"
                          width="1em"
                          height="1em"
                          :fill="theme"
                          aria-hidden="true"
                          focusable="false"
                          class
                        >
                            <path
                              d="M912 190h-69.9c-9.8 0-19.1 4.5-25.1 12.2L404.7 724.5 207 474a32 32 0 0 0-25.1-12.2H112c-6.7 0-10.4 7.7-6.3 12.9l273.9 347c12.8 16.2 37.4 16.2 50.3 0l488.4-618.9c4.1-5.1.4-12.8-6.3-12.8z"
                            />
                        </svg>
                    </i>
                </div>
            </div>
            <div @click="handleTheme('theme-light')" class="setting-drawer-block-checbox-item">
                <img src="@/assets/common/icons/theme/light.svg" alt="light" />
                <div
                  v-if="sideTheme === 'theme-light'"
                  class="setting-drawer-block-checkbox-select-icon div-layout"
                >
                    <i aria-label="图标: check" class="anticon anticon-check">
                        <svg
                          viewBox="64 64 896 896"
                          data-icon="check"
                          width="1em"
                          height="1em"
                          :fill="theme"
                          aria-hidden="true"
                          focusable="false"
                          class
                        >
                            <path
                              d="M912 190h-69.9c-9.8 0-19.1 4.5-25.1 12.2L404.7 724.5 207 474a32 32 0 0 0-25.1-12.2H112c-6.7 0-10.4 7.7-6.3 12.9l273.9 347c12.8 16.2 37.4 16.2 50.3 0l488.4-618.9c4.1-5.1.4-12.8-6.3-12.8z"
                            />
                        </svg>
                    </i>
                </div>
            </div>
        </div>
        <div class="drawer-item">
            <span>主题颜色</span>
            <span class="comp-style">
                <el-color-picker
                  v-model="theme"
                  :predefine="predefineColors"
                  @change="themeChange"
                />
            </span>
        </div>
        <el-divider />

        <h3 class="drawer-title">系统布局配置</h3>

        <!-- <div class="drawer-item">
      <span>开启 TopNav</span>
      <span class="comp-style">
        <el-switch v-model="settingsStore.topNav" @change="topNavChange" class="drawer-switch" />
      </span>
    </div> -->

        <div class="drawer-item">
            <span>开启 Tags-Views</span>
            <span class="comp-style">
                <el-switch v-model="settingsStore.tagsView" class="drawer-switch" />
            </span>
        </div>

        <div class="drawer-item">
            <span>固定 Header</span>
            <span class="comp-style">
                <el-switch v-model="settingsStore.fixedHeader" class="drawer-switch" />
            </span>
        </div>

        <div class="drawer-item">
            <span>显示 Logo</span>
            <span class="comp-style">
                <el-switch v-model="settingsStore.sidebarLogo" class="drawer-switch" />
            </span>
        </div>

        <div class="drawer-item">
            <span>动态标题</span>
            <span class="comp-style">
                <el-switch v-model="settingsStore.dynamicTitle" class="drawer-switch" />
            </span>
        </div>

        <el-divider />

        <el-button
          type="primary"
          plain
          icon="DocumentAdd"
          @click="saveSetting"
        >保存配置</el-button>
        <el-button plain icon="Refresh" @click="resetSetting">重置配置</el-button>
    </el-drawer>
</template>

<script setup>
    import axios from 'axios';
import { ElLoading, ElMessage } from 'element-plus';

import { useDynamicTitle } from '@/utils/dynamicTitle';
import useAppStore from '@/store/system/app';
import useSettingsStore from '@/store/system/settings';
import usePermissionStore from '@/store/system/permission';
import { handleThemeStyle } from '@/utils/theme';

import variables from '@/styles/common/variables.module.scss';

    const { proxy } = getCurrentInstance();
    const appStore = useAppStore();
    const settingsStore = useSettingsStore();
    const permissionStore = usePermissionStore();
    const showSettings = ref(false);
    const theme = ref(settingsStore.theme);
    const sideTheme = ref(settingsStore.sideTheme);
    const storeSettings = computed(() => settingsStore);
    const predefineColors = ref([
        '#2666FB',
        '#ff4500',
        '#ff8c00',
        '#ffd700',
        '#90ee90',
        '#00ced1',
        '#1e90ff',
        '#c71585'
    ]);

    /** 是否需要topnav */
    function topNavChange(val) {
        if (!val) {
            appStore.toggleSideBarHide(false);
            permissionStore.setSidebarRouters(permissionStore.defaultRoutes);
        }
    }

    function themeChange(val) {
        settingsStore.theme = val;
        handleThemeStyle(val);
    }

    function handleTheme(val) {
        settingsStore.sideTheme = val;
        sideTheme.value = val;
    }

    function saveSetting() {
        proxy.$modal.loading('正在保存到本地，请稍候...');
        let layoutSetting = {
            topNav: storeSettings.value.topNav,
            tagsView: storeSettings.value.tagsView,
            fixedHeader: storeSettings.value.fixedHeader,
            sidebarLogo: storeSettings.value.sidebarLogo,
            dynamicTitle: storeSettings.value.dynamicTitle,
            sideTheme: storeSettings.value.sideTheme,
            theme: storeSettings.value.theme
        };
        localStorage.setItem('layout-setting', JSON.stringify(layoutSetting));
        setTimeout(proxy.$modal.closeLoading(), 1000);
    }

    function resetSetting() {
        proxy.$modal.loading('正在清除设置缓存并刷新，请稍候...');
        localStorage.removeItem('layout-setting');
        setTimeout('window.location.reload()', 1000);
    }

    function openSetting() {
        showSettings.value = true;
    }

    defineExpose({
        openSetting
    });
</script>

<style lang="scss" scoped>
    .setting-drawer-title {
        margin-bottom: var(--qt-space-3);
        color: rgba(0, 0, 0, 0.85);
        line-height: 22px;
        font-weight: var(--qt-font-weight-bold);
        .drawer-title {
            font-size: var(--qt-font-size-base);
        }
    }
    .setting-drawer-block-checbox {
        display: flex;
        justify-content: flex-start;
        align-items: center;
        margin-top: 10px;
        margin-bottom: var(--qt-space-5);

        .setting-drawer-block-checbox-item {
            position: relative;
            margin-right: var(--qt-space-4);
            border-radius: var(--qt-radius-small);
            cursor: pointer;

            img {
                width: 48px;
                height: 48px;
            }

            .custom-img {
                width: 48px;
                height: 38px;
                border-radius: 5px;
                box-shadow: 1px 1px 2px #898484;
            }

            .setting-drawer-block-checkbox-select-icon {
                position: absolute;
                top: 0;
                right: 0;
                width: 100%;
                height: 100%;
                padding-top: 15px;
                padding-left: 24px;
                color: #1890ff;
                font-weight: var(--qt-font-weight-bold);
                font-size: var(--qt-font-size-base);
            }
        }
    }

    .drawer-item {
        color: rgba(0, 0, 0, 0.65);
        padding: var(--qt-space-3) 0;
        font-size: var(--qt-font-size-base);

        .comp-style {
            float: right;
            margin: -3px var(--qt-space-2) 0px 0px;
        }
    }
</style>

<style scoped>
.div-layout {
  display: block;
}
</style>
