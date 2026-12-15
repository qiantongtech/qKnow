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
 * @file src/api/system/system/message/message.js
 * @description Defines API requests for the system module.
 * @author guchunxiao
 * @created 2025-05-26
 */

import request from '@/utils/request';

// 查询消息列表
export function listMessage(query) {
    return request({
        url: '/system/message/list',
        method: 'get',
        params: query
    });
}

// 查询消息详细
export function getMessage(id) {
    return request({
        url: '/system/message/' + id,
        method: 'get'
    });
}

export function getNum(query) {
    return request({
        url: '/system/message/getNum',
        method: 'get',
        params: query
    });
}

// 新增消息
export function addMessage(data) {
    return request({
        url: '/system/message',
        method: 'post',
        data: data
    });
}

// 修改消息
export function updateMessage(data) {
    return request({
        url: '/system/message',
        method: 'put',
        data: data
    });
}

// 删除消息
export function delMessage(id) {
    return request({
        url: '/system/message/' + id,
        method: 'delete'
    });
}

// 已读消息
export function read(id) {
    return request({
        url: '/system/message/read?id=' + id,
        method: 'post'
    });
}

// 全部已读
export function readAll() {
    return request({
        url: '/system/message/readAll',
        method: 'post'
    });
}
