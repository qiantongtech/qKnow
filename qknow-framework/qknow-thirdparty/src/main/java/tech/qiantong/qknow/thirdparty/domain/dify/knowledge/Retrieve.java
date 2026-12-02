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

package tech.qiantong.qknow.thirdparty.domain.dify.knowledge;

import com.alibaba.fastjson2.JSONObject;
import lombok.Data;

/**
 * 知识库检索条件
 *
 * @author qknow
 * @date 2025-03-17
 */
@Data
public class Retrieve {

    /** 检索关键词 */
     private String query;

    /** 检索方法 */
    private String searchMethod;

    private Boolean rerankingEnable;

    private String rerankingMode;

    private String rerankingProviderName;

    private String rerankingModelName;

    private String weights;

    private Integer topK;

    private Boolean scoreThresholdEnabled;

    private Double scoreThreshold;


    public String toJSONString() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("query", query);
        JSONObject retrievalModel = new JSONObject();
        retrievalModel.put("search_method", searchMethod);
        retrievalModel.put("reranking_enable", rerankingEnable);
        retrievalModel.put("reranking_mode", rerankingMode);
        JSONObject rerankingModel = new JSONObject();
        rerankingModel.put("reranking_provider_name", rerankingProviderName);
        rerankingModel.put("reranking_model_name", rerankingModelName);
        retrievalModel.put("reranking_model", rerankingModel);
        retrievalModel.put("weights", weights);
        retrievalModel.put("top_k", topK);
        retrievalModel.put("score_threshold_enabled", scoreThresholdEnabled);
        retrievalModel.put("score_threshold", scoreThreshold);
        jsonObject.put("retrieval_model", retrievalModel);
        return jsonObject.toJSONString();
    }
}
