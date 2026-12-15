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
 * @file src/api/app/chat/type/index.js
 * @description Defines API requests for the app module.
 * @author fangbiao
 * @created 2026-01-29
 */

import request from '@/utils/request';

// 查询ai应用类型列表
export function listType(query) {
    return request({
        url: '/app/type/list',
        method: 'get',
        params: query
    });
}

// 查询ai应用类型详细
export function getType(id) {
    return request({
        url: '/app/type/' + id,
        method: 'get'
    });
}

// 新增ai应用类型
export function addType(data) {
    return request({
        url: '/app/type',
        method: 'post',
        data: data
    });
}

// 修改ai应用类型
export function updateType(data) {
    return request({
        url: '/app/type',
        method: 'put',
        data: data
    });
}

// 删除ai应用类型
export function delType(id) {
    return request({
        url: '/app/type/' + id,
        method: 'delete'
    });
}

// 修改ai应用类型状态
export function updateTypeStatus(data) {
    return request({
        url: '/app/type/editStatus',
        method: 'put',
        data: data
    });
}

export function getChatFlowEnableList() {
    return request({
        url: '/app/type/getChatFlowEnableList',
        method: 'get'
    });
}

export function getWorkFlowEnableList() {
    return request({
        url: '/app/type/getWorkFlowEnableList',
        method: 'get'
    });
}
