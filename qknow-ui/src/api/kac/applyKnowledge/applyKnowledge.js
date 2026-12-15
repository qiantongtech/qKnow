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
 * @file src/api/kac/applyKnowledge/applyKnowledge.js
 * @description Defines API requests for the kac module.
 * @author guchunxiao
 * @created 2025-05-26
 */

import request from '@/utils/request';

// 查询应用关联知识库列表
export function listKnowledge(query) {
    return request({
        url: '/kac/knowledge/list',
        method: 'get',
        params: query
    });
}

// 查询应用关联知识库详细
export function getKnowledge(id) {
    return request({
        url: '/kac/knowledge/' + id,
        method: 'get'
    });
}

// 新增应用关联知识库
export function addKnowledge(data) {
    return request({
        url: '/kac/knowledge',
        method: 'post',
        data: data
    });
}

// 修改应用关联知识库
export function updateKnowledge(data) {
    return request({
        url: '/kac/knowledge',
        method: 'put',
        data: data
    });
}

// 删除应用关联知识库
export function delKnowledge(id) {
    return request({
        url: '/kac/knowledge/' + id,
        method: 'delete'
    });
}
