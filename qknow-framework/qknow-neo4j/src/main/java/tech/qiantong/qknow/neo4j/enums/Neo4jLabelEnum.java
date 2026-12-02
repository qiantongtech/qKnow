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

package tech.qiantong.qknow.neo4j.enums;

import lombok.Getter;

@Getter
public enum Neo4jLabelEnum {
    DYNAMICENTITY( "DynamicEntity", 0, ""), //公共标签
    STRUCTURED( "ExtStruck", 1, "task_id"), // 结构化
    UNSTRUCTURED("ExtUnStruck", 2, "task_id"), // 非结构化
    GRAPHENTITY("GraphEntity", 3, "graph_id"); // 故障

    @Getter
    private final String label;
    private final Integer code;
    private final String entityIdName;

    // 构造方法
    private Neo4jLabelEnum(String label, Integer code, String entityIdName) {
        this.label = label;
        this.code = code;
        this.entityIdName = entityIdName;
    }

    public static Neo4jLabelEnum get(Integer code) {
        for (Neo4jLabelEnum v : values()) {
            if (v.eq(code)) {
                return v;
            }
        }
        return null;
    }

    public boolean eq(Integer code) {
        return this.code.equals(code);
    }

}
