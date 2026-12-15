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
 * @file src/api/app/chat/workflow/log.js
 * @description Defines API requests for the app module.
 * @author fangbiao
 * @created 2026-01-29
 */

import { fetchEventSource } from '@microsoft/fetch-event-source';

import request from '@/utils/request';
import { getToken } from '@/utils/auth';

// 查询工作流运行记录列表
export function listLog(query) {
    return request({
        url: '/app/log/list',
        method: 'get',
        params: query
    });
}

// 查询工作流运行记录详细
export function getLog(id) {
    return request({
        url: '/app/log/' + id,
        method: 'get'
    });
}

// 新增工作流运行记录
export function addLog(data) {
    return request({
        url: '/app/log',
        method: 'post',
        data: data
    });
}

// 修改工作流运行记录
export function updateLog(data) {
    return request({
        url: '/app/log',
        method: 'put',
        data: data
    });
}

// 删除工作流运行记录
export function delLog(id) {
    return request({
        url: '/app/log/' + id,
        method: 'delete'
    });
}

export function getParameters(query) {
    return request({
        url: '/app/log/getParameters',
        method: 'get',
        params: query
    });
}

export function uploadFile(data) {
    return request({
        url: '/app/log/uploadFile',
        method: 'post',
        data: data
    });
}

export function runWorkflow(chatTypeId, parameters, ctrl, onMessage, onError, onClose) {
    const token = getToken();
    return fetchEventSource(`${import.meta.env.VITE_APP_BASE_API}/app/log/runWorkflow`, {
        method: 'post',
        headers: {
            'Content-Type': 'application/json',
            Authorization: `Bearer ${token}`
        },
        body: JSON.stringify({
            chatTypeId: chatTypeId,
            parameters: parameters
        }),
        openWhenHidden: true,
        onmessage: onMessage,
        onerror: onError,
        onclose: onClose,
        signal: ctrl.signal
    });
}
