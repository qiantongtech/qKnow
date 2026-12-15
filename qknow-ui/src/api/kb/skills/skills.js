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
 * @file src/api/kb/skills/skills.js
 * @description Defines API requests for the kb module.
 * @author fangbiao
 * @created 2026-01-29
 */

import request from '@/utils/request'

// 查询skills列表
export function listSkills(query) {
    return request({
        url: '/kb/skills/list',
        method: 'get',
        params: query
    })
}

// 查询skills详细
export function getSkills(id) {
    return request({
        url: '/kb/skills/' + id,
        method: 'get'
    })
}

// 新增skills
export function addSkills(data) {
    return request({
        url: '/kb/skills',
        method: 'post',
        data: data
    })
}

// 修改skills
export function updateSkills(data) {
    return request({
        url: '/kb/skills',
        method: 'put',
        data: data
    })
}

// 删除skills
export function delSkills(id) {
    return request({
        url: '/kb/skills/' + id,
        method: 'delete'
    })
}

// 批量导入skills（从ZIP）
export function batchImportSkills(data) {
    return request({
        url: '/kb/skills/batchImport',
        method: 'post',
        data: data
    })
}

// 预览 skills 的 SKILL.md
export function previewSkillMd(id) {
    return request({
        url: '/kb/skills/preview/' + id,
        method: 'get'
    })
}

// 下载 skill 为 ZIP
export function downloadSkill(id) {
    return request({
        url: '/kb/skills/download/' + id,
        method: 'get',
        responseType: 'blob'
    })
}
