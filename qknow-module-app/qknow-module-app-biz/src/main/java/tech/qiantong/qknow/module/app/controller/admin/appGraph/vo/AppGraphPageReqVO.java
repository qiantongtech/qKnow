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

package tech.qiantong.qknow.module.app.controller.admin.appGraph.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;
import tech.qiantong.qknow.common.core.page.PageParam;

@Data
@EqualsAndHashCode(callSuper = true)
public class AppGraphPageReqVO extends PageParam {
    private Long entityId;//任务id

    private String name; // 名称

    private Integer entityType;//任务类型 1结构化 2非结构化 3故障
    private Integer releaseStatus;//发布状态 0未发布 1已发布
}
