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
 * @file src/utils/aesEncrypt.js
 * @description Provides shared aesEncrypt utility functions.
 * @author guchunxiao
 * @created 2025-05-26
 */

import CryptoJS from 'crypto-js';

const aesKey = import.meta.env.VITE_APP_AES_KEY;
const authType = import.meta.env.VITE_APP_AUTH_TYPE;
console.log(aesKey, 'aesKey');
// 解密
export function decrypt(data) {
    const key = CryptoJS.enc.Utf8.parse(aesKey);
    const iv = CryptoJS.enc.Utf8.parse(aesKey);
    // 解密数据
    const decryptedBytes = CryptoJS.AES.decrypt(
        {
            ciphertext: CryptoJS.enc.Base64.parse(data)
        },
        key,
        {
            iv: iv,
            mode: CryptoJS.mode.CBC,
            padding: CryptoJS.pad.ZeroPadding
        }
    );
    const decryptedData = decryptedBytes.toString(CryptoJS.enc.Utf8);
    return decryptedData;
}

// 加密
export function encrypt(data) {
    const key = CryptoJS.enc.Utf8.parse(aesKey);
    const iv = CryptoJS.enc.Utf8.parse(aesKey);
    // 加密数据
    const encryptedBytes = CryptoJS.AES.encrypt(data, key, {
        iv: iv,
        mode: CryptoJS.mode.CBC,
        padding: CryptoJS.pad.ZeroPadding
    });
    const encryptedData = encryptedBytes.ciphertext.toString(CryptoJS.enc.Base64);
    return encryptedData;
}
