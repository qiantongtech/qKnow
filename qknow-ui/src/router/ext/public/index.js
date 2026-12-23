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
 * @file src/router/ext/public/index.js
 * @description Defines application route registration and navigation behavior.
 * @author guchunxiao
 * @created 2025-05-26
 */

import Layout from '@/layout/index.vue';

export default [
    {
        path: 'ext/unstructTask/detail',
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/ext/extUnstructTask/detail/index.vue'),
                name: 'ExtUnstructTaskDetail',
                meta: { title: '非结构化抽取详情', activeMenu: '/kg/ext/unstructTask' }
            }
        ]
    },
    {
        path: 'ext/extStructTask/detail',
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/ext/extStructTask/detail/index.vue'),
                name: 'ExtStructTaskDetail',
                meta: { title: '结构化抽取详情', activeMenu: '/kg/ext/extStructTask' }
            }
        ]
    },
    {
        path: 'ext/extSchemaDetail',
        hidden: true,
        children: [
            {
                path: 'schemaDetail',
                component: () => import('@/views/ext/extSchema/detail/index.vue'),
                name: 'tree',
                meta: { title: '概念配置属性', activeMenu: '/kg/ext/schema' }
            }
        ]
    },
    {
        path: 'ext/extractResults',
        redirect: 'extractResults',
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/app/graphExploration/index.vue'),
                name: 'extractResultsIndex',
                meta: { title: '非结构化抽取结果', activeMenu: '/kg/ext/unstructTask' }
            }
        ]
    },
    {
        path: 'ext/structuredResult',
        redirect: 'structuredResult',
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/app/graphExploration/index.vue'),
                name: 'structuredResultIndex',
                meta: { title: '结构化抽取结果', activeMenu: '/kg/ext/extStructTask' }
            }
        ]
    },
    {
        path: 'ext/addStructTask',
        redirect: 'addStructTask',
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/ext/extStructTask/add/index.vue'),
                name: 'addStructTaskIndex',
                meta: { title: '添加结构化抽取', activeMenu: '/kg/ext/extStructTask' }
            }
        ]
    },
    {
        path: 'ext/editStructTask',
        redirect: 'editStructTask',
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/ext/extStructTask/add/index.vue'),
                name: 'editStructTaskIndex',
                meta: { title: '修改结构化抽取', activeMenu: '/kg/ext/extStructTask' }
            }
        ]
    }
];
