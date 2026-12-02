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

package tech.qiantong.qknow.module.kb.api.flow.util;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSONObject;
import tech.qiantong.qknow.common.core.domain.CommonResult;

import java.util.Objects;

public class BotUtil {

    /**
     * 获取 CommonResult 内容，默认key为 text
     *
     * @param commonResult 统一返回值
     * @return 内容
     */
    public static String getChatResponseContent(CommonResult<String> commonResult) {
        return getChatResponseContent(commonResult, "text");
    }

    /**
     * 获取 CommonResult 内容
     *
     * @param commonResult 统一返回值
     * @param key          数据所属的 key
     * @return 内容
     */
    public static String getChatResponseContent(CommonResult<String> commonResult, String key) {
        String data = commonResult.getData();
        if (StrUtil.isBlank(data)) {
            return null;
        }
        if (!data.startsWith("{")){
            return "";
        }
        JSONObject jsonObject = JSONObject.parseObject(data);
        String string = jsonObject.getString(key);
        return Objects.isNull(string) ? "" : string;
    }
}
