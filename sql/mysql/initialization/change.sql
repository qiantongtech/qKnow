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

-- 系统配置：扩展字段保存版权网址、登录页 banner 和两种侧栏 Logo。
ALTER TABLE `system_content`  ADD COLUMN `config_json` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '系统品牌扩展配置JSON' AFTER `record_number`;

-- 系统管理下的系统配置菜单及保存权限；按组件和权限标识判断，便于重复执行菜单部分。
INSERT INTO `system_menu` VALUES (2487, '系统配置', 1, 12, 'content', 'system/system/content/index', NULL, '', 1, 0, 'C', '0', '0', '', '系统设置', 'system', '2026-12-02 16:11:19', '', NULL, '系统配置菜单');
INSERT INTO `system_menu` VALUES (2488, '系统配置修改', 2487, 1, '', NULL, NULL, '', 1, 0, 'F', '0', '0', 'system:system:content:edit', '#', 'system', '2026-12-02 16:11:19', '', NULL, '系统配置保存权限');


UPDATE `system_content` SET `sys_name` = 'qKnow智能体构建平台', `logo` = '', `login_logo` = '', `carousel_image` = '', `contact_number` = '400-660-8208', `email` = 'support@qiantong.tech', `copyright` = 'Copyright© 2025 江苏千桐科技有限公司 版权所有', `record_number` = '苏ICP备2022008519号-3', `config_json` = '{\"copyrightHttp\":\"https://qiantong.tech\",\"loginBanner\":\"\",\"systemMenuFullLogo\":\"\",\"systemMenuLogo\":\"\"}', `del_flag` = 0, `status` = NULL, `create_by` = NULL, `creator_id` = NULL, `create_time` = NULL, `update_by` = '超级管理员', `updater_id` = 1, `update_time` = '2026-12-02 16:19:14', `remark` = NULL WHERE `id` = 1;
