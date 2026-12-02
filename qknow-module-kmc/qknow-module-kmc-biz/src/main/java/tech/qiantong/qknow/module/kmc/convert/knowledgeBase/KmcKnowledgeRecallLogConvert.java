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

package tech.qiantong.qknow.module.kmc.convert.knowledgeBase;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qknow.module.kmc.controller.admin.knowledgeBase.vo.KmcKnowledgeRecallLogPageReqVO;
import tech.qiantong.qknow.module.kmc.controller.admin.knowledgeBase.vo.KmcKnowledgeRecallLogRespVO;
import tech.qiantong.qknow.module.kmc.controller.admin.knowledgeBase.vo.KmcKnowledgeRecallLogSaveReqVO;
import tech.qiantong.qknow.module.kmc.dal.dataobject.knowledgeBase.KmcKnowledgeRecallLogDO;

import java.util.List;

/**
 * 召回记录 Convert
 *
 * @author qknow
 * @date 2025-07-24
 */
@Mapper
public interface KmcKnowledgeRecallLogConvert {
    KmcKnowledgeRecallLogConvert INSTANCE = Mappers.getMapper(KmcKnowledgeRecallLogConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param kmcKnowledgeRecallLogPageReqVO 请求参数
     * @return KmcKnowledgeRecallLogDO
     */
     KmcKnowledgeRecallLogDO convertToDO(KmcKnowledgeRecallLogPageReqVO kmcKnowledgeRecallLogPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param kmcKnowledgeRecallLogSaveReqVO 保存请求参数
     * @return KmcKnowledgeRecallLogDO
     */
     KmcKnowledgeRecallLogDO convertToDO(KmcKnowledgeRecallLogSaveReqVO kmcKnowledgeRecallLogSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param kmcKnowledgeRecallLogDO 实体对象
     * @return KmcKnowledgeRecallLogRespVO
     */
     KmcKnowledgeRecallLogRespVO convertToRespVO(KmcKnowledgeRecallLogDO kmcKnowledgeRecallLogDO);

    /**
     * DOList 转换为 RespVOList
     * @param kmcKnowledgeRecallLogDOList 实体对象列表
     * @return List<KmcKnowledgeRecallLogRespVO>
     */
     List<KmcKnowledgeRecallLogRespVO> convertToRespVOList(List<KmcKnowledgeRecallLogDO> kmcKnowledgeRecallLogDOList);
}
