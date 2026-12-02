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

package tech.qiantong.qknow.ai.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * AI 知识库文档切片策略枚举
 *
 * @author wang
 */
@AllArgsConstructor
@Getter
public enum AiDocumentSplitStrategyEnum {

    /**
     * 自动识别文档类型并选择最佳切片策略
     */
    AUTO("auto", "自动识别"),

    /**
     * 基于 Token 数量机械切分（默认策略）
     */
    TOKEN("token", "Token 切分"),

    /**
     * 按段落切分（以双换行符为分隔）
     */
    PARAGRAPH("paragraph", "段落切分"),

    /**
     * Markdown QA 格式专用切片器
     * 识别二级标题作为问题，保持问答对完整性
     * 长答案智能切分但保留问题作为上下文
     */
    MARKDOWN_QA("markdown_qa", "Markdown QA 切分"),

    /**
     * 语义化切分，保留句子完整性
     * 在段落和句子边界处切分，避免截断
     */
    SEMANTIC("semantic", "语义切分");

    /**
     * 策略代码
     */
    private final String code;

    /**
     * 策略名称
     */
    private final String name;

}
