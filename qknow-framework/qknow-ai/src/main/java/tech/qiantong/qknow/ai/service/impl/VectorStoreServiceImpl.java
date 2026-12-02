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

import io.weaviate.client.WeaviateClient;
import jakarta.annotation.Resource;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.weaviate.WeaviateVectorStore;
import org.springframework.ai.vectorstore.weaviate.WeaviateVectorStoreOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tech.qiantong.qknow.ai.constant.WeaviateConstant;
import tech.qiantong.qknow.ai.service.IVectorStoreService;

import java.util.ArrayList;
import java.util.List;

/**
 * vectorStore 是向量数据库的连接对象
 *
 * @author fabian
 */
@Service
public class VectorStoreServiceImpl implements IVectorStoreService {

    @Resource
    private WeaviateClient weaviateClient;

    @Value("${weaviate.className:SpringAiWeaviate}")
    private String className;

    /**
     * 获取 VectorStore 数据库连接
     *
     * @param embeddingModel 文本向量模型
     * @return 数据库连接
     */
    @Override
    public WeaviateVectorStore getVectorStore(EmbeddingModel embeddingModel) {
        WeaviateVectorStoreOptions options = new WeaviateVectorStoreOptions();
        options.setObjectClass(className);

        // 可在过滤器中使用的字段
        List<WeaviateVectorStore.MetadataField> filterMetadataFields = new ArrayList<>();
        filterMetadataFields.add(WeaviateVectorStore.MetadataField.number(WeaviateConstant.METADATA_FIELD_KNOWLEDGE_BASE_ID));
        filterMetadataFields.add(WeaviateVectorStore.MetadataField.number(WeaviateConstant.METADATA_FIELD_DOCUMENT_ID));
        filterMetadataFields.add(WeaviateVectorStore.MetadataField.number(WeaviateConstant.METADATA_FIELD_SEGMENT_ID));

        return WeaviateVectorStore.builder(weaviateClient, embeddingModel)
                .consistencyLevel(WeaviateVectorStore.ConsistentLevel.QUORUM)
                .filterMetadataFields(filterMetadataFields)
                .build();
    }
}
