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
 * 文档嵌入状态
 * @author wang
 */
@Getter
public enum DocIndexStatusEnum {
    // 索引完成
    COMPLETED("completed"),
    // 索引中
    SPLITTING("splitting"),
    // 排队中
    WAITING("waiting"),
    // 索引失败
    ERROR("error"),
    ;

    private final String type;

    DocIndexStatusEnum(String type) {
        this.type = type;
    }

    public boolean equals(String type) {
       return this.type.equals(type);
    }
}
