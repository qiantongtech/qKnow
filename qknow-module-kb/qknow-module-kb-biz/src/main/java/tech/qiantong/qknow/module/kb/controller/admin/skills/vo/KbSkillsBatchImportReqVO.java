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

package tech.qiantong.qknow.module.kb.controller.admin.skills.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * skills 批量导入 Request VO
 *
 * @author qknow
 * @date 2026-06-23
 */
@Schema(description = "skills 批量导入 Request VO")
@Data
public class KbSkillsBatchImportReqVO {

    @Schema(description = "上传的 ZIP 文件 URL", example = "")
    @NotBlank(message = "文件URL不能为空")
    private String fileUrl;

    @Schema(description = "原始文件名", example = "")
    private String originalFilename;

    @Schema(description = "存储平台", example = "")
    private String platForm;

    @Schema(description = "工作区ID", example = "")
    private Long workspaceId;

    @Schema(description = "创建人", example = "")
    private String createBy;

    @Schema(description = "创建人ID", example = "")
    private Long creatorId;

}
