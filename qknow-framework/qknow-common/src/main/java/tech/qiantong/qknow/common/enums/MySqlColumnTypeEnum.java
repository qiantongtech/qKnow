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

package tech.qiantong.qknow.common.enums;

import lombok.Getter;

/**
 * MySQL数据库字段类型枚举
 */
@Getter
public enum MySqlColumnTypeEnum {
    TINYINT("TINYINT", DmColumnTypeEnum.TINYINT),
    SMALLINT("SMALLINT", DmColumnTypeEnum.TINYINT),
    MEDIUMINT("MEDIUMINT", DmColumnTypeEnum.INTEGER),
    INT("INT", DmColumnTypeEnum.INTEGER),
    INTEGER("INTEGER", DmColumnTypeEnum.INTEGER),
    BIGINT("BIGINT", DmColumnTypeEnum.BIGINT),
    DECIMAL("DECIMAL", DmColumnTypeEnum.DECIMAL),
    NUMERIC("NUMERIC", DmColumnTypeEnum.NUMERIC),
    FLOAT("FLOAT", DmColumnTypeEnum.FLOAT),
    DOUBLE("DOUBLE", DmColumnTypeEnum.DOUBLE),
    REAL("REAL", DmColumnTypeEnum.DOUBLE),
    CHAR("CHAR", DmColumnTypeEnum.CHAR),
    VARCHAR("VARCHAR", DmColumnTypeEnum.VARCHAR),
    TINYTEXT("TINYTEXT", DmColumnTypeEnum.TEXT),
    TEXT("TEXT", DmColumnTypeEnum.TEXT),
    MEDIUMTEXT("MEDIUMTEXT", DmColumnTypeEnum.TEXT),
    LONGTEXT("LONGTEXT", DmColumnTypeEnum.TEXT),
    DATE("DATE", DmColumnTypeEnum.DATE),
    TIME("TIME", DmColumnTypeEnum.TIMESTAMP),
    TIMESTAMP("TIMESTAMP", DmColumnTypeEnum.TIMESTAMP),
    DATETIME("DATETIME", DmColumnTypeEnum.DATETIME);

    private final String type;
    private final DmColumnTypeEnum dmType;

    MySqlColumnTypeEnum(String type, DmColumnTypeEnum dmType) {
        this.type = type;
        this.dmType = dmType;
    }

    /**
     * 将MySQL类型转换为达梦类型
     */
    public static String convertToDmType(String mysqlType) {
        mysqlType = mysqlType.replaceAll("\\(.*\\)", "").trim().toUpperCase();
        for (MySqlColumnTypeEnum typeEnum : values()) {
            if (typeEnum.getType().equals(mysqlType)) {
                return typeEnum.getDmType().getType();
            }
        }
        return DmColumnTypeEnum.VARCHAR.getType(); // 默认转为VARCHAR
    }
}
