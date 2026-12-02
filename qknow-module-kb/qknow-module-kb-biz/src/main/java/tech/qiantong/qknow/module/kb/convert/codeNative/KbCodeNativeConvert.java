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

package tech.qiantong.qknow.module.kb.convert.codeNative;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qknow.module.kb.controller.admin.codeNative.vo.KbCodeNativePageReqVO;
import tech.qiantong.qknow.module.kb.controller.admin.codeNative.vo.KbCodeNativeRespVO;
import tech.qiantong.qknow.module.kb.controller.admin.codeNative.vo.KbCodeNativeSaveReqVO;
import tech.qiantong.qknow.module.kb.dal.dataobject.codeNative.KbCodeNativeDO;

/**
 * 白盒化开发 Convert
 *
 * @author qknow
 * @date 2026-04-09
 */
@Mapper
public interface KbCodeNativeConvert {
    KbCodeNativeConvert INSTANCE = Mappers.getMapper(KbCodeNativeConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param kbCodeNativePageReqVO 请求参数
     * @return KbCodeNativeDO
     */
     KbCodeNativeDO convertToDO(KbCodeNativePageReqVO kbCodeNativePageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param kbCodeNativeSaveReqVO 保存请求参数
     * @return KbCodeNativeDO
     */
     KbCodeNativeDO convertToDO(KbCodeNativeSaveReqVO kbCodeNativeSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param kbCodeNativeDO 实体对象
     * @return KbCodeNativeRespVO
     */
     KbCodeNativeRespVO convertToRespVO(KbCodeNativeDO kbCodeNativeDO);

    /**
     * DOList 转换为 RespVOList
     * @param kbCodeNativeDOList 实体对象列表
     * @return List<KbCodeNativeRespVO>
     */
     List<KbCodeNativeRespVO> convertToRespVOList(List<KbCodeNativeDO> kbCodeNativeDOList);
}
