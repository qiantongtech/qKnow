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
 * @file src/api/system/ca/cert.js
 * @description Defines API requests for the system module.
 * @author guchunxiao
 * @created 2025-05-26
 */

import request from '@/utils/request.js';

// 查询证书管理列表
export function listCert(query) {
    return request({
        url: '/ca/cert/list',
        method: 'get',
        params: query
    });
}

// 查询证书管理详细
export function getCert(id) {
    return request({
        url: '/ca/cert/' + id,
        method: 'get'
    });
}

// 新增证书管理
export function addCert(data) {
    return request({
        url: '/ca/cert',
        method: 'post',
        data: data
    });
}

// 修改证书管理
export function updateCert(data) {
    return request({
        url: '/ca/cert',
        method: 'put',
        data: data
    });
}

// 删除证书管理
export function delCert(id) {
    return request({
        url: '/ca/cert/' + id,
        method: 'delete'
    });
}
