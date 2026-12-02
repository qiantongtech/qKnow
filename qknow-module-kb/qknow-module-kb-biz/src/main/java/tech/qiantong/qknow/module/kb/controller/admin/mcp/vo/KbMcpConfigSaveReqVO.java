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

package tech.qiantong.qknow.module.kb.controller.admin.mcp.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import tech.qiantong.qknow.common.core.domain.BaseEntity;

/**
 * mcp 配置 创建/修改 Request VO kb_mcp_config
 *
 * @author qknow
 * @date 2026-06-16
 */
@Schema(description = "mcp 配置 Response VO")
@Data
public class KbMcpConfigSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "名称", example = "")
    @NotBlank(message = "名称不能为空")
    private String name;

    @Schema(description = "描述", example = "")
    @NotBlank(message = "描述不能为空")
    private String description;

    @Schema(description = "类型", example = "")
    @NotNull(message = "类型不能为空")
    private Integer type;

    @Schema(description = "工具数量", example = "")
    private Long toolNum;

    @Schema(description = "状态", example = "")
    private Integer status;

    @Schema(description = "url", example = "")
    @Size(max = 256, message = "url长度不能超过256个字符")
    private String url;

    @Schema(description = "url 请求头", example = "")
    private String urlHeader;

    @Schema(description = "命令", example = "")
    private String command;

    @Schema(description = "备注", example = "")
    @Size(max = 512, message = "备注长度不能超过512个字符")
    private String remark;


}
