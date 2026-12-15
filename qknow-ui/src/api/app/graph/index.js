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
 * @file src/api/app/graph/index.js
 * @description Defines API requests for the app module.
 * @author guchunxiao
 * @created 2025-05-26
 */

import request from '@/utils/request';

// 查询知识推荐标签列表
export function getGraph(query) {
    return request({
        url: '/app/graph/getGraph',
        method: 'get',
        params: query
    });
}
// 获取实体分页
export function getGraphPage(query) {
    return request({
        url: '/app/graph/getGraphPage',
        method: 'get',
        params: query
    });
}
// 发布 / 取消发布
export function updateReleaseStatus(data) {
    return request({
        url: '/app/graph/updateReleaseStatus',
        method: 'post',
        data: data
    });
}
// 根据节点id和属性的key删除属性
export function deleteNodeAttributeById(data) {
    return request({
        url: '/app/graph/deleteNodeAttributeById',
        method: 'delete',
        data: data
    });
}
// 新增实体
export function addNode(data) {
    return request({
        url: '/app/graph/addNode',
        method: 'post',
        data: data
    });
}
// 根据节点id删除对应的节点
export function deleteNode(id) {
    return request({
        url: `/app/graph/deleteNode/${id}`,
        method: 'delete'
    });
}
// 根据节点ids删除对应的节点
export function deleteNodeByIds(ids) {
    return request({
        url: `/app/graph/deleteNodeByIds/${ids}`,
        method: 'delete'
    });
}

// 新增关系
export function addTripletRel(data) {
    return request({
        url: '/app/graph/addTripletRel',
        method: 'post',
        data: data
    });
}
// 根据关系ids删除关系
export function deleteRelationshipsByIds(ids) {
    return request({
        url: `/app/graph/deleteRelationshipsByIds/${ids}`,
        method: 'delete'
    });
}
// 根据关系ids删除关系
export function deleteRelationshipById(id) {
    return request({
        url: `/app/graph/deleteRelationshipById/${id}`,
        method: 'delete'
    });
}

// 统计 (实体数量,关系类型数量,三元组数量)
export function getGraphDataStatistics() {
    return request({
        url: '/app/graph/getGraphDataStatistics',
        method: 'get'
    });
}
