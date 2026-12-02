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

package tech.qiantong.qknow.module.ai.convert.modelMarket;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qknow.module.ai.controller.admin.modelMarket.vo.AiApiKeyPageReqVO;
import tech.qiantong.qknow.module.ai.controller.admin.modelMarket.vo.AiApiKeyRespVO;
import tech.qiantong.qknow.module.ai.controller.admin.modelMarket.vo.AiApiKeySaveReqVO;
import tech.qiantong.qknow.module.ai.dal.dataobject.modelMarket.AiApiKeyDO;

/**
 * API秘钥 Convert
 *
 * @author qknow
 * @date 2025-12-23
 */
@Mapper
public interface AiApiKeyConvert {
    AiApiKeyConvert INSTANCE = Mappers.getMapper(AiApiKeyConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param aiApiKeyPageReqVO 请求参数
     * @return AiApiKeyDO
     */
     AiApiKeyDO convertToDO(AiApiKeyPageReqVO aiApiKeyPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param aiApiKeySaveReqVO 保存请求参数
     * @return AiApiKeyDO
     */
     AiApiKeyDO convertToDO(AiApiKeySaveReqVO aiApiKeySaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param aiApiKeyDO 实体对象
     * @return AiApiKeyRespVO
     */
     AiApiKeyRespVO convertToRespVO(AiApiKeyDO aiApiKeyDO);

    /**
     * DOList 转换为 RespVOList
     * @param aiApiKeyDOList 实体对象列表
     * @return List<AiApiKeyRespVO>
     */
     List<AiApiKeyRespVO> convertToRespVOList(List<AiApiKeyDO> aiApiKeyDOList);
}
