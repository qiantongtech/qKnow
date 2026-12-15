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
 * @file src/api/system/auth/user.js
 * @description Defines API requests for the system module.
 * @author guchunxiao
 * @created 2025-05-26
 */

import request from '@/utils/request.js';

// 查询应用和用户关联列表
export function listUser(query) {
    return request({
        url: '/auth/user/list',
        method: 'get',
        params: query
    });
}

// 查询应用和用户关联详细
export function getUser(clientId) {
    return request({
        url: '/auth/user/' + clientId,
        method: 'get'
    });
}

// 新增应用和用户关联
export function addUser(data) {
    return request({
        url: '/auth/user',
        method: 'post',
        data: data
    });
}

// 修改应用和用户关联
export function updateUser(data) {
    return request({
        url: '/auth/user',
        method: 'put',
        data: data
    });
}

// 删除应用和用户关联
export function delUser(clientId) {
    return request({
        url: '/auth/user/' + clientId,
        method: 'delete'
    });
}
