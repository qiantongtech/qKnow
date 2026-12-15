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
 * @file src/router/kmc/dynamic/index.js
 * @description Defines application route registration and navigation behavior.
 * @author fangbiao
 * @created 2026-01-29
 */

/* Layout */
import Layout from '@/layout/index.vue';

// 系统模块动态路由，基于用户权限动态去加载
export default [
    {
        path: '/kmc',
        component: Layout,
        permissions: ['kmc:knowledgeBase:knowledgebase:list'],
        children: [
            {
                path: 'knowledgeBase',
                component: () => import('@/views/kmc/knowledgeBase/index.vue'),
                meta: {
                    title: '知识库',
                    activeMenu: '/kmc/knowledgeBase',
                    tagsView: false,
                    sidebar: false
                } // 标记此页面不使用标签视图
            }
        ]
    }
];
