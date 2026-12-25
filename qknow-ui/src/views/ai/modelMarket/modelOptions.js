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

const MODEL_TYPES = [
    { code: '1', value: 'CHAT', label: '对话', elTagType: 'primary' },
    { code: '2', value: 'IMAGE', label: '图片', elTagType: 'success' },
    { code: '3', value: 'VOICE', label: '语音', elTagType: 'warning' },
    { code: '4', value: 'VIDEO', label: '视频', elTagType: 'danger' },
    { code: '5', value: 'EMBEDDING', label: '向量', elTagType: 'info' },
    { code: '6', value: 'RERANK', label: '重排序', elTagType: 'success' }
];

export function modelTags(options) {
    const defaults = MODEL_TYPES.map(({ label, value }) => ({ label, value }));
    if (!options?.length) return defaults;
    return options.map(option => {
        const fallback = defaults.find(item => item.value === option.value);
        return fallback && (!option.label || option.label === option.value) ? { ...option, label: fallback.label } : option;
    });
}

export function getModelTypeTags(options) {
    const tagsByValue = new Map(options.map((option) => [String(option.value), option]));

    for (const { code, value, label, elTagType } of MODEL_TYPES) {
        const option = tagsByValue.get(code) ?? tagsByValue.get(value);
        const tag = {
            ...option,
            label: option?.label && option.label !== value ? option.label : label,
            elTagType: option?.elTagClass || (option?.elTagType && option.elTagType !== 'default')
                ? option.elTagType
                : elTagType
        };
        tagsByValue.set(code, { ...tag, value: code });
        tagsByValue.set(value, { ...tag, value });
    }

    return [...tagsByValue.values()];
}
