/*
 * This file is part of qKnow.
 *
 * Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.
 *
 * Use, reproduction, modification, and distribution of this file are
 * subject to the terms of the LICENSE file in the project root directory.
 *
 * For both commercial and non-commercial use, you must comply with the
 * requirements in LICENSE to retain the qKnow logo, copyright notices,
 * license notices, and attribution information. Any removal, concealment,
 * obscuring, replacement, or modification of such marks or notices requires
 * a separate commercial license obtained in advance from
 * Jiangsu Qiantong Technology Co., Ltd.
 *
 * When reproducing, modifying, or distributing this file or derivative
 * source code, you must retain this file header notice in its entirety.
 *
 * This notice is a summary of the license terms. The LICENSE file governs
 * the specific rights and obligations.
 *
 * Commercial licensing inquiries: https://docs.qknow.tech/business/policy.html
 */

/**
 * @file src/router/index.js
 * @description Defines application route registration and navigation behavior.
 * @author guchunxiao
 * @created 2025-05-26
 */

import { createWebHistory, createRouter } from 'vue-router';

import { clearCancelTokens } from '@/utils/request';
// 确保导入路径正确

/* 系统模块公共路由 */
import systemPublicRouter from './system/public/index.js';
/* 知识应用模块 */
import appPublicRouter from './app/public/index.js';
/* 知识库模块公共路由 */
import KmcPublicRouter from './kmc/public/index.js';
/* Bot模块动态路由 */
import kbPublicRouter from './kb/public/index.js';
/* 知识图谱模块公共路由 */
import kgPublicRouter from './kg/public/index.js';
/* 应用中心模块动态路由 */
import kacPublicRouter from './kac/public/index.js';
/* 系统模块动态路由 */
import systemDynamicRouter from './system/dynamic/index.js';
/* 知识库模块动态路由 */
import KmcDynamicRouter from './kmc/dynamic/index.js';
/* 知识图谱模块动态路由 */
import KgDynamicRouter from './kg/dynamic/index.js';

/**
 * Note: 路由配置项
 *
 * hidden: true                     // 当设置 true 的时候该路由不会再侧边栏出现 如401，login等页面，或者如一些编辑页面/edit/1
 * alwaysShow: true                 // 当你一个路由下面的 children 声明的路由大于1个时，自动会变成嵌套的模式--如组件页面
 *                                  // 只有一个时，会将那个子路由当做根路由显示在侧边栏--如引导页面
 *                                  // 若你想不管路由下面的 children 声明的个数都显示你的根路由
 *                                  // 你可以设置 alwaysShow: true，这样它就会忽略之前定义的规则，一直显示根路由
 * redirect: noRedirect             // 当设置 noRedirect 的时候该路由在面包屑导航中不可被点击
 * name:'router-name'               // 设定路由的名字，一定要填写不然使用<keep-alive>时会出现各种问题
 * query: '{"id": 1, "name": "ry"}' // 访问路由的默认传递参数
 * roles: ['admin', 'common']       // 访问路由的角色权限
 * permissions: ['a:a:a', 'b:b:b']  // 访问路由的菜单权限
 * meta : {
    noCache: true                   // 如果设置为true，则不会被 <keep-alive> 缓存(默认 false)
    title: 'title'                  // 设置该路由在侧边栏和面包屑中展示的名字
    icon: 'svg-name'                // 设置该路由的图标，对应路径src/assets/common/icons/svg
    breadcrumb: false               // 如果设置为false，则不会在breadcrumb面包屑中显示
    activeMenu: '/system/user'      // 当路由设置了该属性，则会高亮相对应的侧边栏。
  }
 */

// 公共路由
export const constantRoutes = [
    ...systemPublicRouter,
    ...appPublicRouter,
    ...KmcPublicRouter,
    ...kbPublicRouter,
    ...kgPublicRouter,
    ...kacPublicRouter
];

// 动态路由，基于用户权限动态去加载
export const dynamicRoutes = [...systemDynamicRouter, ...KmcDynamicRouter, ...KgDynamicRouter];

const router = createRouter({
    history: createWebHistory(),
    routes: constantRoutes,
    scrollBehavior(to, from, savedPosition) {
        if (savedPosition) {
            return savedPosition;
        } else {
            return { top: 0 };
        }
    }
});

// 在路由守卫中添加取消请求逻辑
router.beforeEach((to, from, next) => {
    clearCancelTokens(); // 在路由切换前取消所有未完成的请求
    if (to.meta.dynamicTitle && to.query.title) {
        // 动态覆盖标题
        document.title = to.query.title;
    } else if (to.meta.type == 'plugin') {
        document.title = to.meta.title || '默认标题';
    }
    next();
});

/**
 * 重置路由
 */
export function resetRouter() {
    window.location.href = `${window.location.protocol}//${window.location.host}/login/`;
}

export default router;
