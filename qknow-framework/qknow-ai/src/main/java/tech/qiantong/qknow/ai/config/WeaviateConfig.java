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

package tech.qiantong.qknow.ai.config;

import io.weaviate.client.Config;
import io.weaviate.client.WeaviateClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * weaviate 向量数据库配置
 *
 * @author fabian
 */
@Configuration
public class WeaviateConfig {

    @Value("${weaviate.scheme:http}")
    private String scheme;
    @Value("${weaviate.apiKey}")
    private String apiKey;
    @Value("${weaviate.host}")
    private String host;

    /**
     * 向容器中添加 数据库客户端
     *
     * @return WeaviateClient
     */
    @Bean
    public WeaviateClient weaviateClient() {
        Map<String, String> header = new HashMap<>();
        if (!Objects.isNull(apiKey) && !Objects.equals(apiKey.trim(), "")) {
            header.put("Authorization", "Bearer " + apiKey.trim());
        }
        return new WeaviateClient(new Config(scheme, host, header));
    }
}
