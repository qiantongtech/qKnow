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
 * @file src/api/kb/agent/config.js
 * @description Defines API requests for the kb module.
 * @author guchunxiao
 * @created 2025-05-26
 */

import request from '@/utils/request';

// 查询agent配置列表
export function listConfig(query) {
    return request({
        url: '/kb/agent/list',
        method: 'get',
        params: query
    });
}

// 查询 agent 配置详细
export function getConfig(id) {
    return request({
        url: '/kb/agent/' + id,
        method: 'get'
    });
}

// 根据 botId 查询 agent 配置详细
export function getConfigByBotId(botId) {
    return request({
        url: '/kb/agent/byBot/' + botId,
        method: 'get'
    });
}

// 新增agent配置
export function addConfig(data) {
    return request({
        url: '/kb/agent',
        method: 'post',
        data: data
    });
}

// 修改agent配置
export function updateConfig(data) {
    return request({
        url: '/kb/agent',
        method: 'put',
        data: data
    });
}

// 删除agent配置
export function delConfig(id) {
    return request({
        url: '/kb/agent/' + id,
        method: 'delete'
    });
}
