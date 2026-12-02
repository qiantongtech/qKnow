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

package tech.qiantong.qknow.module.ext.convert.extStructTask;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qknow.module.ext.controller.admin.extStructTask.vo.ExtStructTaskPageReqVO;
import tech.qiantong.qknow.module.ext.controller.admin.extStructTask.vo.ExtStructTaskRespVO;
import tech.qiantong.qknow.module.ext.controller.admin.extStructTask.vo.ExtStructTaskSaveReqVO;
import tech.qiantong.qknow.module.ext.dal.dataobject.extStructTask.ExtStructTaskDO;

/**
 * 结构化抽取任务 Convert
 *
 * @author qknow
 * @date 2025-02-25
 */
@Mapper
public interface ExtStructTaskConvert {
    ExtStructTaskConvert INSTANCE = Mappers.getMapper(ExtStructTaskConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param extStructTaskPageReqVO 请求参数
     * @return ExtStructTaskDO
     */
     ExtStructTaskDO convertToDO(ExtStructTaskPageReqVO extStructTaskPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param extStructTaskSaveReqVO 保存请求参数
     * @return ExtStructTaskDO
     */
     ExtStructTaskDO convertToDO(ExtStructTaskSaveReqVO extStructTaskSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param extStructTaskDO 实体对象
     * @return ExtStructTaskRespVO
     */
     ExtStructTaskRespVO convertToRespVO(ExtStructTaskDO extStructTaskDO);

    /**
     * DOList 转换为 RespVOList
     * @param extStructTaskDOList 实体对象列表
     * @return List<ExtStructTaskRespVO>
     */
     List<ExtStructTaskRespVO> convertToRespVOList(List<ExtStructTaskDO> extStructTaskDOList);
}
