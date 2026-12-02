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
import tech.qiantong.qknow.module.kmc.controller.admin.knowledgeBase.vo.KmcKnowledgeBasePageReqVO;
import tech.qiantong.qknow.module.kmc.controller.admin.knowledgeBase.vo.KmcKnowledgeBaseRespVO;
import tech.qiantong.qknow.module.kmc.controller.admin.knowledgeBase.vo.KmcKnowledgeBaseSaveReqVO;
import tech.qiantong.qknow.module.kmc.dal.dataobject.knowledgeBase.KmcKnowledgeBaseDO;

import java.util.List;

/**
 * 知识库 Convert
 *
 * @author qknow
 * @date 2025-07-22
 */
@Mapper
public interface KmcKnowledgeBaseConvert {
    KmcKnowledgeBaseConvert INSTANCE = Mappers.getMapper(KmcKnowledgeBaseConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param kmcKnowledgeBasePageReqVO 请求参数
     * @return KmcKnowledgeBaseDO
     */
     KmcKnowledgeBaseDO convertToDO(KmcKnowledgeBasePageReqVO kmcKnowledgeBasePageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param kmcKnowledgeBaseSaveReqVO 保存请求参数
     * @return KmcKnowledgeBaseDO
     */
     KmcKnowledgeBaseDO convertToDO(KmcKnowledgeBaseSaveReqVO kmcKnowledgeBaseSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param kmcKnowledgeBaseDO 实体对象
     * @return KmcKnowledgeBaseRespVO
     */
     KmcKnowledgeBaseRespVO convertToRespVO(KmcKnowledgeBaseDO kmcKnowledgeBaseDO);

    /**
     * DOList 转换为 RespVOList
     * @param kmcKnowledgeBaseDOList 实体对象列表
     * @return List<KmcKnowledgeBaseRespVO>
     */
     List<KmcKnowledgeBaseRespVO> convertToRespVOList(List<KmcKnowledgeBaseDO> kmcKnowledgeBaseDOList);
}
