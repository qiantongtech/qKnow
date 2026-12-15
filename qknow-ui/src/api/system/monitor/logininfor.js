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
 * @file src/api/system/monitor/logininfor.js
 * @description Defines API requests for the system module.
 * @author guchunxiao
 * @created 2025-05-26
 */

import request from '@/utils/request.js';

// 查询登录日志列表
export function list(query) {
    return request({
        url: '/monitor/logininfor/list',
        method: 'get',
        params: query
    });
}

// 删除登录日志
export function delLogininfor(infoId) {
    return request({
        url: '/monitor/logininfor/' + infoId,
        method: 'delete'
    });
}

// 解锁用户登录状态
export function unlockLogininfor(userName) {
    return request({
        url: '/monitor/logininfor/unlock/' + userName,
        method: 'get'
    });
}

// 清空登录日志
export function cleanLogininfor() {
    return request({
        url: '/monitor/logininfor/clean',
        method: 'delete'
    });
}
