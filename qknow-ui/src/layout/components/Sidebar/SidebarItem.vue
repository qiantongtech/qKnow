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

<template>
    <div v-if="!item.hidden">
        <template
          v-if="
                hasOneShowingChild(item.children, item) &&
                (!onlyOneChild.children || onlyOneChild.noShowingChildren) &&
                !item.alwaysShow
            "
        >
            <app-link
              v-if="onlyOneChild.meta"
              :to="resolvePath(onlyOneChild.path, onlyOneChild.query)"
              @click="handleMenuClick(onlyOneChild)"
            >
                <el-menu-item
                  :index="resolvePath(onlyOneChild.path)"
                  :class="{ 'submenu-title-no-dropdown': !isNest, 'nest-menu': props.isNest }"
                >
                    <qt-svg-icon
                      v-if="!props.isNest"
                      :icon-class="onlyOneChild.meta.icon || (item.meta && item.meta.icon)"
                      :style="getTitleStyle(onlyOneChild.meta.title)"
                    />
                    <template
                      #title
                    ><span :title="hasTitle(onlyOneChild.meta.title)" class="menu-title">{{
                            onlyOneChild.meta.title
                        }}</span></template>
                </el-menu-item>
            </app-link>
        </template>

        <el-sub-menu
          v-else
          ref="subMenu"
          :index="resolvePath(item.path)"
          teleported
        >
            <template v-if="item.meta" #title>
                <qt-svg-icon
                  :icon-class="item.meta && item.meta.icon"
                  :style="getTitleStyle(item.meta.title)"
                />
                <span :title="hasTitle(item.meta.title)" class="menu-title">{{
                    item.meta.title
                }}</span>
            </template>

            <sidebar-item
              v-for="(child, index) in item.children"
              :key="child.path + index"
              :is-nest="true"
              :item="child"
              :base-path="resolvePath(child.path)"
              class="nest-menu"
            />
        </el-sub-menu>
    </div>
</template>

<script setup>
    import { isExternal } from '@/utils/validate';
    import AppLink from './Link';
    import { getNormalPath } from '@/utils/anivia.js';
    import useUserStore from '@/store/system/user.js';
    const route = useRoute();
    const router = useRouter();

    const props = defineProps({
        // route object
        item: {
            type: Object,
            required: true
        },
        isNest: {
            type: Boolean,
            default: false
        },
        basePath: {
            type: String,
            default: ''
        }
    });

    const onlyOneChild = ref({});
    const getTitleStyle = (title) => {
        console.log('🚀 ~ getTitleStyle ~ title:', title);
        // if (title == '首页' || title == '系统工具') {
        //   return {
        //     fontSize: '19px !important',
        //     width: '19px !important',
        //     height: '19px !important'
        //   };
        // } else if (title == '知识中心') {
        //   return {
        //     fontSize: '17px !important',
        //     width: '17px !important',
        //     height: '17px !important'
        //   };
        // }
        return {
            fontSize: '19px !important',
            width: '19px !important',
            height: '19px !important'
        };
    };

    const demo = (e) => {
        console.log(e, props.isNest, 111111);
        return props.isNest ? 1 : 2;
    };

    function hasOneShowingChild(children = [], parent) {
        if (!children) {
            children = [];
        }
        const showingChildren = children.filter((item) => {
            if (item.hidden) {
                return false;
            } else {
                // Temp set(will be used if only has one showing child)
                onlyOneChild.value = item;
                return true;
            }
        });

        // When there is only one child router, the child router is displayed by default
        if (showingChildren.length === 1) {
            return true;
        }

        // Show parent if there are no child router to display
        if (showingChildren.length === 0) {
            onlyOneChild.value = { ...parent, path: '', noShowingChildren: true };
            return true;
        }

        return false;
    }

    function resolvePath(routePath, routeQuery) {
        if (isExternal(routePath)) {
            return routePath;
        }
        if (isExternal(props.basePath)) {
            return props.basePath;
        }
        if (routeQuery) {
            let query = JSON.parse(routeQuery);
            return {
                path: getNormalPath(props.basePath + '/' + routePath),
                query: query
            };
        }
        return getNormalPath(props.basePath + '/' + routePath);
    }

    function hasTitle(title) {
        if (title.length > 5) {
            return title;
        } else {
            return '';
        }
    }

    function handleMenuClick(onlyOneChild) {
        const menuPath = resolvePath(onlyOneChild.path, onlyOneChild.query);
        if (!menuPath) return;

        // 从当前路由获取所有 params
        const { params } = route;

        // 替换路径中所有 :param 形式的参数
        const targetPath = menuPath.replace(/:(\w+)/g, (match, key) => {
            if (params && params.hasOwnProperty(key)) {
                return params[key];
            }
            return match; // 没有对应参数就保留原样
        });

        router.push(targetPath);
    }
</script>
