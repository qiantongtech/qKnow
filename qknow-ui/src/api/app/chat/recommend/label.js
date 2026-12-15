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
 * @file src/api/app/chat/recommend/label.js
 * @description Defines API requests for the app module.
 * @author guchunxiao
 * @created 2025-05-26
 */

import request from '@/utils/request';

// 查询知识推荐标签列表
export function listLabel(query) {
    return request({
        url: '/app/label/list',
        method: 'get',
        params: query
    });
}

// 查询知识推荐标签详细
export function getLabel(id) {
    return request({
        url: '/app/label/' + id,
        method: 'get'
    });
}

// 新增知识推荐标签
export function addLabel(data) {
    return request({
        url: '/app/label',
        method: 'post',
        data: data
    });
}

// 修改知识推荐标签
export function updateLabel(data) {
    return request({
        url: '/app/label',
        method: 'put',
        data: data
    });
}

// 删除知识推荐标签
export function delLabel(id) {
    return request({
        url: '/app/label/' + id,
        method: 'delete'
    });
}

// 修改搜索次数
export function updateSearchCount(data) {
    return request({
        url: '/app/label/updateSearchCount',
        method: 'put',
        data: data
    });
}

export function labelAllList() {
    return request({
        url: '/app/label/allList',
        method: 'get'
    });
}
