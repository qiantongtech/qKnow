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
import tech.qiantong.qknow.module.kg.controller.admin.knowledge.vo.KgKnowledgeCategoryPageReqVO;
import tech.qiantong.qknow.module.kg.controller.admin.knowledge.vo.KgKnowledgeCategoryRespVO;
import tech.qiantong.qknow.module.kg.controller.admin.knowledge.vo.KgKnowledgeCategorySaveReqVO;
import tech.qiantong.qknow.module.kg.dal.dataobject.knowledge.KgKnowledgeCategoryDO;

/**
 * 知识分类 Convert
 *
 * @author qknow
 * @date 2025-10-20
 */
@Mapper
public interface KgKnowledgeCategoryConvert {
    KgKnowledgeCategoryConvert INSTANCE = Mappers.getMapper(KgKnowledgeCategoryConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param kgKnowledgeCategoryPageReqVO 请求参数
     * @return KgKnowledgeCategoryDO
     */
     KgKnowledgeCategoryDO convertToDO(KgKnowledgeCategoryPageReqVO kgKnowledgeCategoryPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param kgKnowledgeCategorySaveReqVO 保存请求参数
     * @return KgKnowledgeCategoryDO
     */
     KgKnowledgeCategoryDO convertToDO(KgKnowledgeCategorySaveReqVO kgKnowledgeCategorySaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param kgKnowledgeCategoryDO 实体对象
     * @return KgKnowledgeCategoryRespVO
     */
     KgKnowledgeCategoryRespVO convertToRespVO(KgKnowledgeCategoryDO kgKnowledgeCategoryDO);

    /**
     * DOList 转换为 RespVOList
     * @param kgKnowledgeCategoryDOList 实体对象列表
     * @return List<KgKnowledgeCategoryRespVO>
     */
     List<KgKnowledgeCategoryRespVO> convertToRespVOList(List<KgKnowledgeCategoryDO> kgKnowledgeCategoryDOList);
}
