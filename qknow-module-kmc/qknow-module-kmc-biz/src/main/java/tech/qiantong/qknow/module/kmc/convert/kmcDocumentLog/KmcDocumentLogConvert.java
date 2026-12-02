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

package tech.qiantong.qknow.module.kmc.convert.kmcDocumentLog;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qknow.module.kmc.controller.admin.kmcDocumentLog.vo.KmcDocumentLogPageReqVO;
import tech.qiantong.qknow.module.kmc.controller.admin.kmcDocumentLog.vo.KmcDocumentLogRespVO;
import tech.qiantong.qknow.module.kmc.controller.admin.kmcDocumentLog.vo.KmcDocumentLogSaveReqVO;
import tech.qiantong.qknow.module.kmc.dal.dataobject.kmcDocumentLog.KmcDocumentLogDO;

import java.util.List;

/**
 * 文件操作日志 Convert
 *
 * @author qknow
 * @date 2025-03-24
 */
@Mapper
public interface KmcDocumentLogConvert {
    KmcDocumentLogConvert INSTANCE = Mappers.getMapper(KmcDocumentLogConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param kmcDocumentLogPageReqVO 请求参数
     * @return KmcDocumentLogDO
     */
    KmcDocumentLogDO convertToDO(KmcDocumentLogPageReqVO kmcDocumentLogPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param kmcDocumentLogSaveReqVO 保存请求参数
     * @return KmcDocumentLogDO
     */
    KmcDocumentLogDO convertToDO(KmcDocumentLogSaveReqVO kmcDocumentLogSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param kmcDocumentLogDO 实体对象
     * @return KmcDocumentLogRespVO
     */
    KmcDocumentLogRespVO convertToRespVO(KmcDocumentLogDO kmcDocumentLogDO);

    /**
     * DOList 转换为 RespVOList
     * @param kmcDocumentLogDOList 实体对象列表
     * @return List<KmcDocumentLogRespVO>
     */
    List<KmcDocumentLogRespVO> convertToRespVOList(List<KmcDocumentLogDO> kmcDocumentLogDOList);
}
