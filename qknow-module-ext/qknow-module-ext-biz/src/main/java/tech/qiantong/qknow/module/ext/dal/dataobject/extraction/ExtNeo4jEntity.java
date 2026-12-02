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


public class ExtNeo4jEntity {

    @Data
    public static class Entity {
        private String name;
        private Long id;
        private String taskId;
        private String docId;
        private String paragraphIndex;

        public Entity(String name, Long id, String taskId, String docId, String paragraphIndex) {
            this.name = name;
            this.id = id;
            this.taskId = taskId;
            this.docId = docId;
            this.paragraphIndex = paragraphIndex;
        }
    }

    // 定义关系类
    @Data
    public static class Relationship {
        private Long id;
        private Long startId;
        private String startName;
        private Long endId;
        private String endName;
        private String relationType;

        public Relationship(Long id, Long startId, String startName, Long endId, String endName, String relationType) {
            this.id = id;
            this.startId = startId;
            this.startName = startName;
            this.endId = endId;
            this.endName = endName;
            this.relationType = relationType;
        }
    }

}
