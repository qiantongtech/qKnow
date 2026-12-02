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

package tech.qiantong.qknow.module.system.controller.admin.system.message.websocket;

import com.alibaba.fastjson2.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import tech.qiantong.qknow.module.system.controller.admin.system.message.vo.MessagePageReqVO;
import tech.qiantong.qknow.websocket.WebSocketMessage;

import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import java.util.List;

/**
 * websocket 消息处理
 *
 * @author qknow
 */
@Component
@ServerEndpoint("/websocket/message/{userId}")
public class WebSocketMessageServer {
    // 日志记录
    private static final Logger LOGGER = LoggerFactory.getLogger(WebSocketMessageServer.class);

    /**
     * 连接建立成功时触发的方法
     */
    @OnOpen
    public void onOpen(Session session, @PathParam("userId") String userId) throws Exception {
        String key = userId + '_' + session.getId();
        LOGGER.info("连接成功 - 用户ID: {}", key);
        // 保存连接的 session 对象
        // 一个客户可能会开启多个窗口,不同窗口session不一样, 存储key格式: userId_sessionId
        WebSocketMessage.put(key, session);
    }

    /**
     * 连接关闭时触发的方法
     */
    @OnClose
    public void onClose(Session session, @PathParam("userId") String userId) {
        String key = userId + '_' + session.getId();
        LOGGER.info("连接关闭 - 用户ID: {}", key);
        // 移除用户连接
        //一个客户可能会开启多个窗口,不同窗口session不一样, 存储key格式: userId_sessionId
        WebSocketMessage.remove(key);
    }

    /**
     * 异常时触发的方法
     */
    @OnError
    public void onError(Session session, Throwable exception, @PathParam("userId") String userId) throws Exception {
        if (session.isOpen()) {
            session.close();
        }
        LOGGER.error("连接异常 - 用户ID: {} - 异常信息: {}", userId, exception.getMessage());
        // 移除用户连接
        WebSocketMessage.remove(userId);
    }

    /**
     * 向客户端发送消息
     * 一个客户可能会开启多个窗口,不同窗口session不一样, 存储key格式: userId_sessionId
     * @param userId
     * @param message
     */
    public static void sendMessageToUser(String userId, String message) {
        // 获取用户的 session
        List<Session> sessionList = WebSocketMessage.getUserSessionList(userId);
        if (sessionList.size() > 0) {
            for (Session session : sessionList) {
                // 通过 WebSocketMessage 发送消息
                WebSocketMessage.sendMessageToUserByText(session, message);
            }
        }
    }

    /**
     * 向客户端发送消息
     * @param userId 用户ID
     * @param message 消息内容
     */
    public static void sendMessage(String userId, String message) {
        // 获取用户的 session
        Session session = WebSocketMessage.get(userId);
        if (session != null) {
            // 通过 WebSocketMessage 发送消息
            WebSocketMessage.sendMessageToUserByText(session, message);
        }
    }

    /**
     * 向所有连接的客户端广播消息
     * @param message 消息内容
     */
    public static void broadcastMessage(MessagePageReqVO message) {
        String string = JSONObject.toJSONString(message);
        WebSocketMessage.broadcast(string);
    }

}
