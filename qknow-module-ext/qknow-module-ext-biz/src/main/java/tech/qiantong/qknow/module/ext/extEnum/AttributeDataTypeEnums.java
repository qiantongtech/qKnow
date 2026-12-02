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

package tech.qiantong.qknow.module.ext.extEnum;

/**
 * 概念属性的数据类型
 */
public enum AttributeDataTypeEnums {
    // 涵洞
    TEXT("文本", 0),
    INTEGER("整数", 1),
    FLOAT("小数", 2),
    TIME("时间", 3),
    BYTE("字节类型", 4),
    BOOLEAN("布尔值", 5),
    DICT("字典类型", 6);

    public final String code;
    public final Integer info;

    AttributeDataTypeEnums(String code, Integer info) {
        this.code = code;
        this.info = info;
    }

    public static AttributeDataTypeEnums get(String code) {
        for (AttributeDataTypeEnums v : values()) {
            if (v.eq(code)) {
                return v;
            }
        }
        return null;
    }

    // 根据code返回县市名称
    public static AttributeDataTypeEnums getNme(Integer info) {
        for (AttributeDataTypeEnums v : values()) {
            if (v.like(info)) {
                return v;
            }
        }
        return null;
    }

    public boolean eq(String code) {
        return this.code.equals(code);
    }

    public boolean like(Integer info) {
        return this.info.equals(info);
    }

    public static Integer getInfo(String code) {
        return AttributeDataTypeEnums.get(code)== null ? null : AttributeDataTypeEnums.get(code).info;
    }

    public static String getCode(Integer info) {
        AttributeDataTypeEnums nameEnums = AttributeDataTypeEnums.getNme(info);
        if (nameEnums == null) {
            return null;
        }else {
            return nameEnums.getCode();
        }

    }

    public String getCode() {
        return code;
    }

    public Integer getInfo() {
        return info;
    }
}
