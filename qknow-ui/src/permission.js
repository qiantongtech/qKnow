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
 * @file src/permission.js
 * @description Defines permission project behavior.
 * @author guchunxiao
 * @created 2025-05-26
 */

import { ElMessage } from 'element-plus';
import NProgress from 'nprogress';

import router, { resetRouter } from './router';
import { getToken } from '@/utils/auth';
import { isHttp } from '@/utils/validate';
import { isRelogin } from '@/utils/request';
import useUserStore from '@/store/system/user';
import useSettingsStore from '@/store/system/settings';
import usePermissionStore from '@/store/system/permission';

import 'nprogress/nprogress.css';

NProgress.configure({ showSpinner: false });

// 认证模式
const authType = import.meta.env.VITE_APP_AUTH_TYPE;
// 应用ID
const clientId = import.meta.env.VITE_APP_CLIENTID;
// 服务端地址
const serverUrl = import.meta.env.VITE_APP_SERVER_URL;
// 当前APP地址
const appUrl = import.meta.env.VITE_APP_THIS_APP_URL;

// 白名单
const whiteList = ['/login', '/register', '/sso/login', '/sso', '/app/graphExploration/2'];

router.beforeEach((to, from, next) => {
    NProgress.start();
    if (getToken()) {
        to.meta.title && useSettingsStore().setTitle(to.meta.title);
        /* has token*/
        if (to.path === '/login') {
            next({ path: '/' });
            NProgress.done();
        } else if (whiteList.indexOf(to.path) !== -1) {
            next();
        } else {
            if (useUserStore().roles.length === 0) {
                isRelogin.show = true;
                // 判断当前用户是否已拉取完user_info信息
                useUserStore()
                    .getInfo()
                    .then(() => {
                        isRelogin.show = false;
                        usePermissionStore()
                            .generateRoutes()
                            .then((accessRoutes) => {
                                // 根据roles权限生成可访问的路由表
                                console.log('可访问的路由表', accessRoutes);
                                accessRoutes.forEach((route) => {
                                    if (!isHttp(route.path)) {
                                        router.addRoute(route); // 动态添加可访问路由表
                                    }
                                });
                                next({ ...to, replace: true }); // hack方法 确保addRoutes已完成
                            });
                    })
                    .catch((err) => {
                        useUserStore()
                            .logOut()
                            .then(() => {
                                ElMessage.error(err);
                                next({ path: '/' });
                            });
                    });
            } else {
                next();
            }
        }
    } else {
        // 没有token
        if (whiteList.indexOf(to.path) !== -1) {
            // 在免登录白名单，直接进入
            next();
        } else {
            if (authType !== 'sso') {
                next(`/login?redirect=${to.fullPath}`); // 否则全部重定向到登录页
            } else {
                if (to.path.indexOf('/login') !== -1) {
                    next(`/login?redirect=${to.fullPath}`); // 否则全部重定向到登录页
                } else {
                    window.location.href =
                        serverUrl +
                        '/oauth2/authorize?' +
                        'response_type=code' +
                        '&client_id=' +
                        clientId +
                        '&redirect_uri=' +
                        appUrl +
                        '/sso' +
                        '&state=' +
                        to.fullPath;
                }
            }
            NProgress.done();
        }
    }
});

router.afterEach(() => {
    NProgress.done();
});
