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

package tech.qiantong.qknow.module.kmc.controller.admin.sync.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "第三方存储连接及文件浏览请求")
@Data
public class KmcStorageBrowseReqVO {

    @Valid
    @NotNull(message = "连接信息不能为空")
    private Connection connection;

    @Schema(description = "当前目录", example = "/")
    private String path = "/";

    @Schema(description = "文件名称")
    private String fileName;

    @Schema(description = "页码")
    private Integer pageNum = 1;

    @Schema(description = "每页数量")
    private Integer pageSize = 10;

    @Data
    public static class Connection {

        @NotBlank(message = "数据连接类型不能为空")
        private String datasourceType;

        private String ip;
        private String port;
        private String username;
        private String password;
        private String config;
        private String keyId;
        private String keySecret;
        private String bucket;
        private String endpoint;
        private String domain;
    }
}

