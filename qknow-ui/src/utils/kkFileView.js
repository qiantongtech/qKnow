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
 * @file src/utils/kkFileView.js
 * @description Provides shared kkFileView utility functions.
 * @author fangbiao
 * @created 2026-01-29
 */

// 默认通过当前站点的同源反向代理访问 kkFileView，避免 HTTPS 页面直接
// 请求独立的 HTTP 端口而被浏览器拦截。独立部署时仍可通过环境变量覆盖。
function getFileViewBaseUrl() {
    const configuredUrl = import.meta.env.VITE_APP_FILE_VIEW;
    if (configuredUrl) {
        return configuredUrl.replace(/\/$/, '');
    }
    return window.location.origin + '/kkfileview';
}

// 获取屏幕尺寸
const screenWidth = window.screen.width;
const screenHeight = window.screen.height;

// 设置窗口尺寸为屏幕尺寸的一部分，例如60%
const width = screenWidth * 0.7;
const height = screenHeight * 0.7;

// 计算窗口居中时的左上角位置
const left = (screenWidth - width) / 2;
const top = (screenHeight - height) / 2;

export const filePreview = (fileUrl) => {
    // 打开新窗口并居中
    const newWindow = window.open(
        getFileViewBaseUrl() + '/onlinePreview?url=' + base64Encode(getFileSourceUrl(fileUrl)),
        '',
        `scrollbars=yes, width=${width}, height=${height}, top=${top}, left=${left}`
    );
    if (newWindow && window.focus) {
        newWindow.focus();
    }
};

export const filePreviewUrl = (fileUrl) => {
    return getFileViewBaseUrl() + '/onlinePreview?url=' + base64Encode(getFileSourceUrl(fileUrl));
};

function base64Encode(str) {
    // 首先将字符串转换为Uint8Array
    let uint8Array = new TextEncoder().encode(str);
    // 然后使用btoa进行Base64编码，注意这里使用了Uint8Array的reduce结合atob进行转换
    return btoa(String.fromCharCode.apply(null, uint8Array));
}

function getBaseURL() {
    const { protocol, hostname, port } = window.location;
    return `${protocol}//${hostname}${port ? ':' + port : ''}`;
}

// 接受站内路径或完整 URL，并仅规范化 pathname，避免破坏 http:// 协议头。
function getFileSourceUrl(fileUrl) {
    const sourceUrl = /^https?:\/\//i.test(fileUrl)
        ? String(fileUrl)
        : getBaseURL() + '/' + String(fileUrl || '').replace(/^\/+/, '');
    try {
        const parsedUrl = new URL(sourceUrl);
        parsedUrl.pathname = parsedUrl.pathname.replace(/\/{2,}/g, '/');
        return parsedUrl.toString();
    } catch {
        return sourceUrl;
    }
}
