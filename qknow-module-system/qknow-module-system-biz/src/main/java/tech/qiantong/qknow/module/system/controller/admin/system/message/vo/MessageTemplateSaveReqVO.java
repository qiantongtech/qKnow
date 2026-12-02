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

package tech.qiantong.qknow.module.system.controller.admin.system.message.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 消息模板 创建/修改 Request VO message_template
 *
 * @author qknow
 * @date 2024-10-31
 */
@Schema(description = "消息模板 Response VO")
@Data
public class MessageTemplateSaveReqVO {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;


    @Schema(description = "消息标题", example = "")
    @NotBlank(message = "消息标题不能为空")
    @Size(max = 256, message = "消息标题长度不能超过256个字符")
    private String title;


    @Schema(description = "消息模板内容", example = "")
    @NotBlank(message = "消息模板内容不能为空")
    @Size(max = 256, message = "消息模板内容长度不能超过256个字符")
    private String content;


    @Schema(description = "消息类别", example = "")
    @NotNull(message = "消息类别不能为空")
    private Integer category;


    @Schema(description = "消息等级", example = "")
    @NotNull(message = "消息等级不能为空")
    private Integer msgLevel;

}
