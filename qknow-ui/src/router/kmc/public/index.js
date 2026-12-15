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
 * @file src/router/kmc/public/index.js
 * @description Defines application route registration and navigation behavior.
 * @author guchunxiao
 * @created 2025-05-26
 */

import Layout from '@/layout/index.vue';

export default [
    {
        path: '/kmc',
        component: Layout,
        redirect: 'knowledgeBaseEdit',
        children: [
            {
                path: 'knowledgeBase/add',
                component: () => import('@/views/kmc/knowledgeBase/components/settings.vue'),
                name: 'settingsAdd',
                meta: { title: '添加知识库', tagsView: false, sidebar: false },
                hidden: true
            }
        ]
    },
    {
        path: '/kmc/:kbId',
        component: Layout,
        children: [
            {
                path: 'recallLog',
                component: () => import('@/views/kmc/knowledgeBase/components/recallLog.vue'),
                name: 'recallLog',
                meta: { title: '召回测试记录', activeMenu: '/kmc/:kbId/recall' },
                hidden: true
            },
            {
                path: 'knowledgeSegment/index',
                component: () => import('@/views/kmc/knowledgeSegment/index.vue'),
                name: 'segmentIndex',
                meta: { title: '分段列表', activeMenu: '/kmc/:kbId/kmcDocument' },
                hidden: true
            },
            {
                path: 'knowledgeSegment/detail',
                component: () => import('@/views/kmc/knowledgeSegment/detail/index.vue'),
                name: 'segmentEdit',
                meta: { title: '分段详情', activeMenu: '/kmc/:kbId/knowledgeSegment/detail' },
                hidden: true
            },
            {
                path: 'kmcDocument/add',
                component: () => import('@/views/kmc/kmcDocument/selection/add.vue'),
                name: 'kmcDocumentAdd',
                meta: { title: '新增知识文件', activeMenu: '/kmc/:kbId/kmcDocument' },
                hidden: true
            },
            {
                path: 'kmcDocument/edit',
                component: () => import('@/views/kmc/kmcDocument/selection/add.vue'),
                name: 'kmcDocumentEdit',
                meta: { title: '修改知识文件', activeMenu: '/kmc/:kbId/kmcDocument' },
                hidden: true
            },
            {
                path: 'kmcDocument/storageSync',
                component: () => import('@/views/kmc/kmcDocument/storageSync/index.vue'),
                name: 'kmcDocumentStorageSync',
                meta: { title: '数据同步', activeMenu: '/kmc/:kbId/kmcDocument' },
                hidden: true
            }
        ]
    }
];
