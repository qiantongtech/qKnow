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
 * @file src/api/kg/knowledge/category.js
 * @description Defines API requests for the kg module.
 * @author fangbiao
 * @created 2026-01-29
 */

import request from '@/utils/request';

// 查询知识分类列表
export function listCategory(query) {
    return request({
        url: '/kg/category/list',
        method: 'get',
        params: query
    });
}

export function getAllList(query) {
    return request({
        url: '/kg/category/allList',
        method: 'get',
        params: query
    });
}

// 查询知识分类详细
export function getCategory(id) {
    return request({
        url: '/kg/category/' + id,
        method: 'get'
    });
}

// 新增知识分类
export function addCategory(data) {
    return request({
        url: '/kg/category',
        method: 'post',
        data: data
    });
}

// 修改知识分类
export function updateCategory(data) {
    return request({
        url: '/kg/category',
        method: 'put',
        data: data
    });
}

// 删除知识分类
export function delCategory(id) {
    return request({
        url: '/kg/category/' + id,
        method: 'delete'
    });
}
