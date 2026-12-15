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
 * @file src/api/ai/modelMarket/key.js
 * @description Defines API requests for the ai module.
 * @author chuhongen
 * @created 2026-04-29
 */

import request from '@/utils/request';

// 查询API秘钥列表
export function listKey(query) {
    return request({
        url: '/ai/key/list',
        method: 'get',
        params: query
    });
}

// 查询API秘钥列表
export function listByPlatform(platform) {
    return request({
        url: '/ai/key/listByPlatform?platform=' + platform,
        method: 'get'
    });
}

// 查询API秘钥列表
export function myModelPage(query) {
    return request({
        url: '/ai/key/myModelPage',
        method: 'get',
        params: query
    });
}

// 查询API秘钥详细
export function getKey(id) {
    return request({
        url: '/ai/key/' + id,
        method: 'get'
    });
}

// 查询API秘钥详细
export function getByPlatform(platform) {
    return request({
        url: '/ai/key/getByPlatform?platform=' + platform,
        method: 'get'
    });
}

// 新增API秘钥
export function addKey(data) {
    return request({
        url: '/ai/key',
        method: 'post',
        data: data
    });
}

// 修改API秘钥
export function updateKey(data) {
    return request({
        url: '/ai/key',
        method: 'put',
        data: data
    });
}

// 移除API秘钥
export function removeKey(id) {
    return request({
        url: '/ai/key/' + id,
        method: 'delete'
    });
}

// 移除API秘钥
export function submitBatch(data) {
    return request({
        url: '/ai/key/submitBatch',
        method: 'post',
        data: data
    });
}
