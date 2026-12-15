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
 * @file src/api/kac/solution/solutionApply.js
 * @description Defines API requests for the kac module.
 * @author guchunxiao
 * @created 2025-05-26
 */

import request from '@/utils/request';

// 查询解决方案关联应用列表
export function listSolutionApply(query) {
    return request({
        url: '/kac/solutionApply/list',
        method: 'get',
        params: query
    });
}

// 查询解决方案关联应用详细
export function getSolutionApply(id) {
    return request({
        url: '/kac/solutionApply/' + id,
        method: 'get'
    });
}

// 新增解决方案关联应用
export function addSolutionApply(data) {
    return request({
        url: '/kac/solutionApply',
        method: 'post',
        data: data
    });
}

// 修改解决方案关联应用
export function updateSolutionApply(data) {
    return request({
        url: '/kac/solutionApply',
        method: 'put',
        data: data
    });
}

// 删除解决方案关联应用
export function delSolutionApply(id) {
    return request({
        url: '/kac/solutionApply/' + id,
        method: 'delete'
    });
}
