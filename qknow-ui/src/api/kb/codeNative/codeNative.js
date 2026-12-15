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
 * @file src/api/kb/codeNative/codeNative.js
 * @description Defines API requests for the kb module.
 * @author fangbiao
 * @created 2026-01-29
 */

import request from '@/utils/request';

// 查询bot 管理详细
export function getByBotId(botId) {
    return request({
        url: '/kb/codeNative/' + botId,
        method: 'get'
    });
}

// 修改bot 管理
export function submitCodeNative(data) {
    return request({
        url: '/kb/codeNative/submit',
        method: 'post',
        data: data
    });
}
