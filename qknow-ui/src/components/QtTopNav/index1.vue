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
  @file src/components/QtTopNav/index1.vue
  @description Provides the shared QtTopNav component.
  @author guchunxiao
  @created 2025-05-26
-->

<!--
  QtTopNav shared component.
  @description Renders the horizontal application navigation menu.
  @prop None This component accepts no props.
  @emits None This component emits no events.
-->
<template>
    <el-menu
      :default-active="activeMenu"
      mode="horizontal"
      :ellipsis="false"
      @select="handleSelect"
      class="custom-topmenu topmenu-container"
    >
        <el-menu-item index="/index" class="topmenu-theme" >首页</el-menu-item>
        <template v-for="(item, index) in topMenus" :key="item.path">
            <el-menu-item
              v-if="index < visibleNumber"
              :index="item.path"
              class="topmenu-theme" 
            >
                <qt-svg-icon
                  v-if="item.meta && item.meta.icon && item.meta.icon !== '#'"
                  :icon-class="item.meta.icon"
                />
                {{ item.meta.title }}
            </el-menu-item>
        </template>

        <!-- 顶部菜单超出数量折叠 -->
        <el-sub-menu
          v-if="topMenus.length > visibleNumber"
          index="more"
          popper-class="topmenu-popup"
          class="topmenu-theme" 
        >
            <template #title>更多菜单</template>

            <template v-for="(item, index) in topMenus" :key="item.path">
                <el-menu-item v-if="index >= visibleNumber" :index="item.path">
                    <qt-svg-icon
                      v-if="item.meta && item.meta.icon && item.meta.icon !== '#'"
                      :icon-class="item.meta.icon"
                    />
                    {{ item.meta.title }}
                </el-menu-item>
            </template>
        </el-sub-menu>
    </el-menu>
</template>

<script setup name="QtTopNav1">
    import { constantRoutes } from '@/router';
import { isHttp } from '@/utils/validate';
import useAppStore from '@/store/system/app';
import useSettingsStore from '@/store/system/settings';
import usePermissionStore from '@/store/system/permission';

    // 顶部栏初始数
    const visibleNumber = ref(null);
    // 当前激活菜单的 index
    const currentIndex = ref('/index');
    // 隐藏侧边栏路由
    const hideList = ['/index', '/user/profile'];

    const appStore = useAppStore();
    const settingsStore = useSettingsStore();
    const permissionStore = usePermissionStore();
    const route = useRoute();
    const router = useRouter();

    // 主题颜色
    const theme = computed(() => settingsStore.theme);
    // 所有的路由信息
    const routers = computed(() => permissionStore.topbarRouters);
    // 顶部显示菜单
    const topMenus = computed(() => {
        let topMenus = [];
        routers.value.map((menu) => {
            if (menu.hidden !== true) {
                // 兼容顶部栏一级菜单内部跳转
                if (menu.path === '/') {
                    topMenus.push(menu.children[0]);
                } else {
                    topMenus.push(menu);
                }
            }
        });
        return topMenus;
    });

    // 设置子路由
    const childrenMenus = computed(() => {
        let childrenMenus = [];
        routers.value.map((router) => {
            for (let item in router.children) {
                if (router.children[item].parentPath === undefined) {
                    if (router.path === '/') {
                        router.children[item].path = '/' + router.children[item].path;
                    } else {
                        if (!isHttp(router.children[item].path)) {
                            router.children[item].path =
                                router.path + '/' + router.children[item].path;
                        }
                    }
                    router.children[item].parentPath = router.path;
                }
                childrenMenus.push(router.children[item]);
            }
        });
        return constantRoutes.concat(childrenMenus);
    });

    // 默认激活的菜单
    const activeMenu = computed(() => {
        const path = route.path;
        let activePath = path;
        if (path !== undefined && path.lastIndexOf('/') > 0 && hideList.indexOf(path) === -1) {
            const tmpPath = path.substring(1, path.length);
            activePath = '/' + tmpPath.substring(0, tmpPath.indexOf('/'));
            if (!route.meta.link) {
                appStore.toggleSideBarHide(false);
            }
        } else if (!route.children) {
            activePath = path;
            appStore.toggleSideBarHide(true);
        }
        activeRoutes(activePath);
        return activePath;
    });

    function setVisibleNumber() {
        const width = document.body.getBoundingClientRect().width / 3;
        visibleNumber.value = parseInt(width / 85);
    }

    function handleSelect(key, keyPath) {
        currentIndex.value = key;
        console.log(currentIndex.value, 'currentIndex.value');
        const route = routers.value.find((item) => item.path === key);
        if (isHttp(key)) {
            // http(s):// 路径新窗口打开
            window.open(key, '_blank');
        } else if (!route || !route.children) {
            // 没有子路由路径内部打开
            const routeMenu = childrenMenus.value.find((item) => item.path === key);
            if (routeMenu && routeMenu.query) {
                let query = JSON.parse(routeMenu.query);
                router.push({ path: key, query: query });
            } else {
                router.push({ path: key });
            }
            appStore.toggleSideBarHide(true);
        } else {
            // 显示左侧联动菜单
            activeRoutes(key);
            appStore.toggleSideBarHide(false);
        }
    }

    function activeRoutes(key) {
        let routes = [];
        if (childrenMenus.value && childrenMenus.value.length > 0) {
            childrenMenus.value.map((item) => {
                if (key == item.parentPath || (key == 'index' && '' == item.path)) {
                    routes.push(item);
                }
            });
        }
        if (routes.length > 0) {
            permissionStore.setSidebarRouters(routes);
        } else {
            appStore.toggleSideBarHide(true);
        }
        return routes;
    }

    onMounted(() => {
        window.addEventListener('resize', setVisibleNumber);
    });
    onBeforeUnmount(() => {
        window.removeEventListener('resize', setVisibleNumber);
    });

    onMounted(() => {
        setVisibleNumber();
    });
