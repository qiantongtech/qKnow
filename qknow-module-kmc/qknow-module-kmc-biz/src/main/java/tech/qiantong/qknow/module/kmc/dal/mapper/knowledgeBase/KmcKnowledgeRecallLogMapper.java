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

package tech.qiantong.qknow.module.kmc.dal.mapper.knowledgeBase;

import tech.qiantong.qknow.common.core.page.PageResult;
import tech.qiantong.qknow.module.kmc.controller.admin.knowledgeBase.vo.KmcKnowledgeRecallLogPageReqVO;
import tech.qiantong.qknow.module.kmc.dal.dataobject.knowledgeBase.KmcKnowledgeRecallLogDO;
import tech.qiantong.qknow.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qknow.mybatis.core.query.LambdaQueryWrapperX;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 召回记录Mapper接口
 *
 * @author qknow
 * @date 2025-07-24
 */
public interface KmcKnowledgeRecallLogMapper extends BaseMapperX<KmcKnowledgeRecallLogDO> {

    default PageResult<KmcKnowledgeRecallLogDO> selectPage(KmcKnowledgeRecallLogPageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        // 构造动态查询条件
        return selectPage(reqVO, new LambdaQueryWrapperX<KmcKnowledgeRecallLogDO>()
                .eqIfPresent(KmcKnowledgeRecallLogDO::getWorkspaceId, reqVO.getWorkspaceId())
                .eqIfPresent(KmcKnowledgeRecallLogDO::getKnowledgeId, reqVO.getKnowledgeId())
                .likeIfPresent(KmcKnowledgeRecallLogDO::getQuery, reqVO.getQuery())
                .eqIfPresent(KmcKnowledgeRecallLogDO::getCreateTime, reqVO.getCreateTime())
                .betweenIfPresent(KmcKnowledgeRecallLogDO::getCreateTime, reqVO.getBeginCreateTime(), reqVO.getEndCreateTime())
                .eqIfPresent(KmcKnowledgeRecallLogDO::getCreatorId, reqVO.getCreatorId())
                // 如果 reqVO.getName() 不为空，则添加 name 的精确匹配条件（name = '<name>'）
                // .likeIfPresent(KmcKnowledgeRecallLogDO::getName, reqVO.getName())
                // 按照 createTime 字段降序排序
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }
}
