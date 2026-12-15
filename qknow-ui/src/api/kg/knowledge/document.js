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
 * @file src/api/kg/knowledge/document.js
 * @description Defines API requests for the kg module.
 * @author fangbiao
 * @created 2026-01-29
 */

import request from '@/utils/request';

// 查询知识文件列表
export function listDocument(query) {
    return request({
        url: '/kg/document/list',
        method: 'get',
        params: query
    });
}

export function getFileTypes() {
    return request({
        url: '/kg/document/getFileTypes',
        method: 'get'
    });
}

// 查询知识文件详细
export function getDocument(id) {
    return request({
        url: '/kg/document/' + id,
        method: 'get'
    });
}

// 新增知识文件
export function addDocument(data) {
    return request({
        url: '/kg/document',
        method: 'post',
        data: data
    });
}

// 修改知识文件
export function updateDocument(data) {
    return request({
        url: '/kg/document',
        method: 'put',
        data: data
    });
}

// 删除知识文件
export function delDocument(id) {
    return request({
        url: '/kg/document/' + id,
        method: 'delete'
    });
}

export function kgTrackCount(data) {
    return request({
        url: '/kg/document/trackCount',
        method: 'post',
        data: data
    });
}
