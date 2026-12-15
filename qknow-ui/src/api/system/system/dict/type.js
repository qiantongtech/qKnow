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
 * @file src/api/system/system/dict/type.js
 * @description Defines API requests for the system module.
 * @author guchunxiao
 * @created 2025-05-26
 */

import request from '@/utils/request.js';

// 查询字典类型列表
export function listType(query) {
    return request({
        url: '/system/dict/type/list',
        method: 'get',
        params: query
    });
}

// 查询字典类型详细
export function getType(dictId) {
    return request({
        url: '/system/dict/type/' + dictId,
        method: 'get'
    });
}

// 新增字典类型
export function addType(data) {
    return request({
        url: '/system/dict/type',
        method: 'post',
        data: data
    });
}

// 修改字典类型
export function updateType(data) {
    return request({
        url: '/system/dict/type',
        method: 'put',
        data: data
    });
}

// 删除字典类型
export function delType(dictId) {
    return request({
        url: '/system/dict/type/' + dictId,
        method: 'delete'
    });
}

// 刷新字典缓存
export function refreshCache() {
    return request({
        url: '/system/dict/type/refreshCache',
        method: 'delete'
    });
}

// 获取字典选择框列表
export function optionselect() {
    return request({
        url: '/system/dict/type/optionselect',
        method: 'get'
    });
}
