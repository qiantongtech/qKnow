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
 * @file src/api/ext/extUnstructTask/unstructTask.js
 * @description Defines API requests for the ext module.
 * @author guchunxiao
 * @created 2025-05-26
 */

import request from '@/utils/request';

export function getTaskTextList(query) {
    return request({
        url: '/ext/unstructTask/getTaskTextList',
        method: 'get',
        params: query
    });
}

export function getExtExtractionData(query) {
    return request({
        url: '/ext/unstructTask/getExtExtractionData',
        method: 'get',
        params: query
    });
}

export function getExtExtraction(query) {
    return request({
        url: '/ext/unstructTask/getExtExtraction',
        method: 'get',
        params: query
    });
}

// 图谱探索暂用
export function getExtractionAllData(query) {
    return request({
        url: '/ext/unstructTask/getExtractionAllData',
        method: 'get',
        params: query
    });
}

export function deleteNode(id) {
    return request({
        url: '/ext/unstructTask/deleteNode?id=' + id,
        method: 'post'
    });
}

export function executeExtraction(data) {
    return request({
        url: '/ext/unstructTask/executeExtraction',
        method: 'post',
        data: data
    });
}

//发布
export function strutReleaseByTaskId(data) {
    return request({
        url: '/ext/unstructTask/releaseByTaskId',
        method: 'post',
        data: data
    });
}

//取消发布
export function strutCancelReleaseByTaskId(data) {
    return request({
        url: '/ext/unstructTask/cancelReleaseByTaskId',
        method: 'post',
        data: data
    });
}

// 查询非结构化抽取任务列表
export function listUnstructTask(query) {
    return request({
        url: '/ext/unstructTask/list',
        method: 'get',
        params: query
    });
}

// 查询非结构化抽取任务详细
export function getUnstructTask(id) {
    return request({
        url: '/ext/unstructTask/' + id,
        method: 'get'
    });
}

// 新增非结构化抽取任务
export function addUnstructTask(data) {
    return request({
        url: '/ext/unstructTask',
        method: 'post',
        data: data
    });
}

// 修改非结构化抽取任务
export function updateUnstructTask(data) {
    return request({
        url: '/ext/unstructTask',
        method: 'put',
        data: data
    });
}

// 删除非结构化抽取任务
export function delUnstructTask(id) {
    return request({
        url: '/ext/unstructTask/' + id,
        method: 'delete'
    });
}
// 修改非结构化发布状态
export function updateUnStructTaskPublishStatus(data) {
    return request({
        url: '/ext/unstructTask/updateUnStructTaskPublishStatus',
        method: 'post',
        data: data
    });
}

export function getTextList(ids) {
    return request({
        url: '/ext/unstructTask/getTextList/' + ids,
        method: 'get'
    });
}
