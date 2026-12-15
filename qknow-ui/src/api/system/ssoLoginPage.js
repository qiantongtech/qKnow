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
 * @file src/api/system/ssoLoginPage.js
 * @description Defines API requests for the system module.
 * @author guchunxiao
 * @created 2025-05-26
 */

import request from '@/utils/ssoRequest.js';

// 统一身份认证登录方法
export function ssoLoginPage(name, pwd, rememberMe) {
    const data = {
        name: name,
        pwd: pwd,
        rememberMe: rememberMe
    };
    return request({
        url: '/oauth2/doLogin',
        method: 'post',
        params: data
    });
}

// 获取验证码
export function getCodeImg() {
    return request({
        url: '/captchaImage',
        headers: {
            isToken: false
        },
        method: 'get',
        timeout: 20000
    });
}
