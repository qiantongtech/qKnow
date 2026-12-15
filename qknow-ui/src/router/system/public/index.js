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
 * @file src/router/system/public/index.js
 * @description Defines application route registration and navigation behavior.
 * @author guchunxiao
 * @created 2025-05-26
 */

/* Layout */
import Layout from '@/layout/index.vue';
/* AI模块公共路由 */
import AIPublicRouter from '../../ai/public/index.js';
// 系统模块公共路由
export default [
    {
        path: '/redirect',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '/redirect/:path(.*)',
                component: () => import('@/views/system/redirect/index.vue')
            }
        ]
    },
    {
        path: '/sso',
        component: () => import('@/views/system/sso'),
        hidden: true
    },
    {
        path: '/login',
        component: () => import('@/views/system/login.vue'),
        hidden: true
    },
    {
        path: '/sso/login',
        component: () => import('../../../../ssoLogin/index.vue'),
        hidden: true
    },
    {
        path: '/register',
        component: () => import('@/views/system/register.vue'),
        hidden: true
    },
    {
        path: '/:pathMatch(.*)*',
        component: () => import('@/views/system/error/404.vue'),
        hidden: true
    },
    {
        path: '/401',
        component: () => import('@/views/system/error/401.vue'),
        hidden: true
    },
    // {
    //   path: '',
    //   component: Layout,
    //   redirect: '/index',
    //   children: [
    //     {
    //       path: '/index',
    //       component: () => import('@/views/system/index.vue'),
    //       name: 'Index',
    //       meta: { title: '首页', icon: 'home', affix: true }
    //     }
    //   ]
    // },
    {
        path: '/index',
        redirect: '/kd/integrated',
        hidden: true
    },
    {
        path: '',
        component: 'Layout',
        redirect: '/kd/integrated',
        meta: { title: '看板', icon: '组 24885' },
        children: [
            {
                path: 'kd/integrated',
                component: () => import('@/views/system/index.vue'),
                name: 'Integrated',
                meta: { title: '综合看板', icon: 'book-open-fill' }
            }
        ]
    },
    {
        path: '/bases',
        component: Layout,
        redirect: 'message',
        children: [
            {
                path: 'message',
                component: () => import('@/views/system/system/message/index.vue'),
                name: 'Message',
                meta: { title: '我的消息', icon: 'message' },
                hidden: true
            }
        ]
    },
    {
        path: '/user',
        component: Layout,
        hidden: true,
        redirect: 'noredirect',
        children: [
            {
                path: 'profile',
                component: () => import('@/views/system/system/user/profile/index.vue'),
                name: 'Profile',
                meta: { title: '个人中心', icon: 'user' }
            }
        ]
    },
    {
        path: '/system/notice/detail',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/system/system/notice/detail.vue'),
                name: 'noticeDetail',
                meta: {
                    title: '公告详情',
                    noCache: true,
                    activeMenu: '/system/notice',
                    breadcrumbParent: [{ title: '通知公告', path: '/system/notice' }]
                }
            }
        ]
    },
    {
        path: '/system',
        component: Layout,
        redirect: 'ai',
        // hidden: true,
        children: [...AIPublicRouter]
    }
];
