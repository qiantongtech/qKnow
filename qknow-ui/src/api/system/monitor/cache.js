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
 * @file src/api/system/monitor/cache.js
 * @description Defines API requests for the system module.
 * @author guchunxiao
 * @created 2025-05-26
 */

import request from '@/utils/request.js';

// 查询缓存详细
export function getCache() {
    return request({
        url: '/monitor/cache',
        method: 'get'
    });
}

// 查询缓存名称列表
export function listCacheName() {
    return request({
        url: '/monitor/cache/getNames',
        method: 'get'
    });
}

// 查询缓存键名列表
export function listCacheKey(cacheName) {
    return request({
        url: '/monitor/cache/getKeys/' + cacheName,
        method: 'get'
    });
}

// 查询缓存内容
export function getCacheValue(cacheName, cacheKey) {
    return request({
        url: '/monitor/cache/getValue/' + cacheName + '/' + cacheKey,
        method: 'get'
    });
}

// 清理指定名称缓存
export function clearCacheName(cacheName) {
    return request({
        url: '/monitor/cache/clearCacheName/' + cacheName,
        method: 'delete'
    });
}

// 清理指定键名缓存
export function clearCacheKey(cacheKey) {
    return request({
        url: '/monitor/cache/clearCacheKey/' + cacheKey,
        method: 'delete'
    });
}

// 清理全部缓存
export function clearCacheAll() {
    return request({
        url: '/monitor/cache/clearCacheAll',
        method: 'delete'
    });
}
