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
 * @file src/api/app/chat/conversation/index.js
 * @description Defines API requests for the app module.
 * @author guchunxiao
 * @created 2025-05-26
 */

import request from '@/utils/request.js';

// AI 聊天对话 API
export const ChatConversationApi = {
    // 获得【我的】聊天对话
    getChatConversationMy: (id) => {
        return request({
            url: `/app/conversation/` + id,
            method: 'get'
        });
    },

    // 新增【我的】聊天对话
    createChatConversationMy: (data) => {
        return request({
            url: `/app/conversation`,
            method: 'post',
            data: data
        });
    },

    // 更新【我的】聊天对话
    updateChatConversationMy: (data) => {
        return request({
            url: `/app/conversation`,
            method: 'put',
            data: data
        });
    },

    // 删除【我的】聊天对话
    deleteChatConversationMy: (id) => {
        return request({
            url: `/app/conversation/` + id,
            method: 'delete'
        });
    },

    // 获得【我的】聊天对话列表
    getChatConversationMyList: () => {
        return request({
            url: `/app/conversation/myList`,
            method: 'get'
        });
    }
};
