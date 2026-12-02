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

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.model.ChatResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;

/**
 * LLM调用工具类
 * 提供标准化的LLM调用接口，支持流式和非流式两种模式
 * 统一处理异常和线程调度
 */
@Slf4j
public class LlmUtils {

    // ==================== 流式调用方法 ====================

    /**
     * 执行LLM流式调用
     *
     * @param chatModel LLM模型客户端
     * @param messages 消息列表
     * @return ChatResponse的Flux流
     */
    public static Flux<ChatResponse> streamLlmResponse(ChatModel chatModel, List<Message> messages) {
        return streamLlmResponse(chatModel, new Prompt(messages));
    }

    /**
     * 执行LLM流式调用（核心方法）
     *
     * @param chatModel LLM模型客户端
     * @param prompt 提示词对象
     * @return ChatResponse的Flux流
     */
    public static Flux<ChatResponse> streamLlmResponse(ChatModel chatModel, Prompt prompt) {
        return chatModel.stream(prompt)
                .doOnSubscribe(subscription -> {
                    log.debug("LLM流式调用已订阅");
                })
                .doOnNext(response -> {
                    if (log.isTraceEnabled()) {
                        log.trace("收到LLM响应片段");
                    }
                })
                .doOnComplete(() -> {
                    log.debug("LLM流式调用完成");
                })
                .doOnError(error -> {
                    log.error("LLM流式调用出错", error);
                });
    }

    // ==================== 非流式（直接）调用方法 ====================

    /**
     * 执行LLM非流式调用（直接输出）
     *
     * @param chatModel LLM模型客户端
     * @param messages 消息列表
     * @return 包含ChatResponse的Mono
     */
    public static ChatResponse callLlm(ChatModel chatModel, List<Message> messages) {
        return callLlm(chatModel, new Prompt(messages));
    }

    /**
     * 执行LLM非流式调用（直接输出）- 核心方法
     *
     * @param chatModel LLM模型客户端
     * @param prompt 提示词对象
     * @return 包含ChatResponse的Mono
     */
    public static ChatResponse callLlm(ChatModel chatModel, Prompt prompt) {
        try {
            log.debug("开始同步LLM调用");
            ChatResponse response = chatModel.call(prompt);
            log.debug("同步LLM调用完成");
            return response;
        } catch (Exception e) {
            log.error("同步LLM调用出错", e);
            throw new RuntimeException("LLM调用失败", e);
        }
    }
}
