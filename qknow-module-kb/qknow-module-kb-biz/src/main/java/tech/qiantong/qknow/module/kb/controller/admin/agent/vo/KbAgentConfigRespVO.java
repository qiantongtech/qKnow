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

package tech.qiantong.qknow.module.kb.controller.admin.agent.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qknow.common.core.annotation.Excel;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * agent配置 Response VO 对象 kb_agent_config
 *
 * @author qknow
 * @date 2026-03-19
 */
@Schema(description = "agent配置 Response VO")
@Data
public class KbAgentConfigRespVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Excel(name = "ID")
    @Schema(description = "ID")
    private Long id;

    @Excel(name = "工作区id")
    @Schema(description = "工作区id", example = "")
    private Long workspaceId;

    @Schema(description = "botid", example = "")
    private Long botId;

    @Excel(name = "大模型配置")
    @Schema(description = "大模型配置", example = "")
    private String modelConfig;

    @Excel(name = "提示词")
    @Schema(description = "提示词", example = "")
    private String prePrompt;

    @Excel(name = "历史记录条数")
    @Schema(description = "历史记录条数", example = "1")
    private Integer historyMessageCount;

    @Excel(name = "是否启用长期记忆")
    @Schema(description = "是否启用长期记忆;0否1是", example = "false")
    private Boolean longTermMemoryEnabled;

    @Excel(name = "是否展示思考过程")
    @Schema(description = "是否展示思考过程;0否1是", example = "true")
    private Boolean showThinkingProcess;

    @Excel(name = "参数配置")
    @Schema(description = "参数配置", example = "")
    private String parameters;

    @Excel(name = "知识库ids")
    @Schema(description = "知识库ids", example = "")
    private String knowledgeIds;

    @Excel(name = "知识图谱ids")
    @Schema(description = "知识图谱ids", example = "")
    private String graphIds;

    @Excel(name = "工具方法 ids")
    @Schema(description = "工具方法 ids", example = "")
    private String toolMethodIds;

    @Excel(name = "知识库名称列表")
    @Schema(description = "知识库名称列表", example = "")
    private List<String> knowledgeNames;

    @Excel(name = "工具方法名称列表")
    @Schema(description = "工具方法名称列表", example = "")
    private List<String> toolMethodNames;

    @Excel(name = "skills ids")
    @Schema(description = "skills ids", example = "")
    private String skillIds;

    @Excel(name = "skills 名称列表")
    @Schema(description = "skills 名称列表", example = "")
    private List<String> skillNames;


    @Excel(name = "mcpConfig ids")
    @Schema(description = "mcpConfig ids", example = "")
    private String mcpConfigIds;

    @Excel(name = "mcpConfig 名称列表")
    @Schema(description = "mcpConfig 名称列表", example = "")
    private List<String> mcpConfigNames;

    @Excel(name = "可调用 Bot ids")
    @Schema(description = "Agent 可调用的 Agent、工作流 Bot IDs，多个用逗号分隔", example = "1,3")
    private String callableBotIds;

    @Schema(description = "可调用 Bot 名称列表", example = "")
    private List<String> callableBotNames;

    @Schema(description = "可调用 Bot 类型列表；0工作流、2 Agent", example = "")
    private List<Integer> callableBotTypes;

    @Excel(name = "是否有效")
    @Schema(description = "是否有效", example = "")
    private Boolean validFlag;

    @Excel(name = "删除标志")
    @Schema(description = "删除标志", example = "")
    private Boolean delFlag;

    @Excel(name = "创建人")
    @Schema(description = "创建人", example = "")
    private String createBy;

    @Excel(name = "创建人id")
    @Schema(description = "创建人id", example = "")
    private Long creatorId;

    @Excel(name = "创建时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间", example = "")
    private Date createTime;

    @Excel(name = "更新人")
    @Schema(description = "更新人", example = "")
    private String updateBy;

    @Excel(name = "更新人id")
    @Schema(description = "更新人id", example = "")
    private Long updaterId;

    @Excel(name = "更新时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间", example = "")
    private Date updateTime;

    @Excel(name = "备注")
    @Schema(description = "备注", example = "")
    private String remark;

}
