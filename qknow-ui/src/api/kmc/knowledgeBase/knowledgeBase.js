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
 * @file src/api/kmc/knowledgeBase/knowledgeBase.js
 * @description Defines API requests for the kmc module.
 * @author fangbiao
 * @created 2026-01-29
 */

import request from '@/utils/request';

// 查询知识库列表
export function listKnowledgeBase(query) {
    return request({
        url: '/kmc/knowledgeBase/list',
        method: 'get',
        params: query
    });
}

// 查询知识库详细
export function getKnowledgeBase(id) {
    return request({
        url: '/kmc/knowledgeBase/' + id,
        method: 'get'
    });
}

// 新增知识库
export function addKnowledgeBase(data) {
    return request({
        url: '/kmc/knowledgeBase',
        method: 'post',
        data: data
    });
}

// 修改知识库
export function updateKnowledgeBase(data) {
    return request({
        url: '/kmc/knowledgeBase',
        method: 'put',
        data: data
    });
}

// 删除知识库
export function delKnowledgeBase(id) {
    return request({
        url: '/kmc/knowledgeBase/' + id,
        method: 'delete'
    });
}

// 获取文本嵌入模型
export function getTextEmbedding() {
    return request({
        url: '/kmc/knowledgeBase/getTextEmbedding',
        method: 'get'
    });
}

// 获取文本嵌入模型
export function getRerank() {
    return request({
        url: '/kmc/knowledgeBase/getRerank',
        method: 'get'
    });
}

export function getRole(id) {
    return request({
        url: '/kmc/knowledgeBase/role/' + id,
        method: 'get'
    });
}

// 修改知识库
export function updateKnowledgeBaseRole(data) {
    return request({
        url: '/kmc/knowledgeBase/role',
        method: 'put',
        data: data
    });
}

// 召回测试
export function recallTest(data) {
    return request({
        url: '/kmc/knowledgeBase/recallTest',
        method: 'post',
        data: data
    });
}

// 根据权限获取知识库列表
export function getKmcKnowledgeBaseList(isValid) {
    return request({
        url: '/kmc/knowledgeBase/getKmcKnowledgeBaseList',
        method: 'get',
        params: { isValid }
    });
}

export function changeKnowledgeValid(id, validFlag) {
    return request({
        url: '/kmc/knowledgeBase/changeKnowledgeValid',
        method: 'put',
        params: { id, validFlag }
    });
}
