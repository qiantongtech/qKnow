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
 * @file src/api/kmc/knowledgeSegment/knowledgeSegment.js
 * @description Defines API requests for the kmc module.
 * @author fangbiao
 * @created 2026-01-29
 */

import request from '@/utils/request';

// 查询文件分段列表
export function listKnowledgeSegment(query) {
    return request({
        url: '/kmc/knowledgeSegment/list',
        method: 'get',
        params: query
    });
}

// 查询文件分段列表树形结构
export function listKnowledgeSegmentTree(query) {
    return request({
        url: '/kmc/knowledgeSegment/listTree',
        method: 'get',
        params: query
    });
}

// 获取文件分段所有顶级节点
export function getAllLevelNodes(query) {
    return request({
        url: '/kmc/knowledgeSegment/getAllLevelNodes',
        method: 'get',
        params: query
    });
}

// 查询文件分段详细
export function getKnowledgeSegment(id) {
    return request({
        url: '/kmc/knowledgeSegment/' + id,
        method: 'get'
    });
}

// 新增文件分段
export function addKnowledgeSegment(data) {
    return request({
        url: '/kmc/knowledgeSegment',
        method: 'post',
        data: data
    });
}

// 修改文件分段
export function updateKnowledgeSegment(data) {
    return request({
        url: '/kmc/knowledgeSegment',
        method: 'put',
        data: data
    });
}

// 删除文件分段
export function delKnowledgeSegment(id) {
    return request({
        url: '/kmc/knowledgeSegment/' + id,
        method: 'delete'
    });
}

/** 查询文件已上传的分片下标 */
export function uploadCheck(fileMd5) {
    return request({
        url: '/kmc/knowledgeSegment/upload/check?fileMd5=' + fileMd5,
        method: 'get'
    });
}

/** 合并文件分片 */
export function uploadMerge(data) {
    return request({
        url: '/kmc/knowledgeSegment/upload/merge',
        method: 'post',
        data
    });
}

/** 生成 JSON/JSONL 导出文件 */
export function genJsonFile(data) {
    return request({
        url: '/kmc/knowledgeSegment/gen/jsonFile',
        method: 'get',
        params: data
    });
}
