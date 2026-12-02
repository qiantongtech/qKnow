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

package tech.qiantong.qknow.common.utils;

public class ConversionUtils {

    /**
     * 将字符串转换为 Long 类型。如果字符串为空或无法转换，则返回 0L。
     *
     * @param dataLength 要转换的字符串
     * @return 转换后的 Long 类型值
     */
    public static Long getStringToLong(String dataLength) {
        if (StringUtils.isEmpty(dataLength)) {
            return 0L;
        }
        try {
            return Long.parseLong(dataLength);
        } catch (NumberFormatException e) {
            // 如果转换失败，则返回 0L
            return 0L;
        }
    }

    /**
     * 将字符串转换为 Integer 类型。如果字符串为空或无法转换，则返回 0。
     *
     * @param dataLength 要转换的字符串
     * @return 转换后的 Integer 类型值
     */
    public static Integer getStringToInt(String dataLength) {
        if (StringUtils.isEmpty(dataLength)) {
            return 0;
        }
        try {
            return Integer.parseInt(dataLength);
        } catch (NumberFormatException e) {
            // 如果转换失败，则返回 0
            return 0;
        }
    }

    /**
     * 将字符串转换为 Double 类型。如果字符串为空或无法转换，则返回 0.0。
     *
     * @param dataLength 要转换的字符串
     * @return 转换后的 Double 类型值
     */
    public static Double getStringToDouble(String dataLength) {
        if (StringUtils.isEmpty(dataLength)) {
            return 0.0;
        }
        try {
            return Double.parseDouble(dataLength);
        } catch (NumberFormatException e) {
            // 如果转换失败，则返回 0.0
            return 0.0;
        }
    }

    /**
     * 将字符串转换为 Boolean 类型。如果字符串为空或无法转换，则返回 false。
     *
     * @param value 要转换的字符串
     * @return 转换后的 Boolean 类型值
     */
    public static Boolean getStringToBoolean(String value) {
        if (StringUtils.isEmpty(value)) {
            return false;
        }
        return Boolean.parseBoolean(value);
    }


}
