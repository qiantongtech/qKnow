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
 * @file src/api/retriever/resources.js
 * @description Defines API requests for the retriever module.
 * @author fangbiao
 * @created 2026-01-29
 */

import request from '@/utils/request';

// 查询检索的资源列表
export function listResources(query) {
    return request({
        url: '/app/resources/list',
        method: 'get',
        params: query
    });
}

export function listByMessage(query) {
    return request({
        url: '/app/resources/listByMessage',
        method: 'get',
        params: query
    });
}

// 查询检索的资源详细
export function getResources(id) {
    return request({
        url: '/app/resources/' + id,
        method: 'get'
    });
}

// 新增检索的资源
export function addResources(data) {
    return request({
        url: '/app/resources',
        method: 'post',
        data: data
    });
}

// 修改检索的资源
export function updateResources(data) {
    return request({
        url: '/app/resources',
        method: 'put',
        data: data
    });
}

// 删除检索的资源
export function delResources(id) {
    return request({
        url: '/app/resources/' + id,
        method: 'delete'
    });
}
