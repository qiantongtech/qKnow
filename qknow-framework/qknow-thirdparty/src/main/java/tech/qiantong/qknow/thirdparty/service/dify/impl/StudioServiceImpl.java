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

package tech.qiantong.qknow.thirdparty.service.dify.impl;

import cn.hutool.http.HttpGlobalConfig;
import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSONReader;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import okhttp3.internal.annotations.EverythingIsNonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tech.qiantong.qknow.common.utils.StringUtils;
import tech.qiantong.qknow.thirdparty.api.dify.ChatCallback;
import tech.qiantong.qknow.thirdparty.constant.HttpClientConstants;
import tech.qiantong.qknow.thirdparty.domain.dify.studio.ChatFile;
import tech.qiantong.qknow.thirdparty.domain.dify.studio.ChatMessage;
import tech.qiantong.qknow.thirdparty.domain.dify.studio.ChatParameter;
import tech.qiantong.qknow.thirdparty.domain.dify.studio.ChatWorkflows;
import tech.qiantong.qknow.thirdparty.service.dify.IStudioService;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * ai聊天消息Service业务层处理
 *
 * @author qknow
 * @date 2025-02-17
 */
@Slf4j
@Service
public class StudioServiceImpl implements IStudioService {
//    @Value("${app.model.url}")
//    private String url;

    // 配置连接池
    private static final OkHttpClient CLIENT = new OkHttpClient.Builder()
            .connectTimeout(HttpClientConstants.DEFAULT_CONNECT_TIMEOUT,TimeUnit.MILLISECONDS)
            .readTimeout(HttpClientConstants.DEFAULT_READ_TIMEOUT, TimeUnit.MILLISECONDS)
            .writeTimeout(HttpClientConstants.DEFAULT_WRITE_TIMEOUT, TimeUnit.MILLISECONDS)
            .build();

    /**
     * 构建会话请求
     * @param chatMessage
     * @return
     */
    private Request buildChatMessageRequest(ChatMessage chatMessage) {
        JSONObject inputs = new JSONObject();
        inputs.putAll(chatMessage.getMap());
        // 构建请求体
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("inputs", inputs);
        jsonObject.put("response_mode", "streaming");
        jsonObject.put("conversation_id", chatMessage.getConversationId());
        jsonObject.put("query", chatMessage.getQuery());
        jsonObject.put("user", chatMessage.getUser());

        RequestBody body = RequestBody.create(
                MediaType.parse("application/json"),
                jsonObject.toJSONString()
        );

        return new Request.Builder()
                .url(chatMessage.getUrl() + "/chat-messages")
                .post(body)
                .addHeader("Authorization", "Bearer " + chatMessage.getApiKey())
                .build();
    }

    /**
     * 发送聊天消息
     * @param chatMessage
     * @param callback
     * @return
     */
    @Override
    public Call sendChatMessage(ChatMessage chatMessage, ChatCallback callback) {
        // 构建请求
        Request request = this.buildChatMessageRequest(chatMessage);
        // 执行异步请求
        Call call = CLIENT.newCall(request);
        call.enqueue(new Callback() {
            @Override
            @EverythingIsNonNull
            public void onFailure(Call call, IOException e) {
                // 调用外部回调
                callback.onFailure(e);
            }

            @Override
            @EverythingIsNonNull
            public void onResponse(Call call, Response response) throws IOException {
                // 调用外部回调
                callback.onSuccess(response);
            }
        });

        return call; // 返回Call对象以便管理请求（如取消）
    }

    /**
     * 构建工作流请求
     * @param chatWorkflows
     * @return
     */
    private Request buildChatWorkflowsRequest(ChatWorkflows chatWorkflows) {
        // 构建请求体
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("inputs", chatWorkflows.getJsonObject());
        jsonObject.put("response_mode", "streaming");
        jsonObject.put("user", chatWorkflows.getUser());

        RequestBody body = RequestBody.create(
                MediaType.parse("application/json"),
                jsonObject.toJSONString() // 确保使用正确的JSON序列化方法（如JSON.toJSONString）
        );

        return new Request.Builder()
                .url(chatWorkflows.getUrl() + "/workflows/run")
                .post(body)
                .addHeader("Authorization", "Bearer " + chatWorkflows.getApiKey())
                .build();
    }

