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

-- 按 SVG 文件名重命名对照更新菜单图标（qKnow v2.4.5）。
UPDATE `system_menu` SET `icon` = 'system-center' WHERE `menu_id` = 1 AND CAST(`icon` AS BINARY) = CAST('系统中心' AS BINARY);
UPDATE `system_menu` SET `icon` = 'knowledge-base' WHERE `menu_id` = 2000 AND CAST(`icon` AS BINARY) = CAST('知识库' AS BINARY);
UPDATE `system_menu` SET `icon` = 'knowledge-application' WHERE `menu_id` = 2044 AND CAST(`icon` AS BINARY) = CAST('知识应用' AS BINARY);
UPDATE `system_menu` SET `icon` = 'ai-workbench' WHERE `menu_id` = 2057 AND CAST(`icon` AS BINARY) = CAST('ai工作台' AS BINARY);
UPDATE `system_menu` SET `icon` = 'knowledge-graph' WHERE `menu_id` = 2058 AND CAST(`icon` AS BINARY) = CAST('知识图谱' AS BINARY);
UPDATE `system_menu` SET `icon` = 'home' WHERE `menu_id` = 2061 AND CAST(`icon` AS BINARY) = CAST('首页' AS BINARY);
UPDATE `system_menu` SET `icon` = 'home' WHERE `menu_id` = 2062 AND CAST(`icon` AS BINARY) = CAST('首页' AS BINARY);
UPDATE `system_menu` SET `icon` = 'application-center' WHERE `menu_id` = 2063 AND CAST(`icon` AS BINARY) = CAST('应用中心' AS BINARY);
UPDATE `system_menu` SET `icon` = 'plugin' WHERE `menu_id` = 2064 AND CAST(`icon` AS BINARY) = CAST('插件' AS BINARY);
UPDATE `system_menu` SET `icon` = 'knowledge-base' WHERE `menu_id` = 2262 AND CAST(`icon` AS BINARY) = CAST('知识库' AS BINARY);
UPDATE `system_menu` SET `icon` = 'bot-management' WHERE `menu_id` = 2335 AND CAST(`icon` AS BINARY) = CAST('bot管理' AS BINARY);
UPDATE `system_menu` SET `icon` = 'overview' WHERE `menu_id` = 2405 AND CAST(`icon` AS BINARY) = CAST('概览' AS BINARY);
UPDATE `system_menu` SET `icon` = 'horizontal' WHERE `menu_id` = 2407 AND CAST(`icon` AS BINARY) = CAST('横向' AS BINARY);
UPDATE `system_menu` SET `icon` = 'vertical' WHERE `menu_id` = 2408 AND CAST(`icon` AS BINARY) = CAST('纵向' AS BINARY);
UPDATE `system_menu` SET `icon` = 'my-applications' WHERE `menu_id` = 2410 AND CAST(`icon` AS BINARY) = CAST('我的应用' AS BINARY);
UPDATE `system_menu` SET `icon` = 'plugin-management' WHERE `menu_id` = 2411 AND CAST(`icon` AS BINARY) = CAST('插件管理' AS BINARY);
UPDATE `system_menu` SET `icon` = 'tool-new-icon' WHERE `menu_id` = 2472 AND CAST(`icon` AS BINARY) = CAST('tool_new_icon' AS BINARY);
UPDATE `system_menu` SET `icon` = 'system-settings' WHERE `menu_id` = 2487 AND CAST(`icon` AS BINARY) = CAST('系统设置' AS BINARY);


-- qKnow v2.4.5 抽取任务负责人。存量任务用仍存在的创建用户作为初始负责人。
ALTER TABLE ext_struct_task
    ADD COLUMN responsible_user_id BIGINT NULL COMMENT '负责人用户ID',
    ADD COLUMN responsible_person_name VARCHAR(128) NULL COMMENT '负责人姓名';

ALTER TABLE ext_unstruct_task
    ADD COLUMN responsible_user_id BIGINT NULL COMMENT '负责人用户ID',
    ADD COLUMN responsible_person_name VARCHAR(128) NULL COMMENT '负责人姓名';

UPDATE ext_struct_task AS task
JOIN system_user AS creator ON creator.user_id = task.creator_id AND creator.del_flag = '0'
SET task.responsible_user_id = creator.user_id,
    task.responsible_person_name = creator.nick_name
WHERE task.del_flag = 0 AND task.responsible_user_id IS NULL;

