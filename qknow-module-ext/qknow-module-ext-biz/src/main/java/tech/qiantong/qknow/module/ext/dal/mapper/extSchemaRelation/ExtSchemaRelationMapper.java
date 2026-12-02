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

package tech.qiantong.qknow.module.ext.dal.mapper.extSchemaRelation;

import tech.qiantong.qknow.module.ext.dal.dataobject.extSchemaRelation.ExtSchemaRelationDO;
import java.util.Arrays;
import com.github.yulichang.base.MPJBaseMapper;
import tech.qiantong.qknow.common.core.page.PageResult;
import java.util.HashSet;
import java.util.Set;
import tech.qiantong.qknow.module.ext.controller.admin.extSchemaRelation.vo.ExtSchemaRelationPageReqVO;
import tech.qiantong.qknow.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qknow.mybatis.core.query.LambdaQueryWrapperX;

/**
 * 关系配置Mapper接口
 *
 * @author qknow
 * @date 2025-02-18
 */
public interface ExtSchemaRelationMapper extends BaseMapperX<ExtSchemaRelationDO> {

    default PageResult<ExtSchemaRelationDO> selectPage(ExtSchemaRelationPageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        // 构造动态查询条件
        LambdaQueryWrapperX<ExtSchemaRelationDO> queryWrapper = new LambdaQueryWrapperX<>();

        // 普通的条件
        queryWrapper.eqIfPresent(ExtSchemaRelationDO::getWorkspaceId, reqVO.getWorkspaceId())
                .eqIfPresent(ExtSchemaRelationDO::getStartSchemaId, reqVO.getStartSchemaId())
                .eqIfPresent(ExtSchemaRelationDO::getRelation, reqVO.getRelation())
                .eqIfPresent(ExtSchemaRelationDO::getEndSchemaId, reqVO.getEndSchemaId())
                .eqIfPresent(ExtSchemaRelationDO::getInverseFlag, reqVO.getInverseFlag())
                .eqIfPresent(ExtSchemaRelationDO::getCreateTime, reqVO.getCreateTime());

        // 判断传入的 startEndId，如果不为空，添加查询条件
        if (reqVO.getStartEndId() != null) {
            queryWrapper.eq(ExtSchemaRelationDO::getStartSchemaId, reqVO.getStartEndId())
                    .or()
                    .eq(ExtSchemaRelationDO::getEndSchemaId, reqVO.getStartEndId());
        }

        // 按照 createTime 字段降序排序
        queryWrapper.orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns);

        return selectPage(reqVO, queryWrapper);
    }
}
