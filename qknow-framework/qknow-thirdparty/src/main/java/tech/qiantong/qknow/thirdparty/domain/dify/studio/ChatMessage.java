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

package tech.qiantong.qknow.thirdparty.domain.dify.studio;

import lombok.Data;

import java.util.Map;

/**
 * 知识问答
 * @program: qknow
 * @author wang
 * @date 2025/02/19 16:11
 **/
@Data
public class ChatMessage {

    /** 对话id */
    private String conversationId;

    /** 问题 */
    private String query;

    /** 用户 */
    private String user;

    /** url */
    private String url;

    /** apikey */
    private String apiKey;

    /** 其他参数 */
    private Map<String, Object> map;

}
