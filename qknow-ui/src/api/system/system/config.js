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
 * @file src/api/system/system/config.js
 * @description Defines API requests for the system module.
 * @author guchunxiao
 * @created 2025-05-26
 */

import request from '@/utils/request.js';

// 查询参数列表
export function listConfig(query) {
    return request({
        url: '/system/config/list',
        method: 'get',
        params: query
    });
}

// 查询参数详细
export function getConfig(configId) {
    return request({
        url: '/system/config/' + configId,
        method: 'get'
    });
}

// 根据参数键名查询参数值
export function getConfigKey(configKey) {
    return request({
        url: '/system/config/configKey/' + configKey,
        method: 'get'
    });
}

// 新增参数配置
export function addConfig(data) {
    return request({
        url: '/system/config',
        method: 'post',
        data: data
    });
}

// 修改参数配置
export function updateConfig(data) {
    return request({
        url: '/system/config',
        method: 'put',
        data: data
    });
}

// 删除参数配置
export function delConfig(configId) {
    return request({
        url: '/system/config/' + configId,
        method: 'delete'
    });
}

// 刷新参数缓存
export function refreshCache() {
    return request({
        url: '/system/config/refreshCache',
        method: 'delete'
    });
}