    /**
     * 发送工作流请求
     * @param chatWorkflows
     * @param callback
     * @return
     */
    @Override
    public Call sendChatWorkflow(ChatWorkflows chatWorkflows, ChatCallback callback) {
        // 构建请求
        Request request = this.buildChatWorkflowsRequest(chatWorkflows);
        // 执行异步请求
        Call call = CLIENT.newCall(request);
        call.enqueue(new Callback() {
            @Override
            @EverythingIsNonNull
            public void onFailure(Call call, IOException e) {
                // 调用外部回调
                callback.onFailure(e);
            }

            @Override
            @EverythingIsNonNull
            public void onResponse(Call call, Response response) throws IOException {
                // 调用外部回调
                callback.onSuccess(response);
            }
        });

        return call; // 返回Call对象以便管理请求（如取消）
    }

    @Override
    public List<ChatParameter> getParameters(String url ,String apiKey) {
        String modelURL = url + "/parameters";
        String response = HttpRequest.get(modelURL)
                .header("Authorization", "Bearer " + apiKey)
                .timeout(HttpGlobalConfig.getTimeout()).execute().body();
        JSONObject parseObject = JSONObject.parseObject(response);
        JSONArray jsonArray = parseObject.getJSONArray("user_input_form");
        List<ChatParameter> parameters = Lists.newArrayList();

        if (StringUtils.isNull(jsonArray) || jsonArray.size() == 0) {
            return parameters;
        }
        for (int i = 0; i < jsonArray.size(); i++){
            JSONObject jsonObject = jsonArray.getJSONObject(i);
            // 获取类型字段（如paragraph/file等）
            String type = jsonObject.keySet().iterator().next();
            JSONObject typeData = jsonObject.getJSONObject(type);

            ChatParameter param = new ChatParameter();
            param.setType(type);
            param.setLabel(typeData.getString("label"));
            param.setFieldName(typeData.getString("variable"));
            param.setRequired(typeData.getBoolean("required"));
            param.setDefaultValue(typeData.getString("default"));
            param.setMaxLength(typeData.getInteger("max_length"));
            param.setFileTypes(typeData.getJSONArray("allowed_file_types"));
            param.setFileExtensions(typeData.getJSONArray("allowed_file_extensions"));

            parameters.add(param);
        }
        return parameters;
    }

    @Override
    public ChatFile uploadFile(String url,File file, String userId, String apiKey) {
        Map<String, Object> paramMap = Maps.newHashMap();
        paramMap.put("file", file);
        paramMap.put("user", userId);
        String parseObject = HttpRequest.post(url + "/files/upload")
                .form(paramMap)
                .header("Authorization", "Bearer " + apiKey)
                .timeout(HttpGlobalConfig.getTimeout()).execute().body();
        JSONObject jsonObject = JSONObject.parseObject(parseObject);
        return jsonObject.to(ChatFile.class, JSONReader.Feature.SupportSmartMatch);
    }

    @Override
    public List<String> getSuggested(String url,String messageId, String userId, String apiKey) {
        String modelURL = url + "/messages/" + messageId + "/suggested?user=" + userId;
        String response = HttpRequest.get(modelURL)
                .header("Authorization", "Bearer " + apiKey)
                .timeout(HttpGlobalConfig.getTimeout()).execute().body();
        JSONObject jsonObject = JSONObject.parseObject(response);
        if ("success".equals(jsonObject.getString("result"))) {
            return jsonObject.getList("data", String.class);
        } else {
            throw new RuntimeException("获取建议失败");
        }
    }

    @Override
    public Boolean stopChatMessage(String url,String taskId, String userId, String apiKey) {
        String modelURL = url + "/chat-messages/" + taskId + "/stop";
        JSONObject body = new JSONObject();
        body.put("user", userId);

        String response = HttpRequest.post(modelURL)
                .body(body.toJSONString())
                .header("Authorization", "Bearer " + apiKey)
                .timeout(HttpGlobalConfig.getTimeout()).execute().body();
        JSONObject jsonObject = JSONObject.parseObject(response);
        if ("success".equals(jsonObject.getString("result"))) {
            return true;
        } else {
            throw new RuntimeException("停止任务失败");
        }
    }
}