</script>

<!-- 菜单的下拉项可传送到 body，沿用现有 Element Plus 全局选择器。 -->
<style lang="scss">
    .custom-topmenu > .el-menu-item,
    .custom-topmenu .is-active > .el-sub-menu__title {
        border-bottom: none !important;
        border-top: 2px solid transparent;
    }
    .custom-topmenu > .el-menu-item {
        float: left;
        // height: 50px !important;
        // line-height: 50px !important;
        color: #999093 !important;
        padding: 0 15px !important;
        margin: 0 10px !important;
    }
    /* sub-menu item */
    .custom-topmenu > .el-sub-menu .el-sub-menu__title {
        float: left;
        // height: 50px !important;
        // line-height: 50px !important;
        color: #999093 !important;
        padding: 0 15px !important;
        margin: 0 10px !important;
    }

    .custom-topmenu > .el-menu-item.is-active,
    .custom-topmenu .is-active > .el-submenu__title,
    .custom-topmenu .is-active > .el-sub-menu__title {
        border-top: 2px solid #{'var(--theme)'} !important;
        color: #303133;
        background-color: var(--el-menu-hover-bg-color);
    }

    /* 背景色隐藏 */
    .custom-topmenu > .el-menu-item:not(.is-disabled):focus,
    .custom-topmenu > .el-menu-item:not(.is-disabled):hover,
    .custom-topmenu .el-submenu .el-submenu__title:hover {
        border-top: 2px solid #{'var(--theme)'} !important;
        color: #303133;
        background-color: var(--el-menu-hover-bg-color);
    }
    /* 图标右间距 */
    .custom-topmenu .svg-icon {
        margin-right: var(--qt-space-1);
    }

    /* topmenu more arrow */
    .custom-topmenu .el-sub-menu__icon-arrow {
        position: static;
        vertical-align: middle;
        margin-left: var(--qt-space-2);
        margin-top: 0px;
    }
</style>

<style scoped>
.topmenu-theme {
  --theme: v-bind("theme");
}
</style>
