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

package tech.qiantong.qknow.module.kg.convert.knowledge;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qknow.module.kg.controller.admin.knowledge.vo.KgKnowledgeDocumentLogPageReqVO;
import tech.qiantong.qknow.module.kg.controller.admin.knowledge.vo.KgKnowledgeDocumentLogRespVO;
import tech.qiantong.qknow.module.kg.controller.admin.knowledge.vo.KgKnowledgeDocumentLogSaveReqVO;
import tech.qiantong.qknow.module.kg.dal.dataobject.knowledge.KgKnowledgeDocumentLogDO;

/**
 * 文件操作日志 Convert
 *
 * @author qknow
 * @date 2025-10-22
 */
@Mapper
public interface KgKnowledgeDocumentLogConvert {
    KgKnowledgeDocumentLogConvert INSTANCE = Mappers.getMapper(KgKnowledgeDocumentLogConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param kgKnowledgeDocumentLogPageReqVO 请求参数
     * @return KgKnowledgeDocumentLogDO
     */
     KgKnowledgeDocumentLogDO convertToDO(KgKnowledgeDocumentLogPageReqVO kgKnowledgeDocumentLogPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param kgKnowledgeDocumentLogSaveReqVO 保存请求参数
     * @return KgKnowledgeDocumentLogDO
     */
     KgKnowledgeDocumentLogDO convertToDO(KgKnowledgeDocumentLogSaveReqVO kgKnowledgeDocumentLogSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param kgKnowledgeDocumentLogDO 实体对象
     * @return KgKnowledgeDocumentLogRespVO
     */
     KgKnowledgeDocumentLogRespVO convertToRespVO(KgKnowledgeDocumentLogDO kgKnowledgeDocumentLogDO);

    /**
     * DOList 转换为 RespVOList
     * @param kgKnowledgeDocumentLogDOList 实体对象列表
     * @return List<KgKnowledgeDocumentLogRespVO>
     */
     List<KgKnowledgeDocumentLogRespVO> convertToRespVOList(List<KgKnowledgeDocumentLogDO> kgKnowledgeDocumentLogDOList);
}
