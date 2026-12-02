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

package tech.qiantong.qknow.thirdparty.domain.dify.enums;

import lombok.Getter;

/**
 * 索引内容形式
 */
@Getter
public enum DocFormEnum {
    TEXT_MODEL("text_model"), // text 文档直接 embedding，经济模式默认为该模式
    HIERARCHICAL_MODEL("hierarchical_model"), // parent-child 模式
    QA_MODEL("qa_model"); // Q&A 模式：为分片文档生成 Q&A 对，然后对问题进行 embedding

    private final String type;

    DocFormEnum(String type) {
        this.type = type;
    }
}
