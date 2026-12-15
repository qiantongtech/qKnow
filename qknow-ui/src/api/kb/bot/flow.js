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
 * @file src/api/kb/bot/flow.js
 * @description Defines API requests for the kb module.
 * @author chuhongen
 * @created 2026-05-07
 */

import { fetchEventSource } from '@microsoft/fetch-event-source';

import request from '@/utils/request.js';
import { getToken } from '@/utils/auth';
const token = getToken();
// 获取流程
export function getFlow(botId) {
    return request({
        url: '/kb/flow?botId=' + botId,
        method: 'get'
    });
}

// 新增或修改流程
export function submitFlow(data) {
    return request({
        url: '/kb/flow',
        method: 'post',
        data: data
    });
}

// 运行流程
/*数据格式
{
    "flow": {
        "botId": 1,
        "nodes": [],
        "edges": []
    },
    "input": {
        "query": "你好"
    }
}
 */
export function executeFlow(data) {
    return request({
        url: '/kb/flow/executeFlow',
        method: 'post',
        data: data
    });
}

// 流式运行，输入与 executeFlow 相同
export function executeFlowStream(data) {
    return request({
        url: '/kb/flow/executeFlowStream',
        method: 'post',
        data: data
    });
}

export const ProcessFlow = {
    executeFlowStream: async (flow, input, ctrl, onMessage, onError, onClose) => {
        return fetchEventSource(`${import.meta.env.VITE_APP_BASE_API}/kb/flow/testExecuteFlow`, {
            method: 'post',
            headers: {
                'Content-Type': 'application/json',
                Authorization: `Bearer ${token}`
            },
            openWhenHidden: true,
            body: JSON.stringify({
                flow: flow,
                input: input
            }),
            onmessage: onMessage,
            onerror: onError,
            onclose: onClose,
            signal: ctrl.signal
        });
    }
};
export const ProcessChstFlow = {
    executeChatflowDebugStream: async (
        flow,
        input,
        messageList,
        ctrl,
        onMessage,
        onError,
        onClose
    ) => {
        return fetchEventSource(
            `${import.meta.env.VITE_APP_BASE_API}/kb/flow/testExecuteChatFlow`,
            {
                method: 'post',
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${token}`
                },
                openWhenHidden: true,
                body: JSON.stringify({
                    flow: flow,
                    input: input,
                    messageList: messageList
                }),
                onmessage: onMessage,
                onerror: onError,
                onclose: onClose,
                signal: ctrl.signal
            }
        );
    }
};
