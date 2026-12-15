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
 * @file src/api/kb/mcp/mcpConfig.js
 * @description Defines API requests for the kb module.
 * @author chenjinyao
 * @created 2026-07-27
 */

import request from '@/utils/request'

// 查询mcp 配置列表
export function listMcpConfig(query) {
    return request({
        url: '/kb/mcpConfig/list',
        method: 'get',
        params: query
    })
}

// 查询mcp 配置详细
export function getMcpConfig(id) {
    return request({
        url: '/kb/mcpConfig/' + id,
        method: 'get'
    })
}

// 新增mcp 配置
export function addMcpConfig(data) {
    return request({
        url: '/kb/mcpConfig',
        method: 'post',
        data: data
    })
}

// 修改mcp 配置
export function updateMcpConfig(data) {
    return request({
        url: '/kb/mcpConfig',
        method: 'put',
        data: data
    })
}

// 删除mcp 配置
export function delMcpConfig(id) {
    return request({
        url: '/kb/mcpConfig/' + id,
        method: 'delete'
    })
}

// 修改 mcp 状态
export function updateMcpStatus(mcpId, newStatus) {
    return request({
        url: '/kb/mcpConfig/updateMcpStatus',
        method: 'post',
        data: {
            "id": mcpId,
            "status": newStatus
        }
    })
}

// 同步 mcp 工具列表
export function syncMcpTool(mcpId) {
    return request({
        url: '/kb/mcpConfig/syncMcpTool',
        method: 'post',
        data: {"id": mcpId}
    })
}
