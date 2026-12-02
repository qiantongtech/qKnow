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

package tech.qiantong.qknow.module.kb.convert.runtime;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qknow.module.kb.controller.admin.runtime.vo.KbRuntimePageReqVO;
import tech.qiantong.qknow.module.kb.controller.admin.runtime.vo.KbRuntimeRespVO;
import tech.qiantong.qknow.module.kb.controller.admin.runtime.vo.KbRuntimeSaveReqVO;
import tech.qiantong.qknow.module.kb.dal.dataobject.runtime.KbRuntimeDO;

import java.util.List;

/**
 * bot运行 Convert
 *
 * @author qknow
 * @date 2026-03-18
 */
@Mapper
public interface KbRuntimeConvert {
    KbRuntimeConvert INSTANCE = Mappers.getMapper(KbRuntimeConvert.class);

    /**
     * PageReqVO 转换为 DO
     *
     * @param kbRuntimePageReqVO 请求参数
     * @return KbRuntimeDO
     */
    KbRuntimeDO convertToDO(KbRuntimePageReqVO kbRuntimePageReqVO);

    /**
     * SaveReqVO 转换为 DO
     *
     * @param kbRuntimeSaveReqVO 保存请求参数
     * @return KbRuntimeDO
     */
    KbRuntimeDO convertToDO(KbRuntimeSaveReqVO kbRuntimeSaveReqVO);

    /**
     * DO 转换为 RespVO
     *
     * @param kbRuntimeDO 实体对象
     * @return KbRuntimeRespVO
     */
    KbRuntimeRespVO convertToRespVO(KbRuntimeDO kbRuntimeDO);

    /**
     * DOList 转换为 RespVOList
     *
     * @param kbRuntimeDOList 实体对象列表
     * @return List<KbRuntimeRespVO>
     */
    List<KbRuntimeRespVO> convertToRespVOList(List<KbRuntimeDO> kbRuntimeDOList);
}
