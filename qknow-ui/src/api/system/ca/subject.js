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
 * @file src/api/system/ca/subject.js
 * @description Defines API requests for the system module.
 * @author guchunxiao
 * @created 2025-05-26
 */

import request from '@/utils/request.js';

// 查询主体管理列表
export function listSubject(query) {
    return request({
        url: '/ca/subject/list',
        method: 'get',
        params: query
    });
}

// 查询主体管理详细
export function getSubject(id) {
    return request({
        url: '/ca/subject/' + id,
        method: 'get'
    });
}

// 新增主体管理
export function addSubject(data) {
    return request({
        url: '/ca/subject',
        method: 'post',
        data: data
    });
}

// 修改主体管理
export function updateSubject(data) {
    return request({
        url: '/ca/subject',
        method: 'put',
        data: data
    });
}

// 删除主体管理
export function delSubject(id) {
    return request({
        url: '/ca/subject/' + id,
        method: 'delete'
    });
}
