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
 * @file src/api/kmc/kmcCategory/kmcCategory.js
 * @description Defines API requests for the kmc module.
 * @author guchunxiao
 * @created 2025-05-26
 */

import request from '@/utils/request';

// 查询知识分类列表
export function listKmcCategory(query) {
    return request({
        url: '/kmc/kmcCategory/list',
        method: 'get',
        params: query
    });
}

// 查询知识分类详细
export function getKmcCategory(id) {
    return request({
        url: '/kmc/kmcCategory/' + id,
        method: 'get'
    });
}

// 新增知识分类
export function addKmcCategory(data) {
    return request({
        url: '/kmc/kmcCategory',
        method: 'post',
        data: data
    });
}

// 修改知识分类
export function updateKmcCategory(data) {
    return request({
        url: '/kmc/kmcCategory',
        method: 'put',
        data: data
    });
}

// 删除知识分类
export function delKmcCategory(id) {
    return request({
        url: '/kmc/kmcCategory/' + id,
        method: 'delete'
    });
}

// 查询全部知识分类数据
export function getAllList(query) {
    return request({
        url: '/kmc/kmcCategory/allList',
        method: 'get',
        params: query
    });
}

// 查询部门下拉树结构
export function kmcCategoryTree(query) {
    return request({
        url: '/kmc/kmcCategory/kmcCategoryTree',
        method: 'get',
        params: query
    });
}
