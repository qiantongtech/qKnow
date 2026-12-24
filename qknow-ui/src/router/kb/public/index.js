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
 * @file src/router/kb/public/index.js
 * @description Defines application route registration and navigation behavior.
 * @author fangbiao
 * @created 2026-01-29
 */

/* Layout */
import Layout from '@/layout/index.vue';

// 知识应用模块动公共路由
export default [
    {
        path: '/kb',
        component: Layout,
        redirect: 'kbTool',
        hidden: true,
        children: [
            {
                path: 'tool/toolDetail',
                component: () => import('@/views/kb/tool/detail/index.vue'),
                name: 'Method',
                meta: { title: '工具管理详情', activeMenu: '/kb/tool/tool' }
            }
        ]
    },
    {
        path: '/kb',
        component: Layout,
        redirect: 'kbAgent',
        hidden: true,
        children: [
            {
                name: 'agent',
                path: 'bot/agent/build',
                component: () => import('@/views/kb/agent/index.vue'),
                meta: { title: 'Agent编排', activeMenu: '/kb/bot/agent' }
            }
        ]
    },
    {
        path: '/kb',
        component: Layout,
        children: [
            {
                path: 'bot/processflow',
                component: () => import('@/views/kb/bot/build/index.vue'),
                name: 'ProcessFlow',
                meta: { title: 'Bot构建', activeMenu: '/kb/bot' }
            },
            {
                path: 'bot/codeNative',
                component: () => import('@/views/kb/codeNative/index.vue'),
                name: 'CodeNative',
                meta: { title: '白盒化开发', activeMenu: '/system/bot' }
            },
            {
                path: 'bot/workflow/detail',
                component: () => import('@/views/kb/bot/detail/index.vue'),
                name: 'workflowDetail',
                meta: { title: '工作流详情', activeMenu: '/kb/bot/workflow' }
            },
            {
                path: 'bot/chatflow/detail',
                component: () => import('@/views/kb/bot/detail/index.vue'),
                name: 'chatflowDetail',
                meta: { title: 'Chatflow详情', activeMenu: '/kb/bot/chatflow' }
            },
            {
                path: 'bot/agent/detail',
                component: () => import('@/views/kb/bot/detail/index.vue'),
                name: 'agentDetail',
                meta: { title: 'agent详情', activeMenu: '/kb/bot/agent' }
            },
            {
                path: 'mcp/mcpConfigDetail',
                component: () => import('@/views/kb/mcp/detail/index.vue'),
                name: 'mcpDetail',
                meta: { title: 'MCP 详情', activeMenu: '/kb/mcp' }
            }
        ]
    }
];
