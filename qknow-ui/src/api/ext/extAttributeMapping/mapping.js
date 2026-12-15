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
 * @file src/api/ext/extAttributeMapping/mapping.js
 * @description Defines API requests for the ext module.
 * @author guchunxiao
 * @created 2025-05-26
 */

import request from '@/utils/request';

// 查询属性映射列表
export function listMapping(query) {
    return request({
        url: '/ext/extAttribute/list',
        method: 'get',
        params: query
    });
}

// 查询属性映射详细
export function getMapping(id) {
    return request({
        url: '/ext/extAttribute/' + id,
        method: 'get'
    });
}

// 新增属性映射
export function addMapping(data) {
    return request({
        url: '/ext/extAttribute',
        method: 'post',
        data: data
    });
}

// 修改属性映射
export function updateMapping(data) {
    return request({
        url: '/ext/extAttribute',
        method: 'put',
        data: data
    });
}

// 删除属性映射
export function delMapping(id) {
    return request({
        url: '/ext/extAttribute/' + id,
        method: 'delete'
    });
}
