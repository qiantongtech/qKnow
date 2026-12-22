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

/**
 * @file src/utils/fileIcon.js
 * @description 为文件列表和选择弹框提供统一的文件类型图标。
 */
import { getFileFormat } from '@/utils/app/chat/chat';
import wordIcon from '@/assets/modules/ai/images/office/word-document.png';
import excelIcon from '@/assets/modules/ai/images/office/excel-document.png';
import pdfIcon from '@/assets/modules/ai/images/office/pdf-document.png';
import pptIcon from '@/assets/modules/ai/images/office/powerpoint-document.png';
import textIcon from '@/assets/modules/ai/images/office/text-document.png';
import jsonIcon from '@/assets/modules/ai/images/office/json-document.png';
import jsonlIcon from '@/assets/modules/ai/images/office/jsonl-document.png';
import defaultIcon from '@/assets/modules/ai/images/office/default-document.png';

const FILE_ICONS = {
  doc: wordIcon,
  docx: wordIcon,
  xls: excelIcon,
  xlsx: excelIcon,
  pdf: pdfIcon,
  ppt: pptIcon,
  pptx: pptIcon,
  txt: textIcon,
  json: jsonIcon,
  jsonl: jsonlIcon
};

/** 根据文件名匹配图标，缺少扩展名或格式未知时使用通用图标。 */
export function getFileIcon(name) {
  return FILE_ICONS[getFileFormat(name || '')] || defaultIcon;
}
