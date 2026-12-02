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

package tech.qiantong.qknow.thirdparty.constant;

/**
 * 连接池常量
 *
 * @author qknow
 */
public class HttpClientConstants {

    /**
     * 默认连接超时
     */
    public static final long DEFAULT_CONNECT_TIMEOUT = 10000L;

    /**
     * 默认读取超时
     */
    public static final long DEFAULT_READ_TIMEOUT = 120000L;

    /**
     * 默认写入超时
     */
    public static final long DEFAULT_WRITE_TIMEOUT = 120000L;

    /**
     * 默认总时长
     */
    public static final long DEFAULT_TIMEOUT = DEFAULT_CONNECT_TIMEOUT + DEFAULT_READ_TIMEOUT + DEFAULT_WRITE_TIMEOUT;
}
