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
 * @file src/api/kb/tool/method.js
 * @description Defines API requests for the kb module.
 * @author fangbiao
 * @created 2026-01-29
 */

import request from '@/utils/request';

// 查询工具方法列表
export function listMethod(query) {
    return request({
        url: '/kb/method/list',
        method: 'get',
        params: query
    });
}

// 查询工具方法详细
export function getMethod(id) {
    return request({
        url: '/kb/method/' + id,
        method: 'get'
    });
}

// 新增工具方法
export function addMethod(data) {
    return request({
        url: '/kb/method',
        method: 'post',
        data: data
    });
}

// 修改工具方法
export function updateMethod(data) {
    return request({
        url: '/kb/method',
        method: 'put',
        data: data
    });
}

// 删除工具方法
export function delMethod(id) {
    return request({
        url: '/kb/method/' + id,
        method: 'delete'
    });
}
