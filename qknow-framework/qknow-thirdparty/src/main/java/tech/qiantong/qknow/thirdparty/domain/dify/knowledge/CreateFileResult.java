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

/**
 * 知识库创建后返回的实体结果（document对象）
 * @program: qknow
 * @author wang
 * @date 2025/02/19 16:11
 **/
@Data
public class CreateFileResult {
    /** 文件id */
    private String id;

    private Integer position;

    private String dataSourceType;

    private String datasetProcessRuleId;

    /** 文件名称 */
    private String name;

    private String createdFrom;

    private String createdBy;

    private Integer createdAt;

    private Integer tokens;

    private String indexingStatus;

    private String error;

    private Boolean enabled;

    private String disabledAt;

    private String disabledBy;

    private Boolean archived;

    private String displayStatus;

    private Integer wordCount;

    private Integer hitCount;

    private String docForm;

    /** 上传文档的批次号 */
    private String batch;
}
