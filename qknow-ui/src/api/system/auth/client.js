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
 * @file src/api/system/auth/client.js
 * @description Defines API requests for the system module.
 * @author guchunxiao
 * @created 2025-05-26
 */

import request from '@/utils/request.js';

// 查询应用管理列表
export function listClient(query) {
    return request({
        url: '/auth/client/list',
        method: 'get',
        params: query
    });
}

// 查询应用管理详细
export function getClient(id) {
    return request({
        url: '/auth/client/' + id,
        method: 'get'
    });
}

// 新增应用管理
export function addClient(data) {
    return request({
        url: '/auth/client',
        method: 'post',
        data: data
    });
}

// 修改应用管理
export function updateClient(data) {
    return request({
        url: '/auth/client',
        method: 'put',
        data: data
    });
}

// 删除应用管理
export function delClient(id) {
    return request({
        url: '/auth/client/' + id,
        method: 'delete'
    });
}
