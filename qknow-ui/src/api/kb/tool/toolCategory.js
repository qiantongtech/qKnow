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
 * @file src/api/kb/tool/toolCategory.js
 * @description Defines API requests for the kb module.
 * @author fangbiao
 * @created 2026-07-07
 */

import request from '@/utils/request';

// 查询知识分类详细
export function getToolCategory(id) {
    return request({
        url: '/kb/toolCategory/' + id,
        method: 'get'
    });
}

// 新增知识分类
export function addToolCategory(data) {
    return request({
        url: '/kb/toolCategory',
        method: 'post',
        data: data
    });
}

// 修改知识分类
export function updateToolCategory(data) {
    return request({
        url: '/kb/toolCategory',
        method: 'put',
        data: data
    });
}

// 删除知识分类
export function delToolCategory(id) {
    return request({
        url: '/kb/toolCategory/' + id,
        method: 'delete'
    });
}

// 查询全部知识分类数据
export function getAllList(query) {
    return request({
        url: '/kb/toolCategory/allList',
        method: 'get',
        params: query
    });
}

// 查询部门下拉树结构
export function ToolCategoryTree(query) {
    return request({
        url: '/kb/toolCategory/kmcCategoryTree',
        method: 'get',
        params: query
    });
}
// 查询部门下拉树结构
export function categoryTree() {
    return request({
        url: '/kb/toolCategory/tree',
        method: 'get'
    });
}
