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

package tech.qiantong.qknow.module.kb.dal.enums;

import java.util.Objects;

/**
 * 流程节点类型枚举
 */
public enum FlowNodeTypeEnums {
    START(1, "start"),
    LLM(2, "llm"),
    REPLY(3, "reply"),
    CONDITION(4, "condition"),
    ;

    private final Integer code;
    private final String name;

    FlowNodeTypeEnums(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    /**
     * 根据name获取枚举
     *
     * @param name 节点名字
     * @return 节点类型
     */
    public static FlowNodeTypeEnums getByName(String name) {
        for (FlowNodeTypeEnums value : FlowNodeTypeEnums.values()) {
            if (Objects.equals(value.name, name)) {
                return value;
            }
        }
        return null;
    }

    /**
     * 根据 code 获取枚举
     *
     * @param code 节点code
     * @return 节点类型
     */
    public static FlowNodeTypeEnums getByCode(Integer code) {
        for (FlowNodeTypeEnums value : FlowNodeTypeEnums.values()) {
            if (Objects.equals(value.code, code)) {
                return value;
            }
        }
        return null;
    }

    public Integer getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
