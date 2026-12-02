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

package tech.qiantong.qknow.module.kb.convert.skills;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qknow.module.kb.controller.admin.skills.vo.KbSkillsPageReqVO;
import tech.qiantong.qknow.module.kb.controller.admin.skills.vo.KbSkillsRespVO;
import tech.qiantong.qknow.module.kb.controller.admin.skills.vo.KbSkillsSaveReqVO;
import tech.qiantong.qknow.module.kb.dal.dataobject.skills.KbSkillsDO;

import java.util.List;

/**
 * skills Convert
 *
 * @author qknow
 * @date 2026-06-17
 */
@Mapper
public interface KbSkillsConvert {
    KbSkillsConvert INSTANCE = Mappers.getMapper(KbSkillsConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param kbSkillsPageReqVO 请求参数
     * @return KbSkillsDO
     */
     KbSkillsDO convertToDO(KbSkillsPageReqVO kbSkillsPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param kbSkillsSaveReqVO 保存请求参数
     * @return KbSkillsDO
     */
     KbSkillsDO convertToDO(KbSkillsSaveReqVO kbSkillsSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param kbSkillsDO 实体对象
     * @return KbSkillsRespVO
     */
     KbSkillsRespVO convertToRespVO(KbSkillsDO kbSkillsDO);

    /**
     * DOList 转换为 RespVOList
     * @param kbSkillsDOList 实体对象列表
     * @return List<KbSkillsRespVO>
     */
     List<KbSkillsRespVO> convertToRespVOList(List<KbSkillsDO> kbSkillsDOList);
}
