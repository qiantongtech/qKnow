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

package tech.qiantong.qknow.module.ext.convert.unstructTaskRelation;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qknow.module.ext.controller.admin.unstructTaskRelation.vo.ExtUnstructTaskRelationPageReqVO;
import tech.qiantong.qknow.module.ext.controller.admin.unstructTaskRelation.vo.ExtUnstructTaskRelationRespVO;
import tech.qiantong.qknow.module.ext.controller.admin.unstructTaskRelation.vo.ExtUnstructTaskRelationSaveReqVO;
import tech.qiantong.qknow.module.ext.dal.dataobject.unstructTaskRelation.ExtUnstructTaskRelationDO;

import java.util.List;

/**
 * 任务文件关联 Convert
 *
 * @author qknow
 * @date 2025-04-03
 */
@Mapper
public interface ExtUnstructTaskRelationConvert {
    ExtUnstructTaskRelationConvert INSTANCE = Mappers.getMapper(ExtUnstructTaskRelationConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param extUnstructTaskRelationPageReqVO 请求参数
     * @return ExtUnstructTaskRelationDO
     */
     ExtUnstructTaskRelationDO convertToDO(ExtUnstructTaskRelationPageReqVO extUnstructTaskRelationPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param extUnstructTaskRelationSaveReqVO 保存请求参数
     * @return ExtUnstructTaskRelationDO
     */
     ExtUnstructTaskRelationDO convertToDO(ExtUnstructTaskRelationSaveReqVO extUnstructTaskRelationSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param extUnstructTaskRelationDO 实体对象
     * @return ExtUnstructTaskRelationRespVO
     */
     ExtUnstructTaskRelationRespVO convertToRespVO(ExtUnstructTaskRelationDO extUnstructTaskRelationDO);

    /**
     * DOList 转换为 RespVOList
     * @param extUnstructTaskRelationDOList 实体对象列表
     * @return List<ExtUnstructTaskRelationRespVO>
     */
     List<ExtUnstructTaskRelationRespVO> convertToRespVOList(List<ExtUnstructTaskRelationDO> extUnstructTaskRelationDOList);
}
