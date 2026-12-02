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

package tech.qiantong.qknow.module.kg.api.knowledge;

import tech.qiantong.qknow.module.kg.api.knowledge.dto.KgKnowledgeDocumentRespDTO;

import java.util.List;

public interface IKgKnowledgeApiService {

    /**
     * 获得知识文件列表
     * @author jinwang
     * @date 2025/06/10 17:14
     * @param ids
     */
    public List<KgKnowledgeDocumentRespDTO> getKgDocumentListByIds(List<Long> ids);

    /**
     * 获得知识文件列表
     * @author jinwang
     * @date 2025/06/10 17:14
     * @param id
     */
    public KgKnowledgeDocumentRespDTO getKgDocumentById(Long id);
}
