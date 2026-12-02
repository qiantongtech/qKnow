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

package tech.qiantong.qknow.module.ext.convert.extRelationMappingMiddle;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qknow.module.ext.controller.admin.extRelationMappingMiddle.vo.ExtRelationMappingMiddlePageReqVO;
import tech.qiantong.qknow.module.ext.controller.admin.extRelationMappingMiddle.vo.ExtRelationMappingMiddleRespVO;
import tech.qiantong.qknow.module.ext.controller.admin.extRelationMappingMiddle.vo.ExtRelationMappingMiddleSaveReqVO;
import tech.qiantong.qknow.module.ext.dal.dataobject.extRelationMappingMiddle.ExtRelationMappingMiddleDO;

import java.util.List;

/**
 * 关系映射中间 Convert
 *
 * @author qknow
 * @date 2025-12-16
 */
@Mapper
public interface ExtRelationMappingMiddleConvert {
    ExtRelationMappingMiddleConvert INSTANCE = Mappers.getMapper(ExtRelationMappingMiddleConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param extRelationMappingMiddlePageReqVO 请求参数
     * @return ExtRelationMappingMiddleDO
     */
     ExtRelationMappingMiddleDO convertToDO(ExtRelationMappingMiddlePageReqVO extRelationMappingMiddlePageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param extRelationMappingMiddleSaveReqVO 保存请求参数
     * @return ExtRelationMappingMiddleDO
     */
     ExtRelationMappingMiddleDO convertToDO(ExtRelationMappingMiddleSaveReqVO extRelationMappingMiddleSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param extRelationMappingMiddleDO 实体对象
     * @return ExtRelationMappingMiddleRespVO
     */
     ExtRelationMappingMiddleRespVO convertToRespVO(ExtRelationMappingMiddleDO extRelationMappingMiddleDO);

    /**
     * DOList 转换为 RespVOList
     * @param extRelationMappingMiddleDOList 实体对象列表
     * @return List<ExtRelationMappingMiddleRespVO>
     */
     List<ExtRelationMappingMiddleRespVO> convertToRespVOList(List<ExtRelationMappingMiddleDO> extRelationMappingMiddleDOList);
}
