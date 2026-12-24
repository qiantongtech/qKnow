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

export const statusOptions = [
    { label: '未配置', value: 0, elTagType: 'info' },
    { label: '已配置', value: 1, elTagType: 'warning' }
];

// 部分工作空间未配置模型字典，保留接口中的平台和能力编码作为查询值。
export function modelPlatforms(options) {
    return options?.length ? options : [
        { label: '通义千问', value: 'TongYi' },
        { label: 'DeepSeek', value: 'DeepSeek' },
        { label: 'OpenAI', value: 'OpenAI' },
        { label: 'Ollama', value: 'Ollama' }
    ];
}

export function modelTags(options) {
    const defaults = [
        { label: '对话', value: 'CHAT' },
        { label: '图片', value: 'IMAGE' },
        { label: '语音', value: 'VOICE' },
        { label: '视频', value: 'VIDEO' },
        { label: '向量', value: 'EMBEDDING' },
        { label: '重排序', value: 'RERANK' }
    ];
    if (!options?.length) return defaults;
    return options.map(option => {
        const fallback = defaults.find(item => item.value === option.value);
        return fallback && (!option.label || option.label === option.value) ? { ...option, label: fallback.label } : option;
    });
}
