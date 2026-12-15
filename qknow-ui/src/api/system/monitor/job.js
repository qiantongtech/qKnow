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
 * @file src/api/system/monitor/job.js
 * @description Defines API requests for the system module.
 * @author guchunxiao
 * @created 2025-05-26
 */

import request from '@/utils/request.js';

// 查询定时任务调度列表
export function listJob(query) {
    return request({
        url: '/monitor/job/list',
        method: 'get',
        params: query
    });
}

// 查询定时任务调度详细
export function getJob(jobId) {
    return request({
        url: '/monitor/job/' + jobId,
        method: 'get'
    });
}

// 新增定时任务调度
export function addJob(data) {
    return request({
        url: '/monitor/job',
        method: 'post',
        data: data
    });
}

// 修改定时任务调度
export function updateJob(data) {
    return request({
        url: '/monitor/job',
        method: 'put',
        data: data
    });
}

// 删除定时任务调度
export function delJob(jobId) {
    return request({
        url: '/monitor/job/' + jobId,
        method: 'delete'
    });
}

// 任务状态修改
export function changeJobStatus(jobId, status) {
    const data = {
        jobId,
        status
    };
    return request({
        url: '/monitor/job/changeStatus',
        method: 'put',
        data: data
    });
}

// 定时任务立即执行一次
export function runJob(jobId, jobGroup) {
    const data = {
        jobId,
        jobGroup
    };
    return request({
        url: '/monitor/job/run',
        method: 'put',
        data: data
    });
}
