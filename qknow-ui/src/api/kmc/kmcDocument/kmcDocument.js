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
 * @file src/api/kmc/kmcDocument/kmcDocument.js
 * @description Defines API requests for the kmc module.
 * @author guchunxiao
 * @created 2025-05-26
 */

import request from '@/utils/request';

// 查询知识文件列表
export function listDocument(query) {
    return request({
        url: '/kmcDocument/document/list',
        method: 'get',
        params: query
    });
}

// 查询知识文件详细
export function getDocument(id) {
    return request({
        url: '/kmcDocument/document/' + id,
        method: 'get'
    });
}

// 新增知识文件
export function addDocument(data) {
    return request({
        url: '/kmcDocument/document',
        method: 'post',
        data: data
    });
}

// 修改知识文件
export function updateDocument(data) {
    return request({
        url: '/kmcDocument/document',
        method: 'put',
        data: data
    });
}

// 删除知识文件
export function delDocument(id) {
    return request({
        url: '/kmcDocument/document/' + id,
        method: 'delete'
    });
}

// 获取文件的base64编码
export function getPdfPreview(data) {
    return request({
        url: '/kmcDocument/document/getPdfPreview',
        method: 'post',
        data: data
    });
}

// 修改下载次数并返回修改后的该条数据
export function updateDownloadCount(id) {
    return request({
        url: '/kmcDocument/document/downloadCount/' + id,
        method: 'get'
    });
}

// 修改预览次数并返回修改后的该条数据
export function updatePreviewCount(id) {
    return request({
        url: '/kmcDocument/document/previewCount/' + id,
        method: 'get'
    });
}

// 根据条件查询知识文件列表
export function selectList(query) {
    return request({
        url: '/kmcDocument/document/selectList',
        method: 'get',
        params: query
    });
}

// 获取多少种类型及每种类型下面的文件数量
export function getFileTypes(id) {
    return request({
        url: '/kmcDocument/document/getFileTypes/' + id,
        method: 'get'
    });
}

export function trackCount(data) {
    return request({
        url: '/kmcDocument/document/trackCount',
        method: 'post',
        data: data
    });
}

export function getOne(id) {
    return request({
        url: '/kmcDocument/document/getOne/' + id,
        method: 'get'
    });
}

export function checkFileName(data) {
    return request({
        url: '/kmcDocument/document/checkFileName',
        method: 'get',
        params: data
    });
}
