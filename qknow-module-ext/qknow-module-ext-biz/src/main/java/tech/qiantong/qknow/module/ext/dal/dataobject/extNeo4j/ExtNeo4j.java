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

package tech.qiantong.qknow.module.ext.dal.dataobject.extNeo4j;

import lombok.Data;

/**
 * 结构化抽取任务操作neo4j
 */
public class ExtNeo4j {

    /**
     * 修改关系-结构化抽取
     */
    @Data
    public static class UpdateRelationship {
        private Long relationshipId;//旧关系id
        private String relationship;//关系
        private Long startId;
        private Long endId;
        private String startTableName;
        private String endTableName;
        private Integer extractType;//1结构化抽取 2非结构化抽取
        private Long taskId;
    }

    /**
     * 删除关系
     */
    @Data
    public static class DeleteRelationship {
        private Long relationshipId;//关系id
    }
}
