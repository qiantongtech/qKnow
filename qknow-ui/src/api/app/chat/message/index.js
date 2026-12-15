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
 * @file src/api/app/chat/message/index.js
 * @description Defines API requests for the app module.
 * @author chuhongen
 * @created 2026-05-07
 */

import { fetchEventSource } from '@microsoft/fetch-event-source';

import request from '@/utils/request.js';
import { getToken } from '@/utils/auth';
// import { data } from 'vis-network';

// AI chat 聊天
export const ChatMessageApi = {
    // 消息列表
    getChatMessageListByConversationId: (conversationId) => {
        return request({
            url: `/app/message/list-by-conversation-id?conversationId=${conversationId}`
        });
    },
    getSuggested: (messageId) => {
        return request({
            url: `/app/message/getSuggested/${messageId}`,
            method: 'get',
            timeout: 30 * 1000
        });
    },

    // 发送 Stream 消息
    // 为什么不用 axios 呢？因为它不支持 SSE 调用
    sendChatMessageStream: async (
        conversationId,
        content,
        ctrl,
        enableContext,
        knowledgeBaseIds,
        graphIds,
        onMessage,
        onError,
        onClose
    ) => {
        const token = getToken();
        return fetchEventSource(`${import.meta.env.VITE_APP_BASE_API}/app/message/send-stream`, {
            method: 'post',
            headers: {
                'Content-Type': 'application/json',
                Authorization: `Bearer ${token}`
            },
            openWhenHidden: true,
            body: JSON.stringify({
                conversationId,
                content,
                useContext: enableContext,
                knowledgeBaseIds: knowledgeBaseIds,
                graphIds: graphIds
            }),
            onmessage: onMessage,
            onerror: onError,
            onclose: onClose,
            signal: ctrl.signal
        });
    },
    // 合规性检查
    ruleWriting: async (
        writingId,
        writingTitle,
        writingArticle,
        ruleIds,
        ruleNames,
        customRule,
        ctrl,
        onMessage,
        onError,
        onClose
    ) => {
        const token = getToken();
        return fetchEventSource(
            `${import.meta.env.VITE_APP_BASE_API}/app/complianceCheck/checkStream`,
            {
                method: 'post',
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${token}`
                },
                openWhenHidden: true,
                body: JSON.stringify({
                    writingId: writingId,
                    writingTitle: writingTitle,
                    writingArticle: writingArticle,
                    ruleIds: ruleIds,
                    ruleNames: ruleNames,
                    customRule: customRule
                }),
                onmessage: onMessage,
                onerror: onError,
                onclose: onClose,
                signal: ctrl.signal
            }
        );
    },
    // 智能写作助手大纲
    sendChatIntelligentWriting: async (
        title,
        summary,
        wordCount,
        knowledgeId,
        knowledgeName,
        type,
        id,
        ctrl,
        onMessage,
        onError,
        onClose
    ) => {
        const token = getToken();
        return fetchEventSource(`${import.meta.env.VITE_APP_BASE_API}/app/writing/outline-stream`, {
            method: 'post',
            headers: {
                'Content-Type': 'application/json',
                Authorization: `Bearer ${token}`
            },
            openWhenHidden: true,
            body: JSON.stringify({
                title: title,
                summary: summary,
                wordCount: wordCount,
                knowledgeId: knowledgeId,
                knowledgeName: knowledgeName,
                type: type,
                id: id
            }),
            onmessage: onMessage,
            onerror: onError,
            onclose: onClose,
            signal: ctrl.signal
        });
    },
    // 智能写作助手大纲内容优化
    sendChatIntelligentWritingOptimize: async (
        title,
        outline,
        outlineInfo,
        summary,
        wordCount,
        knowledgeId,
        knowledgeName,
        type,
        id,
        ctrl,
        onMessage,
        onError,
        onClose
    ) => {
        const token = getToken();
        return fetchEventSource(
            `${import.meta.env.VITE_APP_BASE_API}/app/writing/outline-optimize-stream`,
            {
                method: 'post',
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${token}`
                },
                openWhenHidden: true,
                body: JSON.stringify({
                    title: title,
                    outline: outline,
                    info: outlineInfo,
                    summary: summary,
                    wordCount: wordCount,
                    knowledgeId: knowledgeId,
                    knowledgeName: knowledgeName,
                    type: type,
                    id: id
                }),
                onmessage: onMessage,
                onerror: onError,
                onclose: onClose,
                signal: ctrl.signal
            }
        );
    },
    // 模板生成
    templateArticle: async (
        title,
        type,
        planId,
        promptWordId,
        info,
        ctrl,
        onMessage,
        onError,
        onClose
    ) => {
        const token = getToken();
        return fetchEventSource(
            `${import.meta.env.VITE_APP_BASE_API}/app/writing/template-stream`,
            {
                method: 'post',
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${token}`
                },
                openWhenHidden: true,
                body: JSON.stringify({
                    title: title,
                    type: type,
                    planId: planId,
                    promptWordId: promptWordId,
                    info: info
                }),
                onmessage: onMessage,
                onerror: onError,
                onclose: onClose,
                signal: ctrl.signal
            }
        );
    },
    // 智能写作助手文章
    sendChatIntelligentArticle: async (
        title,
        wordCount,
        knowledgeId,
        knowledgeName,
        info,
        id,
        outline,
        type,
        ctrl,
        onMessage,
        onError,
        onClose
    ) => {
        const token = getToken();
        return fetchEventSource(`${import.meta.env.VITE_APP_BASE_API}/app/writing/writing-stream`, {
            method: 'post',
            headers: {
                'Content-Type': 'application/json',
                Authorization: `Bearer ${token}`
            },
            openWhenHidden: true,
            body: JSON.stringify({
                title: title,
                wordCount: wordCount,
                knowledgeId: knowledgeId,
                knowledgeName: knowledgeName,
                info: info,
                id: id,
                outline: outline,
                type: type
            }),
            onmessage: onMessage,
            onerror: onError,
            onclose: onClose,
            signal: ctrl.signal
        });
    },
    // 智能写作助手文章内容优化
    sendChatIntelligentArticleOptimize: async (
        article,
        articleInfo,
        summary,
        outline,
        wordCount,
        knowledgeId,
        knowledgeName,
        id,
        type,
        ctrl,
        onMessage,
        onError,
        onClose
    ) => {
        const token = getToken();
        return fetchEventSource(
            `${import.meta.env.VITE_APP_BASE_API}/app/writing/writing-optimize-stream`,
            {
                method: 'post',
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${token}`
                },
                openWhenHidden: true,
                body: JSON.stringify({
                    article: article,
                    info: articleInfo,
                    summary: summary,
                    outline: outline,
                    wordCount: wordCount,
                    knowledgeId: knowledgeId,
                    knowledgeName: knowledgeName,
                    id: id,
                    type: type
                }),
                onmessage: onMessage,
                onerror: onError,
                onclose: onClose,
                signal: ctrl.signal
            }
        );
    },
    // 重新建议
    suggestAgain: async (
        id,
        rewriteSuggestionType,
        paragraph,
        ctrl,
        onMessage,
        onError,
        onClose
    ) => {
        const token = getToken();
        return fetchEventSource(
            `${import.meta.env.VITE_APP_BASE_API}/app/writing/rewrite-suggestion-stream`,
            {
                method: 'post',
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${token}`
                },
                openWhenHidden: true,
                body: JSON.stringify({
                    id: id,
                    rewriteSuggestionType: rewriteSuggestionType,
                    paragraph: paragraph
                }),
                onmessage: onMessage,
                onerror: onError,
                onclose: onClose,
                signal: ctrl.signal
            }
        );
    },

    // 智能写作日/月/周报告
    sendChatIntelligentReport: async (
        id,
        title,
        type,
        position,
        workContent,
        workPlan,
        problem,
        progress,
        summary,
        ctrl,
        onMessage,
        onError,
        onClose
    ) => {
        const token = getToken();
        return fetchEventSource(`${import.meta.env.VITE_APP_BASE_API}/app/report/report-stream`, {
            method: 'post',
            headers: {
                'Content-Type': 'application/json',
                Authorization: `Bearer ${token}`
            },
            openWhenHidden: true,
            body: JSON.stringify({
                id: id,
                title: title,
                type: type,
                position: position,
                workContent: workContent,
                workPlan: workPlan,
                problem: problem,
                progress: progress,
                summary: summary
            }),
            onmessage: onMessage,
            onerror: onError,
            onclose: onClose,
            signal: ctrl.signal
        });
    },

    // 删除消息
    deleteChatMessage: (id) => {
        return request({
            url: `/app/message/` + id,
            method: 'delete'
        });
    },
    // 删除指定对话的消息
    deleteByConversationId: (conversationId) => {
        return request({
            url: `/app/message/deleteByConversationId?conversationId=${conversationId}`,
            method: 'delete'
        });
    }
};

export function outlineStream(query) {
    return request({
        url: '/app/writing/outline-stream',
        method: 'post',
        params: query
    });
}

export function putwriting(query) {
    return request({
        url: '/app/writing',
        method: 'put',
        data: query
    });
}

export function lsMyList(query) {
    return request({
        url: '/app/writing/myList',
        method: 'get',
        params: query
    });
}

export function deleteWriting(ids) {
    return request({
        url: `/app/writing/${ids}`,
        method: 'delete'
    });
}
