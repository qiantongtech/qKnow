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
 * @file src/api/kac/apply/apply.js
 * @description Defines API requests for the kac module.
 * @author guchunxiao
 * @created 2025-05-26
 */

import request from '@/utils/request';

// 查询应用管理列表
export function listApply(query) {
    return request({
        url: '/kac/apply/list',
        method: 'get',
        params: query
    });
}

// 查询应用管理详细
export function getApply(id) {
    return request({
        url: '/kac/apply/' + id,
        method: 'get'
    });
}

// 新增应用管理
export function addApply(data) {
    return request({
        url: '/kac/apply',
        method: 'post',
        data: data
    });
}

// 修改应用管理
export function updateApply(data) {
    return request({
        url: '/kac/apply',
        method: 'put',
        data: data
    });
}

// 删除应用管理
export function delApply(id) {
    return request({
        url: '/kac/apply/' + id,
        method: 'delete'
    });
}

// 查询应用管理详细
export function getByApplyIdId(applyId) {
    return request({
        url: '/kac/apply/apply/' + applyId,
        method: 'get'
    });
}

// 复制应用管理
export function copy(data) {
    return request({
        url: '/kac/apply/copy',
        method: 'post',
        data: data
    });
}
