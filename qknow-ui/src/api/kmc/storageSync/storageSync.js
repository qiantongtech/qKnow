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
 * @file src/api/kmc/storageSync/storageSync.js
 * @description Defines API requests for the kmc module.
 * @author chuhongen
 * @created 2026-08-25
 */

import request from '@/utils/request';

/**
 * 使用未落库的连接参数测试第三方存储连接。
 */
export function testStorageConnection(data) {
  return request({
    url: '/kmc/sync/testConnection',
    method: 'post',
    data
  });
}

/**
 * 按路径懒加载第三方存储目录。
 */
export function getStorageDirectoryTree(data) {
  return request({
    url: '/kmc/sync/fileTree',
    method: 'post',
    data
  });
}

/**
 * 查询第三方存储当前目录下的文件和文件夹。
 */
export function listStorageFiles(data) {
  return request({
    url: '/kmc/sync/fileList',
    method: 'post',
    data
  });
}

/**
 * 将第三方存储文件准备为系统统一预览地址。
 */
export function prepareStorageFilePreview(data) {
  return request({
    url: '/kmc/sync/filePreview',
    method: 'post',
    data
  });
}

/**
 * 下载第三方存储文件；目录由后端打包为 ZIP。
 */
export function downloadStorageFile(data) {
  return request({
    url: '/kmc/sync/fileDownload',
    method: 'post',
    data,
    responseType: 'blob'
  });
}

/** 展开选中的文件夹，并按知识文件支持格式过滤候选文件。 */
export function resolveStorageCandidates(data) {
  return request({
    url: '/kmc/sync/resolveCandidates',
    method: 'post',
    data
  });
}

/** 将过滤后的第三方存储文件导入当前知识库。 */
export function importStorageDocuments(data) {
  return request({
    url: '/kmc/sync/importDocuments',
    method: 'post',
    data
  });
}