UPDATE ext_unstruct_task AS task
JOIN system_user AS creator ON creator.user_id = task.creator_id AND creator.del_flag = '0'
SET task.responsible_user_id = creator.user_id,
    task.responsible_person_name = creator.nick_name
WHERE task.del_flag = 0 AND task.responsible_user_id IS NULL;

INSERT INTO `system_dict_type` VALUES (105, 'Bot 运行状态', 'bot_run_status', '0', '吴同', '2026-04-24 11:21:45', '吴同', '2026-04-24 11:21:57', NULL);
INSERT INTO `system_dict_type` VALUES (106, '属性单/多值', 'ext_attribute_multiple', '0', '吴同', '2026-12-25 10:41:52', '吴同', '2026-04-24 11:21:57', NULL);

INSERT INTO `system_dict_data` VALUES (189, 1, '运行中', '0', 'bot_run_status', NULL, 'primary', 'N', '0', '吴同', '2026-04-24 11:22:29', '', NULL, NULL);
INSERT INTO `system_dict_data` VALUES (190, 2, '成功', '1', 'bot_run_status', NULL, 'success', 'N', '0', '吴同', '2026-04-24 11:22:48', '', NULL, NULL);
INSERT INTO `system_dict_data` VALUES (191, 3, '失败', '2', 'bot_run_status', NULL, 'danger', 'N', '0', '吴同', '2026-04-24 11:23:06', '', NULL, NULL);
INSERT INTO `system_dict_data` VALUES (192, 1, '单值', '0', 'ext_attribute_multiple', NULL, 'primary', 'Y', '0', '吴同', '2026-12-25 10:41:52', '', NULL, NULL);
INSERT INTO `system_dict_data` VALUES (193, 2, '多值', '1', 'ext_attribute_multiple', NULL, 'success', 'N', '0', '吴同', '2026-12-25 10:41:52', '', NULL, NULL);

