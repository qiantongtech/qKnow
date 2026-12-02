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

package tech.qiantong.qknow.thirdparty.domain.dify.knowledge;

import lombok.Data;

import java.util.List;

/**
 * 知识库检索结果
 *
 * @author qknow
 * @date 2025-03-17
 */
@Data
public class RetrieveResult {

    /** */
    private String id;

    /** */
    private Integer position;

    /** 文档id */
    private String documentId;

    /** 匹配的文档内容 */
    private String content;

    /** */
    private String answer;

    /** */
    private Integer wordCount;

    /** */
    private Integer tokens;

    /** 关键字 */
    private List<String> keywords;

    /** */
    private String indexNodeId;

    /** */
    private String indexNodeHash;

    /** */
    private Integer hitCount;

    /** */
    private Boolean enabled;

    /** */
    private Long disabledAt;

    /** */
    private String disabledBy;

    /** 状态 */
    private String status;

    /** */
    private String createdBy;

    /** */
    private Long createdAt;

    /** */
    private Long indexingAt;

    /** */
    private Long completedAt;

    /** */
    private String error;

    /** */
    private Long stoppedAt;

    /** 文档名称 */
    private String documentName;

    /** 相似度 */
    private Double score;

    private String dataSourceType;

    private String docMetadata;

}
