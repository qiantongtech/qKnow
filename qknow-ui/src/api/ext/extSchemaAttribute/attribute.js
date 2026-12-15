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
 * @file src/api/ext/extSchemaAttribute/attribute.js
 * @description Defines API requests for the ext module.
 * @author guchunxiao
 * @created 2025-05-26
 */

import request from '@/utils/request';

// 查询概念属性列表
export function listAttribute(query) {
    return request({
        url: '/ext/attribute/list',
        method: 'get',
        params: query
    });
}

// 查询概念属性详细
export function getAttribute(id) {
    return request({
        url: '/ext/attribute/' + id,
        method: 'get'
    });
}

// 新增概念属性
export function addAttribute(data) {
    return request({
        url: '/ext/attribute',
        method: 'post',
        data: data
    });
}

// 修改概念属性
export function updateAttribute(data) {
    return request({
        url: '/ext/attribute',
        method: 'put',
        data: data
    });
}

// 删除概念属性
export function delAttribute(id) {
    return request({
        url: '/ext/attribute/' + id,
        method: 'delete'
    });
}

// 查询概念属性列表
export function getAllExtSchemaAttributeList(query) {
    return request({
        url: '/ext/attribute/getAllExtSchemaAttributeList',
        method: 'get',
        params: query
    });
}