UPDATE `system_dict_data` SET `dict_sort` = 2, `dict_label` = '全量更新', `dict_value` = '0', `dict_type` = 'ext_update_type', `css_class` = NULL, `list_class` = 'primary', `is_default` = 'N', `status` = '0', `create_by` = '吴同', `create_time` = '2026-04-24 10:01:38', `update_by` = '超级管理员', `update_time` = '2026-12-25 10:44:36', `remark` = NULL WHERE `dict_code` = 122;
UPDATE `system_dict_data` SET `dict_sort` = 2, `dict_label` = '增量更新', `dict_value` = '1', `dict_type` = 'ext_update_type', `css_class` = NULL, `list_class` = 'primary', `is_default` = 'N', `status` = '0', `create_by` = '吴同', `create_time` = '2026-04-24 10:01:38', `update_by` = '超级管理员', `update_time` = '2026-12-25 10:44:39', `remark` = NULL WHERE `dict_code` = 123;
UPDATE `system_dict_data` SET `dict_sort` = 0, `dict_label` = '高质量', `dict_value` = 'high_quality', `dict_type` = 'kmc_know_index', `css_class` = '', `list_class` = 'primary', `is_default` = 'N', `status` = '0', `create_by` = '吴同', `create_time` = '2026-04-24 10:01:38', `update_by` = '超级管理员', `update_time` = '2026-12-25 10:45:27', `remark` = NULL WHERE `dict_code` = 97;
UPDATE `system_dict_data` SET `dict_sort` = 1, `dict_label` = '经济', `dict_value` = 'economy', `dict_type` = 'kmc_know_index', `css_class` = '', `list_class` = 'primary', `is_default` = 'N', `status` = '0', `create_by` = '吴同', `create_time` = '2026-04-24 10:01:38', `update_by` = '超级管理员', `update_time` = '2026-12-25 10:45:32', `remark` = NULL WHERE `dict_code` = 98;
UPDATE `system_dict_data` SET `dict_sort` = 1, `dict_label` = 'DeepSeek', `dict_value` = 'DeepSeek', `dict_type` = 'ai_model_platform', `css_class` = NULL, `list_class` = 'primary', `is_default` = 'N', `status` = '0', `create_by` = '吴同', `create_time` = '2026-04-24 10:01:38', `update_by` = '超级管理员', `update_time` = '2026-12-25 11:50:30', `remark` = NULL WHERE `dict_code` = 153;
UPDATE `system_dict_data` SET `dict_sort` = 3, `dict_label` = '通义千问', `dict_value` = 'TongYi', `dict_type` = 'ai_model_platform', `css_class` = NULL, `list_class` = 'primary', `is_default` = 'N', `status` = '0', `create_by` = '吴同', `create_time` = '2026-04-24 10:01:38', `update_by` = '超级管理员', `update_time` = '2026-12-25 11:50:33', `remark` = NULL WHERE `dict_code` = 162;
UPDATE `system_dict_data` SET `dict_sort` = 2, `dict_label` = 'Ollama', `dict_value` = 'Ollama', `dict_type` = 'ai_model_platform', `css_class` = NULL, `list_class` = 'primary', `is_default` = 'N', `status` = '0', `create_by` = '吴同', `create_time` = '2026-04-24 10:01:38', `update_by` = '超级管理员', `update_time` = '2026-12-25 11:50:36', `remark` = NULL WHERE `dict_code` = 163;
UPDATE `system_dict_data` SET `dict_sort` = 4, `dict_label` = 'OpenAI', `dict_value` = 'OpenAI', `dict_type` = 'ai_model_platform', `css_class` = NULL, `list_class` = 'primary', `is_default` = 'N', `status` = '0', `create_by` = '吴同', `create_time` = '2026-04-21 13:57:05', `update_by` = '超级管理员', `update_time` = '2026-12-25 11:50:40', `remark` = NULL WHERE `dict_code` = 172;
UPDATE `system_dict_data` SET `dict_sort` = 1, `dict_label` = '对话', `dict_value` = '1', `dict_type` = 'ai_model_tag', `css_class` = NULL, `list_class` = 'primary', `is_default` = 'N', `status` = '0', `create_by` = '吴同', `create_time` = '2026-04-24 10:01:38', `update_by` = '', `update_time` = NULL, `remark` = NULL WHERE `dict_code` = 154;
UPDATE `system_dict_data` SET `dict_sort` = 2, `dict_label` = '图片', `dict_value` = '2', `dict_type` = 'ai_model_tag', `css_class` = NULL, `list_class` = 'success', `is_default` = 'N', `status` = '0', `create_by` = '吴同', `create_time` = '2026-04-24 10:01:38', `update_by` = '', `update_time` = NULL, `remark` = NULL WHERE `dict_code` = 155;
UPDATE `system_dict_data` SET `dict_sort` = 3, `dict_label` = '语音', `dict_value` = '3', `dict_type` = 'ai_model_tag', `css_class` = NULL, `list_class` = 'warning', `is_default` = 'N', `status` = '0', `create_by` = '吴同', `create_time` = '2026-04-24 10:01:38', `update_by` = '', `update_time` = NULL, `remark` = NULL WHERE `dict_code` = 156;
UPDATE `system_dict_data` SET `dict_sort` = 4, `dict_label` = '视频', `dict_value` = '4', `dict_type` = 'ai_model_tag', `css_class` = NULL, `list_class` = 'danger', `is_default` = 'N', `status` = '0', `create_by` = '吴同', `create_time` = '2026-04-24 10:01:38', `update_by` = '', `update_time` = NULL, `remark` = NULL WHERE `dict_code` = 157;
UPDATE `system_dict_data` SET `dict_sort` = 5, `dict_label` = '向量', `dict_value` = '5', `dict_type` = 'ai_model_tag', `css_class` = NULL, `list_class` = 'info', `is_default` = 'N', `status` = '0', `create_by` = '吴同', `create_time` = '2026-04-24 10:01:38', `update_by` = '', `update_time` = NULL, `remark` = NULL WHERE `dict_code` = 158;
UPDATE `system_dict_data` SET `dict_sort` = 6, `dict_label` = '重排序', `dict_value` = '6', `dict_type` = 'ai_model_tag', `css_class` = NULL, `list_class` = 'success', `is_default` = 'N', `status` = '0', `create_by` = '吴同', `create_time` = '2026-04-24 10:01:38', `update_by` = '', `update_time` = NULL, `remark` = NULL WHERE `dict_code` = 159;



INSERT INTO `system_config` VALUES (100, '演示模式-是否开启演示模式功能', 'sys.login.demoModel', 'true', 'Y', '吴同', '2026-05-12 09:39:05', '吴同', '2026-09-03 19:06:19', '不开启演示模式查的就是接口返回的数据，开启演示模式查的就是定义的数据。');
