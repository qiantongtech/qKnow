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

package tech.qiantong.qknow.module.ext.dal.dataobject.extDatasource;

import lombok.Data;

@Data
public class ExtDataSourceTable {
    private Long id;
    private Long dataId;
    private String primaryKey;
    private Object primaryKeyData;
    private String tableName;
    private String databaseName;

    @Data
    public static class GetTableData{
        private String query;
        private String url;
        private String username;
        private String password;
        private String dbType;

        private String tableA;
        private Integer afieldNum;
        private String tableB;
    }

    @Data
    public static class GetTableDataByDataId{
        private Long databaseId;
        private Long dataId;
        private String tableName;
    }
}
