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
