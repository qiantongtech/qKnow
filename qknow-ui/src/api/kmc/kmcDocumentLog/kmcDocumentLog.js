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
 * @file src/api/kmc/kmcDocumentLog/kmcDocumentLog.js
 * @description Defines API requests for the kmc module.
 * @author guchunxiao
 * @created 2025-05-26
 */

import request from '@/utils/request';

// 查询文件操作日志列表
export function listKmcDocumentLog(query) {
    return request({
        url: '/kmc/kmcDocumentLog/list',
        method: 'get',
        params: query
    });
}

// 查询文件操作日志详细
export function getKmcDocumentLog(id) {
    return request({
        url: '/kmc/kmcDocumentLog/' + id,
        method: 'get'
    });
}

// 新增文件操作日志
export function addKmcDocumentLog(data) {
    return request({
        url: '/kmc/kmcDocumentLog',
        method: 'post',
        data: data
    });
}

// 修改文件操作日志
export function updateKmcDocumentLog(data) {
    return request({
        url: '/kmc/kmcDocumentLog',
        method: 'put',
        data: data
    });
}

// 删除文件操作日志
export function delKmcDocumentLog(id) {
    return request({
        url: '/kmc/kmcDocumentLog/' + id,
        method: 'delete'
    });
}

export function getUserAttention(query) {
    return request({
        url: '/kmc/kmcDocumentLog/getUserAttention',
        method: 'get',
        params: query
    });
}
