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
 * @file src/api/system/tool/gen.js
 * @description Defines API requests for the system module.
 * @author guchunxiao
 * @created 2025-05-26
 */

import request from '@/utils/request.js';

// 查询生成表数据
export function listTable(query) {
    return request({
        url: '/tool/gen/list',
        method: 'get',
        params: query
    });
}
// 查询db数据库列表
export function listDbTable(query) {
    return request({
        url: '/tool/gen/db/list',
        method: 'get',
        params: query
    });
}

// 查询表详细信息
export function getGenTable(tableId) {
    return request({
        url: '/tool/gen/' + tableId,
        method: 'get'
    });
}

// 修改代码生成信息
export function updateGenTable(data) {
    return request({
        url: '/tool/gen',
        method: 'put',
        data: data
    });
}

// 导入表
export function importTable(data) {
    return request({
        url: '/tool/gen/importTable',
        method: 'post',
        params: data
    });
}

// 创建表
export function createTable(data) {
    return request({
        url: '/tool/gen/createTable',
        method: 'post',
        params: data
    });
}

// 预览生成代码
export function previewTable(tableId) {
    return request({
        url: '/tool/gen/preview/' + tableId,
        method: 'get'
    });
}

// 删除表数据
export function delTable(tableId) {
    return request({
        url: '/tool/gen/' + tableId,
        method: 'delete'
    });
}

// 生成代码（自定义路径）
export function genCode(tableName) {
    return request({
        url: '/tool/gen/genCode/' + tableName,
        method: 'get'
    });
}

// 同步数据库
export function synchDb(tableName) {
    return request({
        url: '/tool/gen/synchDb/' + tableName,
        method: 'get'
    });
}
