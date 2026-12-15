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
 * @file src/plugins/modal.js
 * @description Registers the modal application integration.
 * @author guchunxiao
 * @created 2025-05-26
 */

import { ElMessage, ElMessageBox, ElNotification, ElLoading } from 'element-plus';

let loadingInstance;

export default {
    // 消息提示
    msg(content) {
        ElMessage.info(content);
    },
    // 错误消息
    msgError(content) {
        ElMessage.error(content);
    },
    // 成功消息
    msgSuccess(content) {
        ElMessage.success(content);
    },
    // 警告消息
    msgWarning(content) {
        ElMessage.warning(content);
    },
    // 弹出提示
    alert(content) {
        ElMessageBox.alert(content, '系统提示');
    },
    // 错误提示
    alertError(content) {
        ElMessageBox.alert(content, '系统提示', { type: 'error' });
    },
    // 成功提示
    alertSuccess(content) {
        ElMessageBox.alert(content, '系统提示', { type: 'success' });
    },
    // 警告提示
    alertWarning(content) {
        ElMessageBox.alert(content, '系统提示', { type: 'warning' });
    },
    // 通知提示
    notify(content) {
        ElNotification.info(content);
    },
    // 错误通知
    notifyError(content) {
        ElNotification.error(content);
    },
    // 成功通知
    notifySuccess(content) {
        ElNotification.success(content);
    },
    // 警告通知
    notifyWarning(content) {
        ElNotification.warning(content);
    },
    // 确认窗体
    confirm(content) {
        return ElMessageBox.confirm(content, '系统提示', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
        });
    },
    // 提交内容
    prompt(content) {
        return ElMessageBox.prompt(content, '系统提示', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
        });
    },
    // 打开遮罩层
    loading(content) {
        loadingInstance = ElLoading.service({
            lock: true,
            text: content,
            background: 'rgba(0, 0, 0, 0.7)'
        });
    },
    // 关闭遮罩层
    closeLoading() {
        loadingInstance.close();
    }
};
