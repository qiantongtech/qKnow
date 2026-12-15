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
 * @file src/api/ext/extDatasource/datasource.js
 * @description Defines API requests for the ext module.
 * @author guchunxiao
 * @created 2025-05-26
 */

import request from '@/utils/request';

// 查询数据源列表
export function listDatasource(query) {
    return request({
        url: '/ext/datasource/list',
        method: 'get',
        params: query
    });
}

export function getTestConnection(id) {
    return request({
        url: '/ext/datasource/testConnection?id=' + id,
        method: 'get'
    });
}

export function getTableList(query) {
    return request({
        url: '/ext/datasource/getTableList',
        method: 'get',
        params: query
    });
}

export function getTableData(query) {
    return request({
        url: '/ext/datasource/getTableData',
        method: 'get',
        params: query
    });
}

//根据数据源id, 数据id和表名获取行数据
export function getTableDataByDataId(query) {
    return request({
        url: '/ext/datasource/getTableDataByDataId',
        method: 'get',
        params: query
    });
}

// 查询数据源详细
export function getDatasource(id) {
    return request({
        url: '/ext/datasource/' + id,
        method: 'get'
    });
}

// 新增数据源
export function addDatasource(data) {
    return request({
        url: '/ext/datasource',
        method: 'post',
        data: data
    });
}

// 修改数据源
export function updateDatasource(data) {
    return request({
        url: '/ext/datasource',
        method: 'put',
        data: data
    });
}

// 删除数据源
export function delDatasource(id) {
    return request({
        url: '/ext/datasource/' + id,
        method: 'delete'
    });
}
