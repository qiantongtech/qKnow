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

package tech.qiantong.qknow.module.kb.dal.mapper.tool;

import tech.qiantong.qknow.module.kb.dal.dataobject.tool.KbToolDO;
import java.util.Arrays;
import com.github.yulichang.base.MPJBaseMapper;
import tech.qiantong.qknow.common.core.page.PageResult;
import java.util.HashSet;
import java.util.Set;
import tech.qiantong.qknow.module.kb.controller.admin.tool.vo.KbToolPageReqVO;
import tech.qiantong.qknow.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qknow.mybatis.core.query.LambdaQueryWrapperX;

/**
 * 工具管理Mapper接口
 *
 * @author qknow
 * @date 2026-03-19
 */
public interface KbToolMapper extends BaseMapperX<KbToolDO> {

    default PageResult<KbToolDO> selectPage(KbToolPageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        // 构造动态查询条件
        return selectPage(reqVO, new LambdaQueryWrapperX<KbToolDO>()
                .eqIfPresent(KbToolDO::getWorkspaceId, reqVO.getWorkspaceId())
                .likeIfPresent(KbToolDO::getName, reqVO.getName())
                .eqIfPresent(KbToolDO::getDescription, reqVO.getDescription())
                .eqIfPresent(KbToolDO::getTags, reqVO.getTags())
                .eqIfPresent(KbToolDO::getType, reqVO.getType())
                .eqIfPresent(KbToolDO::getSource, reqVO.getSource())
                .eqIfPresent(KbToolDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(KbToolDO::getStatus, reqVO.getStatus())
                .inIfPresent(KbToolDO::getCategoryId, reqVO.getCategoryIdList())
                // 如果 reqVO.getName() 不为空，则添加 name 的精确匹配条件（name = '<name>'）
                // .likeIfPresent(KbToolDO::getName, reqVO.getName())
                // 按照 createTime 字段降序排序
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }
}
