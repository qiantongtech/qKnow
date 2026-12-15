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
 * @file src/router/kac/public/index.js
 * @description Defines application route registration and navigation behavior.
 * @author fangbiao
 * @created 2026-01-29
 */

/* Layout */
import Layout from '@/layout/index.vue';

// 应用中心模块动公共路由
export default [
    {
        path: '/kac',
        component: Layout,
        redirect: '/kac/horizontal',
        hidden: true,
        children: [
            {
                path: 'horizontal/horizontalDetail',
                component: () => import('@/views/kac/horizontal/detail/index.vue'),
                name: 'horizontalDetail',
                meta: { title: '横向通用应用详情', activeMenu: '/kac/horizontal' }
            },
            {
                path: 'myApp/myAppDetail',
                component: () => import('@/views/kac/horizontal/detail/index.vue'),
                name: 'myAppDetail',
                meta: { title: '我的应用详情', activeMenu: '/kac/myApp' }
            },
            {
                path: 'vertical/verticalDetail',
                component: () => import('@/views/kac/horizontal/detail/index.vue'),
                name: 'verticalDetail',
                meta: { title: '纵向行业应用详情', activeMenu: '/kac/vertical' }
            }
        ]
    }
];
