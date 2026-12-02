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

package tech.qiantong.qknow.ai.service.impl;

import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Service;
import tech.qiantong.qknow.ai.service.IChatClientService;
import tech.qiantong.qknow.ai.service.IChatModelService;

/**
 * @author fabian
 */
@Service
public class ChatClientServiceImpl implements IChatClientService {

    @Resource
    IChatModelService chatModelService;

    /**
     * 获取 chatClient 对象
     *
     * @param platForm  平台名称
     * @param baseUrl   baseUrl
     * @param apiKey    apiKey
     * @param modelName 模型名称
     * @return chatClient
     */
    @Override
    public ChatClient getChatClient(String platForm, String baseUrl, String apiKey, String modelName) {
        ChatModel chatModel = chatModelService.getChatModel(platForm, baseUrl, apiKey, modelName);
        return ChatClient.builder(chatModel).build();
    }
}
