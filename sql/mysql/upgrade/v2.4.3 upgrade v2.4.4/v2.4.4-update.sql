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

ALTER TABLE `kb_agent_config`
    ADD COLUMN `history_message_count` int(11) NOT NULL DEFAULT 1 COMMENT '历史记录条数' AFTER `pre_prompt`,
    ADD COLUMN `long_term_memory_enabled` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否启用长期记忆;0否1是' AFTER `history_message_count`,
    ADD COLUMN `show_thinking_process` tinyint(1) NOT NULL DEFAULT 1 COMMENT '是否展示思考过程;0否1是' AFTER `long_term_memory_enabled`,
    ADD COLUMN `mcp_config_ids` varchar(128) NULL DEFAULT NULL COMMENT 'mcp配置 ids' AFTER `skill_ids`,
    ADD COLUMN `callable_bot_ids` varchar(128) NULL DEFAULT NULL COMMENT 'Agent可调用的Agent、工作流Bot ids' AFTER `mcp_config_ids`;
