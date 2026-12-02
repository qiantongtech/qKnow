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

package tech.qiantong.qknow.module.ext.dal.dataobject.extraction;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Property;
import tech.qiantong.qknow.neo4j.domain.BaseNeo4jEntity;

@EqualsAndHashCode(callSuper = true)
@Data
@Node("ExtExtraction")
public class ExtExtractionDO extends BaseNeo4jEntity {
    @Id
    @GeneratedValue
    Long id;
    private String head;
    @Property(name = "taskId")
    private Long taskId;
    private Integer docId;
    private Integer paragraphIndex;
    private String tail;
    private String relation;
    private String confidence;
    private String workspaceId;

    private Long startSchemaId;
    private String  startTextIds;
    private Long endSchemaId;
    private String endTextIds;
}
