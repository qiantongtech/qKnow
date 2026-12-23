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
 * @file src/api/da/datasource/daDatasource.js
 * @description Defines API requests for the da module.
 * @author guchunxiao
 * @created 2025-05-26
 */

import request from '@/utils/request';

// 查询数据源列表
export function listDaDatasource(query) {
    return request({
        url: '/dm/dmDatasource/list',
        method: 'get',
        params: query
    });
}

// 查询数据源列表
export function getDaDatasourceList(query) {
    return request({
        url: '/dm/dmDatasource/getDataSourceByAsset',
        method: 'get',
        params: query
    });
}

// 查询数据源详细
export function getDaDatasource(id) {
    return request({
        url: '/dm/dmDatasource/' + id,
        method: 'get'
    });
}

// 测试连接
export function clientsTest(id) {
    return request({
        url: '/dm/dmDatasource/clientsTest/' + id,
        method: 'get'
    });
}

// 测试连接(表单数据)
export function clientsTestWithForm(data) {
    return request({
        url: '/dm/dmDatasource/clientsTestWithForm',
        method: 'post',
        data: data
    });
}

// 新增数据源
export function addDaDatasource(data) {
    return request({
        url: '/dm/dmDatasource',
        method: 'post',
        data: data
    });
}

// 修改数据源
export function updateDaDatasource(data) {
    return request({
        url: '/dm/dmDatasource',
        method: 'put',
        data: data
    });
}

// 删除数据源
export function delDaDatasource(id) {
    return request({
        url: '/dm/dmDatasource/' + id,
        method: 'delete'
    });
}

// 根据id获取表信息
export function getTablesByDataSourceId(query) {
    return request({
        url: '/da/daAsset/getTablesByDataSourceId',
        method: 'get',
        params: query
    });
}

// 根据id获取表信息
export function getColumnByAssetId(query) {
    return request({
        url: '/da/daAssetColumn/getColumnByAssetId',
        method: 'get',
        params: query
    });
}

// 获取数据源里面的数据表
export function getDaDatasourceTableList(query) {
    const id = query && typeof query === 'object' ? query.dataSourceId ?? query.id : query;
    return request({
        url: '/dm/dmDatasource/tableList/' + id,
        method: 'get'
    });
}

// 获取数据源里面的数据表的数据字段
export function getColumnsList(data) {
    return request({
        url: '/dm/dmDatasource/columnsList',
        method: 'post',
        data: data
    });
}
