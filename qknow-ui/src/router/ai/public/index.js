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
 * @file src/router/ai/public/index.js
 * @description Defines application route registration and navigation behavior.
 * @author chuhongen
 * @created 2026-04-29
 */

export default [
    {
        path: '/system/ai/modelMarket',
        hidden: true,
        children: [
            {
                path: 'detail',
                component: () => import('@/views/ai/modelMarket/detail/index.vue'),
                name: 'ModelMarketDetail',
                meta: { title: '模型详情', activeMenu: '/system/ai/modelMarket' }
            }
        ]
    },
    {
        path: '/system/ai/myModel',
        hidden: true,
        children: [
            {
                path: 'detail',
                component: () => import('@/views/ai/modelMarket/detail/index.vue'),
                name: 'myModelDetail',
                meta: { title: '模型详情', activeMenu: '/system/ai/myModel' }
            }
        ]
    }
];
