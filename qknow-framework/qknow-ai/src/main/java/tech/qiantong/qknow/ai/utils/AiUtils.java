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

package tech.qiantong.qknow.ai.utils;

import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.deepseek.DeepSeekAssistantMessage;

/**
 * AI常用工具类
 * @author wang
 * @date 2025/12/22 09:45
 **/
public class AiUtils {

    /**
     * 删除深度思考块 (默认深度思考标签)
     * @param content 原文内容
     * @return 处理后的内容
     */
    public static String deleteDeepThinkingBlock(String content) {
        // 默认的深度思考块标签
        String startTag = "<think";
        String endTag = "</think>";

        return deleteDeepThinkingBlock(content, startTag, endTag);
    }

    /**
     * 删除深度思考块 (自定义标签)
     * @param content 原文内容
     * @param startTag 开始标签
     * @param endTag 结束标签
     * @return 处理后的内容
     */
    public static String deleteDeepThinkingBlock(String content, String startTag, String endTag) {
        if (content == null) {
            return "";
        }

        int startIndex = content.indexOf(startTag);

        if (startIndex == -1) {
            // 如果没有深度思考块，则直接返回原文
            return content;
        }

        String afterStart = content.substring(startIndex);
        int endIndex = afterStart.indexOf(endTag);

        String remainingContent = content.substring(0, startIndex);
        if (endIndex != -1) {
            int end = endIndex + endTag.length();
            remainingContent += afterStart.substring(end);
        }

        return remainingContent;
    }

    /**
     * 获取 ChatResponse 内容
     * @param response 响应
     * @return 内容
     */
    @SuppressWarnings("ConstantValue")
    public static String getChatResponseContent(ChatResponse response) {
        if (response == null
                || response.getResult() == null
                || response.getResult().getOutput() == null) {
            return null;
        }
        return response.getResult().getOutput().getText();
    }

    /**
     * 获取深度思考块内容
     * @param response 响应
     * @return 深度思考块内容
     */
    @SuppressWarnings("ConstantValue")
    public static String getChatResponseReasoningContent(ChatResponse response) {
        if (response == null
                || response.getResult() == null
                || response.getResult().getOutput() == null) {
            return null;
        }
        if (response.getResult().getOutput() instanceof DeepSeekAssistantMessage) {
            return ((DeepSeekAssistantMessage) (response.getResult().getOutput())).getReasoningContent();
        }
        return null;
    }
}
