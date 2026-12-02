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
package tech.qiantong.qknow.module.kmc.service.sync;

import tech.qiantong.qknow.module.kmc.dal.dataobject.document.KmcDocumentDO;
import tech.qiantong.qknow.module.kmc.dal.dataobject.knowledgeSegment.KmcDocumentSegmentDO;

import java.util.List;
import java.util.Map;

/**
 * 全文检索服务
 *
 * @author fabian
 */
public interface ILuceneService {

    /**
     * 保存 文档片段
     *
     * @param documentDO 文档对象
     * @param segmentDO  分段对象
     */
    void saveSegment(KmcDocumentSegmentDO segmentDO, KmcDocumentDO documentDO);

    /**
     * 批量报错文档片段
     *
     * @param documentDO  文档对象
     * @param segmentList 分段列表
     */
    void saveAiDocumentBatch(Map<String, Long> map, KmcDocumentDO documentDO, List<org.springframework.ai.document.Document> segmentList);

    /**
     * 更新文档片段
     *
     * @param documentDO 文档对象
     * @param segmentDO  分段对象
     */
    void updateSegment(KmcDocumentSegmentDO segmentDO, KmcDocumentDO documentDO);

    /**
     * 批量删除文档片段
     *
     * @param segmentDOList 文档片段列表
     */
    void deleteSegmentList(List<KmcDocumentSegmentDO> segmentDOList);

    /**
     * 根据文档id 删除索引
     *
     * @param documentId 文档id
     */
    void deleteByDocumentId(String documentId);
}
