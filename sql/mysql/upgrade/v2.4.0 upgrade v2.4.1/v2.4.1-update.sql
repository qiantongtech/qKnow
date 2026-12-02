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


ALTER TABLE kmc_document ADD segment_num int NULL COMMENT '分段数量';
ALTER TABLE kmc_document CHANGE segment_num segment_num int NULL COMMENT '分段数量' AFTER chat_model_provider;
ALTER TABLE kmc_document
    ADD COLUMN file_type varchar(32) NULL COMMENT '文件类型;text：普通文件，json：JSON文件' AFTER `segment_num`,
    ADD COLUMN json_style varchar(64) NULL COMMENT 'json 风格' AFTER `file_type`;
ALTER TABLE kmc_document_segment
    ADD COLUMN `thinking` text NULL COMMENT '思考过程' AFTER `sync_status`;
