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

package tech.qiantong.qknow.ai.enums.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * AI 模型平台
 *
 * @author wang
 */
@Getter
@AllArgsConstructor
public enum AiPlatformEnum {

    // ========== 国内平台 ==========

    TONG_YI("TongYi", "通义千问", "1,2,3,4,5,6","通义千问提供的模型。","https://dashscope.aliyuncs.com/api/v1"), // 阿里
    YI_YAN("YiYan", "文心一言", "","",""), // 百度
    DEEP_SEEK("DeepSeek", "DeepSeek", "1,2,3","深度求索提供的模型，例如 deepseek-chat、deepseek-coder 。","https://api.deepseek.com/v1"), // DeepSeek
    ZHI_PU("ZhiPu", "智谱", "","",""), // 智谱 AI
    XING_HUO("XingHuo", "星火","","", ""), // 讯飞
    DOU_BAO("DouBao", "豆包", "","",""), // 字节
    HUN_YUAN("HunYuan", "混元", "","",""), // 腾讯
    SILICON_FLOW("SiliconFlow", "硅基流动", "","",""), // 硅基流动
    MINI_MAX("MiniMax", "MiniMax", "","",""), // 稀宇科技
    MOONSHOT("Moonshot", "月之暗面", "","",""), // KIMI
    BAI_CHUAN("BaiChuan", "百川智能", "","",""), // 百川智能

    // ========== 国外平台 ==========

    OPENAI("OpenAI", "OpenAI", "1,2,3,4,5,6","符合 openai 规范的模型",""), // OpenAI 官方
    AZURE_OPENAI("AzureOpenAI", "AzureOpenAI", "","",""), // OpenAI 微软
    ANTHROPIC("Anthropic", "Anthropic", "","",""), // Anthropic Claude
    GEMINI("Gemini", "Gemini", "","",""), // 谷歌 Gemini
    OLLAMA("Ollama", "Ollama", "1,2,3","Ollama 提供的模型。",""),

    STABLE_DIFFUSION("StableDiffusion", "StableDiffusion", "","",""), // Stability AI
    MIDJOURNEY("Midjourney", "Midjourney", "","",""), // Midjourney
    SUNO("Suno", "Suno", "","",""), // Suno AI
    GROK("Grok", "Grok", "","",""), // Grok

    ;

    /**
     * 平台
     */
    private final String platform;
    /**
     * 平台名
     */
    private final String name;

    /**
     * 平台标签
     */
    private final String platform_tag;

    /**
     * 描述
     */
    private final String description;

    /**
     * openAiUrl 地址，以 v1 结尾，不带 /
     */
    private final String openAiUrl;

    public static final String[] ARRAYS = Arrays.stream(values()).map(AiPlatformEnum::getPlatform).toArray(String[]::new);

    public static AiPlatformEnum validatePlatform(String platform) {
        for (AiPlatformEnum platformEnum : AiPlatformEnum.values()) {
            if (platformEnum.getPlatform().equals(platform)) {
                return platformEnum;
            }
        }
        throw new IllegalArgumentException("非法平台： " + platform);
    }

    public String[] array() {
        return ARRAYS;
    }

}
