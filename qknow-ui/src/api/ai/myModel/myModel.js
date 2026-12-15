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
 * @file src/api/ai/myModel/myModel.js
 * @description Defines API requests for the ai module.
 * @author chuhongen
 * @created 2026-04-29
 */

import request from '@/utils/request';

// 更改模型是否启用
export function changeModelEnable(data) {
    return request({
        url: '/ai/model/changeModelEnable',
        method: 'put',
        data
    });
}

// 更改模型是否启用
export function getChatModelDict() {
    return request({
        url: '/ai/model/getChatModelDict',
        method: 'get'
    });
}

// 获取平台下模型列表
export function getModelPage(query) {
    return request({
        url: '/ai/model/getModelPage',
        method: 'get',
        params: query,
        timeout: 40 * 1000
    });
}

// 获取平台下模型列表
export function syncModel(keyId) {
    return request({
        url: '/ai/model/syncModel?keyId=' + keyId,
        method: 'get'
    });
}
