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

package tech.qiantong.qknow.module.kb.dal.dataobject.agent;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;
import tech.qiantong.qknow.common.core.domain.BaseEntity;

/**
 * agent配置 DO 对象 kb_agent_config
 *
 * @author qknow
 * @date 2026-03-19
 */
@Data
@TableName(value = "kb_agent_config")
// 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
// @KeySequence("kb_agent_config_seq")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class KbAgentConfigDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /** ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 工作区id */
    private Long workspaceId;

    /** bot id */
    private Long botId;

    /** 大模型配置 */
    private String modelConfig;

    /** 提示词 */
    private String prePrompt;

    /** 历史记录条数 */
    private Integer historyMessageCount;

    /** 是否启用长期记忆;0否1是 */
    private Boolean longTermMemoryEnabled;

    /** 是否展示思考过程;0否1是 */
    private Boolean showThinkingProcess;

    /** 参数配置 */
    private String parameters;

    /** 知识库ids */
    private String knowledgeIds;

    /** 知识图谱ids */
    private String graphIds;

    /** 工具方法ids */
    private String toolMethodIds;

    /** skills ids */
    private String skillIds;

    /** mcpConfig ids */
    private String mcpConfigIds;

    /** Agent 可调用的 Agent、工作流 Bot ids */
    private String callableBotIds;

    /** 是否有效 */
    private Boolean validFlag;

    /** 删除标志 */
    @TableLogic
    private Boolean delFlag;


}
