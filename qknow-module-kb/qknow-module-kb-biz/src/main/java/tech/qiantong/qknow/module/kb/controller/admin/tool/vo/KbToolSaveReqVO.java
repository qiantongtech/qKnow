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

package tech.qiantong.qknow.module.kb.controller.admin.tool.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import tech.qiantong.qknow.common.core.domain.BaseEntity;

/**
 * 工具管理 创建/修改 Request VO kb_tool
 *
 * @author qknow
 * @date 2026-03-19
 */
@Schema(description = "工具管理 Response VO")
@Data
public class KbToolSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "工作区id", example = "")
    private Long workspaceId;

    @Schema(description = "名称", example = "")
    @NotBlank(message = "名称不能为空")
    @Size(max = 32, message = "名称长度不能超过32个字符")
    private String name;

    @Schema(description = "描述", example = "")
    //@NotBlank(message = "描述不能为空")
    @Size(max = 128, message = "描述长度不能超过128个字符")
    private String description;

    @Schema(description = "标签", example = "")
    @Size(max = 256, message = "标签长度不能超过256个字符")
    private String tags;

    @Schema(description = "类型", example = "")
    private Integer type;

    @Schema(description = "来源", example = "")
    @Size(max = 128, message = "来源长度不能超过128个字符")
    private String source;

    @Schema(description = "备注", example = "")
    @Size(max = 512, message = "备注长度不能超过512个字符")
    private String remark;

    @Schema(description = "分类id", example = "")
    private Long categoryId;

    @Schema(description = "工具内容", example = "")
    private String content;

    @Schema(description = "参数定义", example = "")
    private String paramSchema;

    @Schema(description = "状态", example = "")
    private Integer status;
}
